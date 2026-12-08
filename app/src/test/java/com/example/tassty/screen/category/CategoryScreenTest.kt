package com.example.tassty.screen.category

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.mapper.FilterCategory
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.component.FilterContent
import com.example.tassty.component.SortContent
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.RestaurantPreviewData
import com.example.tassty.util.UserData
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.intArrayOf

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34])
class CategoryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun categoryContent_displaysCategoryHeaderAndRestaurants(){
        val restaurants = RestaurantPreviewData.restaurantMenuUiModel

        val uiState = CategoryUiState(
            restaurants = Resource(data = restaurants),
            activeFilters = UserData.defaultFilter
        )

        composeTestRule.setContent{
            TasstyTheme {
                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("category_lazy_column")
            .performScrollToNode(hasTestTag("category_title"))

        composeTestRule.onNodeWithTag("category_title", useUnmergedTree = true).assertIsDisplayed()
            .assertTextEquals("Ramen")

        composeTestRule.onNodeWithTag("category_subtitle", useUnmergedTree = true)
            .assertTextEquals("Some lunch boosters!")

        if(restaurants.isNotEmpty()){
            composeTestRule
                .onNodeWithText(restaurants.first().restaurant.name)
                .assertIsDisplayed()
        }
    }

    @Test
    fun categoryContent_whenSearchQueryTyped_triggersOnQueryChange(){
        var latestQuery = ""
        val restaurants = RestaurantPreviewData.restaurantMenuUiModel

        val uiState by mutableStateOf(CategoryUiState(
            query = latestQuery,
            restaurants = Resource(data = restaurants),
            activeFilters = UserData.defaultFilter
        ))

        composeTestRule.setContent{
            TasstyTheme {
                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = { newQuery ->
                        latestQuery = newQuery
                    }
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("category_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("search_bar"))

        composeTestRule.onNodeWithTag("search_bar",useUnmergedTree = true)
            .performTextInput("coffee")

        assert(latestQuery == "coffee") { "Expected latest query should have match" }
    }

    @Test
    fun categoryContent_whenCategoriesLoading_displaysLoadingItems(){
        val uiState by mutableStateOf(CategoryUiState(
            restaurants = Resource(isLoading = true),
            activeFilters = UserData.defaultFilter
        ))

        composeTestRule.setContent{
            TasstyTheme {
                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("category_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("category_shimmer_item"))

        composeTestRule
            .onAllNodesWithTag("category_shimmer_item", useUnmergedTree = true)
            .assertCountEquals(1)
    }

    @Test
    fun categoryContent_whenCategoriesEmpty_displaysEmptyContent(){

        val uiState by mutableStateOf(CategoryUiState(
            restaurants = Resource(data = emptyList()),
            activeFilters = UserData.defaultFilter
        ))

        composeTestRule.setContent{
            TasstyTheme {
                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("category_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("empty_search_content"))

        composeTestRule
            .onNodeWithTag("empty_search_content", useUnmergedTree = true).assertExists()
            .assertIsDisplayed()

    }

    @Test
    fun categoryContent_whenCategoriesError_displaysEmptyContent(){
        val uiState by mutableStateOf(CategoryUiState(
            restaurants = Resource(errorMessage = "Network Error", data = emptyList()),
            activeFilters = UserData.defaultFilter
        ))

        composeTestRule.setContent{
            TasstyTheme {
                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("category_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("empty_search_content"))

        composeTestRule
            .onNodeWithTag("empty_search_content", useUnmergedTree = true).assertExists()
            .assertIsDisplayed()

    }

    @Test
    fun categoryContent_whenCategoriesSuccess_displaysRestaurantAndMenuItems() {
        val restaurants = RestaurantPreviewData.restaurantMenuUiModel

        val uiState by mutableStateOf(CategoryUiState(
            restaurants = Resource(data = restaurants),
            activeFilters = UserData.defaultFilter
        ))

        composeTestRule.setContent{
            TasstyTheme {
                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("category_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("restaurant_large_list_card"))

        composeTestRule
            .onAllNodesWithTag("restaurant_large_list_card", useUnmergedTree = true)
            .assertCountEquals(1)

        composeTestRule
            .onNodeWithTag("menus_lazy_row", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("food_tiny_grid_card"))

        composeTestRule
            .onAllNodesWithTag("food_tiny_grid_card", useUnmergedTree = true)
            .assertCountEquals(2)
    }

    @Test
    fun categoryContent_whenBackButtonIsClicked_showNavigateBackToHome(){
        var isNavigateToHome by mutableStateOf(false)
        val restaurants = RestaurantPreviewData.restaurantMenuUiModel

        val uiState = CategoryUiState(
            restaurants = Resource(data = restaurants),
            activeFilters = UserData.defaultFilter
        )

        composeTestRule.setContent{
            TasstyTheme {
                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {
                        isNavigateToHome = true
                    },
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("back_button")
            .assertExists().assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        assert(isNavigateToHome){
            "Expected back button clicked will navigate back to home , but still false"
        }
    }

    @Test
    fun categoryContent_whenRestaurantClicked_showNavigateToDetail(){
        var navigatedId: String? = null
        val restaurants = RestaurantPreviewData.restaurantMenuUiModel
        val targetRestaurant = restaurants.first().restaurant

        val uiState = CategoryUiState(
            restaurants = Resource(data = restaurants),
            activeFilters = UserData.defaultFilter
        )

        composeTestRule.setContent{
            TasstyTheme {
                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = { id ->
                        navigatedId = id
                    },
                    onQueryChange = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("category_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("restaurant_large_list_card_${targetRestaurant.id}"))

        composeTestRule.onNodeWithTag("restaurant_large_list_card_${targetRestaurant.id}").assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        assert(navigatedId == targetRestaurant.id){
            "Expected navigate to restaurant with id ${targetRestaurant.id} but still null"
        }
    }

    @Test
    fun categoryContent_whenFilterButtonIsClicked_showFilterSheetVisible(){
        var isFilterSheetVisible by mutableStateOf( false)
        val priceFilter = UserData.priceFilterUi

        composeTestRule.setContent{
            TasstyTheme {
                val uiState = CategoryUiState(
                    restaurants = Resource(data = RestaurantPreviewData.restaurantMenuUiModel),
                    activeFilters = UserData.defaultFilter,
                    priceRanges = priceFilter,
                    modesOptions = UserData.modeFilterUi,
                    ratingsOptions = UserData.ratingFilterUi,
                    cuisineOptions = UserData.cuisineFilterUi,
                    isFilterSheetVisible = isFilterSheetVisible
                )

                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {
                        isFilterSheetVisible = true
                    },
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )


                CustomBottomSheet(
                    visible = uiState.isFilterSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    FilterContent(
                        rupiahPriceRanges = uiState.priceRanges,
                        restoRatingsOptions = uiState.ratingsOptions,
                        modesOptions = uiState.modesOptions,
                        cuisineOption = uiState.cuisineOptions,
                        onUpdateDraftFilter = { _, _ -> },
                        onApplyFilter = {},
                        onResetFilter = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("filter_button", useUnmergedTree = true).assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.onNodeWithTag("filter_lazy_content",useUnmergedTree = true).assertExists()

        composeTestRule.onNodeWithTag("filter_lazy_content",useUnmergedTree = true)
            .performScrollToNode(hasTestTag("radio_filter_item_${priceFilter[0].label}"))

        assert(isFilterSheetVisible){
            "Expected that isFilterSheetVisible is true, but still false"
        }
    }

    @Test
    fun categoryFilterContent_whenRadioFilterOptionClicked_updatesPriceIsSelected() {
        var isFilterSheetVisible by mutableStateOf( true)
        var priceFilter by mutableStateOf(UserData.priceFilterUi)

        composeTestRule.setContent{
            TasstyTheme {
                val uiState = CategoryUiState(
                    restaurants = Resource(data = RestaurantPreviewData.restaurantMenuUiModel),
                    activeFilters = UserData.defaultFilter,
                    priceRanges = priceFilter,
                    modesOptions = UserData.modeFilterUi,
                    ratingsOptions = UserData.ratingFilterUi,
                    cuisineOptions = UserData.cuisineFilterUi,
                    isFilterSheetVisible = isFilterSheetVisible
                )

                CustomBottomSheet(
                    visible = uiState.isFilterSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    FilterContent(
                        rupiahPriceRanges = uiState.priceRanges,
                        restoRatingsOptions = uiState.ratingsOptions,
                        modesOptions = uiState.modesOptions,
                        cuisineOption = uiState.cuisineOptions,
                        onUpdateDraftFilter = { category, key ->
                            priceFilter = priceFilter.map { item ->
                                if(item.key == key) item.copy(isSelected = !item.isSelected) else item
                            }
                        },
                        onApplyFilter = {},
                        onResetFilter = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("filter_lazy_content",useUnmergedTree = true).assertExists()

        composeTestRule.onNodeWithTag("filter_lazy_content",useUnmergedTree = true)
            .performScrollToNode(hasTestTag("radio_filter_item_${priceFilter[0].label}"))

        composeTestRule.onNodeWithTag("radio_filter_item_${priceFilter[0].label}").assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        assert(priceFilter[0].isSelected){
            "Expected that price filter selected true, but still false"
        }
    }

    @Test
    fun categoryFilterContent_whenChipFilterOptionClicked_updatesRatingIsSelected() {
        var isFilterSheetVisible by mutableStateOf( true)
        var ratingFilter by mutableStateOf(UserData.ratingFilterUi)

        composeTestRule.setContent{
            TasstyTheme {
                val uiState = CategoryUiState(
                    restaurants = Resource(data = RestaurantPreviewData.restaurantMenuUiModel),
                    activeFilters = UserData.defaultFilter,
                    priceRanges = UserData.priceFilterUi,
                    modesOptions = UserData.modeFilterUi,
                    ratingsOptions = ratingFilter,
                    cuisineOptions = UserData.cuisineFilterUi,
                    isFilterSheetVisible = isFilterSheetVisible
                )

                CustomBottomSheet(
                    visible = uiState.isFilterSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    FilterContent(
                        rupiahPriceRanges = uiState.priceRanges,
                        restoRatingsOptions = uiState.ratingsOptions,
                        modesOptions = uiState.modesOptions,
                        cuisineOption = uiState.cuisineOptions,
                        onUpdateDraftFilter = {rating , key ->
                            ratingFilter = ratingFilter.map { item ->
                                if(item.key == key) item.copy(isSelected = !item.isSelected) else item
                            }
                        },
                        onApplyFilter = {},
                        onResetFilter = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("filter_lazy_content",useUnmergedTree = true).assertExists()

        composeTestRule.onNodeWithTag("filter_lazy_content",useUnmergedTree = true)
            .performScrollToNode(hasTestTag("chip_filter_item_${ratingFilter[0].label}"))

        composeTestRule.onNodeWithTag("chip_filter_item_${ratingFilter[0].label}",useUnmergedTree = true).assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        assert(ratingFilter[0].isSelected){
            "Expected that rating filter selected true, but still false"
        }
    }

    @Test
    fun categoryFilterContent_whenApplyButtonClicked_displayActiveFilters(){
        var isFilterSheetVisible by mutableStateOf( true)
        var ratingFilter by mutableStateOf(UserData.ratingFilterUi)
        var priceFilter by mutableStateOf(UserData.priceFilterUi)
        var activeFilter by mutableStateOf( UserData.defaultFilter)

        composeTestRule.setContent{
            TasstyTheme {
                val uiState = CategoryUiState(
                    restaurants = Resource(data = RestaurantPreviewData.restaurantMenuUiModel),
                    activeFilters = activeFilter,
                    priceRanges = priceFilter,
                    modesOptions = UserData.modeFilterUi,
                    ratingsOptions = ratingFilter,
                    cuisineOptions = UserData.cuisineFilterUi,
                    isFilterSheetVisible = isFilterSheetVisible
                )

                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )

                CustomBottomSheet(
                    visible = uiState.isFilterSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    FilterContent(
                        rupiahPriceRanges = uiState.priceRanges,
                        restoRatingsOptions = uiState.ratingsOptions,
                        modesOptions = uiState.modesOptions,
                        cuisineOption = uiState.cuisineOptions,
                        onUpdateDraftFilter = { category, key ->
                            if (category == FilterCategory.PRICE) {
                                priceFilter = priceFilter.map { item ->
                                    if (item.key == key) item.copy(isSelected = !item.isSelected) else item
                                }
                            }
                            if (category == FilterCategory.RATING) {
                                ratingFilter = ratingFilter.map { item ->
                                    if (item.key == key) item.copy(isSelected = !item.isSelected) else item
                                }
                            }
                        },
                        onApplyFilter = {
                            val selectedPrice = priceFilter.firstOrNull{ it.isSelected }
                            val selectedRating = ratingFilter.firstOrNull { it.isSelected }

                            activeFilter = activeFilter.map { currentItem ->
                                when (currentItem.category) {
                                    FilterCategory.PRICE -> selectedPrice?.let {
                                        currentItem.copy(key = it.key, label = it.label)
                                    } ?: currentItem

                                    FilterCategory.RATING -> selectedRating?.let {
                                        currentItem.copy(key = it.key, label = it.label)
                                    } ?: currentItem

                                    else -> currentItem
                                }
                            }

                            isFilterSheetVisible = false
                        },
                        onResetFilter = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("filter_lazy_content",useUnmergedTree = true)
            .performScrollToNode(hasTestTag("radio_filter_item_${priceFilter[0].label}"))

        composeTestRule.onNodeWithTag("radio_filter_item_${priceFilter[0].label}", useUnmergedTree = true).assertIsDisplayed()
            .performSemanticsAction(SemanticsActions.OnClick)

        assert(priceFilter[0].isSelected){
            "Expected ${priceFilter[0].label} label is clicked selected will be true but still false"
        }

        composeTestRule.onNodeWithTag("filter_lazy_content",useUnmergedTree = true)
            .performScrollToNode(hasTestTag("apply_filter_button"))

        composeTestRule.onNodeWithTag("apply_filter_button",useUnmergedTree = true)
            .assertExists().assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isFilterSheetVisible){ "Expected filter sheet will be false, but still true" }

        val selectedPriceLabel = activeFilter.find { it.category == FilterCategory.PRICE }?.label

        assert(selectedPriceLabel == priceFilter[0].label){
            "Expected selected label price will be $selectedPriceLabel but still null"
        }
    }

    @Test
    fun categoryFilterContent_whenResetButtonClicked_resetDisplayActiveFilters(){
        var isFilterSheetVisible by mutableStateOf( true)
        var ratingFilter by mutableStateOf(UserData.ratingFilterUi)
        var priceFilter by mutableStateOf(UserData.priceFilterUi)

        val selectedPrice = UserData.priceFilterUi.first()
        val selectedRating = UserData.ratingFilterUi.first()

        val initialActiveFilter = UserData.defaultFilter.map { currentItem ->
            when (currentItem.category) {
                FilterCategory.PRICE -> currentItem.copy(
                    key = selectedPrice.key,
                    label = selectedPrice.label
                )
                FilterCategory.RATING -> currentItem.copy(
                    key = selectedRating.key,
                    label = selectedRating.label
                )
                else -> currentItem
            }
        }
        var activeFilter by mutableStateOf(initialActiveFilter)

        composeTestRule.setContent{
            TasstyTheme {
                val uiState = CategoryUiState(
                    restaurants = Resource(data = RestaurantPreviewData.restaurantMenuUiModel),
                    activeFilters = activeFilter,
                    priceRanges = priceFilter,
                    modesOptions = UserData.modeFilterUi,
                    ratingsOptions = ratingFilter,
                    cuisineOptions = UserData.cuisineFilterUi,
                    isFilterSheetVisible = isFilterSheetVisible
                )

                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )

                CustomBottomSheet(
                    visible = uiState.isFilterSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    FilterContent(
                        rupiahPriceRanges = uiState.priceRanges,
                        restoRatingsOptions = uiState.ratingsOptions,
                        modesOptions = uiState.modesOptions,
                        cuisineOption = uiState.cuisineOptions,
                        onUpdateDraftFilter = { category, key -> },
                        onApplyFilter = {},
                        onResetFilter = {
                            activeFilter = UserData.defaultFilter
                            isFilterSheetVisible = false
                        }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("filter_lazy_content",useUnmergedTree = true)
            .performScrollToNode(hasTestTag("reset_button"))

        composeTestRule.onNodeWithTag("reset_button",useUnmergedTree = true)
            .assertExists().assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        assert(!isFilterSheetVisible){
            "Expected filter sheet will be false, but still true"
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("category_lazy_column", useUnmergedTree = true).assertExists()

        composeTestRule.onNodeWithTag("filter_chip_${selectedPrice.label}").assertDoesNotExist()
    }

    @Test
    fun categorySortContent_whenSortButtonIsClicked_showSortSheetVisible(){
        var isSortSheetVisible by mutableStateOf( false)
        var sortFilter by mutableStateOf(UserData.sortFilterUi)
        val activeFilter by mutableStateOf(UserData.defaultFilter)

        composeTestRule.setContent{
            TasstyTheme {
                val uiState = CategoryUiState(
                    restaurants = Resource(data = RestaurantPreviewData.restaurantMenuUiModel),
                    activeFilters = activeFilter,
                    priceRanges = UserData.priceFilterUi,
                    modesOptions = UserData.modeFilterUi,
                    ratingsOptions = UserData.ratingFilterUi,
                    cuisineOptions = UserData.cuisineFilterUi,
                    sortList = sortFilter,
                    isSortSheetVisible = isSortSheetVisible
                )

                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {
                        isSortSheetVisible = true
                    },
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )

                CustomBottomSheet(
                    visible = uiState.isSortSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    SortContent(
                        sortList = uiState.sortList,
                        onUpdateDraftFilter = {_,_->},
                        onApplySort = {},
                        onResetSort = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("category_lazy_column", useUnmergedTree = true)
            .performScrollToNode(hasTestTag("filter_chip_${activeFilter[0].label}"))

        composeTestRule.onNodeWithTag("filter_chip_${activeFilter[0].label}").assertExists().assertIsDisplayed().performSemanticsAction(
            SemanticsActions.OnClick)

        composeTestRule.onNodeWithTag("sort_rest_by", useUnmergedTree = true).assertExists()
            .assertTextEquals("Sort restos by")

        composeTestRule.onNodeWithTag("radio_filter_item_${sortFilter[0].label}").assertExists()
            .assertIsDisplayed()

        assert(isSortSheetVisible){
            "Expected that isSortSheetVisible is true, but still false"
        }
    }

    @Test
    fun categorySortContent_whenChipFilterOptionClicked_updatesSortIsSelected(){
        var isSortSheetVisible by mutableStateOf( true)
        var sortFilter by mutableStateOf(UserData.sortFilterUi)
        val activeFilter by mutableStateOf(UserData.defaultFilter)

        composeTestRule.setContent{
            TasstyTheme {
                val uiState = CategoryUiState(
                    restaurants = Resource(data = RestaurantPreviewData.restaurantMenuUiModel),
                    activeFilters = activeFilter,
                    priceRanges = UserData.priceFilterUi,
                    modesOptions = UserData.modeFilterUi,
                    ratingsOptions = UserData.ratingFilterUi,
                    cuisineOptions = UserData.cuisineFilterUi,
                    sortList = sortFilter,
                    isSortSheetVisible = isSortSheetVisible
                )

                CustomBottomSheet(
                    visible = uiState.isSortSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    SortContent(
                        sortList = uiState.sortList,
                        onUpdateDraftFilter = { category, key->
                            sortFilter = sortFilter.map { item ->
                                if(item.key == key) item.copy(isSelected = !item.isSelected) else item
                            }
                        },
                        onApplySort = {},
                        onResetSort = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("sort_rest_by", useUnmergedTree = true).assertExists()
            .assertTextEquals("Sort restos by")

        composeTestRule.onNodeWithTag("radio_filter_item_${sortFilter[0].label}").assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        assert(sortFilter[0].isSelected){
            "Expected that sort filter ${sortFilter[0].label} selected true, but still false"
        }
    }

    @Test
    fun categorySortContent_whenApplyButtonClicked_displayActiveSortFilters(){
        var isSortSheetVisible by mutableStateOf( true)
        var sortFilter by mutableStateOf(UserData.sortFilterUi)
        var activeFilter by mutableStateOf(UserData.defaultFilter)

        composeTestRule.setContent{
            TasstyTheme {
                val uiState = CategoryUiState(
                    restaurants = Resource(data = RestaurantPreviewData.restaurantMenuUiModel),
                    activeFilters = activeFilter,
                    priceRanges = UserData.priceFilterUi,
                    modesOptions = UserData.modeFilterUi,
                    ratingsOptions = UserData.ratingFilterUi,
                    cuisineOptions = UserData.cuisineFilterUi,
                    sortList = sortFilter,
                    isSortSheetVisible = isSortSheetVisible
                )

                CustomBottomSheet(
                    visible = uiState.isSortSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    SortContent(
                        sortList = uiState.sortList,
                        onUpdateDraftFilter = { category, key->
                            sortFilter = sortFilter.map { item ->
                                if(item.key == key) item.copy(isSelected = !item.isSelected) else item
                            }
                        },
                        onApplySort = {
                            val selectedSort = sortFilter.firstOrNull{ it.isSelected }

                            activeFilter = activeFilter.map { currentItem ->
                                when (currentItem.category) {
                                    FilterCategory.SORT -> selectedSort?.let {
                                        currentItem.copy(key = it.key, label = it.label)
                                    } ?: currentItem

                                    else -> currentItem
                                }
                            }

                            isSortSheetVisible = false
                        },
                        onResetSort = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("sort_rest_by", useUnmergedTree = true).assertExists()
            .assertTextEquals("Sort restos by")

        composeTestRule.onNodeWithTag("radio_filter_item_${sortFilter[0].label}").assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(sortFilter[0].isSelected){
            "Expected that sort filter ${sortFilter[0].label} selected true, but still false"
        }

        composeTestRule.onNodeWithTag("apply_sort_button", useUnmergedTree = true).assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isSortSheetVisible){ "Expected filter sheet will be false, but still true" }

        val selectedSortLabel = activeFilter.find { it.category == FilterCategory.SORT }?.label
        assert(selectedSortLabel == sortFilter[0].label){
            "Expected selected label price will be $selectedSortLabel but still null"
        }
    }

    @Test
    fun categorySortContent_whenResetButtonClicked_resetDisplayActiveFilters(){
        var isSortSheetVisible by mutableStateOf( true)
        var sortFilter by mutableStateOf(UserData.sortFilterUi)

        val selectedSort = UserData.sortFilterUi.first()

        val initialActiveFilter = UserData.defaultFilter.map { currentItem ->
            when (currentItem.category) {
                FilterCategory.SORT-> currentItem.copy(
                    key = selectedSort.key,
                    label = selectedSort.label
                )
                else -> currentItem
            }
        }
        var activeFilter by mutableStateOf(initialActiveFilter)

        composeTestRule.setContent{
            TasstyTheme {
                val uiState = CategoryUiState(
                    restaurants = Resource(data = RestaurantPreviewData.restaurantMenuUiModel),
                    activeFilters = activeFilter,
                    priceRanges = UserData.priceFilterUi,
                    modesOptions = UserData.modeFilterUi,
                    ratingsOptions = UserData.ratingFilterUi,
                    cuisineOptions = UserData.cuisineFilterUi,
                    sortList = sortFilter,
                    isSortSheetVisible = isSortSheetVisible
                )

                CategoryContent(
                    categoryName = "Ramen",
                    imageUrl = "image_url",
                    uiState = uiState,
                    onFilterClick = {},
                    onNavigateBack = {},
                    onSortClick = {},
                    onNavigateToDetail = {},
                    onQueryChange = {}
                )

                CustomBottomSheet(
                    visible = uiState.isSortSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    SortContent(
                        sortList = uiState.sortList,
                        onUpdateDraftFilter = { category, key-> },
                        onApplySort = {},
                        onResetSort = {
                            activeFilter = UserData.defaultFilter
                            isSortSheetVisible = false
                        }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("sort_rest_by", useUnmergedTree = true).assertExists()
            .assertTextEquals("Sort restos by")

        composeTestRule.onNodeWithTag("reset_button",useUnmergedTree = true).assertExists()
            .assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isSortSheetVisible){
            "Expected filter sheet will be false, but still true"
        }
    }
}