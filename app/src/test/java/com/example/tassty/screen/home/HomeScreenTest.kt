package com.example.tassty.screen.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.CategoryUiModel
import com.example.core.ui.model.MenuUiModel
import com.example.core.ui.model.RestaurantUiModel
import com.example.core.ui.model.VoucherUiModel
import com.example.tassty.component.CollectionAddContent
import com.example.tassty.component.CollectionContent
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.CollectionData
import com.example.tassty.util.MenuPreviewData
import com.example.tassty.util.RestaurantPreviewData
import com.example.tassty.util.VoucherData
import com.example.tassty.utils.AppendErrorPagingSource
import com.example.tassty.utils.AppendLoadingPagingSource
import com.example.tassty.utils.ErrorPagingSource
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Test
import org.robolectric.annotation.Config
import org.junit.Assert.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34])
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun homeContent_displaysGreetingAndUserName_correctly() {
        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(data = RestaurantPreviewData.categoriesUiModel),
            recommendedRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            todayVouchers = Resource(data = VoucherData.voucherUiModel),
            recommendedMenus = Resource(data = MenuPreviewData.menuUiList)
        )

        composeTestRule.setContent {
            val suggestedMenus =
                flowOf(PagingData.from(MenuPreviewData.menuUiList)).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Atifa", substring = true).assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Good Morning")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Depok")
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_whenPulledDown_triggersRefreshAndLoadingState() {
        var categoriesState by mutableStateOf(Resource(data = RestaurantPreviewData.categoriesUiModel))
        var recommendedRestaurantsState by mutableStateOf(Resource(data = RestaurantPreviewData.restaurantUiList))
        var nearbyRestaurants by mutableStateOf(Resource(data = RestaurantPreviewData.restaurantUiList))
        var todayVouchers by mutableStateOf(Resource(data = VoucherData.voucherUiModel))
        var recommendedMenus by mutableStateOf(Resource(data = MenuPreviewData.menuUiList))
        var isRefreshTriggered by mutableStateOf(false)

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            isRefreshing = isRefreshTriggered ,
            allCategories = categoriesState,
            recommendedRestaurants = recommendedRestaurantsState,
            nearbyRestaurants = nearbyRestaurants,
            todayVouchers = todayVouchers,
            recommendedMenus = recommendedMenus
        )

        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.from(MenuPreviewData.menuUiList))
                .collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {
                        isRefreshTriggered = true
                        categoriesState = Resource(isLoading = true)
                        recommendedRestaurantsState = Resource(isLoading = true)
                        nearbyRestaurants =  Resource(isLoading = true)
                        todayVouchers = Resource(isLoading = true)
                        recommendedMenus= Resource(isLoading = true)
                    },
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("pull_refresh_container", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
            .performTouchInput { swipeDown() }

        composeTestRule.waitForIdle()

        assert(isRefreshTriggered) {
            "Expected onPullToRefresh to be triggered, but was false"
        }

        assert(categoriesState.isLoading) {
            "Expected categories resource isLoading to be true, but was false"
        }
        assert(recommendedRestaurantsState.isLoading) {
            "Expected recommended restaurants resource isLoading to be true, but was false"
        }
        assert(nearbyRestaurants.isLoading) {
            "Expected nearby restaurants resource isLoading to be true, but was false"
        }
        assert(todayVouchers.isLoading) {
            "Expected today vouchers resource isLoading to be true, but was false"
        }
        assert(recommendedMenus.isLoading) {
            "Expected recommended menus resource isLoading to be true, but was false"
        }
    }

    @Test
    fun homeScreen_whenTokenRefresh_triggersRefreshAndLoadingState() {
        var categoriesState by mutableStateOf(Resource<ImmutableList<CategoryUiModel>>(errorMessage = "Network Error"))
        var recommendedRestaurantsState by mutableStateOf(Resource<ImmutableList<RestaurantUiModel>>(errorMessage = "Network Error"))
        var nearbyRestaurants by mutableStateOf(Resource<ImmutableList<RestaurantUiModel>>(errorMessage = "Network Error"))
        var todayVouchers by mutableStateOf(Resource<ImmutableList<VoucherUiModel>>(errorMessage = "Network Error"))
        var recommendedMenus by mutableStateOf(Resource<ImmutableList<MenuUiModel>>(errorMessage = "Network Error"))
        var isRefreshTriggered by mutableStateOf(false)

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            isRefreshing = isRefreshTriggered ,
            allCategories = categoriesState,
            recommendedRestaurants = recommendedRestaurantsState,
            nearbyRestaurants = nearbyRestaurants,
            todayVouchers = todayVouchers,
            recommendedMenus = recommendedMenus
        )

        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.from(MenuPreviewData.menuUiList))
                .collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {
                        isRefreshTriggered = true
                        categoriesState = Resource(isLoading = true)
                        recommendedRestaurantsState = Resource(isLoading = true)
                        nearbyRestaurants =  Resource(isLoading = true)
                        todayVouchers = Resource(isLoading = true)
                        recommendedMenus= Resource(isLoading = true)
                    },
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("error_content").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sorry!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Failed to connect. Please check \nyour internet connection.")
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("refresh_button")
            .assertExists().assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isRefreshTriggered) {
            "Expected onPullToRefresh to be triggered, but was false"
        }

        assert(categoriesState.isLoading) {
            "Expected categories resource isLoading to be true, but was false"
        }
        assert(recommendedRestaurantsState.isLoading) {
            "Expected recommended restaurants resource isLoading to be true, but was false"
        }
        assert(nearbyRestaurants.isLoading) {
            "Expected nearby restaurants resource isLoading to be true, but was false"
        }
        assert(todayVouchers.isLoading) {
            "Expected today vouchers resource isLoading to be true, but was false"
        }
        assert(recommendedMenus.isLoading) {
            "Expected recommended menus resource isLoading to be true, but was false"
        }
    }

    @Test
    fun homeContent_whenSearchBarClicked_navigatesToSearch() {
        var isSearchNavigated = false

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(data = RestaurantPreviewData.categoriesUiModel),
            recommendedRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            todayVouchers = Resource(data = VoucherData.voucherUiModel),
            recommendedMenus = Resource(data = MenuPreviewData.menuUiList)
        )

        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {
                        isSearchNavigated = true
                    },
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("header_section")
            .assertExists().assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Search delicacies..")
            .performClick()

        assert(isSearchNavigated) { "Clicking SearchBar should trigger navigation to search screen" }
    }

    @Test
    fun homeContent_whenCategoriesSuccess_displaysCategoryItems() {
        val categories = RestaurantPreviewData.categoriesUiModel
        assertTrue("Category data must not be empty", categories.isNotEmpty())

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = categories,
                isLoading = false,
                errorMessage = null
            ),
            recommendedRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            nearbyRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            todayVouchers = Resource(
                data = VoucherData.voucherUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedMenus = Resource(
                data = MenuPreviewData.menuUiList,
                isLoading = false,
                errorMessage = null
            )
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to category Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("category_list_section"))

        // Verify that the category section exists.
        composeTestRule
            .onNodeWithTag("category_list_section")
            .assertExists()

        // Verify that all category cards are displayed in the semantics tree.
        composeTestRule
            .onAllNodesWithTag(
                "category_card",
                useUnmergedTree = true
            )
            .assertCountEquals(categories.size)
    }

    @Test
    fun homeContent_whenCategoriesLoading_displaysLoadingItems() {
        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = null,
                isLoading = true,
                errorMessage = null
            )
        )

        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to category Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("category_loading_section"))


        // Verify that the loading section is displayed.
        composeTestRule
            .onNodeWithTag("category_loading_section")
            .assertExists()
            .assertIsDisplayed()

        // Verify that eight loading placeholders are displayed.
        composeTestRule
            .onNodeWithTag("category_loading_section")
            .onChildren()
            .assertCountEquals(5)
    }

    @Test
    fun homeContent_whenCategoriesErrorOccurs_displaysErrorScreen() {
        val uiState = HomeUiState(
            allCategories = Resource(errorMessage = "Network Error")
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Sorry!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Failed to connect. Please check \nyour internet connection.")
            .assertIsDisplayed()
    }

    @Test
    fun homeContent_whenCategoriesClicked_navigatesToCategory(){
        val categories = RestaurantPreviewData.categoriesUiModel
        val firstCategory = categories.first()

        var capturedCategoryId = ""
        var capturedCategoryName = ""
        var capturedCategoryImageUrl = ""

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(data = categories),
            recommendedRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            todayVouchers = Resource(data = VoucherData.voucherUiModel),
            recommendedMenus = Resource(data = MenuPreviewData.menuUiList)
        )

        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { id, name, imageUrl ->
                        capturedCategoryId = id
                        capturedCategoryName = name
                        capturedCategoryImageUrl = imageUrl
                    },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to category Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("category_list_section"))

        // Verify that the category section exists.
        composeTestRule
            .onNodeWithTag("category_list_section")
            .assertExists()

        composeTestRule
            .onAllNodesWithTag("category_card", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .performClick()

        assert(capturedCategoryId == firstCategory.id) { "Category ID should match" }
        assert(capturedCategoryName == firstCategory.name) { "Category Name should match" }
        assert(capturedCategoryImageUrl == firstCategory.imageUrl) { "Category ImageUrl should match" }
    }

    @Test
    fun homeContent_whenRecommendedMenuSuccess_displaysMenuItems() {
        val menus = MenuPreviewData.menuUiList
        assertTrue("Menu data must not be empty", menus.isNotEmpty())

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = RestaurantPreviewData.categoriesUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            nearbyRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            todayVouchers = Resource(
                data = VoucherData.voucherUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedMenus = Resource(
                data = menus,
                isLoading = false,
                errorMessage = null
            )
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("recommended_menu_list_section"))

        // Verify that the recommended menu section exists.
        composeTestRule
            .onNodeWithTag("recommended_menu_list_section")
            .assertExists()

        // Verify that food cards are displayed in the semantics tree.
        composeTestRule
            .onAllNodesWithTag(
                "food_grid_card",
                useUnmergedTree = true
            )
            .assertCountEquals(menus.size)
    }

    @Test
    fun homeContent_whenRecommendedMenuLoading_displaysLoadingItems() {
        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            recommendedMenus = Resource(
                data = null,
                isLoading = true,
                errorMessage = null
            )
        )

        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("recommended_menu_loading_section"))

        // Verify that the loading section is displayed.
        composeTestRule
            .onNodeWithTag("recommended_menu_loading_section")
            .assertExists()
            .assertIsDisplayed()

        // Verify that three loading placeholders are displayed.
        composeTestRule
            .onNodeWithTag("recommended_menu_loading_section")
            .onChildren()
            .assertCountEquals(3)
    }

    @Test
    fun homeContent_whenRecommendedMenuErrorOccurs_displaysErrorScreen() {
        val uiState = HomeUiState(
            recommendedMenus = Resource(
                errorMessage = "Network Error",
                isLoading = false,
                data = null
            )
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("recommended_menu_error_section"))

        // Verify that the error section is displayed.
        composeTestRule
            .onNodeWithTag("recommended_menu_error_section")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Recommended for you", substring = true, ignoreCase = true)
            .assertIsDisplayed()

        composeTestRule
            .onAllNodesWithTag("refresh_button_text", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeContent_whenRecommendedMenuSeeAllClicked_navigatesToRecommendedMenu(){
        var isSeeAllNavigated = false

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(data = RestaurantPreviewData.categoriesUiModel),
            recommendedRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            todayVouchers = Resource(data = VoucherData.voucherUiModel),
            recommendedMenus = Resource(data = MenuPreviewData.menuUiList)
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {
                        isSeeAllNavigated = true
                    }
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("recommended_menu_list_section"))

        // Verify that the "See All" text exists inside the recommended menu section and click it.
        composeTestRule.onNode(
                hasText("See All", ignoreCase = true) and
                        hasAnyAncestor(hasTestTag("recommended_menu_list_section")),
                useUnmergedTree = true
            )
            .assertExists()
            .performClick()

        assert(isSeeAllNavigated) { "Clicking 'See All' should trigger navigation to recommended menu screen" }
    }

    @Test
    fun homeContent_whenMenuCartClicked_navigatesToDetailMenu(){
        val menus = MenuPreviewData.menuUiList
        val firstMenu = menus.first()

        var capturedMenuId = ""

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(data = RestaurantPreviewData.categoriesUiModel),
            recommendedRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            todayVouchers = Resource(data = VoucherData.voucherUiModel),
            recommendedMenus = Resource(data = menus),
            collections = CollectionData.collectionUiModel,
            isCollectionSheetVisible = false
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = { id ->
                        capturedMenuId = id
                    },
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("add_cart_button_${firstMenu.id}"))

        composeTestRule.onNodeWithTag("add_cart_button_${firstMenu.id}").assertExists()
            .assertIsDisplayed().performClick()

        composeTestRule.waitForIdle()

        assert(capturedMenuId == firstMenu.id) { "Menu ID passed to detail navigation should match" }

    }

    @Test
    fun homeContent_whenMenuFavoriteClicked_triggersFavoriteActionWithCorrectMenuId() {
        val menus = MenuPreviewData.menuUiList
        val firstMenu = menus.first()

        var capturedMenuId = ""
        val isSheetVisible = mutableStateOf(false)

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            val uiState = HomeUiState(
                greeting = "Good Morning",
                userName = "Atifa",
                addressName = "Depok",
                allCategories = Resource(data = RestaurantPreviewData.categoriesUiModel),
                recommendedRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
                nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
                todayVouchers = Resource(data = VoucherData.voucherUiModel),
                recommendedMenus = Resource(data = menus),
                isCollectionSheetVisible = isSheetVisible.value,
                collections = CollectionData.collectionUiModel
            )

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = { menu ->
                        isSheetVisible.value = true
                        capturedMenuId = menu.id
                    },
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )

                CustomBottomSheet(
                    visible = isSheetVisible.value,
                    onDismiss = { isSheetVisible.value = false }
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

        // Scroll to recommended menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("favorite_button_${firstMenu.id}"))

        composeTestRule.onNodeWithTag("favorite_button_${firstMenu.id}").assertExists()
            .assertIsDisplayed().performClick()

        composeTestRule.waitForIdle()

        assert(isSheetVisible.value) { "Clicking favorite button should trigger favorite action and show sheet" }
        assert(capturedMenuId == firstMenu.id) { "Menu ID passed should match" }

        composeTestRule
            .onNodeWithTag("collection_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun collectionContent_whenListIsEmpty_displaysEmptyState() {
        val uiState = HomeUiState(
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
        val uiState = HomeUiState(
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
    fun collectionContent_whenDismissClicked_dismissesSheetAndShowsHomeScreen() {
        var isCollectionSheetVisible by mutableStateOf(true)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = HomeUiState(
                    isCollectionSheetVisible = isCollectionSheetVisible
                )

                CustomBottomSheet(
                    visible = uiState.isCollectionSheetVisible,
                    onDismiss = {
                        isCollectionSheetVisible = false
                    }
                ) {
                    CollectionContent(
                        items = CollectionData.collectionUiModel,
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

        val uiState = HomeUiState(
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
                val uiState = HomeUiState(
                    isCollectionSheetVisible = isCollectionSheetVisible,
                    collections = CollectionData.collectionUiModel,
                    recommendedMenus = Resource(data = menus)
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
                val uiState = HomeUiState(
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
                val uiState = HomeUiState(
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
                val uiState = HomeUiState(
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
                val uiState = HomeUiState(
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
    fun homeContent_whenNearbyRestaurantSuccess_displaysRestaurantItems() {
        val restaurants = RestaurantPreviewData.restaurantUiList
        assertTrue("Restaurant data must not be empty", restaurants.isNotEmpty())

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = RestaurantPreviewData.categoriesUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            nearbyRestaurants = Resource(
                data = restaurants,
                isLoading = false,
                errorMessage = null
            ),
            todayVouchers = Resource(
                data = VoucherData.voucherUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedMenus = Resource(
                data = MenuPreviewData.menuUiList,
                isLoading = false,
                errorMessage = null
            )
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to restaurant Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("nearby_restaurant_map_section"))

        // Verify that the nearby restaurant section exists.
        composeTestRule
            .onNodeWithTag("nearby_restaurant_map_section")
            .assertExists()

    }

    @Test
    fun homeContent_whenNearbyRestaurantLoading_displaysLoadingItems() {
        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            nearbyRestaurants = Resource(
                data = null,
                isLoading = true,
                errorMessage = null
            )
        )

        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to nearby restaurant Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("nearby_restaurant_loading_section"))

        // Verify that the loading section is displayed.
        composeTestRule
            .onNodeWithTag("nearby_restaurant_loading_section")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeContent_whenNearbyRestaurantErrorOccurs_displaysErrorScreen() {
        val uiState = HomeUiState(
            nearbyRestaurants = Resource(
                errorMessage = "Network Error",
                isLoading = false,
                data = null
            )
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("nearby_restaurant_error_section"))

        // Verify that the error section is displayed.
        composeTestRule
            .onNodeWithTag("nearby_restaurant_error_section")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Restos Nearby you", substring = true, ignoreCase = true)
            .assertIsDisplayed()

        composeTestRule
            .onAllNodesWithTag("refresh_button_text", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeContent_whenNearbyRestaurantSeeAllClicked_navigatesToNearbyRestaurant(){
        var isSeeAllNavigated = false

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(data = RestaurantPreviewData.categoriesUiModel),
            recommendedRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            todayVouchers = Resource(data = VoucherData.voucherUiModel),
            recommendedMenus = Resource(data = MenuPreviewData.menuUiList)
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {
                        isSeeAllNavigated = true
                    },
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to nearby restaurant Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("nearby_restaurant_map_section"))

        // Verify that the "See All" text exists inside the nearby restaurant section and click it.
        composeTestRule.onNode(
            hasText("See All", ignoreCase = true) and
                    hasAnyAncestor(hasTestTag("nearby_restaurant_map_section")),
            useUnmergedTree = true
        )
            .assertExists()
            .performClick()

        assert(isSeeAllNavigated) { "Clicking 'See All' should trigger navigation to recommended menu screen" }
    }

    @Test
    fun homeContent_whenRecommendedRestaurantSuccess_displaysRestaurantItems() {
        val restaurants = RestaurantPreviewData.restaurantUiList
        assertTrue("Restaurant data must not be empty", restaurants.isNotEmpty())

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = RestaurantPreviewData.categoriesUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedRestaurants = Resource(
                data = restaurants,
                isLoading = false,
                errorMessage = null
            ),
            nearbyRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            todayVouchers = Resource(
                data = VoucherData.voucherUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedMenus = Resource(
                data = MenuPreviewData.menuUiList,
                isLoading = false,
                errorMessage = null
            )
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended restaurant Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("recommended_restaurant_list_section"))

        // Verify that the recommended restaurant section exists.
        composeTestRule
            .onNodeWithTag("recommended_restaurant_list_section")
            .assertExists()

        composeTestRule
            .onAllNodesWithTag(
                "restaurant_grid_card",
                useUnmergedTree = true
            )
            .assertCountEquals(restaurants.size)

    }

    @Test
    fun homeContent_whenRecommendedRestaurantLoading_displaysLoadingItems() {
        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            recommendedRestaurants = Resource(
                data = null,
                isLoading = true,
                errorMessage = null
            )
        )

        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended restaurant Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("recommended_restaurant_loading_section"))

        // Verify that the loading section is displayed.
        composeTestRule
            .onNodeWithTag("recommended_restaurant_loading_section")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("recommended_restaurant_loading_section")
            .onChildren()
            .assertCountEquals(3)
    }

    @Test
    fun homeContent_whenRecommendedRestaurantErrorOccurs_displaysErrorScreen() {
        val uiState = HomeUiState(
            recommendedMenus = Resource(
                errorMessage = "Network Error",
                isLoading = false,
                data = null
            )
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended restaurant Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("recommended_restaurant_error_section"))

        // Verify that the error section is displayed.
        composeTestRule
            .onNodeWithTag("recommended_restaurant_error_section")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText(
            "Recommended Restaurant",
            substring = true,
            ignoreCase = true
        )
            .assertIsDisplayed()

        composeTestRule
            .onAllNodesWithTag("refresh_button_text", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeContent_whenRecommendedRestaurantSeeAllClicked_navigatesToRecommendedRestaurant(){
        var isSeeAllNavigated = false

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(data = RestaurantPreviewData.categoriesUiModel),
            recommendedRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            todayVouchers = Resource(data = VoucherData.voucherUiModel),
            recommendedMenus = Resource(data = MenuPreviewData.menuUiList)
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {
                        isSeeAllNavigated = true
                    },
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("recommended_restaurant_list_section"))

        // Verify that the "See All" text exists inside the recommended menu section and click it.
        composeTestRule.onNode(
            hasText("See All", ignoreCase = true) and
                    hasAnyAncestor(hasTestTag("recommended_restaurant_list_section")),
            useUnmergedTree = true
        )
            .assertExists()
            .performClick()

        assert(isSeeAllNavigated) { "Clicking 'See All' should trigger navigation to recommended menu screen" }
    }

    @Test
    fun homeContent_whenRecommendedRestaurantClicked_navigatesToDetail(){
        val restaurants = RestaurantPreviewData.restaurantUiList
        val firstRestaurants = restaurants.first()

        var capturedRestaurantId = ""

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(data = RestaurantPreviewData.categoriesUiModel),
            recommendedRestaurants = Resource(data = restaurants),
            nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            todayVouchers = Resource(data = VoucherData.voucherUiModel),
            recommendedMenus = Resource(data = MenuPreviewData.menuUiList)
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = { id ->
                        capturedRestaurantId = id
                    },
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended restaurant Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("recommended_restaurant_list_section"))

        composeTestRule.onAllNodesWithTag("restaurant_grid_card",useUnmergedTree = true)
            .onFirst().assertExists().performClick()

        assert(capturedRestaurantId == firstRestaurants.id) { "Restaurant ID passed to detail navigation should match" }
    }

    @Test
    fun homeContent_whenTodayVoucherSuccess_displaysVoucherItems() {
        val vouchers = VoucherData.voucherUiModel
        assertTrue("Voucher data must not be empty", vouchers.isNotEmpty())

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = RestaurantPreviewData.categoriesUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            nearbyRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            todayVouchers = Resource(
                data = vouchers,
                isLoading = false,
                errorMessage = null
            ),
            recommendedMenus = Resource(
                data = MenuPreviewData.menuUiList,
                isLoading = false,
                errorMessage = null
            )
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to voucher Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("voucher_list_section"))

        // Verify that the voucher list section exists.
        composeTestRule
            .onNodeWithTag("voucher_list_section")
            .assertExists()

        composeTestRule
            .onAllNodesWithTag("voucher_large_card", useUnmergedTree = true)
            .let { nodes ->
                assert(nodes.fetchSemanticsNodes().isNotEmpty())
            }
    }

    @Test
    fun homeContent_whenTodayVoucherLoading_displaysLoadingItems() {
        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            todayVouchers = Resource(
                data = null,
                isLoading = true,
                errorMessage = null
            )
        )

        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to voucher Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("voucher_loading_section"))

        // Verify that the loading section is displayed.
        composeTestRule
            .onNodeWithTag("voucher_loading_section")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("voucher_loading_section")
            .onChildren()
            .assertCountEquals(3)

    }

    @Test
    fun homeContent_whenTodayVoucherErrorOccurs_displaysErrorScreen() {
        val uiState = HomeUiState(
            todayVouchers = Resource(errorMessage = "Network Error", isLoading = false, data = null)
        )

        // 2. Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to recommended restaurant Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("voucher_error_section"))

        // Verify that the error section is displayed.
        composeTestRule
            .onNodeWithTag("voucher_error_section")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Today\'s deals", substring = true, ignoreCase = true)
            .assertIsDisplayed()

        composeTestRule
            .onAllNodesWithTag("refresh_button_text", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeContent_whenTodayVoucherSeeAllClicked_navigatesToVoucher(){
        var isSeeAllNavigated = false

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(data = RestaurantPreviewData.categoriesUiModel),
            recommendedRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            nearbyRestaurants = Resource(data = RestaurantPreviewData.restaurantUiList),
            todayVouchers = Resource(data = VoucherData.voucherUiModel),
            recommendedMenus = Resource(data = MenuPreviewData.menuUiList)
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = flowOf(PagingData.empty<MenuUiModel>()).collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {
                        isSeeAllNavigated = true
                    },
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to Voucher Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("voucher_list_section"))

        // Verify that the "See All" text exists inside the voucher section and click it.
        composeTestRule.onNode(
            hasText("See All", ignoreCase = true) and
                    hasAnyAncestor(hasTestTag("voucher_list_section")),
            useUnmergedTree = true
        )
            .assertExists()
            .performClick()

        assert(isSeeAllNavigated) { "Clicking 'See All' should trigger navigation to voucher screen" }
    }

    @Test
    fun homeContent_whenSuggestedMenuPagingSuccess_displaysMenuItems() {
        val menus = MenuPreviewData.menuUiList
        val pagingData = PagingData.from(menus)
        val fakePagingFlow = flowOf(pagingData)

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = RestaurantPreviewData.categoriesUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            nearbyRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            todayVouchers = Resource(
                data = VoucherData.voucherUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedMenus = Resource(
                data = MenuPreviewData.menuUiList,
                isLoading = false,
                errorMessage = null
            )
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = fakePagingFlow.collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to suggested paging menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("suggested_menu_list_section"))

        composeTestRule.onNodeWithTag("suggested_menu_list_section")
            .assertExists()

        composeTestRule
            .onAllNodesWithTag(
                "food_large_grid_card",
                useUnmergedTree = true
            )
            .assertCountEquals(menus.size)
    }

    @Test
    fun homeContent_whenSuggestedMenuPagingError_displaysErrorState() {
        val pager = Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = { ErrorPagingSource<MenuUiModel>() }
        )

        val fakePagingFlow = pager.flow

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = RestaurantPreviewData.categoriesUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            nearbyRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            todayVouchers = Resource(
                data = VoucherData.voucherUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedMenus = Resource(
                data = MenuPreviewData.menuUiList,
                isLoading = false,
                errorMessage = null
            )
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = fakePagingFlow.collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to suggested paging menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("suggested_menu_error_section"))

        composeTestRule
            .onNodeWithTag("suggested_menu_error_section").assertExists().assertIsDisplayed()

        composeTestRule.onNodeWithText("Suggested menus", substring = true, ignoreCase = true)
            .assertIsDisplayed()

        composeTestRule
            .onAllNodesWithTag("refresh_button_text", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeContent_whenSuggestedMenuPagingAppendLoading_displaysLoadingItems() {
        val pager = Pager(
            config = PagingConfig(pageSize = 2, prefetchDistance = 1),
            pagingSourceFactory = { AppendLoadingPagingSource() }
        )

        val fakePagingFlow = pager.flow
        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = RestaurantPreviewData.categoriesUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            nearbyRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            todayVouchers = Resource(
                data = VoucherData.voucherUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedMenus = Resource(
                data = null,
                isLoading = false,
                errorMessage = null
            )
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = fakePagingFlow.collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasText("Shabu Premium"))

        composeTestRule
            .onNodeWithText("Shabu Premium")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("loading_suggested_row_section"))

        composeTestRule.waitForIdle()

        composeTestRule
            .onNode(hasTestTag("loading_suggested_row_section"), useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun homeContent_whenSuggestedMenuPagingAppendError_displaysErrorState() {
        val pager = Pager(
            config = PagingConfig(pageSize = 2, prefetchDistance = 1),
            pagingSourceFactory = { AppendErrorPagingSource() }
        )

        val fakePagingFlow = pager.flow

        val uiState = HomeUiState(
            greeting = "Good Morning",
            userName = "Atifa",
            addressName = "Depok",
            allCategories = Resource(
                data = RestaurantPreviewData.categoriesUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            nearbyRestaurants = Resource(
                data = RestaurantPreviewData.restaurantUiList,
                isLoading = false,
                errorMessage = null
            ),
            todayVouchers = Resource(
                data = VoucherData.voucherUiModel,
                isLoading = false,
                errorMessage = null
            ),
            recommendedMenus = Resource(
                data = MenuPreviewData.menuUiList,
                isLoading = false,
                errorMessage = null
            )
        )

        // Set content
        composeTestRule.setContent {
            val suggestedMenus = fakePagingFlow.collectAsLazyPagingItems()
            val snackHostState = SnackbarHostState()

            TasstyTheme {
                HomeContent(
                    snackHostState = snackHostState,
                    uiState = uiState,
                    suggestedMenus = suggestedMenus,
                    onTokenRefresh = {},
                    onPullToRefresh = {},
                    onNavigateToDetail = {},
                    onNavigateToCategory = { _, _, _ -> },
                    onNavigateToSearch = {},
                    onNavigateToVoucher = {},
                    onNavigateToDetailVoucher = {},
                    onNavigateToNearbyRestaurant = {},
                    onNavigateToRecommended = {},
                    onFavoriteClick = {},
                    onCartClick = {},
                    onNavigateToRecommendedMenu = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify that the Home LazyColumn exists.
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .assertExists()

        // Scroll to suggested paging menu Section
        composeTestRule
            .onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("suggested_menu_append_error_section"))

        composeTestRule
            .onNodeWithTag("suggested_menu_append_error_section").assertExists().assertIsDisplayed()

        composeTestRule.onNodeWithText("Failed to load menu", substring = true, ignoreCase = true)
            .assertIsDisplayed()

        composeTestRule
            .onAllNodesWithTag("refresh_button_text", useUnmergedTree = true)
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }
}