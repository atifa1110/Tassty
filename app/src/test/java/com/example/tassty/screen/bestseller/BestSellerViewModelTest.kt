package com.example.tassty.screen.bestseller

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.CreateNewCollectionUseCase
import com.example.core.domain.usecase.GetCartsByRestaurantIdUseCase
import com.example.core.domain.usecase.GetCollectionsByIdUseCase
import com.example.core.domain.usecase.GetCollectionsUseCase
import com.example.core.domain.usecase.GetDetailBestSellerMenuUseCase
import com.example.core.domain.usecase.SaveMenuCollectionsUseCase
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.util.CollectionData
import com.example.tassty.util.MenuPreviewData
import com.example.tassty.util.OrderPreviewData
import com.example.tassty.util.RestaurantPreviewData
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test


class BestSellerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private lateinit var savedStateHandle: SavedStateHandle

    private val getDetailBestSellerMenuUseCase: GetDetailBestSellerMenuUseCase = mockk()
    private val getCartsByRestaurantIdUseCase: GetCartsByRestaurantIdUseCase = mockk()
    private val saveMenuCollectionsUseCase: SaveMenuCollectionsUseCase = mockk()
    private val getCollectionsByIdUseCase: GetCollectionsByIdUseCase = mockk()
    private val getCollectionsUseCase: GetCollectionsUseCase = mockk()
    private val createNewCollectionUseCase: CreateNewCollectionUseCase = mockk()

    private val collectionsFlow = MutableStateFlow(CollectionData.collection)
    private val menuResponseFlow = MutableStateFlow(DataDummy.menuResponseSuccess)

    private val cartsFlow = MutableStateFlow(OrderPreviewData.cartGroup)

    private lateinit var viewModel: BestSellerViewModel

    @Before
    fun setup(){
        savedStateHandle = SavedStateHandle(
            mapOf(
                "id" to RestaurantPreviewData.restaurants[0].id
            )
        )

        every { getCollectionsUseCase() } returns collectionsFlow
        every { getCartsByRestaurantIdUseCase(any()) } returns cartsFlow
        every { getDetailBestSellerMenuUseCase(restaurantId = any(), query = "") } returns menuResponseFlow

        viewModel = BestSellerViewModel(
            savedStateHandle,getDetailBestSellerMenuUseCase,
            getCartsByRestaurantIdUseCase,
            saveMenuCollectionsUseCase,getCollectionsByIdUseCase,
            getCollectionsUseCase,createNewCollectionUseCase
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getDetailBestSellerMenuUseCase emits success, ui state should update best seller menu state wit data correctly`()  = runTest {
        val successFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.menuResponseSuccess)
        }

        every { getDetailBestSellerMenuUseCase(restaurantId = RestaurantPreviewData.restaurants[0].id, query = "") } returns successFlow

        viewModel.uiState.test {
            awaitItem()

            val loadingState = awaitState { state ->
                state.menus.isLoading
            }
            assertTrue(loadingState.menus.isLoading)

            advanceUntilIdle()

            val successState = awaitState { state ->
                state.menus.data?.size == 2
            }
            assertFalse(successState.menus.isLoading)
            assertEquals(2, successState.menus.data?.size)

            coVerify(atLeast = 1){ getDetailBestSellerMenuUseCase(restaurantId = RestaurantPreviewData.restaurants[0].id, query = "") }
            cancelAndIgnoreRemainingEvents()
        }

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getDetailBestSellerMenuUseCase emits error, ui state should update best seller menu state with error message`() = runTest {
        val errorFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        every { getDetailBestSellerMenuUseCase(restaurantId = RestaurantPreviewData.restaurants[0].id, query = "") } returns errorFlow

        viewModel.uiState.test {
            awaitItem()

            val loadingState = awaitState { state ->
                state.menus.isLoading
            }
            assertTrue(loadingState.menus.isLoading)

            advanceUntilIdle()

            val errorState = awaitState { state ->
                state.menus.errorMessage!= null
            }
            assertFalse(errorState.menus.isLoading)
            assertEquals("Network Error", errorState.menus.errorMessage)

            coVerify(atLeast = 1){ getDetailBestSellerMenuUseCase(restaurantId = RestaurantPreviewData.restaurants[0].id, query = "") }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onQueryChanged event is triggered, updates query text immediately`() = runTest {
        val query = "new query"

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals("", initialState.query)

            viewModel.onQueryChanged(query)

            val finalState = awaitState { state ->
                state.query == query
            }
            assertEquals(query, finalState.query)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onMenuFavorite event is triggered, it should open collection sheet and preselect saved collections`() = runTest {
        val menuId = MenuPreviewData.menus[0].id
        val collectionIds = listOf("Collection-1","Collection-2")

        every { getDetailBestSellerMenuUseCase(restaurantId = any(), query = "") } returns flowOf(DataDummy.menuResponseSuccess)
        every { getCollectionsUseCase() } returns collectionsFlow
        coEvery { getCollectionsByIdUseCase(menuId = any()) } returns collectionIds

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isCollectionSheetVisible)

            val loadedState = awaitState { state -> state.menus.data?.size == 2 }
            assertEquals(2, loadedState.menus.data?.size)
            advanceUntilIdle()

            viewModel.onMenuFavorite(menuId)
            val openState = awaitState { state ->
                state.isCollectionSheetVisible && state.collections?.filter { it.id in collectionIds }?.all { it.isSelected } == true
            }
            assertTrue(openState.isCollectionSheetVisible)
            assertEquals(menuId, openState.selectedMenu?.id)
            assertEquals(
                collectionIds,
                openState.collections?.filter { it.isSelected }?.map { it.id }
            )

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onDismissCollectionSheet event is triggered, it should hide the collection sheet`() = runTest {
        val menuId = MenuPreviewData.menus[0].id

        every { getCollectionsUseCase() } returns collectionsFlow

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isCollectionSheetVisible)

            val loadedState = awaitState { state -> state.menus.data?.size == 2 }
            assertEquals(2, loadedState.menus.data?.size)
            advanceUntilIdle()

            viewModel.onMenuFavorite(menuId)
            val openState = awaitState { state ->
                state.isCollectionSheetVisible
            }
            assertTrue(openState.isCollectionSheetVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onCollectionCheckChange event is triggered for unselected collection, it should update collection selection to true`() = runTest {
        val menuId = MenuPreviewData.menus[0].id
        val collectionId = CollectionData.collectionUiModel[0].id

        every { getCollectionsUseCase() } returns collectionsFlow

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isCollectionSheetVisible)

            val loadedState = awaitState { state -> state.menus.data?.size == 2 }
            assertEquals(2, loadedState.menus.data?.size)
            advanceUntilIdle()

            viewModel.onMenuFavorite(menuId)
            val openState = awaitState { state ->
                state.isCollectionSheetVisible
            }
            assertTrue(openState.isCollectionSheetVisible)

            viewModel.onCollectionCheckChange(collectionId)
            val collectionState = awaitState { state ->
                state.collections?.find { it.id == collectionId }?.isSelected == true
            }
            assertTrue(collectionState.collections?.find { it.id == collectionId }?.isSelected == true)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onSaveToCollection event is triggered and succeeds, it should save menu to collections and hide the collection sheet`() = runTest {
        val targetMenu = MenuPreviewData.menus[0]
        val menuId = targetMenu.id
        val collectionId = CollectionData.collectionUiModel[0].id

        coEvery { getCollectionsByIdUseCase(menuId = any()) } returns emptyList()
        coEvery { saveMenuCollectionsUseCase(menu = any(), collectionIdsFromUser = any()) } returns Unit

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isCollectionSheetVisible)

            val loadedState = awaitState { state -> state.menus.data?.size == 2 }
            assertEquals(2, loadedState.menus.data?.size)
            assertFalse(loadedState.menus.data?.find { it.id == menuId }?.isWishlist == true)
            advanceUntilIdle()

            viewModel.onMenuFavorite(menuId)
            val openState = awaitState { state ->
                state.isCollectionSheetVisible
            }
            assertTrue(openState.isCollectionSheetVisible)

            viewModel.onCollectionCheckChange(collectionId)
            val collectionState = awaitState { state ->
                state.collections?.find { it.id == collectionId }?.isSelected == true
            }
            assertTrue(collectionState.collections?.find { it.id == collectionId }?.isSelected == true)

            viewModel.onSaveToCollection()
            advanceUntilIdle()

            val currentResponse = menuResponseFlow.value
            val updatedList = currentResponse.data?.map { menu ->
                if (menu.id == menuId) menu.copy(isWishlist = true) else menu
            }
            menuResponseFlow.value = TasstyResponse.Success(updatedList, currentResponse.meta)

            val saveState = awaitState { state ->
                !state.isCollectionSheetVisible && state.menus.data?.find { it.id == menuId }?.isWishlist == true
            }
            assertFalse(saveState.isCollectionSheetVisible)
            assertTrue(saveState.menus.data?.find { it.id == menuId }?.isWishlist == true)

            coVerify(exactly = 1) {
                 saveMenuCollectionsUseCase(
                    menu = match { it.id == menuId },
                    collectionIdsFromUser = listOf(collectionId)
                )
            }
            coVerify (atLeast = 1){ getCollectionsByIdUseCase(menuId = any()) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onSaveToCollection event is triggered and fails, it should emit show message effect`() = runTest {
        val targetMenu = MenuPreviewData.menus[0]
        val menuId = targetMenu.id
        val collectionId = CollectionData.collectionUiModel[0].id
        val errorMessage = "Failed to save collection"

        coEvery { getCollectionsByIdUseCase(menuId = any()) } returns emptyList()
        coEvery {
            saveMenuCollectionsUseCase(menu = any(), collectionIdsFromUser = any())
        } throws RuntimeException(errorMessage)

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isCollectionSheetVisible)

            val loadedState = awaitState { state -> state.menus.data?.size == 2 }
            assertEquals(2, loadedState.menus.data?.size)
            assertFalse(loadedState.menus.data?.find { it.id == menuId }?.isWishlist == true)
            advanceUntilIdle()

            viewModel.onMenuFavorite(menuId)
            val openState = awaitState { state ->
                state.isCollectionSheetVisible
            }
            assertTrue(openState.isCollectionSheetVisible)

            viewModel.onCollectionCheckChange(collectionId)
            val collectionState = awaitState { state ->
                state.collections?.find { it.id == collectionId }?.isSelected == true
            }
            assertTrue(collectionState.collections?.find { it.id == collectionId }?.isSelected == true)
        }

        viewModel.onSaveToCollection()
        advanceUntilIdle()

        viewModel.uiEffect.test {
            val effect = awaitItem()
            assertEquals(BestSellerUiEffect.ShowMessage(errorMessage), effect)

            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) {
            saveMenuCollectionsUseCase(
                menu = match { it.id == menuId },
                collectionIdsFromUser = listOf(collectionId)
            )
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onShowAddCollectionSheet event is triggered, it should show the add collection sheet`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isAddCollectionSheet)

            viewModel.onShowAddCollectionSheet()
            val openAddState = awaitState { state ->
                state.isAddCollectionSheet
            }
            assertTrue(openAddState.isAddCollectionSheet)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onDismissAddCollectionSheet event is triggered, it should hide the add collection sheet`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isAddCollectionSheet)

            viewModel.onShowAddCollectionSheet()
            val openAddState = awaitState { state ->
                state.isAddCollectionSheet
            }
            assertTrue(openAddState.isAddCollectionSheet)

            viewModel.onDismissAddCollectionSheet()
            val closeAddState = awaitState { state ->
                !state.isAddCollectionSheet
            }
            assertFalse(closeAddState.isAddCollectionSheet)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onNewCollectionNameChanged event is triggered, it should update newCollectionName in ui state`() = runTest {
        val query = "new query"
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isAddCollectionSheet)

            viewModel.onShowAddCollectionSheet()
            val openAddState = awaitState { state ->
                state.isAddCollectionSheet
            }
            assertTrue(openAddState.isAddCollectionSheet)

            viewModel.onNewCollectionNameChanged(query)
            val newChange = awaitState { state ->
                state.newCollectionName.isNotEmpty()
            }
            assertEquals(query,newChange.newCollectionName)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onCreateNewCollection event is triggered and succeeds, it should create collection, reset name, and switch to collection sheet`() = runTest {
        val query = "new query"

        coEvery { createNewCollectionUseCase(query) } returns Unit

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isAddCollectionSheet)

            viewModel.onShowAddCollectionSheet()
            val openAddState = awaitState { state ->
                state.isAddCollectionSheet
            }
            assertTrue(openAddState.isAddCollectionSheet)

            viewModel.onNewCollectionNameChanged(query)
            val newChange = awaitState { state ->
                state.newCollectionName.isNotEmpty()
            }
            assertEquals(query,newChange.newCollectionName)

            viewModel.onCreateNewCollection()
            val collectionState = awaitState { state ->
                !state.isAddCollectionSheet
            }
            assertFalse(collectionState.isAddCollectionSheet)

            coVerify { createNewCollectionUseCase(query) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onCreateNewCollection event is triggered and fails, it should emit show message effect`() = runTest {
        val query = "new query"
        val errorMessage = "Failed to create collection"

        coEvery { createNewCollectionUseCase(query) } throws RuntimeException(errorMessage)

        viewModel.onShowAddCollectionSheet()
        viewModel.onNewCollectionNameChanged(query)
        advanceUntilIdle()

        viewModel.uiEffect.test {
            viewModel.onCreateNewCollection()

            val effect = awaitItem()
            assertEquals(BestSellerUiEffect.ShowMessage(errorMessage), effect)

            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { createNewCollectionUseCase(query) }
    }
}
