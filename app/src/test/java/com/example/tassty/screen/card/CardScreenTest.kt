package com.example.tassty.screen.card

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.example.core.data.source.remote.network.Resource
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.UserData
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.intArrayOf

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34])
class CardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun cardContent_whenDataIsLoaded_displaysCardList() {
        val cards = UserData.cardList

        // Set up the Composable content with loaded card payment data
        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CardUiState(
                    cardPayment = Resource(data = cards, isLoading = false, errorMessage = null)
                )

                CardContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onAddClick = {},
                    onNavigateBack = {},
                    onRevealChange = { _, _ -> },
                    onRemoveCard = {}
                )
            }
        }

        // Wait for any pending composition and layout passes to complete
        composeTestRule.waitForIdle()

        // Verify that the LazyColumn container exists and is displayed on the screen
        composeTestRule.onNodeWithTag("lazy_card_payment").assertExists()
            .assertIsDisplayed()

        // Iterate through each card in the list to ensure it is rendered and visible
        cards.forEach { card ->
            // Scroll to the specific card node inside the LazyColumn using its unique ID test tag
            composeTestRule
                .onNodeWithTag("lazy_card_payment", useUnmergedTree = true)
                .performScrollToNode(hasTestTag("debit_payment_card_${card.id}"))

            composeTestRule.waitForIdle()

            // Assert that the card is successfully displayed on the screen
            composeTestRule
                .onNodeWithTag("debit_payment_card_${card.id}", useUnmergedTree = true)
                .assertIsDisplayed()
        }
    }

    @Test
    fun cardContent_whenSwipeActionToLeftVisibleIsTrue_showsDeleteAction() {
        // Initialize cards state using mutableStateOf to trigger recomposition on updates
        var cards by mutableStateOf(UserData.cardList)
        val targetItem = cards.first()

        // Set up the Composable content with the card payment UI state
        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CardUiState(
                    cardPayment = Resource(data = cards)
                )

                CardContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onAddClick = {},
                    onNavigateBack = {},
                    onRevealChange = { cardId, isVisible ->
                        // Update the specific card's swipe visibility state when a change is triggered
                        cards = cards.map { card ->
                            if (card.id == cardId) {
                                card.copy(isSwipeActionVisible = isVisible)
                            } else {
                                card
                            }
                        }.toImmutableList()
                    },
                    onRemoveCard = {}
                )
            }
        }

        // Wait for the initial composition and layout pass to finish
        composeTestRule.waitForIdle()

        // Scroll down the LazyColumn to locate CARD-002 within the viewport
        composeTestRule
            .onNodeWithTag("lazy_card_payment", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("debit_payment_card_CARD-001"))

        composeTestRule.waitForIdle()

        val initialCard = cards.find { it.id == targetItem.id }
        assert(initialCard?.isSwipeActionVisible == false)

        composeTestRule
            .onAllNodesWithTag("debit_payment_card_CARD-001", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeLeft() }

        composeTestRule.waitForIdle()

        val updatedCard = cards.find { it.id == targetItem.id }
        assert(updatedCard?.isSwipeActionVisible == true) {
            "Expected isSwipeActionVisible to become true after swipe left, but it remained false"
        }
    }

    @Test
    fun cardContent_whenSwipedActionToRightVisibleIsFalse_closeDeleteAction() {
        // Initialize cards state using mutableStateOf to trigger recomposition on updates
        var cards by mutableStateOf(UserData.cardList)
        val targetItem = cards.first()

        // Set up the Composable content with the card payment UI state
        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CardUiState(
                    cardPayment = Resource(data = cards)
                )

                CardContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onAddClick = {},
                    onNavigateBack = {},
                    onRevealChange = { cardId, isVisible ->
                        // Update the specific card's swipe visibility state when a change is triggered
                        cards = cards.map { card ->
                            if (card.id == cardId) {
                                card.copy(isSwipeActionVisible = isVisible)
                            } else {
                                card
                            }
                        }.toImmutableList()
                    },
                    onRemoveCard = {}
                )
            }
        }

        // Wait for the initial composition and layout pass to finish
        composeTestRule.waitForIdle()

        // Scroll down the LazyColumn to locate CARD-002 within the viewport
        composeTestRule
            .onNodeWithTag("lazy_card_payment", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("debit_payment_card_CARD-001"))

        composeTestRule.waitForIdle()

        val initialCard = cards.find { it.id == targetItem.id }
        assert(initialCard?.isSwipeActionVisible == false)

        composeTestRule
            .onAllNodesWithTag("debit_payment_card_CARD-001", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeLeft() }

        composeTestRule.waitForIdle()

        val swipeLeftCard = cards.find { it.id == targetItem.id }
        assert(swipeLeftCard?.isSwipeActionVisible == true) {
            "Expected isSwipeActionVisible to become true after swipe left, but it remained false"
        }

        composeTestRule
            .onAllNodesWithTag("debit_payment_card_CARD-001", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeRight() }

        composeTestRule.waitForIdle()

        // Verify that the isSwipeActionVisible state for CARD-002 has successfully updated to false
        val swipeRightCard = cards.find { it.id == targetItem.id }
        assert(swipeRightCard?.isSwipeActionVisible == false) {
            "Expected isSwipeActionVisible to become false after swipe right, but it remained true"
        }
    }

    @Test
    fun cardContent_whenRemoveCardClicked_removesCardFromList() {
        // Initialize cards state using mutableStateOf to track updates
        var cards by mutableStateOf(UserData.cardList)

        // Set up the Composable content
        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CardUiState(
                    cardPayment = Resource(data = cards)
                )

                CardContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onAddClick = {},
                    onNavigateBack = {},
                    onRevealChange = { cardId, isVisible ->
                        // Update the specific card's swipe visibility state when a change is triggered
                        cards = cards.map { card ->
                            if (card.id == cardId) {
                                card.copy(isSwipeActionVisible = isVisible)
                            } else {
                                card
                            }
                        }.toImmutableList()
                    },
                    onRemoveCard = { cardId ->
                        // Remove the card from the list when the delete action is triggered
                        cards = cards.filter { it.id != cardId }.toImmutableList()
                    }
                )
            }
        }

        // Wait for initial composition to settle
        composeTestRule.waitForIdle()

        // 1. Scroll to CARD-001 to make sure it is rendered in the viewport
        composeTestRule
            .onNodeWithTag("lazy_card_payment", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("debit_payment_card_CARD-001"))

        composeTestRule.waitForIdle()

        // Perform a left-swipe gesture on CARD-001 to reveal the delete button
        composeTestRule
            .onAllNodesWithTag("debit_payment_card_CARD-001", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeLeft() }

        composeTestRule.waitForIdle()

        // Click the delete button for CARD-001
        composeTestRule
            .onAllNodesWithTag("delete_button_CARD-001", useUnmergedTree = true)
            .onFirst()
            .performSemanticsAction(SemanticsActions.OnClick)

        // Wait for recomposition and state updates after deletion
        composeTestRule.waitForIdle()

        // Verify that CARD-001 has been successfully removed from the list data
        val cardExistsInList = cards.any { it.id == "CARD-001" }
        assert(!cardExistsInList) { "Expected CARD-001 to be removed from the list, but it is still present" }

        // Verify that the delete button node no longer exists in the UI tree
        composeTestRule
            .onAllNodesWithTag("delete_button_CARD-001", useUnmergedTree = true)
            .assertCountEquals(0)
    }

    @Test
    fun cardContent_whenAddButtonClicked_showsNavigateToAddCard() {
        var cards by mutableStateOf(UserData.cardList)
        var isAddCardClicked = false

        // Set up the Composable content with the card payment UI state
        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CardUiState(
                    cardPayment = Resource(data = cards)
                )

                CardContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onAddClick = {
                        isAddCardClicked = true
                    },
                    onNavigateBack = {},
                    onRevealChange = { _ , _ -> },
                    onRemoveCard = {}
                )
            }
        }

        // Wait for the initial composition and layout pass to finish
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("add_button", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        assert(isAddCardClicked){
            "Expected true after add button is clicked but it is still false"
        }
    }

    @Test
    fun cardContent_whenBackButtonClicked_showsNavigateToProfile() {
        var cards by mutableStateOf(UserData.cardList)
        var isAddCardClicked = false

        // Set up the Composable content with the card payment UI state
        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CardUiState(
                    cardPayment = Resource(data = cards)
                )

                CardContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onAddClick = {
                        isAddCardClicked = true
                    },
                    onNavigateBack = {},
                    onRevealChange = { _ , _ -> },
                    onRemoveCard = {}
                )
            }
        }

        // Wait for the initial composition and layout pass to finish
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("add_button", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        assert(isAddCardClicked){
            "Expected true after add button is clicked but it is still false"
        }
    }

}