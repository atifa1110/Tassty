package com.example.tassty.screen.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.Resource
import com.example.core.domain.usecase.GetAllCategoriesUseCase
import com.example.core.domain.usecase.GetFilterOptionsUseCase
import com.example.core.domain.usecase.GetMenuYouSearchUseCase
import com.example.core.domain.usecase.GetRestaurantYouSearchUseCase
import com.example.core.domain.usecase.GetSearchHistoryUseCase
import com.example.core.domain.usecase.GetSearchPopularUseCase
import com.example.core.domain.usecase.GetSearchRestaurantUseCase
import com.example.core.domain.usecase.SaveSearchQueryUseCase
import com.example.core.domain.utils.SearchFilter
import com.example.core.utils.mapToResource
import com.example.core.utils.FilterManager
import com.example.core.ui.mapper.FilterCategory
import com.example.core.ui.mapper.toUiModel
import com.example.core.utils.toImmutableListState
import com.example.tassty.model.mapToActiveFilters
import com.example.tassty.screen.category.FilterState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import kotlin.collections.map

/**
 * UI Architecture Pattern:
 * - **MVI (Model-View-Intent)**: The UI sends "Events" (Intents) and observes a single "State".
 * - **_internalState**: Holds temporary UI logic state (e.g., query text, visibility of sheets).
 * - **uiState**: The final, immutable state exposed to the UI, combined from all data streams.
 */

/**
 * ViewModel for the Search screen that orchestrates the entire search and discovery experience.
 * * This class handles:
 * - **Filter Management**: Delegates filter logic to [filterManager] to set selected filters into active states seamlessly.
 * - **Discovery Content**: Populates the initial page by fetching categories, featured restaurants, and menus through dedicated UseCases.
 * - **Dynamic Searching**: Powering the search page by handling real-time, debounced restaurant queries and complex filtering.
 * - **State Synchronization**: Merging multiple data streams into a single, reactive [uiState] for the UI to consume.
 */
@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val filterManager: FilterManager,
    getSearchHistoryUseCase: GetSearchHistoryUseCase,
    getSearchPopularUseCase: GetSearchPopularUseCase,
    getAllCategoriesUseCase: GetAllCategoriesUseCase,
    getSearchRestaurantUseCase: GetSearchRestaurantUseCase,
    getRestaurantUseCase: GetRestaurantYouSearchUseCase,
    getMenuSearchUseCase: GetMenuYouSearchUseCase,
    getFilterOptionsUseCase: GetFilterOptionsUseCase,
    private val saveSearchQueryUseCase: SaveSearchQueryUseCase,
) : ViewModel(), FilterManager by filterManager {

    private val _internalState = MutableStateFlow(SearchInternalState())

    private val _isPopularExpanded = MutableStateFlow(false)
    val isPopularExpanded: StateFlow<Boolean> = _isPopularExpanded.asStateFlow()

    /**
     * - Master filter options are mapped and combined with the current filter selection state (`filterData`).
     * - The `isSelected` status is now directly handled here (reactive stream),
     * - keeping the `uiState` clean from mapping or re-mapping selection states.
     */
    private val filterStateFlow = combine(
        getFilterOptionsUseCase(),
        filterData
    ) { resource, currentFilterData ->
        resource.mapToResource { data ->
            val selectedMap = currentFilterData.selected
            FilterState(
                sortList = data.sortOptions.map { sort ->
                    sort.toUiModel(FilterCategory.SORT).copy(isSelected = sort.key == selectedMap[FilterCategory.SORT])
                },
                priceRanges = data.priceRangeOptions.map { price ->
                    price.toUiModel(FilterCategory.PRICE).copy(isSelected = price.key == selectedMap[FilterCategory.PRICE])
                },
                ratingsOptions = data.ratingOptions.map { rating ->
                    rating.toUiModel(FilterCategory.RATING).copy(isSelected = rating.key == selectedMap[FilterCategory.RATING])
                },
                modesOptions = data.modeOptions.map { mode ->
                    mode.toUiModel(FilterCategory.MODE).copy(isSelected = mode.key == selectedMap[FilterCategory.MODE])
                },
                cuisineOptions = data.cuisineOptions.map { cuisine ->
                    cuisine.toUiModel(FilterCategory.CUISINE).copy(isSelected = cuisine.key == selectedMap[FilterCategory.CUISINE])
                }
            )
        }
    }.flowOn(Dispatchers.Default)


    private val categoriesFlow = getAllCategoriesUseCase()
        .map { it.toImmutableListState { category -> category.toUiModel() } }
        .distinctUntilChanged().flowOn(Dispatchers.Default)

    private val restaurantsFlow = getRestaurantUseCase()
        .map { it.toImmutableListState { resto -> resto.toUiModel() } }
        .distinctUntilChanged().flowOn(Dispatchers.Default)

    private val menusFlow = getMenuSearchUseCase()
        .map { it.toImmutableListState { menu -> menu.toUiModel() } }
        .distinctUntilChanged().flowOn(Dispatchers.Default)

    private val searchHistoryFlow = getSearchHistoryUseCase().map {
        it.map { history -> history.toUiModel() }
    }

    private val searchPopularFlow = getSearchPopularUseCase()
        .map { it.toImmutableListState { menu -> menu.toUiModel() } }
        .distinctUntilChanged().flowOn(Dispatchers.Default)

    /**
     * Combines multiple data sources (Categories, Featured Restaurants, and Menus).
     * Provides the default "Discovery" content shown before the user starts searching.
     */
    private val contentFlow = combine(
        categoriesFlow,
        restaurantsFlow,
        menusFlow,
        searchHistoryFlow,
        searchPopularFlow
    ) { categories, restaurants, menus , history, popular ->
        SearchContent(
            history = history,
            popular = popular,
            categories = categories,
            restaurants = restaurants,
            menus = menus
        )
    }

    /**
     * - Automatically manages search results based on user input and applied filters.
     *
     * - Logic Flow:
     * - 1. Monitoring: Watches for changes in both the search query text and applied filter options.
     * - 2. Trigger Condition: Automatically triggers a search if either a search query is entered OR any filter (such as cuisine, sort, price, etc.) is applied.
     * - 3. Reset State: Instantly returns an empty result if both the search box is cleared and all filters are reset.
     * - 4. Cancellation: Automatically cancels old search requests if a new query or filter change is initiated.
     * - 5. Dynamic API Mapping: Constructs the [SearchFilter] using the current query and applied filter categories to fetch matching restaurants.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val searchResultFlow = combine(
        _internalState.map { it.query }
            .distinctUntilChanged()
            .debounce { query -> if (query.isNotEmpty()) 300L else 0L },
        filterData.map { it.applied }.distinctUntilChanged()
    ) { query, appliedFilters ->
        Pair(query, appliedFilters)
    }.flatMapLatest { (query, appliedFilters) ->
        val hasQuery = query.isNotBlank()
        val hasActiveFilters = appliedFilters.isNotEmpty()

        if (!hasQuery && !hasActiveFilters) {
            flowOf(Resource(data = emptyList(), isLoading = true))
        } else {
            flow {
                val filter = SearchFilter(
                    keyword = query,
                    sorting = appliedFilters[FilterCategory.SORT],
                    priceRange = appliedFilters[FilterCategory.PRICE],
                    minRating = appliedFilters[FilterCategory.RATING]?.toDouble(),
                    mode = appliedFilters[FilterCategory.MODE],
                    cuisineId = appliedFilters[FilterCategory.CUISINE]
                )
                getSearchRestaurantUseCase(filter).collect { response ->
                    emit(response.mapToResource { data ->
                        data.map { it.toUiModel() }
                    })
                }
            }
        }
    }

    init {
        _internalState
            .map { it.query }
            .distinctUntilChanged()
            .debounce (800L)
            .map { it.trim() }
            .filter { it.length >= 3 }
            .onEach { query ->
                saveSearchQueryUseCase(query)
            }
            .launchIn(viewModelScope)
    }

    /**
     * Merges all data streams into a single source of truth for the UI.
     * Consolidates search results, filter selections, and discovery content.
     */
    val uiState: StateFlow<SearchUiState> = combine(
        _internalState,
        filterStateFlow,
        filterData,
        contentFlow,
        searchResultFlow
    ){ internal, filterMaster, filterData, content, search ->
        val data = filterMaster.data?: return@combine SearchUiState()

        val hasQuery = internal.query.isNotBlank()
        val hasActiveFilters = filterData.applied.isNotEmpty()

        SearchUiState(
            popular = content.popular,
            history = content.history,
            isSearching = hasQuery || hasActiveFilters,
            isSortSheetVisible = internal.isSortSheetVisible,
            isFilterSheetVisible = internal.isFilterSheetVisible,
            queryResult = search,
            categories = content.categories,
            restaurants = content.restaurants,
            menus = content.menus,
            sortList = data.sortList,
            priceRanges = data.priceRanges,
            ratingsOptions = data.ratingsOptions,
            modesOptions = data.modesOptions,
            cuisineOptions = data.cuisineOptions,
            query = internal.query,
            activeFilters = mapToActiveFilters(filterData,data)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState()
    )

    fun onEvent(event: SearchEvent) {
        when(event){
            is SearchEvent.ChangeQuery -> onQueryChange(event.query)
            is SearchEvent.Refresh -> {}
            is SearchEvent.Retry -> {}
            is SearchEvent.ClearError -> {}
            is SearchEvent.ShowFilterSheet -> _internalState.update { it.copy(isFilterSheetVisible = true) }
            is SearchEvent.UpdateDraftFilter -> {
                onFilterSelected(event.category,event.value)
            }
            is SearchEvent.ApplyFilters -> {
                _internalState.update {
                    applyFilters()
                    it.copy(isFilterSheetVisible = false)
                }
            }

            is SearchEvent.ResetFilter -> {
                _internalState.update {
                    resetFilters()
                    it.copy(isFilterSheetVisible = false)
                }
            }
            is SearchEvent.ShowSortSheet -> _internalState.update { it.copy(isSortSheetVisible = true) }
            is SearchEvent.ApplySort -> {
                _internalState.update {
                    applySort()
                    it.copy(isSortSheetVisible = false)
                }
            }

            is SearchEvent.ResetSort -> {
                _internalState.update {
                    resetSort()
                    it.copy(isSortSheetVisible = false)
                }
            }

            is SearchEvent.ExpandPopular -> {
                togglePopularExpand()
            }

            is SearchEvent.SelectCategory -> onCategoryClicked(event.cuisineId)
        }
    }

    fun togglePopularExpand() {
        _isPopularExpanded.value = !_isPopularExpanded.value
    }

    /**
     * Updates the search query and toggles the search screen visibility.
     * Determines whether to show discovery content or search results.
     */
    private fun onQueryChange(query: String) {
        val isSearching = query.isNotBlank()
        _internalState.update {
            it.copy(
                query = query,
                isSearching = isSearching
            )
        }
    }

    /**
     * Dipanggil ketika user mengklik salah satu kategori dari discovery list.
     * Otomatis menset filter cuisine dan langsung menerapkannya (applied).
     */
    fun onCategoryClicked(cuisineId: String) {
        onFilterSelected(FilterCategory.CUISINE, cuisineId)
        applyFilters()
    }

    override fun onCleared() {
        super.onCleared()
        resetFilters()
        resetSort()
    }
}

