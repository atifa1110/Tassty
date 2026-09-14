package com.example.core.repository


import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.FilterOptionDto
import com.example.core.data.model.FilterOptionsDto
import com.example.core.data.model.MenuShortDto
import com.example.core.data.model.RestaurantMenuDto
import com.example.core.data.repository.SearchRepositoryImpl
import com.example.core.data.source.remote.datasource.SearchNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.utils.RestaurantSearchFilter
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test


class SearchRepositoryTest {


    private val dataSource: SearchNetworkDataSource = mockk()
    private lateinit var repository: SearchRepositoryImpl

    val mockMenuDto = listOf(
        MenuShortDto(
            id = "MEN-001",
            name = "Menu",
            imageUrl = "",
            price = 10000,
            customizable = true,
            isAvailable = false,
            maxQuantity = 10,
            stockLabel = "",
            stockStatus = ""
        )
    )
    val mockSearchDto = listOf(
        RestaurantMenuDto(
            id = "REST-001",
            name = "REST",
            imageUrl = "",
            categories = listOf(),
            city = "",
            rank = 0,
            rating = 4.0,
            distance = 200,
            deliveryCost = 10000,
            deliveryTime = "",
            isOpen = true,
            closingTimeServer = null,
            menus = mockMenuDto
        )
    )

    val mockFilterDto =
        FilterOptionsDto(
           sortOptions = listOf(
               FilterOptionDto(
               key = "Filter-1",
               label = "Filter"
               )
           ),
            ratingOptions = listOf(
                FilterOptionDto(
                    key = "Filter-2",
                    label = "Filter"
                )
            ),
            priceOptions = listOf(
                FilterOptionDto(
                    key = "Filter-3",
                    label = "Filter"
                )
            ),
            cuisineOptions = listOf(),
            modeOptions = listOf()
        )


    private val mockMeta = Meta(200, "success", "Success", null)
    val errorMeta = Meta(500, "error", "Internal Server Error", null)

    @Before
    fun setup() {
        repository = SearchRepositoryImpl(dataSource)
    }


    @Test
    fun `getSearchRestaurants - when success - should emit loading then success data`() = runTest {
        val expectedDomain = mockSearchDto.map { it.toDomain() }
        val filter = RestaurantSearchFilter("Menu")
        coEvery { dataSource.searchRestaurants(filter) } returns
                TasstyResponse.Success(mockSearchDto, mockMeta)

        repository.getSearchRestaurants(filter).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getSearchRestaurants - when failed - should emit loading then failed message`() = runTest {
        val filter = RestaurantSearchFilter("Menu")
        coEvery { dataSource.searchRestaurants(filter) } returns TasstyResponse.Error(errorMeta)

        repository.getSearchRestaurants(filter).test{
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `filterOption - when success - should emit loading then success data`() = runTest {
        val expectedDomain = mockFilterDto.toDomain()
        coEvery { dataSource.filterOption() } returns
                TasstyResponse.Success(mockFilterDto, mockMeta)

        repository.filterOption().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `filterOption - when failed - should emit loading then failed message`() = runTest {
        coEvery { dataSource.filterOption() } returns TasstyResponse.Error(errorMeta)

        repository.filterOption().test{
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }


}