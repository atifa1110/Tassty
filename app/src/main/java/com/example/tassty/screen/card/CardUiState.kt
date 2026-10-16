package com.example.tassty.screen.card

import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.CardUserUiModel
import kotlinx.collections.immutable.ImmutableList

data class CardUiState(
    val cardPayment: Resource<ImmutableList<CardUserUiModel>> = Resource(),
    val isDeleteCardSheetVisible: Boolean = false,
    val selectedCard: String? = null
)

data class CardInternalState(
    val revealedCardIds: Set<String> = emptySet(),
    val isDeleteCardSheetVisible: Boolean = false,
    val selectedCard: String? = null,
    val deletedCardIds: Set<String> = emptySet()
)

sealed class CardEvent{
    data class ShowMessage(val message: String) : CardEvent()
}