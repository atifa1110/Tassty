package com.example.tassty.screen.recommended_menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import com.example.core.domain.usecase.CreateNewCollectionUseCase
import com.example.core.domain.usecase.GetCartsByRestaurantIdUseCase
import com.example.core.domain.usecase.GetCollectionsByIdUseCase
import com.example.core.domain.usecase.GetCollectionsUseCase
import com.example.core.domain.usecase.GetRecommendedMenusForHomeUseCase
import com.example.core.domain.usecase.GetRecommendedMenusPagedUseCase
import com.example.core.domain.usecase.SaveMenuCollectionsUseCase
import com.example.core.ui.mapper.toDomain
import com.example.core.ui.mapper.toUiModel
import com.example.core.ui.model.MenuUiModel
import com.example.core.utils.toImmutableListState
import com.example.tassty.screen.bestseller.BestSellerUiEffect
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecommendedMenuViewModel @Inject constructor(
    private val getRecommendedMenusPagedUseCase: GetRecommendedMenusPagedUseCase,
    private val getCartsByRestaurantIdUseCase: GetCartsByRestaurantIdUseCase,
    private val saveMenuCollectionsUseCase: SaveMenuCollectionsUseCase,
    private val getCollectionsByIdUseCase: GetCollectionsByIdUseCase,
    private val getCollectionsUseCase: GetCollectionsUseCase,
    private val createNewCollectionUseCase: CreateNewCollectionUseCase
) : ViewModel(){

    private val _internalState = MutableStateFlow(RecommendedMenuInternalState())

    private val _uiEffect = Channel<BestSellerUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    private val collectionsFlow = combine(
        getCollectionsUseCase().map { list -> list.map { it.toUiModel() }.toImmutableList() },
        _internalState.map { it.selectedCollectionIds }.distinctUntilChanged()
    ) { collections, selectedIds ->
        collections.map { it.copy(isSelected = selectedIds.contains(it.id)) }.toImmutableList()
    }.flowOn(Dispatchers.Default)

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val pagedMenusFlow: Flow<PagingData<MenuUiModel>> = _internalState
        .map { it.query }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            getRecommendedMenusPagedUseCase()
                .map { pagingData ->
                    pagingData.map { domainModel -> domainModel.toUiModel() }
                        .filter { uiModel ->
                            if (query.isBlank()) true
                            else uiModel.name.contains(query, ignoreCase = true)
                        }
                }
        }
        .cachedIn(viewModelScope)

    val uiState: StateFlow<RecommendedMenuUiState> = combine(
        getCartsByRestaurantIdUseCase(""),
        _internalState,
        collectionsFlow
    ) { cart, internal, collections ->
        RecommendedMenuUiState(
            query = internal.query,
            totalItems = cart.totalQuantity,
            totalPrice = cart.totalPrice,
            isCollectionSheetVisible = internal.isCollectionSheetVisible,
            collections = collections,
            isAddCollectionSheet = internal.isAddCollectionSheet,
            newCollectionName = internal.newCollectionName
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RecommendedMenuUiState()
    )

    fun onQueryChanged(query: String) {
        _internalState.update { it.copy(query = query) }
    }

    fun onShowCollectionSheet(){
        _internalState.update {
            it.copy(isCollectionSheetVisible = false)
        }
    }

    fun onMenuFavorite(menu: MenuUiModel){
        viewModelScope.launch {
            val savedIds = getCollectionsByIdUseCase(menu.id)
            _internalState.update {
                it.copy(
                    selectedCollectionIds = savedIds.toSet(),
                    isCollectionSheetVisible = true,
                    selectedMenu = menu
                )
            }
        }
    }

    fun onCollectionCheckChange(id: String){
        _internalState.update { state ->
            val current = state.selectedCollectionIds.toMutableSet()
            if (current.contains(id)) current.remove(id) else current.add(id)
            state.copy(selectedCollectionIds = current)
        }
    }

    fun onSaveToCollection(){
        val state = _internalState.value
        val menu = state.selectedMenu
        val selectedCollectionIds = state.selectedCollectionIds.toList()

        viewModelScope.launch {
            try {
                saveMenuCollectionsUseCase(
                    menu = menu.toDomain(),
                    collectionIdsFromUser = selectedCollectionIds
                )
                _internalState.update {
                    it.copy(isCollectionSheetVisible = false)
                }
            } catch (e: Exception) {
                _uiEffect.send(BestSellerUiEffect.ShowMessage(e.message?:""))
            }
        }
    }

    fun onShowAddCollectionSheet(){
        _internalState.update { it.copy(isAddCollectionSheet = true) }
    }

    fun onDismissAddCollectionSheet(){
        _internalState.update { it.copy(isAddCollectionSheet = false) }
    }

    fun onNewCollectionNameChanged(name: String){
        _internalState.update { it.copy(newCollectionName = name) }
    }

    fun onCreateNewCollection() = viewModelScope.launch {
        try {
            createNewCollectionUseCase(_internalState.value.newCollectionName)
            _internalState.update {
                it.copy(
                    isAddCollectionSheet = false,
                    isCollectionSheetVisible = true,
                    newCollectionName = ""
                )
            }
        }catch (e: Exception){
            _uiEffect.send(BestSellerUiEffect.ShowMessage(e.message?:""))
        }
    }
}