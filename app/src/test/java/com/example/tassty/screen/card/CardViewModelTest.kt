package com.example.tassty.screen.card

import app.cash.turbine.test
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.DeleteUserCardUseCase
import com.example.core.domain.usecase.GetUserCardUseCase
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.screen.address.AddressEvent
import com.example.tassty.util.UserData
import com.example.tassty.utils.DataDummy
import com.example.tassty.utils.awaitState
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test


class CardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val getUserCardUseCase: GetUserCardUseCase = mockk(relaxed = true)
    private val deleteUserCardUseCase: DeleteUserCardUseCase = mockk(relaxed = true)

    private lateinit var viewModel: CardViewModel

    @Before
    fun setup() {
        every { getUserCardUseCase() } returns flowOf(DataDummy.cardResponseSuccess)
        viewModel = CardViewModel(getUserCardUseCase,deleteUserCardUseCase)
    }

    @Test
    fun `when getUserCardUseCase emits success, contentFlow should update categories state correctly`() = runTest {

        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.cardResponseSuccess)
        }

        every { getUserCardUseCase() } returns customFlow

        viewModel = CardViewModel(getUserCardUseCase,deleteUserCardUseCase)

        viewModel.uiState.test {
            // Skip initial state if necessary
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.cardPayment.isLoading)

            // Trigger refresh or observe the combined result
            val successState = awaitState { state ->
                state.cardPayment.data?.size == 2
            }

            // Verify the mapping results
            assertFalse(successState.cardPayment.isLoading)
            assertEquals(2, successState.cardPayment.data?.size)
            assertEquals("visa", successState.cardPayment.data?.get(0)?.cardBrand)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when getUserCardUseCase emits error, contentFlow should update card state with error message`() = runTest {
        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        // Mock use cases (other use cases can return empty or success to keep it simple)
        every { getUserCardUseCase() } returns customFlow

        viewModel = CardViewModel(getUserCardUseCase,deleteUserCardUseCase)

        // Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // Skip initial state
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.cardPayment.isLoading)

            // Trigger refresh or observe the combined result
            val errorState = awaitItem()
            assertFalse(errorState.cardPayment.isLoading)
            assertEquals("Network Error", errorState.cardPayment.errorMessage)
            assertEquals(null,errorState.cardPayment.data)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onRevealChange sets isSwipeActionVisible true for specified card`() = runTest {
        val cardIdSwipe = UserData.cards[0].id

        viewModel.uiState.test {
            val initialState = awaitState { state ->
                state.cardPayment.data?.size == 2
            }

            assertFalse(initialState.cardPayment.data?.find { it.id == cardIdSwipe }?.isSwipeActionVisible == true)
            assertFalse(initialState.cardPayment.data?.find { it.id == "CARD-002" }?.isSwipeActionVisible == true)

            viewModel.onRevealChange(cardId = cardIdSwipe, isRevealed = true)

            val revealedState = awaitState { state ->
                state.cardPayment.data?.find { it.id == cardIdSwipe }?.isSwipeActionVisible == true
            }

            assertTrue(revealedState.cardPayment.data?.find { it.id == cardIdSwipe }?.isSwipeActionVisible == true)
            assertFalse(revealedState.cardPayment.data?.find { it.id == "CARD-002" }?.isSwipeActionVisible == true)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onRevealChange sets isSwipeActionVisible false for specified card`() = runTest {
        val cardIdSwipe = UserData.cards[0].id

        viewModel.uiState.test {
            val initialState = awaitState { state ->
                state.cardPayment.data?.size == 2
            }

            assertFalse(initialState.cardPayment.data?.find { it.id == cardIdSwipe }?.isSwipeActionVisible == true)

            viewModel.onRevealChange(cardId = cardIdSwipe, isRevealed = true)

            val revealedState = awaitState { state ->
                state.cardPayment.data?.find { it.id == cardIdSwipe }?.isSwipeActionVisible == true
            }

            assertTrue(revealedState.cardPayment.data?.find { it.id == cardIdSwipe }?.isSwipeActionVisible == true)

            viewModel.onRevealChange(cardId =cardIdSwipe, isRevealed = false)

            val hiddenState = awaitState { state ->
                state.cardPayment.data?.find { it.id == cardIdSwipe }?.isSwipeActionVisible == false
            }
            assertFalse(hiddenState.cardPayment.data?.find { it.id == cardIdSwipe }?.isSwipeActionVisible == true)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onSelectedCard is called, should show delete sheet and set selected card`() = runTest {
        val targetCardId = UserData.cards[0].id

        viewModel = CardViewModel(getUserCardUseCase, deleteUserCardUseCase)

        viewModel.uiState.test {
            awaitState { state -> state.cardPayment.data?.size == 2 }

            viewModel.onSelectedCard(targetCardId)

            val selectedState = awaitState { state ->
                state.isDeleteCardSheetVisible && state.selectedCard == targetCardId
            }

            assertTrue(selectedState.isDeleteCardSheetVisible)
            assertEquals(targetCardId, selectedState.selectedCard)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when handleDeleteCardById success, card should be removed from list and show success message`() = runTest {
        val cardIdToDelete = UserData.cards[0].id
        val errorMessage = "Card deleted successfully"

        every { deleteUserCardUseCase(cardId = cardIdToDelete) } returns flowOf(DataDummy.cardDeleteeResponse)

        viewModel = CardViewModel(getUserCardUseCase,deleteUserCardUseCase)

        viewModel.uiState.test {
            val initialState = awaitState { state -> state.cardPayment.data?.size == 2 }
            assertEquals(2, initialState.cardPayment.data?.size)

            viewModel.onSelectedCard(cardIdToDelete)

            val selected = awaitState {
                state -> state.isDeleteCardSheetVisible &&
                    state.selectedCard == cardIdToDelete
            }

            assertEquals(cardIdToDelete, selected.selectedCard)
            assertTrue(selected.isDeleteCardSheetVisible)

            viewModel.handleDeleteCardById(cardIdToDelete)

            val finalState = awaitState { state ->
                !state.isDeleteCardSheetVisible &&
                        state.selectedCard == null &&
                        state.cardPayment.data?.size == 1
            }

            assertFalse(finalState.isDeleteCardSheetVisible)
            assertEquals(null, finalState.selectedCard)
            assertTrue(finalState.cardPayment.data?.none { it.id == cardIdToDelete } == true)

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.uiEvent.test {
            val emittedEvent = awaitItem()
            assertEquals(CardEvent.ShowMessage(errorMessage),emittedEvent)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when handleDeleteCardById error, should send error message event from meta message`() = runTest {
        val cardIdToDelete = UserData.cards[0].id
        val errorResponse = DataDummy.errorResponse

        every { deleteUserCardUseCase(cardId = cardIdToDelete) } returns flowOf(errorResponse)

        viewModel = CardViewModel(getUserCardUseCase, deleteUserCardUseCase)

        viewModel.uiState.test {
            val initialState = awaitState { state -> state.cardPayment.data?.size == 2 }
            assertEquals(2, initialState.cardPayment.data?.size)

            viewModel.onSelectedCard(cardIdToDelete)

            val selected = awaitState {
                    state -> state.isDeleteCardSheetVisible &&
                    state.selectedCard == cardIdToDelete
            }

            assertEquals(cardIdToDelete, selected.selectedCard)
            assertTrue(selected.isDeleteCardSheetVisible)

            viewModel.handleDeleteCardById(cardIdToDelete)

            val finalState = awaitState { state ->
                !state.isDeleteCardSheetVisible &&
                        state.selectedCard == null &&
                        state.cardPayment.data?.size == 2
            }

            assertFalse(finalState.isDeleteCardSheetVisible)
            assertEquals(null, finalState.selectedCard)

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.uiEvent.test {
            val effect = awaitItem()
            assertEquals(CardEvent.ShowMessage(errorResponse.meta.message), effect)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onDismissDeleteCard is called, should hide delete sheet and clear selected card`() = runTest {
        val targetCardId = UserData.cards[0].id

        viewModel = CardViewModel(getUserCardUseCase, deleteUserCardUseCase)

        viewModel.uiState.test {
            awaitState { state -> state.cardPayment.data?.size == 2 }

            viewModel.onSelectedCard(targetCardId)
            awaitState { state -> state.isDeleteCardSheetVisible }

            viewModel.onDismissDeleteCard()

            val dismissedState = awaitState { state ->
                !state.isDeleteCardSheetVisible && state.selectedCard == null
            }

            assertFalse(dismissedState.isDeleteCardSheetVisible)
            assertEquals(null, dismissedState.selectedCard)
            assertEquals(2, dismissedState.cardPayment.data?.size)

            cancelAndIgnoreRemainingEvents()
        }
    }
}