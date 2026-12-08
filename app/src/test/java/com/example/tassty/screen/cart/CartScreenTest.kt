package com.example.tassty.screen.cart

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.example.core.data.source.remote.network.Resource
import com.example.core.domain.model.OrderCalculate
import com.example.core.domain.utils.toCleanRupiahFormat
import com.example.core.ui.model.CartGroupUiModel
import com.example.core.ui.model.CartItemUiModel
import com.example.core.ui.model.UserAddressUiModel
import com.example.core.ui.model.VoucherUiModel
import com.example.tassty.component.CartDeliveryLocationContent
import com.example.tassty.component.CartEditContent
import com.example.tassty.component.CartPromoContent
import com.example.tassty.component.CartRemoveMenuContent
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.component.DeleteAllCartContent
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.OrderPreviewData
import com.example.tassty.util.RestaurantPreviewData
import com.example.tassty.util.UserData
import com.example.tassty.util.VoucherData
import kotlinx.collections.immutable.persistentListOf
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
class CartScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun cartContent_whenCartIsEmpty_showEmptyCartContent(){

        val uiState = CartUiState(carts = null)

        composeTestRule.setContent {
            TasstyTheme {
                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("empty_cart_content").assertExists()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Your cart is empty!", substring = true).assertIsDisplayed()

    }

    @Test
    fun cartContent_whenCartMenuIsEmpty_showEmptyCartContent(){
        val uiState = CartUiState(carts = CartGroupUiModel(
            restaurant = RestaurantPreviewData.restaurantUiList[0],
            menus = emptyList())
        )

        composeTestRule.setContent {
            TasstyTheme {
                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("empty_cart_content").assertExists()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Your cart is empty!", substring = true).assertIsDisplayed()
    }

    @Test
    fun cartContent_whenRecommendedButtonIsClicked_showNavigateToRecommendedRestaurant(){
        var isNavigateToRecommended by mutableStateOf(false)

        val uiState = CartUiState(carts = CartGroupUiModel(
            restaurant = RestaurantPreviewData.restaurantUiList[0],
            menus = emptyList()),
        )

        composeTestRule.setContent {
            TasstyTheme {
                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {
                        isNavigateToRecommended = true
                    },
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("empty_cart_content").assertExists()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Your cart is empty!", substring = true).assertIsDisplayed()

        composeTestRule.onNodeWithTag("recommended_restaurant_button").assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        assert(isNavigateToRecommended){
            "Expected isNavigateToRecommended is true, but false"
        }
    }

    @Test
    fun cartContent_whenCartIsNotEmpty_displaysCartItems(){
        val uiState = CartUiState(
            carts = OrderPreviewData.cartUiModel
        )

        composeTestRule.setContent {
            TasstyTheme {
                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {
                    },
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .assertExists()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("cart_list_section"))

        composeTestRule
            .onNodeWithTag("cart_list_section")
            .assertExists()

        composeTestRule.onNodeWithText("${uiState.carts?.menus?.size} Menus", substring = true)
            .assertExists()

        uiState.carts?.menus?.forEach { cart ->
            val nodes = composeTestRule.onAllNodesWithTag(
                "cart_card_${cart.cartId}",
                useUnmergedTree = true
            )
            nodes[0].assertIsDisplayed()
        }
    }

    @Test
    fun cartContent_whenDeleteButtonIsClicked_shouldCloseSheetAndSetEmptyCart(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var isDeleteAllSheetVisible by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isDeleteAllSheetVisible = isDeleteAllSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {
                        isDeleteAllSheetVisible = true
                    },
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isDeleteAllSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    DeleteAllCartContent(
                        onDelete = {
                            isDeleteAllSheetVisible = false
                            carts = carts.copy(
                                menus = persistentListOf()
                            )
                        },
                        onDismissClick = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("delete_button").assertExists().assertIsDisplayed().performClick()

        composeTestRule.waitForIdle()

        assert(isDeleteAllSheetVisible){
            "Expected delete sheet visible is true, but after click delete sheet visible is still false"
        }

        composeTestRule.onNodeWithTag("delete_all_sheet_content",useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithText("Are you sure want to \ndelete all your carts?", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("yes_button", useUnmergedTree = true).assertExists().performSemanticsAction(
            SemanticsActions.OnClick
        )

        composeTestRule.waitForIdle()

        assert(!isDeleteAllSheetVisible) {
            "Expected delete sheet to be dismissed, but it is still visible"
        }

        assert(carts.menus.isEmpty()){
            "Expected carts menus is empty after deleting, but after click carts menus still exist"
        }

        composeTestRule.onNodeWithTag("empty_cart_content").assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun cartContent_whenCancelDeleteIsClicked_shouldCloseSheetAndKeepCartsIntact() {
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var isDeleteAllSheetVisible by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isDeleteAllSheetVisible = isDeleteAllSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {
                        isDeleteAllSheetVisible = true
                    },
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isDeleteAllSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    DeleteAllCartContent(
                        onDelete = {},
                        onDismissClick = {
                            isDeleteAllSheetVisible = false
                        }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("delete_button").assertExists().assertIsDisplayed().performClick()

        composeTestRule.waitForIdle()

        assert(isDeleteAllSheetVisible){
            "Expected delete sheet visible is true, but after click delete sheet visible is still false"
        }

        composeTestRule.onNodeWithTag("delete_all_sheet_content",useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithText("Are you sure want to \ndelete all your carts?", useUnmergedTree = true).assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("no_button", useUnmergedTree = true).assertExists().performSemanticsAction(
            SemanticsActions.OnClick
        )

        composeTestRule.waitForIdle()

        assert(!isDeleteAllSheetVisible) {
            "Expected delete sheet to be dismissed, but it is still visible"
        }

        assert(carts.menus.size == 2){
            "Expected cart items to remain unchanged, but they were modified or deleted"
        }
    }

    @Test
    fun cartContent_whenAddMoreIsClicked_shouldNavigateToDetailRestaurant(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        val targetRestaurantId = carts.restaurant.id
        var clickedRestaurantId: String? = null

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = { id ->
                        clickedRestaurantId = id
                    },
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("add_more_button",useUnmergedTree = true).assertExists()
            .assertIsDisplayed().performClick()

        composeTestRule.waitForIdle()

        assert(clickedRestaurantId != null) {
            "Expected restaurant ID to be passed, but it was null"
        }

        assert(clickedRestaurantId == targetRestaurantId) {
            "Expected restaurant ID to be $targetRestaurantId, but was $clickedRestaurantId"
        }
    }

    @Test
    fun cartContent_whenCartCheckBoxIsClicked_updatesSelectedCartState(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        val targetItem = carts.menus.first()

        assert(!targetItem.isSelected)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = { id ->
                        carts = carts.copy(
                            menus = carts.menus.map { item ->
                                if (item.cartId == id) {
                                    item.copy(isSelected = !item.isSelected)
                                } else {
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .assertExists()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("checkbox_cart_${targetItem.cartId}"))

        composeTestRule.onNodeWithTag("checkbox_cart_${targetItem.cartId}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val updatedItem = carts.menus.first { it.cartId == targetItem.cartId }
        assert(updatedItem.isSelected) {
            "Expected cart isSelected to be true after clicking in list, but was false"
        }
    }

    @Test
    fun cartContent_whenCartCheckBoxIsClickedTwice_updatesSelectedCartState() {
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        val targetItem = carts.menus.first()

        assert(!targetItem.isSelected)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = { id ->
                        carts = carts.copy(
                            menus = carts.menus.map { item ->
                                if (item.cartId == id) {
                                    item.copy(isSelected = !item.isSelected)
                                } else {
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .assertExists()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("checkbox_cart_${targetItem.cartId}"))

        composeTestRule.onNodeWithTag("checkbox_cart_${targetItem.cartId}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val selectedTrueItem = carts.menus.first { it.cartId == targetItem.cartId }
        assert(selectedTrueItem.isSelected) {
            "Expected cart isSelected to be true after clicking in list, but was false"
        }

        composeTestRule.onNodeWithTag("checkbox_cart_${targetItem.cartId}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        val selectedFalseItem = carts.menus.first { it.cartId == targetItem.cartId }
        assert(!selectedFalseItem.isSelected) {
            "Expected cart isSelected to be false after clicking in list, but was true"
        }
    }

    @Test
    fun cartContent_whenSelectAllIsClicked_updatesSelectedCartState() {
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var isAllSelected = false

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isSelectAll = isAllSelected
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = { isSelected ->
                        isAllSelected = isSelected
                        carts = carts.copy(
                            menus = carts.menus.map { item->
                                item.copy(isSelected = isAllSelected)
                            }.toImmutableList()
                        )
                    },
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .assertExists()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("select_all_button"))

        composeTestRule.onNodeWithTag("select_all_button", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        carts.menus.forEach { cart ->
            assert(cart.isSelected) {
                "Expected cart isSelected to be true after clicking in list, but was false"
            }
        }
    }

    @Test
    fun cartContent_whenSelectAllIsClickedTwice_updatesSelectedCartState() {
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var isAllSelected = false

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isSelectAll = isAllSelected
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = { isSelected ->
                        isAllSelected = isSelected

                        carts = carts.copy(
                            menus = carts.menus.map { item->
                                item.copy(isSelected = isAllSelected)
                            }.toImmutableList()
                        )
                    },
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .assertExists()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("select_all_button"))

        composeTestRule.onNodeWithTag("select_all_button", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        carts.menus.forEach { cart ->
            assert(cart.isSelected) {
                "Expected cart isSelected to be true after clicking in list, but was false"
            }
        }

        composeTestRule.onNodeWithTag("select_all_button", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        carts.menus.forEach { cart ->
            assert(!cart.isSelected) {
                "Expected cart isSelected to be false after clicking in list, but was true"
            }
        }
    }

    @Test
    fun cartContent_whenIncreaseButtonIsClicked_updatesQuantityCartState() {
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        val targetItem = carts.menus.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = { id ->
                        carts = carts.copy(
                            menus = carts.menus.map { item->
                                if(item.cartId == id){
                                    item.copy(quantity = item.quantity + 1)
                                }else{
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .assertExists()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("increase_button_${targetItem.cartId}"))

        composeTestRule.onNodeWithTag("increase_button_${targetItem.cartId}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val updateItems = carts.menus.first{ it.cartId == targetItem.cartId}
        assert(updateItems.quantity == 2) {
            "Expected cart quantity increase into 2 after clicking in list, but quantity still 1"
        }
    }

    @Test
    fun cartContent_whenDecreaseButtonIsClicked_updatesQuantityCartState() {
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        val targetItem = carts.menus.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = { id ->
                        carts = carts.copy(
                            menus = carts.menus.map { item->
                                if(item.cartId == id){
                                    item.copy(quantity = item.quantity + 1)
                                }else{
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onDecrementQuantity = { id ->
                        carts = carts.copy(
                            menus = carts.menus.map { item->
                                if(item.cartId == id){
                                    item.copy(quantity = item.quantity - 1)
                                }else{
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .assertExists()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("increase_button_${targetItem.cartId}"))

        composeTestRule.onNodeWithTag("increase_button_${targetItem.cartId}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val increaseItems = carts.menus.first{ it.cartId == targetItem.cartId}
        assert(increaseItems.quantity == 2) {
            "Expected cart quantity increase into 2 after clicking in list, but quantity still 1"
        }

        composeTestRule.onNodeWithTag("decrease_button_${targetItem.cartId}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val decreaseItems = carts.menus.first{ it.cartId == targetItem.cartId}
        assert(decreaseItems.quantity == 1) {
            "Expected cart quantity decrease into 1 after clicking in list, but quantity still 2"
        }
    }

    @Test
    fun cartContent_whenNotesButtonClickedAndItemIsCustomizable_shouldNavigateToDetailMenu() {
        var carts by mutableStateOf(OrderPreviewData.cartUiModel)
        val targetItem = carts.menus.first()

        var selectedCart by mutableStateOf<CartItemUiModel?>(null)
        var isNavigateToDetailMenu by mutableStateOf(false)
        var isNoteSheetIsVisible by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedCart = selectedCart,
                    isNoteSheetVisible = isNoteSheetIsVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = { id ->
                        selectedCart = carts.menus.find { it.cartId == id }
                        if (selectedCart?.customizable == true) {
                            isNavigateToDetailMenu = true
                        } else {
                            isNoteSheetIsVisible = true
                        }
                    },
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("notes_button_${targetItem.cartId}"))

        composeTestRule.onNodeWithTag("notes_button_${targetItem.cartId}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(selectedCart?.cartId == targetItem.cartId) {
            "Expected selectedCart to match targetItem"
        }
        assert(isNavigateToDetailMenu) {
            "Expected isNavigateToDetailMenu to be true when customizable is true"
        }
        assert(!isNoteSheetIsVisible) {
            "Expected isNoteSheetIsVisible to remain false"
        }
    }

    @Test
    fun cartContent_whenNotesButtonClickedAndItemIsNotCustomizable_shouldOpenNoteSheet() {
        var carts by mutableStateOf(OrderPreviewData.cartUiModel)
        val targetItem = carts.menus[1]

        var selectedCart by mutableStateOf<CartItemUiModel?>(null)
        var isNavigateToDetailMenu by mutableStateOf(false)
        var isNoteSheetIsVisible by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedCart = selectedCart,
                    isNoteSheetVisible = isNoteSheetIsVisible,
                    note = selectedCart?.notes?:""
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = { id ->
                        selectedCart = carts.menus.find { it.cartId == id }
                        if (selectedCart?.customizable == true) {
                            isNavigateToDetailMenu = true
                        } else {
                            isNoteSheetIsVisible = true
                        }
                    },
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isNoteSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartEditContent(
                        text = uiState.note,
                        onTextChange = { },
                        onUpdateCart = {},
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("notes_button_${targetItem.cartId}"))

        composeTestRule.onNodeWithTag("notes_button_${targetItem.cartId}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cart_edit_content", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("notes", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals(selectedCart?.notes?:"")

        assert(selectedCart?.cartId == targetItem.cartId) {
            "Expected selectedCart to match targetItem"
        }
        assert(!isNavigateToDetailMenu) {
            "Expected isNavigateToDetailMenu to be true when customizable is true"
        }
        assert(isNoteSheetIsVisible) {
            "Expected isNoteSheetIsVisible to remain false"
        }
    }

    @Test
    fun cartEditNoteContent_whenTypingNewNotes_shouldUpdateTextFieldValue() {
        var carts by mutableStateOf(OrderPreviewData.cartUiModel)
        val targetItem = carts.menus[1]

        var noteText by mutableStateOf(targetItem.notes)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedCart = targetItem,
                    isNoteSheetVisible = true,
                    note = noteText
                )

                CustomBottomSheet(
                    visible = uiState.isNoteSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartEditContent(
                        text = uiState.note,
                        onTextChange = { newNotes ->
                            noteText = newNotes
                        },
                        onUpdateCart = {},
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("notes", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals(targetItem.notes)

        val newNoteInput = "es nya dikurangi sedikit"

        composeTestRule
            .onNodeWithTag("notes", useUnmergedTree = true)
            .performClick()
            .performTextReplacement(newNoteInput)

        composeTestRule.waitForIdle()

        assert(noteText == newNoteInput) {
            "Expected text to be '$newNoteInput', but was '${targetItem.notes}'"
        }
    }

    @Test
    fun cartEditContent_whenUpdateButtonIsClicked_shouldTriggerUpdateCartWithCorrectData() {
        var carts by mutableStateOf(OrderPreviewData.cartUiModel)
        var isNoteSheetIsVisible by mutableStateOf(true)
        val targetItem = carts.menus[1]

        val capturedCartId = targetItem.cartId

        var noteText by mutableStateOf(targetItem.notes)
        var capturedNoteText by mutableStateOf("")

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedCart = targetItem,
                    isNoteSheetVisible = isNoteSheetIsVisible,
                    note = noteText
                )

                CustomBottomSheet(
                    visible = uiState.isNoteSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartEditContent(
                        text = uiState.note,
                        onTextChange = { newNotes ->
                            noteText = newNotes
                        },
                        onUpdateCart = { updatedNotes ->
                            capturedNoteText = updatedNotes
                            isNoteSheetIsVisible = false
                        },
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        val newNoteInput = "ok aja"

        composeTestRule
            .onNodeWithTag("notes", useUnmergedTree = true)
            .performClick()
            .performTextReplacement(newNoteInput)

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("update_notes_button", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(capturedCartId == targetItem.cartId) {
            "Expected cartId to be ${targetItem.cartId}, but was $capturedCartId"
        }
        assert(capturedNoteText == newNoteInput) {
            "Expected note text to be '${newNoteInput}', but was '$capturedNoteText'"
        }

        assert(!isNoteSheetIsVisible) {
            "Expected isNoteSheetIsVisible to set close after success update"
        }
    }

    @Test
    fun cartEditContent_whenDismissButtonClicked_shouldCloseNoteSheet() {
        var carts by mutableStateOf(OrderPreviewData.cartUiModel)
        val targetItem = carts.menus[1]

        var isNoteSheetVisible by mutableStateOf(true)
        var isDismissCalled = false

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedCart = targetItem,
                    isNoteSheetVisible = isNoteSheetVisible,
                    note = targetItem.notes
                )

                CustomBottomSheet(
                    visible = uiState.isNoteSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartEditContent(
                        text = uiState.note,
                        onTextChange = {},
                        onUpdateCart = {},
                        onDismiss = {
                            isDismissCalled = true
                            isNoteSheetVisible = false
                        }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        assert(isNoteSheetVisible) { "Expected note sheet to be visible initially" }

        composeTestRule
            .onNodeWithTag("dismiss_button", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isDismissCalled) { "Expected onDismiss callback to be triggered" }
        assert(!isNoteSheetVisible) { "Expected isNoteSheetVisible to be false after dismissing" }
    }

    @Test
    fun cartContent_whenSwipeActionToLeftVisibleIsTrue_showsDeleteAction() {
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        val targetItem = carts.menus.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { cartId, isVisible ->
                        carts = carts.copy(
                            menus = carts.menus.map { item ->
                                if(item.cartId == cartId){
                                    item.copy(isSwipeActionVisible = isVisible)
                                }else{
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("cart_card_${targetItem.cartId}"))

        val initialCart = carts.menus.find { it.cartId == targetItem.cartId }
        assert(initialCart?.isSwipeActionVisible == false)

        composeTestRule.onAllNodesWithTag("cart_card_${targetItem.cartId}", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeLeft() }

        composeTestRule.waitForIdle()

        val swipeCartLeft = carts.menus.find { it.cartId == targetItem.cartId }
        assert(swipeCartLeft?.isSwipeActionVisible == true){
            "Expected isSwipeActionVisible to become true after swipe left, but it remained false"
        }
    }

    @Test
    fun cartContent_whenSwipedActionToRightVisibleIsFalse_closeDeleteAction(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        val targetItem = carts.menus.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { cartId, isVisible ->
                        carts = carts.copy(
                            menus = carts.menus.map { item ->
                                if(item.cartId == cartId){
                                    item.copy(isSwipeActionVisible = isVisible)
                                }else{
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("cart_card_${targetItem.cartId}"))

        val initialCart = carts.menus.find { it.cartId == targetItem.cartId }
        assert(initialCart?.isSwipeActionVisible == false)

        composeTestRule.onAllNodesWithTag("cart_card_${targetItem.cartId}", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeLeft() }

        composeTestRule.waitForIdle()

        val swipeCartLeft = carts.menus.find { it.cartId == targetItem.cartId }
        assert(swipeCartLeft?.isSwipeActionVisible == true){
            "Expected isSwipeActionVisible to become true after swipe left, but it remained false"
        }

        composeTestRule.onAllNodesWithTag("cart_card_${targetItem.cartId}", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeRight() }

        composeTestRule.waitForIdle()

        val swipeCartRight = carts.menus.find { it.cartId == targetItem.cartId }
        assert(swipeCartRight?.isSwipeActionVisible == false){
            "Expected isSwipeActionVisible to become false after swipe right, but it remained true"
        }
    }

    @Test
    fun cartContent_whenDeleteButtonClicked_showsDeleteSheet() {
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var isRemoveItemSheetVisible by mutableStateOf(false)
        val targetItem = carts.menus.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedCart = targetItem,
                    isRemoveItemSheetVisible = isRemoveItemSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {
                        isRemoveItemSheetVisible = true
                    },
                    onNavigateToDetailRest = {},
                    onRevealChange = { cartId, isVisible ->
                        carts = carts.copy(
                            menus = carts.menus.map { item ->
                                if(item.cartId == cartId){
                                    item.copy(isSwipeActionVisible = isVisible)
                                }else{
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isRemoveItemSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartRemoveMenuContent(
                        cart = uiState.selectedCart,
                        onRemoveCartItem = {},
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("cart_card_${targetItem.cartId}"))

        val initialCart = carts.menus.find { it.cartId == targetItem.cartId }
        assert(initialCart?.isSwipeActionVisible == false)

        composeTestRule.onAllNodesWithTag("cart_card_${targetItem.cartId}", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeLeft() }

        composeTestRule.onNodeWithTag("delete_cart_button_${targetItem.cartId}",useUnmergedTree = true)
            .assertExists()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isRemoveItemSheetVisible){
            "Expected isRemoveItemSheetVisible to be true, but it was false"
        }

        composeTestRule.onNodeWithTag("cart_remove_menu_content",useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

    }

    @Test
    fun cartRemoveContent_whenRemoveButtonClicked_updateCartsList(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var isRemoveItemSheetVisible by mutableStateOf(false)
        val targetItem = carts.menus.first()

        var selectedCart by mutableStateOf<CartItemUiModel?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedCart = selectedCart,
                    isRemoveItemSheetVisible = isRemoveItemSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = { cartId ->
                        selectedCart = carts.menus.find { it.cartId == cartId }
                        isRemoveItemSheetVisible = true
                    },
                    onNavigateToDetailRest = {},
                    onRevealChange = { cartId, isVisible ->
                        carts = carts.copy(
                            menus = carts.menus.map { item ->
                                if(item.cartId == cartId){
                                    item.copy(isSwipeActionVisible = isVisible)
                                }else{
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isRemoveItemSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartRemoveMenuContent(
                        cart = uiState.selectedCart,
                        onRemoveCartItem = { cartId ->
                            carts = carts.copy(
                                menus = carts.menus.filter { item ->
                                    item.cartId != cartId
                                }.toImmutableList()
                            )
                            isRemoveItemSheetVisible = false
                        },
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("cart_card_${targetItem.cartId}"))

        val initialCart = carts.menus.find { it.cartId == targetItem.cartId }
        assert(initialCart?.isSwipeActionVisible == false)

        composeTestRule.onAllNodesWithTag("cart_card_${targetItem.cartId}", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeLeft() }

        composeTestRule.onNodeWithTag("delete_cart_button_${targetItem.cartId}",useUnmergedTree = true)
            .assertExists()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(selectedCart?.cartId == targetItem.cartId){
            "Expected selectedCart is ${targetItem.cartId} but still empty"
        }
        assert(isRemoveItemSheetVisible){
            "Expected isRemoveItemSheetVisible to be true, but it was false"
        }

        composeTestRule.onNodeWithTag("cart_remove_menu_content",useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule.onNodeWithTag("yes_button", useUnmergedTree = true).assertExists()
            .performSemanticsAction(SemanticsActions.OnClick)

        assert(!isRemoveItemSheetVisible){
            "Expected isRemoveItemSheetVisible to be false, but it was true"
        }

        assert(carts.menus.size == 1) {
            "Expected after ${targetItem.cartId} is removed from the list, cart list size should be 1"
        }

    }

    @Test
    fun cartRemoveContent_whenDismissButtonClicked_updateCartsList(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var isRemoveItemSheetVisible by mutableStateOf(false)
        val targetItem = carts.menus.first()

        var selectedCart by mutableStateOf<CartItemUiModel?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedCart = selectedCart,
                    isRemoveItemSheetVisible = isRemoveItemSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = { cartId ->
                        selectedCart = carts.menus.find { it.cartId == cartId }
                        isRemoveItemSheetVisible = true
                    },
                    onNavigateToDetailRest = {},
                    onRevealChange = { cartId, isVisible ->
                        carts = carts.copy(
                            menus = carts.menus.map { item ->
                                if(item.cartId == cartId){
                                    item.copy(isSwipeActionVisible = isVisible)
                                }else{
                                    item
                                }
                            }.toImmutableList()
                        )
                    },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isRemoveItemSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartRemoveMenuContent(
                        cart = uiState.selectedCart,
                        onRemoveCartItem = {},
                        onDismiss = {
                            carts = carts.copy(
                                menus = carts.menus.map { item ->
                                    item.copy(isSwipeActionVisible = false)
                                }.toImmutableList()
                            )
                            isRemoveItemSheetVisible = false
                        }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("cart_card_${targetItem.cartId}"))

        val initialCart = carts.menus.find { it.cartId == targetItem.cartId }
        assert(initialCart?.isSwipeActionVisible == false)

        composeTestRule.onAllNodesWithTag("cart_card_${targetItem.cartId}", useUnmergedTree = true)
            .onFirst()
            .performTouchInput { swipeLeft() }

        composeTestRule.onNodeWithTag("delete_cart_button_${targetItem.cartId}",useUnmergedTree = true)
            .assertExists()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(selectedCart?.cartId == targetItem.cartId){
            "Expected selectedCart is ${targetItem.cartId} but still empty"
        }
        assert(isRemoveItemSheetVisible){
            "Expected isRemoveItemSheetVisible to be true, but it was false"
        }

        composeTestRule.onNodeWithTag("cart_remove_menu_content",useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule.onNodeWithTag("no_button", useUnmergedTree = true).assertExists()
            .performSemanticsAction(SemanticsActions.OnClick)

        assert(!isRemoveItemSheetVisible){
            "Expected isRemoveItemSheetVisible to be false, but it was true"
        }

        assert(carts.menus.size == 2) {
            "Expected after ${targetItem.cartId} is removed from the list, cart list size should be 1"
        }

        val swipeData = carts.menus.find { it.cartId == selectedCart?.cartId }?.isSwipeActionVisible
        assert(swipeData == false){
            "Expected after ${targetItem.cartId} isSwipeAction is false, but still true"
        }
    }

    @Test
    fun cartContent_whenSelectedLocationIsEmpty_showsEmptyLocation(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedAddress = null
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("delivery_location_selected_content"))

        composeTestRule.onNodeWithTag("delivery_location_selected_content", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule.onNodeWithTag("empty_location_card",useUnmergedTree = true).assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun cartContent_whenSelectedLocationIsClicked_showsListAddress(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        val addresses = UserData.addresses
        var isLocationSheetVisible by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isLocationSheetVisible = isLocationSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {
                        isLocationSheetVisible = true
                    },
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isLocationSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartDeliveryLocationContent(
                        resource = Resource(data = addresses),
                        onAddressChange = {},
                        onSetLocationClicked = {},
                        onDismiss = {},
                        onNavigateToAddress = {}
                    )
                }

            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("delivery_location_selected_content"))

        composeTestRule.onNodeWithTag("delivery_location_selected_content", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule.onNodeWithTag("empty_location_card",useUnmergedTree = true).assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        assert(isLocationSheetVisible){
            "Expected isLocationSheetVisible is true, but still false"
        }

        composeTestRule.waitForIdle()

        addresses.forEach { address ->
            composeTestRule
                .onNodeWithTag("address_lazy_column", useUnmergedTree = true)
                .performScrollToNode(hasTestTag("location_selector_card_${address.id}"))

            composeTestRule
                .onAllNodesWithTag("location_selector_card_${address.id}", useUnmergedTree = true)
                .assertCountEquals(1)
        }

        assert(addresses.isNotEmpty()) { "Addresses list cannot be empty for testing" }
    }

    @Test
    fun cartAddressContent_whenGoToAddressButtonIsClicked_showNavigateToAddress(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var addresses by mutableStateOf(UserData.addresses)
        var isLocationSheetVisible by mutableStateOf(true)
        var isNavigateToAddressVisible by mutableStateOf(true)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isLocationSheetVisible = isLocationSheetVisible,
                    selectedAddress = addresses.first()
                )

                CustomBottomSheet(
                    visible = uiState.isLocationSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartDeliveryLocationContent(
                        resource = Resource(data = addresses),
                        onAddressChange = { addressId -> },
                        onSetLocationClicked = {},
                        onDismiss = {},
                        onNavigateToAddress = {
                            isLocationSheetVisible = false
                            isNavigateToAddressVisible = true
                        }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithTag("text_button",useUnmergedTree = true).onFirst().assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        assert(!isLocationSheetVisible){
            "Expected isLocationSheetVisible is $isLocationSheetVisible, but still true"
        }
        assert(isNavigateToAddressVisible){
            "Expected isNavigateToAddress  is true, but still false"
        }

    }

    @Test
    fun cartAddressContent_whenAddressCardIsClicked_updateAddressList(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var addresses by mutableStateOf(UserData.addresses)
        var isLocationSheetVisible by mutableStateOf(true)
        var selectedAddress by mutableStateOf<UserAddressUiModel?>(null)
        val targetItem = addresses.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedAddress = selectedAddress,
                    isLocationSheetVisible = isLocationSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isLocationSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartDeliveryLocationContent(
                        resource = Resource(data = addresses),
                        onAddressChange = { addressId ->
                            addresses = addresses.map { address ->
                                address.copy(
                                    isSelected = address.id == addressId
                                )
                            }.toImmutableList()
                            selectedAddress = addresses.find { it.id == addressId }
                        },
                        onSetLocationClicked = {},
                        onDismiss = {},
                        onNavigateToAddress = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("address_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("location_selector_card_${targetItem.id}"))

        composeTestRule.onNodeWithTag("location_selector_card_${targetItem.id}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val updateAddress = addresses.find { it.id == targetItem.id }
        assert(updateAddress?.isSelected == true){
            "Expected address selected is true when card click, but still false"
        }
        assert(selectedAddress == updateAddress){
            "Expected address selected is ${selectedAddress?.id} when card click, but still null"
        }
    }

    @Test
    fun cartAddressContent_whenConfirmButtonClicked_updateAddressListAndShowSelectedAddress(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var addresses by mutableStateOf(UserData.addresses)
        var selectedAddress by mutableStateOf<UserAddressUiModel?>(null)
        var isLocationSheetVisible by mutableStateOf(true)
        val targetItem = addresses.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedAddress = selectedAddress,
                    isLocationSheetVisible = isLocationSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isLocationSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartDeliveryLocationContent(
                        resource = Resource(data = addresses),
                        onAddressChange = { addressId ->
                            addresses = addresses.map { address ->
                                address.copy(
                                    isSelected = address.id == addressId
                                )
                            }.toImmutableList()

                            selectedAddress = addresses.find { it.id == addressId }
                        },
                        onSetLocationClicked = {
                            isLocationSheetVisible = false
                        },
                        onDismiss = {},
                        onNavigateToAddress = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("address_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("location_selector_card_${targetItem.id}"))

        composeTestRule.onNodeWithTag("location_selector_card_${targetItem.id}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val updateAddress = addresses.find { it.id == targetItem.id }
        assert(updateAddress?.isSelected == true){
            "Expected address selected is true when card click, but still false"
        }
        assert(selectedAddress == updateAddress){
            "Expected address selected is ${selectedAddress?.id} when card click, but still null"
        }

        composeTestRule.onNodeWithTag("confirm_button").assertExists().assertIsDisplayed()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isLocationSheetVisible){
            "Expected isLocationSheetVisible is false but still true"
        }

        composeTestRule
            .onNodeWithTag("cart_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("location_card_${targetItem.id}"))
            .assertExists().assertIsDisplayed()
    }

    @Test
    fun cartAddressContent_whenDismissButtonClicked_updateAddressListAndShowEmptySelectedAddress(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var addresses by mutableStateOf(UserData.addresses)
        val targetItem = addresses.first()
        var selectedAddress by mutableStateOf<UserAddressUiModel?>(null)
        var isLocationSheetVisible by mutableStateOf(true)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedAddress = selectedAddress,
                    isLocationSheetVisible = isLocationSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isLocationSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartDeliveryLocationContent(
                        resource = Resource(data = addresses),
                        onAddressChange = { addressId ->
                            addresses = addresses.map { address ->
                                address.copy(
                                    isSelected = address.id == addressId
                                )
                            }.toImmutableList()

                            selectedAddress = addresses.find { it.id == addressId }
                        },
                        onSetLocationClicked = {},
                        onDismiss = {
                            isLocationSheetVisible = false
                            selectedAddress = null
                        },
                        onNavigateToAddress = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("address_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("location_selector_card_${targetItem.id}"))

        composeTestRule.onNodeWithTag("location_selector_card_${targetItem.id}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val updateAddress = addresses.find { it.id == targetItem.id }
        assert(updateAddress?.isSelected == true){
            "Expected address selected is true when card click, but still false"
        }
        assert(selectedAddress == updateAddress){
            "Expected address selected is ${selectedAddress?.id} when card click, but still null"
        }

        composeTestRule.onNodeWithTag("dismiss_button").assertExists().assertIsDisplayed()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isLocationSheetVisible){
            "Expected isLocationSheetVisible is false but still true"
        }
        assert(selectedAddress == null){
            "Expected address selected is null when dismiss button click, but still exist"
        }

        composeTestRule
            .onNodeWithTag("cart_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("empty_location_card"))
            .assertExists().assertIsDisplayed()
    }

    @Test
    fun cartContent_whenSelectedVoucherIsEmpty_showsEmptySelectedVoucher(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("voucher_selected_content"))

        composeTestRule.onNodeWithTag("voucher_selected_content", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule.onNodeWithTag("empty_voucher_card",useUnmergedTree = true).assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun cartContent_whenSelectedVoucherIsClicked_showsListVoucher(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var vouchers by mutableStateOf(VoucherData.voucherUiModel)
        var isVoucherSheetVisible by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isVoucherSheetVisible = isVoucherSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {
                        isVoucherSheetVisible = true
                    },
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isVoucherSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartPromoContent(
                        resource = Resource(vouchers),
                        onVoucherSelectionChanged = { },
                        onApplyVoucherClicked = { },
                        onDismiss = {}
                    )
                }

            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("voucher_selected_content"))

        composeTestRule.onNodeWithTag("voucher_selected_content", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule.onNodeWithTag("empty_voucher_card",useUnmergedTree = true).assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        assert(isVoucherSheetVisible){
            "Expected isVoucherSheetVisible is true, but still false"
        }

        composeTestRule.waitForIdle()

        vouchers.forEach { voucher ->
            composeTestRule
                .onNodeWithTag("voucher_lazy_column", useUnmergedTree = true)
                .performScrollToNode(hasTestTag("voucher_selector_card_${voucher.id}"))

            composeTestRule
                .onAllNodesWithTag("voucher_selector_card_${voucher.id}", useUnmergedTree = true)
                .assertCountEquals(1)
        }

        assert(vouchers.isNotEmpty()) { "Vouchers list cannot be empty for testing" }
    }

    @Test
    fun cartVoucherContent_whenVoucherCardIsClicked_updateVoucherList(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var vouchers by mutableStateOf(VoucherData.voucherUiModel)
        var isVoucherSheetVisible by mutableStateOf(true)
        var selectedVoucher by mutableStateOf<VoucherUiModel?>(null)
        val targetItem = vouchers.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedVoucher = selectedVoucher,
                    isVoucherSheetVisible = isVoucherSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isVoucherSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartPromoContent(
                        resource = Resource(vouchers),
                        onVoucherSelectionChanged = { voucherId->
                            vouchers = vouchers.map { voucher ->
                                voucher.copy(isSelected = voucher.id == voucherId)
                            }.toImmutableList()
                            selectedVoucher = vouchers.find { it.id == voucherId }
                        },
                        onApplyVoucherClicked = { },
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voucher_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("voucher_selector_card_${targetItem.id}"))

        composeTestRule.onNodeWithTag("voucher_selector_card_${targetItem.id}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val updateVoucher = vouchers.find { it.id == targetItem.id }
        assert(updateVoucher?.isSelected == true){
            "Expected voucher selected is true when card click, but still false"
        }
        assert(selectedVoucher == updateVoucher){
            "Expected voucher selected is ${selectedVoucher?.id} when card click, but still null"
        }
    }

    @Test
    fun cartVoucherContent_whenConfirmButtonClicked_updateVoucherListAndShowSelectedVoucher(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var vouchers by mutableStateOf(VoucherData.voucherUiModel)
        var isVoucherSheetVisible by mutableStateOf(true)
        var selectedVoucher by mutableStateOf<VoucherUiModel?>(null)
        val targetItem = vouchers.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedVoucher = selectedVoucher,
                    isVoucherSheetVisible = isVoucherSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isVoucherSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartPromoContent(
                        resource = Resource(vouchers),
                        onVoucherSelectionChanged = { voucherId->
                            vouchers = vouchers.map { voucher ->
                                voucher.copy(isSelected = voucher.id == voucherId)
                            }.toImmutableList()
                            selectedVoucher = vouchers.find { it.id == voucherId }
                        },
                        onApplyVoucherClicked = {
                            isVoucherSheetVisible = false
                        },
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voucher_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("voucher_selector_card_${targetItem.id}"))

        composeTestRule.onNodeWithTag("voucher_selector_card_${targetItem.id}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val updateVoucher = vouchers.find { it.id == targetItem.id }
        assert(updateVoucher?.isSelected == true){
            "Expected voucher selected is true when card click, but still false"
        }
        assert(selectedVoucher == updateVoucher){
            "Expected voucher selected is ${selectedVoucher?.id} when card click, but still null"
        }

        composeTestRule.onNodeWithTag("confirm_button").assertExists().assertIsDisplayed()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isVoucherSheetVisible){
            "Expected isVoucherSheetVisible is false but still true"
        }

        composeTestRule
            .onNodeWithTag("cart_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("voucher_apply_card_${targetItem.id}"))
            .assertExists().assertIsDisplayed()
    }

    @Test
    fun cartVoucherContent_whenDismissButtonClicked_updateVoucherListAndShowEmptySelectedVoucher(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var vouchers by mutableStateOf(VoucherData.voucherUiModel)
        var isVoucherSheetVisible by mutableStateOf(true)
        var selectedVoucher by mutableStateOf<VoucherUiModel?>(null)
        val targetItem = vouchers.first()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    selectedVoucher = selectedVoucher,
                    isVoucherSheetVisible = isVoucherSheetVisible
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = {},
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = {_,_->},
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )

                CustomBottomSheet(
                    visible = uiState.isVoucherSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CartPromoContent(
                        resource = Resource(vouchers),
                        onVoucherSelectionChanged = { voucherId->
                            vouchers = vouchers.map { voucher ->
                                voucher.copy(isSelected = voucher.id == voucherId)
                            }.toImmutableList()
                            selectedVoucher = vouchers.find { it.id == voucherId }
                        },
                        onApplyVoucherClicked = {
                            isVoucherSheetVisible = false
                        },
                        onDismiss = {
                            isVoucherSheetVisible = false
                            selectedVoucher = null
                        }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voucher_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("voucher_selector_card_${targetItem.id}"))

        composeTestRule.onNodeWithTag("voucher_selector_card_${targetItem.id}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val updateVoucher = vouchers.find { it.id == targetItem.id }
        assert(updateVoucher?.isSelected == true){
            "Expected voucher selected is true when card click, but still false"
        }
        assert(selectedVoucher == updateVoucher){
            "Expected address selected is ${selectedVoucher?.id} when card click, but still null"
        }

        composeTestRule.onNodeWithTag("dismiss_button").assertExists().assertIsDisplayed()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isVoucherSheetVisible){
            "Expected isVoucherSheetVisible is false but still true"
        }
        assert(selectedVoucher == null){
            "Expected address selected is null when dismiss button click, but still exist"
        }

        composeTestRule
            .onNodeWithTag("cart_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("empty_voucher_card"))
            .assertExists().assertIsDisplayed()
    }

    @Test
    fun cartContent_whenMenusAndAddressIsSelected_showsZeroOrHiddenPriceAndDisableButton(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var vouchers by mutableStateOf(VoucherData.voucherUiModel)
        var addresses by mutableStateOf(UserData.addresses)
        var selectedVoucher by mutableStateOf(vouchers.first())
        var selectedAddress by mutableStateOf(addresses.first())
        var isSelectedAll by mutableStateOf(true)
        val calculatePrice = OrderCalculate()

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isSelectAll = isSelectedAll,
                    selectedAddress = selectedAddress,
                    selectedVoucher = selectedVoucher,
                    calculate = calculatePrice,
                    isCheckoutButtonEnabled = calculatePrice.finalAmount > 0
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = { isSelected ->
                        isSelectedAll = isSelected
                        carts = carts.copy(
                            menus = carts.menus.map { item->
                                item.copy(isSelected = isSelected)
                            }.toImmutableList()
                        )
                    },
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("order_summary_price"))

        composeTestRule.onNodeWithTag("order_summary_price", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("total_price_${calculatePrice.subtotal}",useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals(calculatePrice.subtotal.toCleanRupiahFormat())

        composeTestRule
            .onNodeWithTag("delivery_fee_${calculatePrice.deliveryFee}",useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals(calculatePrice.deliveryFee.toCleanRupiahFormat())

        composeTestRule
            .onNodeWithTag("discount_${calculatePrice.discount}")
            .assertDoesNotExist()

        composeTestRule
            .onNodeWithTag("total_order_${calculatePrice.finalAmount}",useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals(calculatePrice.finalAmount.toCleanRupiahFormat())

        composeTestRule
            .onNodeWithTag("checkout_button",useUnmergedTree = true)
            .assertExists().assertIsNotEnabled().assertIsDisplayed()
    }

    @Test
    fun cartContent_whenUserSelectsMenuAndAddress_calculatesAndEnablesButton(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var vouchers by mutableStateOf(VoucherData.voucherUiModel)
        var addresses by mutableStateOf(UserData.addresses)
        var selectedVoucher by mutableStateOf(vouchers.first())
        var selectedAddress by mutableStateOf(addresses.first())
        var isSelectedAll by mutableStateOf(true)
        val calculatePrice = OrderCalculate(
            subtotal = 10000,
            deliveryFee = 1000,
            discount = 1000,
            finalAmount = 10000
        )

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isSelectAll = isSelectedAll,
                    selectedAddress = selectedAddress,
                    selectedVoucher = selectedVoucher,
                    calculate = calculatePrice,
                    isCheckoutButtonEnabled = calculatePrice.finalAmount > 0
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = { isSelected ->
                        isSelectedAll = isSelected
                        carts = carts.copy(
                            menus = carts.menus.map { item->
                                item.copy(isSelected = isSelected)
                            }.toImmutableList()
                        )
                    },
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("cart_lazy_column")
            .performScrollToNode(hasTestTag("order_summary_price"))

        composeTestRule.onNodeWithTag("order_summary_price", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("total_price_${calculatePrice.subtotal}",useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals(calculatePrice.subtotal.toCleanRupiahFormat())

        composeTestRule
            .onNodeWithTag("delivery_fee_${calculatePrice.deliveryFee}",useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals(calculatePrice.deliveryFee.toCleanRupiahFormat())

        composeTestRule
            .onNodeWithTag("discount_${calculatePrice.discount}", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("total_order_${calculatePrice.finalAmount}",useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals(calculatePrice.finalAmount.toCleanRupiahFormat())

        composeTestRule
            .onNodeWithTag("checkout_button",useUnmergedTree = true)
            .assertExists().assertIsEnabled().assertIsDisplayed()
    }

    @Test
    fun cartContent_whenCheckOutButtonIsClicked_showNavigateToPayment(){
        var carts by mutableStateOf( OrderPreviewData.cartUiModel)
        var vouchers by mutableStateOf(VoucherData.voucherUiModel)
        var addresses by mutableStateOf(UserData.addresses)
        var selectedVoucher by mutableStateOf(vouchers.first())
        var selectedAddress by mutableStateOf(addresses.first())
        var isSelectedAll by mutableStateOf(true)
        val calculatePrice = OrderCalculate(
            subtotal = 10000,
            deliveryFee = 1000,
            discount = 1000,
            finalAmount = 10000
        )
        var isNavigateToPayment by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = CartUiState(
                    carts = carts,
                    isSelectAll = isSelectedAll,
                    selectedAddress = selectedAddress,
                    selectedVoucher = selectedVoucher,
                    calculate = calculatePrice,
                    isCheckoutButtonEnabled = calculatePrice.finalAmount > 0
                )

                CartContent(
                    context = LocalContext.current,
                    uiState = uiState,
                    onSelectLocationClicked = {},
                    onSelectPromoClicked = {},
                    onCartSelectionChange = {},
                    onSelectAllClicked = { isSelected ->
                        isSelectedAll = isSelected
                        carts = carts.copy(
                            menus = carts.menus.map { item->
                                item.copy(isSelected = isSelected)
                            }.toImmutableList()
                        )
                    },
                    onIncrementQuantity = {},
                    onDecrementQuantity = {},
                    onDeleteAllClicked = {},
                    onRemoveItemClicked = {},
                    onNavigateToDetailRest = {},
                    onRevealChange = { _, _ -> },
                    onEditNoteMenuClick = {},
                    onNavigateToRecommended = {},
                    onContinuePayment = {
                        isNavigateToPayment = true
                    }
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("checkout_button",useUnmergedTree = true)
            .assertExists().assertIsEnabled().assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        assert(isNavigateToPayment)
    }
}