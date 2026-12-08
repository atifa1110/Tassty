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
    getUserCardUseCase: GetUserCardUseCase,
    private val deleteUserCardUseCase: DeleteUserCardUseCase
) : ViewModel() {

    private val _internalState = MutableStateFlow(CardInternalState())

    private val _uiEvent = Channel<CardEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private val cardsDataFlow = getUserCardUseCase().map { response ->
            response.toImmutableListState { cardUser -> cardUser.toUiModel() }
        }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<CardUiState> = combine(
        cardsDataFlow,
        _internalState
    ) { resource, internal ->

        val cleanedData = resource.data?.map { card ->
            card.copy(isSwipeActionVisible = internal.revealedCardIds.contains(card.id))
        }?.filter { card ->
            !internal.deletedCardIds.contains(card.id)
        }?.toImmutableList()

        CardUiState(
            cardPayment = resource.copy(data = cleanedData),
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
                        _internalState.update {
                            it.copy(
                                selectedCard = null,
                                isDeleteCardSheetVisible = false
                            )
                        }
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

    fun onDismissDeleteCard(){
        _internalState.update {
            it.copy(
                selectedCard = null,
                isDeleteCardSheetVisible = false,
                revealedCardIds = emptySet(),
                deletedCardIds = emptySet()
            )
        }
    }

    fun onSelectedCard(cardId: String){
        _internalState.update { it.copy(selectedCard = cardId, isDeleteCardSheetVisible = true) }
    }
}