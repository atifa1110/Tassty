package com.example.tassty.screen.bestseller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertValueEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.MenuUiModel
import com.example.tassty.component.CollectionAddContent
import com.example.tassty.component.CollectionContent
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.screen.home.HomeUiState
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.CollectionData
import com.example.tassty.util.MenuPreviewData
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
class BestSellerScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun bestSellerContent_whenBestSellerLoading_displaysLoadingItems(){
        val uiState = BestSellerUiState(
            menus = Resource(isLoading = true),
        )

        composeTestRule.setContent {
            TasstyTheme {
                BestSellerContent(
                    uiState = uiState,
                    onNavigateBack = {},
                    onQueryChanged = {},
                    onFavoriteClick = {},
                    onNavigateToCart = {},
                    onNavigateToDetailMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("best_seller_lazy_column", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("best_seller_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("shimmer_food_wide_list_card"))

        composeTestRule
            .onAllNodesWithTag("shimmer_food_wide_list_card",useUnmergedTree = true)
            .onFirst()
            .onChildren()
            .assertCountEquals(4)
    }

    @Test
    fun bestSellerContent_whenBestSellerErrorOccurs_displaysErrorScreen(){
        val uiState = BestSellerUiState(
            menus = Resource(errorMessage = "Network Error"),
        )

        composeTestRule.setContent {
            TasstyTheme {
                BestSellerContent(
                    uiState = uiState,
                    onNavigateBack = {},
                    onQueryChanged = {},
                    onFavoriteClick = {},
                    onNavigateToCart = {},
                    onNavigateToDetailMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("best_seller_lazy_column",useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("best_seller_lazy_column",useUnmergedTree = true).performScrollToNode(hasTestTag("error_screen"))
        composeTestRule.onNodeWithTag("error_screen",useUnmergedTree = true).assertExists().assertIsDisplayed()
    }

    @Test
    fun bestSellerContent_whenBestSellerSuccess_displayMenusItems(){
        val bestSellerMenu = MenuPreviewData.menuUiList
        val targetItems = bestSellerMenu[0]

        val uiState = BestSellerUiState(
            menus = Resource(data = bestSellerMenu),
        )

        composeTestRule.setContent {
            TasstyTheme {
                BestSellerContent(
                    uiState = uiState,
                    onNavigateBack = {},
                    onQueryChanged = {},
                    onFavoriteClick = {},
                    onNavigateToCart = {},
                    onNavigateToDetailMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("best_seller_lazy_column", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("best_seller_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("food_wide_list_card_${targetItems.id}"))

        composeTestRule.onNodeWithTag("food_wide_list_card_${targetItems.id}").assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun bestSellerContent_whenQueryIsChanged_displaysEnteredText(){
        var query by mutableStateOf("")
        val newQuery = "coffee"
        val uiState = BestSellerUiState(
            menus = Resource(data = MenuPreviewData.menuUiList),
            query = query
        )

        composeTestRule.setContent {
            TasstyTheme {
                BestSellerContent(
                    uiState = uiState,
                    onNavigateBack = {},
                    onQueryChanged = { newQuery ->
                        query = newQuery
                    },
                    onFavoriteClick = {},
                    onNavigateToCart = {},
                    onNavigateToDetailMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("search_bar", useUnmergedTree = true).assertExists()
            .performTextInput(newQuery)

        assert(query == newQuery){
            "Expected query $newQuery but still empty"
        }

    }

    @Test
    fun bestSellerContent_whenBackButtonIsClicked_showNavigateBack(){
        var isNavigateToBack by mutableStateOf(false)
        val uiState = BestSellerUiState(
            menus = Resource(data = MenuPreviewData.menuUiList),
        )

        composeTestRule.setContent {
            TasstyTheme {
                BestSellerContent(
                    uiState = uiState,
                    onNavigateBack = {
                        isNavigateToBack = true
                    },
                    onQueryChanged = { },
                    onFavoriteClick = {},
                    onNavigateToCart = {},
                    onNavigateToDetailMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("back_button", useUnmergedTree = true).assertExists()
            .assertIsDisplayed().performSemanticsAction(
                SemanticsActions.OnClick)

        assert(isNavigateToBack){
            "Expected isNavigateToBack is true but still false"
        }
    }

    @Test
    fun bestSellerContent_whenMenuCartIsClicked_showNavigateToDetailMenu(){
        val bestSellerMenu = MenuPreviewData.menuUiList
        val targetItems = bestSellerMenu[0]
        var selectedMenuId by mutableStateOf("")

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = BestSellerUiState(
                    menus = Resource(data = MenuPreviewData.menuUiList),
                )

                BestSellerContent(
                    uiState = uiState,
                    onNavigateBack = {},
                    onQueryChanged = { },
                    onFavoriteClick = {},
                    onNavigateToCart = {},
                    onNavigateToDetailMenu = { menuId->
                       selectedMenuId = menuId
                    }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("best_seller_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("add_cart_button_${targetItems.id}"))

        composeTestRule.onNodeWithTag("add_cart_button_${targetItems.id}", useUnmergedTree = true)
            .assertExists().performClick()

        assert(selectedMenuId == targetItems.id){ "Menu ID passed to detail navigation should match" }
    }

    @Test
    fun bestSellerContent_whenMenuFavoriteIsClicked_showCollectionSheetVisible(){
        val bestSellerMenu = MenuPreviewData.menuUiList
        val targetItems = bestSellerMenu[0]
        var selectedMenu by mutableStateOf<MenuUiModel?>(null)
        var isCollectionSheetVisible by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = BestSellerUiState(
                    collections =  CollectionData.collectionUiModel,
                    menus = Resource(data = MenuPreviewData.menuUiList),
                    selectedMenu = selectedMenu,
                    isCollectionSheetVisible = isCollectionSheetVisible
                )

                BestSellerContent(
                    uiState = uiState,
                    onNavigateBack = {},
                    onQueryChanged = { },
                    onFavoriteClick = { menuId ->
                        selectedMenu = bestSellerMenu.find { it.id == menuId }
                        isCollectionSheetVisible = true
                    },
                    onNavigateToCart = {},
                    onNavigateToDetailMenu = {}
                )

                CustomBottomSheet(
                    visible = uiState.isCollectionSheetVisible,
                    onDismiss = {}
                ) {
                    CollectionContent (
                        items = uiState.collections,
                        onCollectionSelected = { _, _ -> },
                        onSaveCollectionClick = { },
                        onAddCollectionClick = { }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("best_seller_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("favorite_button_${targetItems.id}"))

        composeTestRule.onNodeWithTag("favorite_button_${targetItems.id}", useUnmergedTree = true)
            .assertExists().performClick()

        composeTestRule.waitForIdle()

        assert(isCollectionSheetVisible){
            "Favorite button click should show collection sheet but still false"
        }
        assert(selectedMenu == targetItems) {
            "Favorite button click should pass menu ${targetItems.id}, but was $selectedMenu"
        }

        composeTestRule
            .onNodeWithTag("collection_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun collectionContent_whenListIsEmpty_displaysEmptyState() {
        val uiState = BestSellerUiState(
            isCollectionSheetVisible = true,
            collections = persistentListOf()
        )

        composeTestRule.setContent {
            TasstyTheme {
                CustomBottomSheet(
                    visible = uiState.isCollectionSheetVisible,
                    onDismiss = {}
                ) {
                    CollectionContent(
                        items = uiState.collections,
                        onCollectionSelected = { _, _ -> },
                        onSaveCollectionClick = {},
                        onAddCollectionClick = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_lazy", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("collection_header_section"))

        composeTestRule
            .onNodeWithText("0 Collection", ignoreCase = true, useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_lazy", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("collection_empty_section"))

        composeTestRule
            .onAllNodesWithTag("collection_empty_section", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun collectionContent_whenListIsNotEmpty_displaysCollectionCards() {
        val uiState = BestSellerUiState(
            isCollectionSheetVisible = true,
            collections = CollectionData.collectionUiModel
        )

        composeTestRule.setContent {
            TasstyTheme {
                CustomBottomSheet(
                    visible = uiState.isCollectionSheetVisible,
                    onDismiss = {}
                ) {
                    CollectionContent(
                        items = uiState.collections,
                        onCollectionSelected = { _, _ -> },
                        onSaveCollectionClick = {},
                        onAddCollectionClick = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_lazy", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("collection_header_section"))

        composeTestRule
            .onNodeWithText("2 Collection", ignoreCase = true, useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_lazy", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("collection_card"))

        composeTestRule
            .onNodeWithTag("collection_card")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun collectionContent_whenDismissClicked_dismissesSheetAndShowsBestSellerScreen() {
        var isCollectionSheetVisible by mutableStateOf(true)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = BestSellerUiState(
                    isCollectionSheetVisible = isCollectionSheetVisible,
                    collections = CollectionData.collectionUiModel
                )

                CustomBottomSheet(
                    visible = uiState.isCollectionSheetVisible,
                    onDismiss = {
                        isCollectionSheetVisible = false
                    }
                ) {
                    CollectionContent(
                        items = uiState.collections,
                        onCollectionSelected = { _, _ -> },
                        onSaveCollectionClick = {},
                        onAddCollectionClick = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("custom_box", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("custom_box", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isCollectionSheetVisible) {
            "Expected isSheetVisible to be false after clicking outside, but was true"
        }
    }

    @Test
    fun collectionContent_whenCollectionClicked_updatesCollectionState() {
        var collections by mutableStateOf(CollectionData.collectionUiModel)
        val targetItem = collections.first()

        assert(!targetItem.isSelected)

        val uiState = BestSellerUiState(
            isCollectionSheetVisible = true,
            collections = collections
        )

        composeTestRule.setContent {
            TasstyTheme {
                CustomBottomSheet(
                    visible = uiState.isCollectionSheetVisible,
                    onDismiss = {}
                ) {
                    CollectionContent(
                        items = uiState.collections,
                        onCollectionSelected = { id, check ->
                            collections = collections.map { item ->
                                if (item.id == id) item.copy(isSelected = check) else item
                            }.toImmutableList()
                        },
                        onSaveCollectionClick = {},
                        onAddCollectionClick = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_lazy", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("collection_card"))

        composeTestRule
            .onAllNodesWithTag("collection_card", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        val updatedItem = collections.first { it.id == targetItem.id }
        assert(updatedItem.isSelected) {
            "Expected collection isSelected to be true after clicking in list, but was false"
        }
    }

    @Test
    fun collectionContent_whenCollectionSaveClicked_updatesMenuState() {
        var menus by mutableStateOf(MenuPreviewData.menuUiList)
        var collections by mutableStateOf(CollectionData.collectionUiModel)
        val selectedMenu = menus.first()

        var isCollectionSheetVisible by mutableStateOf(true)
        var isSaveTriggered by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = BestSellerUiState(
                    isCollectionSheetVisible = isCollectionSheetVisible,
                    collections = CollectionData.collectionUiModel,
                )

                CustomBottomSheet(
                    visible = uiState.isCollectionSheetVisible,
                    onDismiss = {}
                ) {
                    CollectionContent(
                        items = uiState.collections,
                        onCollectionSelected = { id, check ->
                            collections = collections.map { item ->
                                if (item.id == id) item.copy(isSelected = check) else item
                            }.toImmutableList()
                        },
                        onSaveCollectionClick = {
                            isSaveTriggered = true
                            isCollectionSheetVisible = false

                            menus = menus.map { menu ->
                                if (menu.id == selectedMenu.id) {
                                    menu.copy(isWishlist = true)
                                } else {
                                    menu
                                }
                            }.toImmutableList()
                        },
                        onAddCollectionClick = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_lazy", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("collection_card"))

        composeTestRule
            .onAllNodesWithTag("collection_card", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_save_button", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_content", useUnmergedTree = true)
            .assertDoesNotExist()

        assert(isSaveTriggered) {
            "Expected isSaveTriggered to be true, but was false"
        }

        assert(!isCollectionSheetVisible) {
            "Expected isCollectionSheetVisible to be false, but was true"
        }

        val updatedMenu = menus.first { it.id == selectedMenu.id }
        assert(updatedMenu.isWishlist) {
            "Expected selected menu isWishlist to be true after saving, but was false"
        }
    }

    @Test
    fun collectionContent_whenAddCollectionClicked_opensAddCollectionSheet() {
        var isCollectionSheetVisible by mutableStateOf(true)
        var isAddCollectionSheetVisible by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = BestSellerUiState(
                    isCollectionSheetVisible = isCollectionSheetVisible,
                    isAddCollectionSheet = isAddCollectionSheetVisible,
                    collections = CollectionData.collectionUiModel
                )

                CustomBottomSheet(
                    visible = uiState.isCollectionSheetVisible,
                    onDismiss = {}
                ) {
                    CollectionContent(
                        items = uiState.collections,
                        onCollectionSelected = { _, _ -> },
                        onSaveCollectionClick = {},
                        onAddCollectionClick = {
                            isCollectionSheetVisible = false
                            isAddCollectionSheetVisible = true
                        }
                    )
                }

                CustomBottomSheet(
                    visible = uiState.isAddCollectionSheet,
                    onDismiss = {}
                ) {
                    CollectionAddContent (
                        collectionName = "",
                        onAddCollection = {},
                        onDismissClick = {},
                        onValueName = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_add_button", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.onNodeWithTag("collection_add_content", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        assert(!isCollectionSheetVisible) {
            "Expected isCollectionSheetVisible to be false, but was true"
        }

        assert(isAddCollectionSheetVisible) {
            "Expected isAddSheetVisible to be true, but was false"
        }
    }

    @Test
    fun collectionAddContent_whenTypingNewCollectionName_updatesState() {
        var isAddSheetVisible by mutableStateOf(true)
        var newCollectionName by mutableStateOf("")

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = BestSellerUiState(
                    isAddCollectionSheet = isAddSheetVisible,
                    newCollectionName = newCollectionName
                )

                CustomBottomSheet(
                    visible = uiState.isAddCollectionSheet,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    CollectionAddContent(
                        collectionName = uiState.newCollectionName,
                        onValueName = {
                            newCollectionName = it
                        },
                        onDismissClick = {},
                        onAddCollection = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_add_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_name_input", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performTextInput("New Collection")

        composeTestRule.waitForIdle()

        assert(newCollectionName == "New Collection") {
            "Expected newCollectionName to be 'New Collection', but was '$newCollectionName'"
        }
    }

    @Test
    fun collectionAddContent_whenAddCollectionClicked_savesNewCategoryAndClosesSheet() {
        var isAddSheetVisible by mutableStateOf(true)
        var inputName by mutableStateOf("")
        var isCollectionCreated by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = BestSellerUiState(
                    isAddCollectionSheet = isAddSheetVisible,
                    newCollectionName = inputName
                )

                CustomBottomSheet(
                    visible = uiState.isAddCollectionSheet,
                    onDismiss = {}
                ) {
                    CollectionAddContent(
                        collectionName = uiState.newCollectionName,
                        onValueName = { inputName = it },
                        onDismissClick = {},
                        onAddCollection = {
                            if (inputName.isNotBlank()) {
                                isCollectionCreated = true
                                isAddSheetVisible = false
                            }
                        }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_name_input", useUnmergedTree = true)
            .assertExists()
            .performTextInput("New Collection")

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_create_button", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isCollectionCreated) {
            "Expected collection to be successfully created, but was false"
        }
        assert(!isAddSheetVisible) {
            "Expected isAddSheetVisible to be false after saving, but was true"
        }
    }

    @Test
    fun collectionAddContent_whenDismissClicked_returnsToCollectionSheet() {
        var isAddSheetVisible by mutableStateOf(true)
        var isCollectionSheetVisible by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = BestSellerUiState(
                    isAddCollectionSheet = isAddSheetVisible,
                    isCollectionSheetVisible = isCollectionSheetVisible
                )

                CustomBottomSheet(
                    visible = uiState.isAddCollectionSheet,
                    onDismiss = {}
                ) {
                    CollectionAddContent(
                        collectionName = "",
                        onValueName = {},
                        onDismissClick = {
                            isAddSheetVisible = false
                            isCollectionSheetVisible = true
                        },
                        onAddCollection = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("collection_add_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("collection_dismiss_button", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isAddSheetVisible) {
            "Expected isAddSheetVisible to be false after dismissing, but was true"
        }
        assert(isCollectionSheetVisible) {
            "Expected isCollectionSheetVisible to be true after dismissing, but was false"
        }
    }

    @Test
    fun bestSellerContent_whenSHoppingCartBottomClicked_showNavigateToCart(){
        var isNavigateToCart by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = BestSellerUiState(
                    collections =  CollectionData.collectionUiModel,
                    menus = Resource(data = MenuPreviewData.menuUiList),
                    totalPrice = 120000,
                    totalItems = 2
                )

                BestSellerContent(
                    uiState = uiState,
                    onNavigateBack = {},
                    onQueryChanged = { },
                    onFavoriteClick = {},
                    onNavigateToCart = {
                        isNavigateToCart = true
                    },
                    onNavigateToDetailMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("shopping_cart_bottom_bar", useUnmergedTree = true)
            .assertExists().performClick()

        assert(isNavigateToCart){
            "Shopping cart bottom click should show navigate to cart true but still false"
        }
    }
}