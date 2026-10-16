package com.example.tassty.screen.card

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.DeleteUserCardUseCase
import com.example.core.domain.usecase.GetUserCardUseCase
import com.example.core.ui.mapper.toUiModel
import com.example.core.utils.toImmutableListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CardViewModel @Inject constructor(
    private val getUserCardUseCase: GetUserCardUseCase,
    private val deleteUserCardUseCase: DeleteUserCardUseCase
) : ViewModel() {

    private val _internalState = MutableStateFlow(CardInternalState())

    private val _uiEvent = Channel<CardEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private val allCardFlow = combine(
        getUserCardUseCase(),
        _internalState.map { Pair(it.revealedCardIds, it.deletedCardIds) }.distinctUntilChanged()
    ) { response, (revealedIds, deletedIds) ->
        response.toImmutableListState { address ->
            val uiModel = address.toUiModel()
            uiModel.copy(
                isSwipeActionVisible = revealedIds.contains(uiModel.id)
            )
        }.let { resourceState ->
            val filteredList = resourceState.data?.filter {
                !deletedIds.contains(it.id)
            }?.toImmutableList()

            resourceState.copy(data = filteredList)
        }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()


    val uiState: StateFlow<CardUiState> = combine(
        allCardFlow,
        _internalState
    ) { cards, internal ->

        CardUiState(
            cardPayment = cards,
            isDeleteCardSheetVisible = internal.isDeleteCardSheetVisible,
            selectedCard = internal.selectedCard
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CardUiState()
    )

    fun onRevealChange(cardId: String, isRevealed: Boolean) {
        _internalState.update { state ->
            state.copy(
                revealedCardIds = if (isRevealed) {
                    setOf(cardId)
                } else {
                    emptySet()
                }
            )
        }
    }

    fun handleDeleteCardById(cardId: String){
        viewModelScope.launch {
            deleteUserCardUseCase(cardId = cardId).collect { result->
                when(result){
                    is TasstyResponse.Error -> {
                        _uiEvent.send(CardEvent.ShowMessage(result.meta.message))
                    }
                    is TasstyResponse.Loading -> {}
                    is TasstyResponse.Success -> {
                        _internalState.update {
                            it.copy(
                                selectedCard = null,
                                isDeleteCardSheetVisible = false,
                                revealedCardIds = emptySet(),
                                deletedCardIds = it.deletedCardIds + cardId
                            )
                        }
                        _uiEvent.send(CardEvent.ShowMessage(result.data?:""))
                    }
                }
            }
        }
    }

    fun onDismissDeleteAddress(){
        _internalState.update {
            it.copy(
                selectedCard = null,
                isDeleteCardSheetVisible = false,
                revealedCardIds = emptySet(),
                deletedCardIds = emptySet()
            )
        }
    }

    fun onSelectedAddress(cardId: String){
        _internalState.update { it.copy(selectedCard = cardId, isDeleteCardSheetVisible = true) }
    }

}