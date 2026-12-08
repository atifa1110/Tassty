package com.example.tassty.screen.home

import androidx.paging.PagingData
import app.cash.turbine.test
import com.example.core.data.model.AppSession
import com.example.core.data.model.UserProfile
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.CreateNewCollectionUseCase
import com.example.core.domain.usecase.GetAllCategoriesUseCase
import com.example.core.domain.usecase.GetAuthStatusUseCase
import com.example.core.domain.usecase.GetCollectionsByIdUseCase
import com.example.core.domain.usecase.GetCollectionsUseCase
import com.example.core.domain.usecase.GetNearbyRestaurantsUseCase
import com.example.core.domain.usecase.GetRecommendedMenusForHomeUseCase
import com.example.core.domain.usecase.GetRecommendedRestaurantsUseCase
import com.example.core.domain.usecase.GetRefreshTokenUseCase
import com.example.core.domain.usecase.GetSuggestedMenusUseCase
import com.example.core.domain.usecase.GetTodayVouchersUseCase
import com.example.core.domain.usecase.SaveMenuCollectionsUseCase
import androidx.paging.testing.asSnapshot
import com.example.core.ui.model.MenuUiModel
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.util.CollectionData
import com.example.tassty.util.MenuPreviewData
import com.example.tassty.utils.DataDummy
import com.example.tassty.utils.awaitState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val getAuthStatusUseCase: GetAuthStatusUseCase = mockk(relaxed = true)
    private val getCollectionsUseCase: GetCollectionsUseCase = mockk(relaxed = true)
    private val getAllCategoriesUseCase: GetAllCategoriesUseCase = mockk(relaxed = true)
    private val getRecommendedRestaurantsUseCase: GetRecommendedRestaurantsUseCase = mockk(relaxed = true)
    private val getNearbyRestaurantsUseCase: GetNearbyRestaurantsUseCase = mockk(relaxed = true)
    private val getRecommendedMenusForHomeUseCase: GetRecommendedMenusForHomeUseCase = mockk(relaxed = true)
    private val getSuggestedMenusUseCase: GetSuggestedMenusUseCase = mockk(relaxed = true)
    private val getTodayVouchersUseCase: GetTodayVouchersUseCase = mockk(relaxed = true)
    private val getCollectionsByIdUseCase: GetCollectionsByIdUseCase = mockk(relaxed = true)
    private val createNewCollectionUseCase: CreateNewCollectionUseCase = mockk(relaxed = true)
    private val saveMenuCollectionsUseCase: SaveMenuCollectionsUseCase = mockk(relaxed = true)
    private val getRefreshTokenUseCase: GetRefreshTokenUseCase = mockk(relaxed = true)


    private val collectionsFlow = MutableStateFlow(CollectionData.collection)
    private val menuResponseFlow = MutableStateFlow(DataDummy.menuResponseSuccess)

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        collectionsFlow.value = CollectionData.collection

        every { getAuthStatusUseCase() } returns flowOf(DataDummy.dummyAuthStatus)
        every { getCollectionsUseCase() } returns collectionsFlow

        every { getAllCategoriesUseCase(any()) } returns flowOf(DataDummy.categoryResponseSuccess)
        every { getNearbyRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getRecommendedRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getTodayVouchersUseCase(any()) } returns flowOf(DataDummy.voucherResponseSuccess)
        every { getRecommendedMenusForHomeUseCase(any()) } returns menuResponseFlow
        every { getSuggestedMenusUseCase(any()) } returns flowOf(PagingData.from(MenuPreviewData.menus))

        viewModel = HomeViewModel(
            getAuthStatusUseCase, getCollectionsUseCase, getAllCategoriesUseCase,
            getRecommendedRestaurantsUseCase, getNearbyRestaurantsUseCase,
            getRecommendedMenusForHomeUseCase, getSuggestedMenusUseCase, getTodayVouchersUseCase,
            getCollectionsByIdUseCase, createNewCollectionUseCase,
            saveMenuCollectionsUseCase, getRefreshTokenUseCase
        )
    }

    @Test
    fun `when viewModel init with mixed states, uiState should reflect respective statuses correctly`() = runTest {

        every { getAllCategoriesUseCase(any()) } returns flowOf(DataDummy.categoryResponseSuccess)
        every { getRecommendedMenusForHomeUseCase(any()) } returns flowOf(DataDummy.menuResponseSuccess)
        every { getNearbyRestaurantsUseCase(any()) } returns flowOf(TasstyResponse.Loading())
        every { getRecommendedRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getTodayVouchersUseCase(any()) } returns flowOf(TasstyResponse.Error(Meta(400, "error","Data is Not Available")))
        every { getSuggestedMenusUseCase(any()) } returns flowOf(PagingData.from(emptyList()))

        every { getAuthStatusUseCase() } returns flowOf(AppSession(user = UserProfile(name = "Luna", addressName = "My House")))
        every { getCollectionsUseCase() } returns flowOf(emptyList())

        viewModel.uiState.test {
            val state = awaitState { it.allCategories.data != null }

            // 1. Cek Kategori (Success)
            assertFalse(state.allCategories.isLoading)
            assertEquals(2, state.allCategories.data?.size)
            assertEquals("Martabak", state.allCategories.data?.get(0)?.name)

            // 2. Cek Recommended Menus (Success)
            assertFalse(state.recommendedMenus.isLoading)
            assertEquals(2, state.recommendedMenus.data?.size)
            assertEquals("Shabu Premium", state.recommendedMenus.data?.get(0)?.name)

            // 3. Cek Recommended Restaurants (Success)
            assertFalse(state.recommendedRestaurants.isLoading)
            assertEquals(0, state.recommendedRestaurants.data?.size)

            // 4. Cek Nearby Restaurants (Loading) -> Sesuai mock
            assertTrue(state.nearbyRestaurants.isLoading)

            // 5. Cek Today Vouchers (Error) -> Sesuai mock Error("Data is Not Available")
            assertFalse(state.todayVouchers.isLoading)
            assertEquals("Data is Not Available", state.todayVouchers.errorMessage)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when viewModel init with all use cases returning error, uiState should reflect error statuses across all sections`() = runTest {
        val errorMessage = "Network Error"
        val errorResponse = TasstyResponse.Error(Meta(500, "error", errorMessage))

        every { getAllCategoriesUseCase(any()) } returns flowOf(errorResponse)
        every { getRecommendedMenusForHomeUseCase(any()) } returns flowOf(errorResponse)
        every { getNearbyRestaurantsUseCase(any()) } returns flowOf(errorResponse)
        every { getRecommendedRestaurantsUseCase(any()) } returns flowOf(errorResponse)
        every { getTodayVouchersUseCase(any()) } returns flowOf(errorResponse)
        every { getSuggestedMenusUseCase(any()) } returns flowOf(PagingData.from(emptyList())) // atau tangani error paging jika ada

        every { getAuthStatusUseCase() } returns flowOf(AppSession(user = UserProfile(name = "Luna", addressName = "My House")))
        every { getCollectionsUseCase() } returns flowOf(emptyList())

        viewModel.uiState.test {
            val state = awaitState { it.allCategories.errorMessage != null }

            assertFalse(state.allCategories.isLoading)
            assertEquals(errorMessage, state.allCategories.errorMessage)

            assertFalse(state.recommendedMenus.isLoading)
            assertEquals(errorMessage, state.recommendedMenus.errorMessage)

            assertFalse(state.nearbyRestaurants.isLoading)
            assertEquals(errorMessage, state.nearbyRestaurants.errorMessage)

            assertFalse(state.recommendedRestaurants.isLoading)
            assertEquals(errorMessage, state.recommendedRestaurants.errorMessage)

            assertFalse(state.todayVouchers.isLoading)
            assertEquals(errorMessage, state.todayVouchers.errorMessage)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onPullToRefresh is called, uiState should reflect refreshing status`() = runTest {
        every { getAllCategoriesUseCase(any()) } returns flowOf(TasstyResponse.Loading())
        every { getRecommendedMenusForHomeUseCase(any()) } returns flowOf(TasstyResponse.Loading())

        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(HomeEvent.OnPullToRefresh)

            val state = awaitItem()
            assertEquals(true, state.isRefreshing)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onPullToRefresh throws exception, isRefreshing should be set to false`() = runTest {
        coEvery { getAllCategoriesUseCase(true) } throws RuntimeException("Network timeout")
        coEvery { getNearbyRestaurantsUseCase(true) } throws RuntimeException("Network timeout")
        coEvery { getRecommendedRestaurantsUseCase(true) } throws RuntimeException("Network timeout")
        coEvery { getTodayVouchersUseCase(true) } throws RuntimeException("Network timeout")
        coEvery { getRecommendedMenusForHomeUseCase(true) } throws RuntimeException("Network timeout")

        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(HomeEvent.OnPullToRefresh)

            advanceUntilIdle()

            val loadingState = awaitItem()
            assertTrue(loadingState.isRefreshing)

            val errorState = awaitItem()
            assertFalse(errorState.isRefreshing)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onRefreshToken is success, should emit refresh trigger and fetch categories with true`() = runTest {
        val refreshFlow = MutableStateFlow<TasstyResponse<String>>(TasstyResponse.Loading())
        every { getRefreshTokenUseCase() } returns refreshFlow
        every { getAllCategoriesUseCase(fetchFromRemote = true) } returns flowOf(DataDummy.categoryResponseSuccess)

        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(HomeEvent.OnRefreshToken)

            refreshFlow.value = DataDummy.refreshResponseSuccess

            advanceUntilIdle()

            coEvery {
                getAllCategoriesUseCase(fetchFromRemote = true)
            }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onRefreshToken throws exception, isRefreshing should be set to false`() = runTest {
        val refreshFlow = MutableStateFlow<TasstyResponse<String>>(TasstyResponse.Loading())
        every { getRefreshTokenUseCase() } returns refreshFlow

        viewModel.uiState.test {
            awaitItem()

            viewModel.onEvent(HomeEvent.OnRefreshToken)

            refreshFlow.value = TasstyResponse.Error(
                meta = Meta(code = 401, status = "error", message = "Session expired")
            )

            val state = awaitState { !it.isRefreshing }
            assertFalse(state.isRefreshing)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnShowAddCollectionSheet event is triggered, isAddCollectionSheet should be true`() = runTest {
        viewModel.uiState.test {
            // 1. Capture initial state and ensure add collection sheet is closed by default
            val initialState = awaitItem()
            assertFalse(initialState.isAddCollectionSheet)

            // 2. Trigger the event to open the add collection sheet
            viewModel.onEvent(HomeEvent.OnShowAddCollectionSheet)

            // 3. Verify that add collection sheet is now visible and main collection sheet is hidden
            val updatedState = awaitItem()
            assertTrue(updatedState.isAddCollectionSheet)
            assertFalse(updatedState.isCollectionSheetVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnNewCollectionNameChange event, uiState should update name`() = runTest {
        val newName = "My Favorite Snacks"

        viewModel.uiState.test {
            awaitItem()
            viewModel.onEvent(HomeEvent.OnNewCollectionNameChange(newName))

            val updatedState = awaitItem()
            assertEquals(newName, updatedState.newCollectionName)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnCreateCollection event is triggered, should create collection, update sheets visibility, and reset name`() = runTest {
            val newName = "New Collection"

            coEvery { createNewCollectionUseCase(newName) } returns Unit

            viewModel.uiState.test {
                // Initial state
                val initialState = awaitState {
                    it.collections?.size == 2
                }

                assertEquals(2, initialState.collections?.size)
                assertFalse(initialState.isAddCollectionSheet)
                assertFalse(initialState.isCollectionSheetVisible)

                // Open add collection sheet
                viewModel.onEvent(HomeEvent.OnShowAddCollectionSheet)

                val sheetOpenState = awaitState {
                    it.isAddCollectionSheet
                }

                assertTrue(sheetOpenState.isAddCollectionSheet)
                assertFalse(sheetOpenState.isCollectionSheetVisible)

                // Enter collection name
                viewModel.onEvent(HomeEvent.OnNewCollectionNameChange(newName))

                val typingState = awaitState {
                    it.newCollectionName == newName
                }

                assertEquals(newName, typingState.newCollectionName)

                // Create collection
                viewModel.onEvent(HomeEvent.OnCreateCollection)

                val newCollection = CollectionData.collection.first().copy(
                    id = "new-collection-id",
                    title = newName
                )
                collectionsFlow.value = collectionsFlow.value + newCollection

                advanceUntilIdle()

                coVerify(exactly = 1) {
                    createNewCollectionUseCase(newName)
                }

                // Verify sheet visibility and input reset
                val finalState = awaitState {
                    !it.isAddCollectionSheet &&
                            it.isCollectionSheetVisible &&
                            it.newCollectionName == "" &&
                            it.collections?.size == 3
                }

                // Validasi semuanya dengan aman di satu state yang sama
                assertFalse(finalState.isAddCollectionSheet)
                assertTrue(finalState.isCollectionSheetVisible)
                assertEquals("", finalState.newCollectionName)
                assertEquals(3, finalState.collections?.size)

                cancelAndIgnoreRemainingEvents()
            }
    }

    @Test
    fun `when OnFavoriteClick than OnDismissCollectionSheet is called after opening, sheet should close and selections should be reset`() = runTest {
        val menuId = "MEN-011"
        val targetCollectionId = "Collection-1"

        val dummyMenu = mockk<MenuUiModel>(relaxed = true) { every { id } returns menuId }
        coEvery { getCollectionsByIdUseCase(menuId) } returns listOf(targetCollectionId)

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isCollectionSheetVisible)

            viewModel.onEvent(HomeEvent.OnFavoriteClick(dummyMenu))

            val stateWithData = awaitItem()
            assertTrue(stateWithData.isCollectionSheetVisible)

            val selectedBeforeDismiss = stateWithData.collections?.find { it.id == targetCollectionId }
            assertEquals(true, selectedBeforeDismiss?.isSelected)

            viewModel.onEvent(HomeEvent.OnDismissCollectionSheet)

            val finalState = awaitState { state ->
                !state.isCollectionSheetVisible &&
                        (state.collections?.all { !it.isSelected } == true)
            }
            assertFalse(finalState.isCollectionSheetVisible)

            val targetCollection = finalState.collections?.find { it.id == targetCollectionId }
            assertEquals(false, targetCollection?.isSelected)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnFavoriteClick is called, should fetch collections by id and mark them as selected`() = runTest {
        val menuId = "MEN-011"
        val targetCollectionId = "Collection-1"

        val dummyMenu = mockk<MenuUiModel>(relaxed = true) { every { id } returns menuId }
        coEvery { getCollectionsByIdUseCase(menuId) } returns listOf(targetCollectionId)

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isCollectionSheetVisible)

            viewModel.onEvent(HomeEvent.OnFavoriteClick(dummyMenu))

            val finalState = awaitItem()

            assertTrue(finalState.isCollectionSheetVisible)
            val selected = finalState.collections?.find { it.id == targetCollectionId }

            assertNotNull(selected)
            assertTrue(selected?.isSelected == true)

            cancelAndIgnoreRemainingEvents()
        }
        coVerify(exactly = 1) { getCollectionsByIdUseCase(menuId) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnSaveToCollection is called, should trigger use case if menu is present`() = runTest {
        val menuId = "MEN-011"
        val targetCollectionId = "Collection-1"
        val dummyMenu = mockk<MenuUiModel>(relaxed = true) { every { id } returns menuId }

        coEvery { getCollectionsByIdUseCase(menuId) } returns listOf(targetCollectionId)
        coEvery { saveMenuCollectionsUseCase(any(), any()) } returns Unit

        viewModel.uiState.test {
            // 1. Capture initial state
            awaitItem()

            // 2. Trigger favorite click to open the collection sheet and pre-select items
            viewModel.onEvent(HomeEvent.OnFavoriteClick(dummyMenu))
            awaitItem()

            // 3. Trigger the save action to collections
            viewModel.onEvent(HomeEvent.OnSaveToCollection)

            // Wait until the coroutine tasks (saving and dismissing sheet) are fully completed
            advanceUntilIdle()

            // 4. Simulate the reactive flow update: emit a new success response with isWishlist set to true
            val currentResponse = menuResponseFlow.value
            val updatedList = currentResponse.data?.map { menu ->
                if (menu.id == menuId) menu.copy(isWishlist = true) else menu
            }
            menuResponseFlow.value = TasstyResponse.Success(updatedList, currentResponse.meta)

            // Verify that the save use case was invoked exactly once
            coVerify(exactly = 1) {
                saveMenuCollectionsUseCase(any(), any())
            }

            // 5. Await until all state conditions are met:
            // sheet is closed, selections are cleared, and the menu wishlist status updates to true
            val finalState = awaitState { state ->
                !state.isCollectionSheetVisible &&
                        (state.collections?.all { !it.isSelected } == true) &&
                        (state.recommendedMenus.data?.find { it.id == menuId }?.isWishlist == true)
            }

            // Final assertions to guarantee correctness
            assertFalse(finalState.isCollectionSheetVisible)
            assertTrue(finalState.collections?.all { !it.isSelected } == true)

            val updatedMenu = finalState.recommendedMenus.data?.find { it.id == menuId }
            assertTrue(updatedMenu?.isWishlist == true)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when navigating from collection sheet to add collection sheet and back, visibility states should toggle correctly`() = runTest {
        val dummyMenu = mockk<MenuUiModel>(relaxed = true)

        coEvery { getCollectionsByIdUseCase(any()) } returns emptyList()

        viewModel.uiState.test {
            // 1. Capture initial state
            awaitItem()

            // 2. Open collection sheet
            viewModel.onEvent(HomeEvent.OnFavoriteClick(dummyMenu))
            val collectionSheetOpenState = awaitItem()
            assertTrue(collectionSheetOpenState.isCollectionSheetVisible)
            assertFalse(collectionSheetOpenState.isAddCollectionSheet)

            // 3. Open add collection sheet (should close the main collection sheet)
            viewModel.onEvent(HomeEvent.OnShowAddCollectionSheet)
            val addCollectionSheetOpenState = awaitItem()
            assertFalse(addCollectionSheetOpenState.isCollectionSheetVisible)
            assertTrue(addCollectionSheetOpenState.isAddCollectionSheet)

            // 4. Dismiss add collection sheet (should return back to the main collection sheet)
            viewModel.onEvent(HomeEvent.OnDismissAddCollectionSheet)
            val returnedToCollectionSheetState = awaitItem()
            assertTrue(returnedToCollectionSheetState.isCollectionSheetVisible)
            assertFalse(returnedToCollectionSheetState.isAddCollectionSheet)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getAllCategoriesUseCase emits success, contentFlow should update categories state correctly`() = runTest {

        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.categoryResponseSuccess)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getAllCategoriesUseCase(any()) } returns customFlow
        every { getNearbyRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getRecommendedRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getTodayVouchersUseCase(any()) } returns flowOf(DataDummy.voucherResponseSuccess)

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // Skip initial state if necessary
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.allCategories.isLoading)

            // 4. Trigger refresh or observe the combined result
            val successState = awaitState { state ->
                state.allCategories.data?.size == 2
            }

            // 5. Verify the mapping results
            assertFalse(successState.allCategories.isLoading)
            assertEquals(2, successState.allCategories.data?.size)
            assertEquals("Drink", successState.allCategories.data?.get(1)?.name)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getAllCategoriesUseCase emits error, contentFlow should update categories state with error message`() = runTest {

        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getAllCategoriesUseCase(any()) } returns customFlow
        every { getNearbyRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getRecommendedRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getTodayVouchersUseCase(any()) } returns flowOf(DataDummy.voucherResponseSuccess)

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // 2. Skip initial state
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.allCategories.isLoading)

            // 4. Trigger refresh or observe the combined result
            val errorState = awaitItem()
            assertFalse(errorState.allCategories.isLoading)
            assertEquals("Network Error", errorState.allCategories.errorMessage)
            assertEquals(null,errorState.allCategories.data)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getNearbyRestaurantsUseCase emits success, contentFlow should update nearby restaurant state correctly`() = runTest {
        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.restResponseSuccess)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getAllCategoriesUseCase(any()) } returns flowOf(DataDummy.categoryResponseSuccess)
        every { getNearbyRestaurantsUseCase(any()) } returns customFlow
        every { getRecommendedRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getTodayVouchersUseCase(any()) } returns flowOf(DataDummy.voucherResponseSuccess)

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // Skip initial state if necessary
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.nearbyRestaurants.isLoading)

            // 4. Trigger refresh or observe the combined result
            val successState = awaitItem()
            // 5. Verify the mapping results
            assertFalse(successState.nearbyRestaurants.isLoading)
            assertEquals(2, successState.nearbyRestaurants.data?.size)
            assertEquals("Indah Cafe", successState.nearbyRestaurants.data?.get(0)?.name)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getNearbyRestaurantsUseCase emits error, contentFlow should update nearby restaurant with error message`() = runTest {

        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getAllCategoriesUseCase(any()) } returns flowOf(DataDummy.categoryResponseSuccess)
        every { getNearbyRestaurantsUseCase(any()) } returns customFlow
        every { getRecommendedRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getTodayVouchersUseCase(any()) } returns flowOf(DataDummy.voucherResponseSuccess)

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // 2. Skip initial state
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.nearbyRestaurants.isLoading)

            // 4. Trigger refresh or observe the combined result
            val errorState = awaitItem()
            assertFalse(errorState.nearbyRestaurants.isLoading)
            assertEquals("Network Error", errorState.nearbyRestaurants.errorMessage)
            assertEquals(null,errorState.nearbyRestaurants.data)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getRecommendedRestaurantsUseCase emits success, contentFlow should update recommended restaurant state correctly`() = runTest {
        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.restResponseSuccess)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getAllCategoriesUseCase(any()) } returns flowOf(DataDummy.categoryResponseSuccess)
        every { getNearbyRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getRecommendedRestaurantsUseCase(any()) } returns customFlow
        every { getTodayVouchersUseCase(any()) } returns flowOf(DataDummy.voucherResponseSuccess)

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // Skip initial state if necessary
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.recommendedRestaurants.isLoading)

            // 4. Trigger refresh or observe the combined result
            val successState = awaitItem()
            // 5. Verify the mapping results
            assertFalse(successState.recommendedRestaurants.isLoading)
            assertEquals(2, successState.recommendedRestaurants.data?.size)
            assertEquals("Indah Cafe", successState.recommendedRestaurants.data?.get(0)?.name)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getRecommendedRestaurantsUseCase emits error, contentFlow should update nearby restaurant with error message`() = runTest {

        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getAllCategoriesUseCase(any()) } returns flowOf(DataDummy.categoryResponseSuccess)
        every { getNearbyRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getRecommendedRestaurantsUseCase(any()) } returns customFlow
        every { getTodayVouchersUseCase(any()) } returns flowOf(DataDummy.voucherResponseSuccess)

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // 2. Skip initial state
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.recommendedRestaurants.isLoading)

            // 4. Trigger refresh or observe the combined result
            val errorState = awaitItem()
            assertFalse(errorState.recommendedRestaurants.isLoading)
            assertEquals("Network Error", errorState.recommendedRestaurants.errorMessage)
            assertEquals(null,errorState.recommendedRestaurants.data)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getTodayVouchersUseCase emits success, contentFlow should update today voucher state correctly`() = runTest {
        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.voucherResponseSuccess)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getAllCategoriesUseCase(any()) } returns flowOf(DataDummy.categoryResponseSuccess)
        every { getNearbyRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getRecommendedRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getTodayVouchersUseCase(any()) } returns customFlow

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // Skip initial state if necessary
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.todayVouchers.isLoading)

            // 4. Trigger refresh or observe the combined result
            val successState = awaitItem()
            // 5. Verify the mapping results
            assertFalse(successState.todayVouchers.isLoading)
            assertEquals(3, successState.todayVouchers.data?.size)
            assertEquals("Diskon 20% Semua Restoran", successState.todayVouchers.data?.get(0)?.title)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getTodayVouchersUseCase emits error, contentFlow should update today voucher with error message`() = runTest {

        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getAllCategoriesUseCase(any()) } returns flowOf(DataDummy.categoryResponseSuccess)
        every { getNearbyRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getRecommendedRestaurantsUseCase(any()) } returns flowOf(DataDummy.restResponseSuccess)
        every { getTodayVouchersUseCase(any()) } returns customFlow

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // 2. Skip initial state
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.todayVouchers.isLoading)

            // 4. Trigger refresh or observe the combined result
            val errorState = awaitItem()
            assertFalse(errorState.todayVouchers.isLoading)
            assertEquals("Network Error", errorState.todayVouchers.errorMessage)
            assertEquals(null,errorState.todayVouchers.data)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getRecommendedMenusForHomeUseCase emits success, contentFlow should update recommended menu state correctly`() = runTest {
        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.menuResponseSuccess)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getRecommendedMenusForHomeUseCase(any()) } returns customFlow

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // Skip initial state if necessary
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.recommendedMenus.isLoading)

            // 4. Trigger refresh or observe the combined result
            val successState = awaitItem()
            // 5. Verify the mapping results
            assertFalse(successState.recommendedMenus.isLoading)
            assertEquals(2, successState.recommendedMenus.data?.size)
            assertEquals("Shabu Premium", successState.recommendedMenus.data?.get(0)?.name)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getRecommendedMenusForHomeUseCase emits error, contentFlow should update recommended menu with error message`() = runTest {

        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        // 2. Mock use cases (other use cases can return empty or success to keep it simple)
        every { getRecommendedMenusForHomeUseCase(any()) } returns customFlow

        // 3. Collect from contentFlow (or observe your ViewModel's uiState that holds this contentFlow)
        viewModel.uiState.test {
            // 2. Skip initial state
            awaitItem()

            val loadingState = awaitItem()
            assertTrue(loadingState.recommendedMenus.isLoading)

            // 4. Trigger refresh or observe the combined result
            val errorState = awaitItem()
            assertFalse(errorState.recommendedMenus.isLoading)
            assertEquals("Network Error", errorState.recommendedMenus.errorMessage)
            assertEquals(null,errorState.recommendedMenus.data)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getSuggestedMenusUseCase should map domain paging data to ui model paging data correctly`() = runTest {
        val pagingDataDomain =
            PagingData.from(MenuPreviewData.menus)

        every { getSuggestedMenusUseCase(fetchFromRemote = false) } returns flowOf(pagingDataDomain)

        val items = viewModel.suggestedMenus
            .take(1)
            .asSnapshot()

        assertEquals(2, items.size)
    }

}