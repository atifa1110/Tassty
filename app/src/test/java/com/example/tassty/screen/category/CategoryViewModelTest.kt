package com.example.tassty.screen.category

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import app.cash.turbine.test
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.GetFilterOptionsUseCase
import com.example.core.domain.usecase.GetSearchRestaurantsByCategoryUseCase
import com.example.core.domain.utils.SearchFilter
import com.example.core.ui.mapper.FilterCategory
import com.example.core.utils.FilterDataState
import com.example.core.utils.FilterManager
import com.example.core.utils.FilterManagerImpl
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.util.UserData
import com.example.tassty.utils.DataDummy
import com.example.tassty.utils.awaitState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CategoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var filterManager: FilterManager
    private val getFilterOptionsUseCase: GetFilterOptionsUseCase = mockk()
    private val getSearchRestaurantsByCategoryUseCase: GetSearchRestaurantsByCategoryUseCase = mockk()

    private lateinit var viewModel : CategoryViewModel

    @Before
    fun setup(){
        savedStateHandle = SavedStateHandle(
            mapOf(
                "id" to "CAT-001",
            )
        )

        filterManager = FilterManagerImpl()

        every { getSearchRestaurantsByCategoryUseCase(any(), any()) } returns flowOf( DataDummy.searchResponse)
        every { getFilterOptionsUseCase() } returns flowOf(DataDummy.filterResponse)

        viewModel = CategoryViewModel(
            savedStateHandle,filterManager,
            getFilterOptionsUseCase,
            getSearchRestaurantsByCategoryUseCase
        )
    }

    @Test
    fun `when getSearchRestaurantsByCategoryUseCase with empty filter emits success, uiState should update restaurants data correctly`() = runTest{
        val searchFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.searchResponse)
        }

        every { getSearchRestaurantsByCategoryUseCase(id = any(), filter = SearchFilter(keyword = "")) } returns searchFlow

        viewModel.uiState.test {
            val loadingState = awaitState { state ->
                state.restaurants.isLoading
            }
            assertTrue(loadingState.restaurants.isLoading)

            advanceUntilIdle()

            val successState = awaitItem()
            assertTrue(!successState.restaurants.isLoading)
            assertEquals(1, successState.restaurants.data?.size)

            coVerify (atLeast = 1) {
                getSearchRestaurantsByCategoryUseCase(
                    id = any(),
                    filter = SearchFilter(keyword = "")
                )
            }

            cancelAndIgnoreRemainingEvents()
        }

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getSearchRestaurantsByCategoryUseCase with empty filter emits error, uiState should update restaurants state with error message`() = runTest{
        val searchFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        every { getSearchRestaurantsByCategoryUseCase(id = any(), filter = SearchFilter(keyword = "")) } returns searchFlow

        viewModel.uiState.test {
            val loadingState = awaitState { state ->
                state.restaurants.isLoading
            }
            assertTrue(loadingState.restaurants.isLoading)

            advanceUntilIdle()

            val errorState = awaitState { state ->
                !state.restaurants.isLoading && state.restaurants.errorMessage != null
            }
            assertTrue(!errorState.restaurants.isLoading)
            assertEquals("Network Error", errorState.restaurants.errorMessage)
            assertEquals(null, errorState.restaurants.data?.size)

            coVerify (atLeast = 1) {
                getSearchRestaurantsByCategoryUseCase(
                    id = any(),
                    filter = SearchFilter(keyword = "")
                )
            }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when ShowFilterSheet event is triggered, updates isFilterSheetVisible to true`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isFilterSheetVisible)

            viewModel.onEvent(CategoryEvent.ShowFilterSheet)

            val finalState = awaitState { state ->
                state.isFilterSheetVisible
            }
            assertTrue(finalState.isFilterSheetVisible)
        }
    }

    @Test
    fun `when ShowSortSheet event is triggered, updates isSortSheetVisible to true`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isSortSheetVisible)

            viewModel.onEvent(CategoryEvent.ShowSortSheet)

            val finalState = awaitState { state ->
                state.isSortSheetVisible
            }
            assertTrue(finalState.isSortSheetVisible)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getFilterOptionsUseCase emits success, uiState should update filter data correctly`() = runTest{
        val filterFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.filterResponse)
        }

        every { getFilterOptionsUseCase() } returns filterFlow

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isFilterSheetVisible)

            advanceUntilIdle()

            viewModel.onEvent(CategoryEvent.ShowFilterSheet)
            val openSheetState = awaitState { state ->
                state.isFilterSheetVisible && state.sortList.isNotEmpty() && state.priceRanges.isNotEmpty()
                        && state.ratingsOptions.isNotEmpty() && state.cuisineOptions.isNotEmpty() && state.modesOptions.isNotEmpty()
            }
            assertTrue(openSheetState.isFilterSheetVisible)
            assertEquals(2, openSheetState.sortList.size)
            assertEquals(2, openSheetState.priceRanges.size)
            assertEquals(1, openSheetState.ratingsOptions.size)
            assertEquals(1, openSheetState.cuisineOptions.size)
            assertEquals(1, openSheetState.modesOptions.size)
        }
    }

    @Test
    fun `when onQueryChange event is triggered, updates query text immediately`() = runTest {
        val query = "new query"

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals("", initialState.query)

            viewModel.onEvent(CategoryEvent.onQueryChange(query))

            val finalState = awaitState { state ->
                state.query == query
            }
            assertEquals(query, finalState.query)
        }
    }

    @Test
    fun `when ApplyFilters event is triggered, updates activeFilters and closes filter sheet`() = runTest {
        val filterData = DataDummy.filterResponse.data
        val priceKey = filterData?.priceRangeOptions?.first()?.key?:""
        val ratingKey = filterData?.ratingOptions?.first()?.key?:""

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isFilterSheetVisible)

            viewModel.onEvent(CategoryEvent.ShowFilterSheet)
            val sheetOpenedState = awaitItem()
            assertTrue(sheetOpenedState.isFilterSheetVisible)

            viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.PRICE, priceKey))
            val priceSelectedState = awaitState { state ->
                state.priceRanges.find { it.key == priceKey }?.isSelected == true
            }
            assertTrue(priceSelectedState.priceRanges.first { it.key == priceKey }.isSelected)

            viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.RATING, ratingKey))
            val ratingSelectedState = awaitState { state ->
                state.ratingsOptions.find { it.key == ratingKey }?.isSelected == true
            }
            assertTrue(ratingSelectedState.ratingsOptions.first { it.key == ratingKey }.isSelected)

            viewModel.onEvent(CategoryEvent.ApplyFilters)
            val appliedFilterState = awaitState { state ->
                !state.isFilterSheetVisible && state.activeFilters.find { it.category == FilterCategory.PRICE }?.key == priceKey
                        && state.activeFilters.find { it.category == FilterCategory.RATING }?.key == ratingKey
            }

            assertFalse(appliedFilterState.isFilterSheetVisible)
            assertTrue(appliedFilterState.activeFilters.find { it.category == FilterCategory.PRICE }?.key == priceKey)
            assertTrue(appliedFilterState.activeFilters.find { it.category == FilterCategory.RATING}?.key == ratingKey)
            assertEquals(priceKey, filterManager.filterData.value.applied[FilterCategory.PRICE])
            assertEquals(ratingKey, filterManager.filterData.value.applied[FilterCategory.RATING])
        }
    }

    @Test
    fun `when ApplySort event is triggered, applies sort option and closes sort sheet`() = runTest {
        val filterData = DataDummy.filterResponse.data
        val sortKey = filterData?.sortOptions?.first()?.key?:""

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isSortSheetVisible)

            viewModel.onEvent(CategoryEvent.ShowSortSheet)
            val sheetOpenedState = awaitItem()
            assertTrue(sheetOpenedState.isSortSheetVisible)

            viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.SORT, sortKey))
            val sortSelectedState = awaitState { state ->
                state.sortList.find { it.key == sortKey}?.isSelected == true
            }
            assertTrue(sortSelectedState.sortList.first { it.key == sortKey }.isSelected)

            viewModel.onEvent(CategoryEvent.ApplySort)
            val appliedSortState = awaitState { state ->
                !state.isSortSheetVisible && state.activeFilters.find { it.category == FilterCategory.SORT }?.key == sortKey
            }
            assertFalse(appliedSortState.isSortSheetVisible)
            assertTrue(appliedSortState.activeFilters.find { it.category == FilterCategory.SORT}?.key == sortKey)
            assertEquals(sortKey,filterManager.filterData.value.applied[FilterCategory.SORT])

        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when ResetFilter is called, then filters are cleared and filter sheet closes`() = runTest {
        val filterData = DataDummy.filterResponse.data
        val priceKey = filterData?.priceRangeOptions?.first()?.key?:""
        val ratingKey = filterData?.ratingOptions?.first()?.key?:""

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isFilterSheetVisible)

            viewModel.onEvent(CategoryEvent.ShowFilterSheet)
            val sheetOpenedState = awaitItem()
            assertTrue(sheetOpenedState.isFilterSheetVisible)

            viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.PRICE, priceKey))
            val priceSelectedState = awaitState { state ->
                state.priceRanges.find { it.key == priceKey }?.isSelected == true
            }
            assertTrue(priceSelectedState.priceRanges.first { it.key == priceKey }.isSelected)

            viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.RATING, ratingKey))
            val ratingSelectedState = awaitState { state ->
                state.ratingsOptions.find { it.key == ratingKey }?.isSelected == true
            }
            assertTrue(ratingSelectedState.ratingsOptions.first { it.key == ratingKey }.isSelected)

            viewModel.onEvent(CategoryEvent.ApplyFilters)
            val appliedFilterState = awaitState { state ->
                !state.isFilterSheetVisible && state.activeFilters.find { it.category == FilterCategory.PRICE }?.key == priceKey
                        && state.activeFilters.find { it.category == FilterCategory.RATING }?.key == ratingKey
            }

            assertFalse(appliedFilterState.isFilterSheetVisible)
            assertTrue(appliedFilterState.activeFilters.find { it.category == FilterCategory.PRICE }?.key == priceKey)
            assertTrue(appliedFilterState.activeFilters.find { it.category == FilterCategory.RATING}?.key == ratingKey)

            viewModel.onEvent(CategoryEvent.ShowFilterSheet)
            viewModel.onEvent(CategoryEvent.ResetFilter)

            advanceUntilIdle()

            val resetFilterState = awaitState { state ->
                !state.isFilterSheetVisible
            }
            assertFalse(resetFilterState.isFilterSheetVisible)
            assertEquals("default", resetFilterState.activeFilters.find { it.category == FilterCategory.PRICE }?.key)
            assertEquals("default", resetFilterState.activeFilters.find { it.category == FilterCategory.RATING }?.key)

            assertEquals(null,filterManager.filterData.value.applied[FilterCategory.PRICE])
            assertEquals(null,filterManager.filterData.value.applied[FilterCategory.RATING])

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when ResetSort is called, then sort filters are cleared and sort filter sheet closes`() = runTest {
        val filterData = DataDummy.filterResponse.data
        val sortKey = filterData?.sortOptions?.first()?.key?:""

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isSortSheetVisible)

            viewModel.onEvent(CategoryEvent.ShowSortSheet)
            val sheetOpenedState = awaitItem()
            assertTrue(sheetOpenedState.isSortSheetVisible)

            viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.SORT, sortKey))
            val sortSelectedState = awaitState { state ->
                state.sortList.find { it.key == sortKey}?.isSelected == true
            }
            assertTrue(sortSelectedState.sortList.first { it.key == sortKey }.isSelected)

            viewModel.onEvent(CategoryEvent.ApplySort)
            val appliedSortState = awaitState { state ->
                !state.isSortSheetVisible && state.activeFilters.find { it.category == FilterCategory.SORT }?.key == sortKey
            }
            assertFalse(appliedSortState.isSortSheetVisible)
            assertTrue(appliedSortState.activeFilters.find { it.category == FilterCategory.SORT}?.key == sortKey)

            viewModel.onEvent(CategoryEvent.ShowSortSheet)
            viewModel.onEvent(CategoryEvent.ResetSort)

            advanceUntilIdle()

            val resetFilterState = awaitState { state ->
                !state.isSortSheetVisible
            }
            assertFalse(resetFilterState.isSortSheetVisible)
            assertEquals("default", resetFilterState.activeFilters.find { it.category == FilterCategory.SORT }?.key)
            assertEquals(null,filterManager.filterData.value.applied[FilterCategory.SORT])

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when UpdateDraftFilter and ApplyFilters are called, then filter sheet closes, activeFilters updates, and search use case is invoked with updated SearchFilter`() = runTest {
        val filterData = DataDummy.filterResponse.data
        val priceKey = filterData?.priceRangeOptions?.first()?.key?:""
        val ratingKey = filterData?.ratingOptions?.first()?.key?:""

        val searchFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.searchResponse)
        }

        every { getFilterOptionsUseCase() } returns flowOf(DataDummy.filterResponse)
        every { getSearchRestaurantsByCategoryUseCase(any(),
            SearchFilter(keyword = "", priceRange = priceKey, minRating = ratingKey.toDouble())) } returns searchFlow

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertFalse(initialState.isFilterSheetVisible)

            viewModel.onEvent(CategoryEvent.ShowFilterSheet)
            val sheetOpenedState = awaitItem()
            assertTrue(sheetOpenedState.isFilterSheetVisible)

            viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.PRICE, priceKey))
            val priceSelectedState = awaitState { state ->
                state.priceRanges.find { it.key == priceKey }?.isSelected == true
            }
            assertTrue(priceSelectedState.priceRanges.first { it.key == priceKey }.isSelected)

            viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.RATING, ratingKey))
            val ratingSelectedState = awaitState { state ->
                state.ratingsOptions.find { it.key == ratingKey }?.isSelected == true
            }
            assertTrue(ratingSelectedState.ratingsOptions.first { it.key == ratingKey }.isSelected)

            viewModel.onEvent(CategoryEvent.ApplyFilters)
            val appliedFilterState = awaitState { state ->
                !state.isFilterSheetVisible && state.activeFilters.find { it.category == FilterCategory.PRICE }?.key == priceKey
                        && state.activeFilters.find { it.category == FilterCategory.RATING }?.key == ratingKey
                        && state.restaurants.isLoading
            }

            assertFalse(appliedFilterState.isFilterSheetVisible)
            assertTrue(appliedFilterState.activeFilters.find { it.category == FilterCategory.PRICE }?.key == priceKey)
            assertTrue(appliedFilterState.activeFilters.find { it.category == FilterCategory.RATING}?.key == ratingKey)
            assertTrue(appliedFilterState.restaurants.isLoading)

            advanceUntilIdle()

            val finalState = awaitState { state ->
                !state.restaurants.isLoading && state.restaurants.data != null
            }
            assertFalse(finalState.restaurants.isLoading)
            assertEquals(1, finalState.restaurants.data?.size)

            cancelAndIgnoreRemainingEvents()
        }

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onCleared is called, then filters and sort are reset`() = runTest {
        val filterData = DataDummy.filterResponse.data
        val priceKey = filterData?.priceRangeOptions?.first()?.key ?: ""
        val sortKey = filterData?.sortOptions?.first()?.key ?: ""

        every { getFilterOptionsUseCase() } returns flowOf(DataDummy.filterResponse)
        every { getSearchRestaurantsByCategoryUseCase(any(), any()) } returns flowOf(DataDummy.searchResponse)

        viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.PRICE, priceKey))
        viewModel.onEvent(CategoryEvent.ApplyFilters)
        viewModel.onEvent(CategoryEvent.UpdateDraftFilter(FilterCategory.SORT, sortKey))
        viewModel.onEvent(CategoryEvent.ApplySort)
        advanceUntilIdle()

        val onClearedMethod = ViewModel::class.java.getDeclaredMethod("onCleared")
        onClearedMethod.isAccessible = true
        onClearedMethod.invoke(viewModel)

        assertTrue(filterManager.filterData.value.applied.isEmpty())
    }
}