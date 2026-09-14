package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.DetailMenuDto
import com.example.core.data.model.DetailRestaurantDto
import com.example.core.data.model.MenuDto
import com.example.core.data.model.RouteDto
import com.example.core.data.repository.DetailRepositoryImpl
import com.example.core.data.source.remote.datasource.DetailNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DetailRepositoryTest  {

    private val dataSource: DetailNetworkDataSource = mockk()
    private lateinit var repository: DetailRepositoryImpl

    val mockMeta = Meta(200, "Success", "OK", null)
    val errorMeta = Meta(500, "error", "Internal Server Error", null)

    private val mockDetailRestaurantDto = DetailRestaurantDto(
        id = "RES-123"
    )
    private val mockDetailRouteDto = RouteDto(
        distance = "100 m"
    )

    private val mockDetailListMenuDto = listOf(
        MenuDto(
            id="MEN-001"
        )
    )

    private val mockDetailMenuDto = DetailMenuDto(
        id = "MEN-001",
        name = "Menu",
        description = "",
        imageUrl = "",
        priceOriginal = 10000,
        optionGroups = listOf()
    )

    @Before
    fun setUp() {
        repository = DetailRepositoryImpl(dataSource)
    }

    @Test
    fun `getDetailRestaurants - when success - should emit loading then success data`() = runTest {
        val restaurantId = "RES-123"
        val expectedDomain = mockDetailRestaurantDto.toDomain()
        coEvery { dataSource.getDetailRestaurant(restaurantId) } returns
                TasstyResponse.Success(mockDetailRestaurantDto , mockMeta)

        repository.getDetailRestaurant(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getDetailRestaurants - when failed - should emit loading then failed message`() = runTest {
        val restaurantId = "RES-123"
        coEvery { dataSource.getDetailRestaurant(restaurantId)  } returns TasstyResponse.Error(errorMeta)

        repository.getDetailRestaurant(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getDetailRoute - when success - should emit loading then success data`() = runTest {
        val restaurantId = "RES-123"
        val expectedDomain = mockDetailRouteDto.toDomain()
        coEvery { dataSource.getDetailRoute(restaurantId) } returns
                TasstyResponse.Success(mockDetailRouteDto , mockMeta)

        repository.getDetailRoute(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getDetailRoute - when failed - should emit loading then failed message`() = runTest {
        val restaurantId = "RES-123"
        coEvery { dataSource.getDetailRoute(restaurantId)  } returns TasstyResponse.Error(errorMeta)

        repository.getDetailRoute(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getDetailBestSellerMenu- when success - should emit loading then success data`() = runTest {
        val restaurantId = "RES-123"
        val expectedDomain = mockDetailListMenuDto.map {  it.toDomain() }
        coEvery { dataSource.getDetailBestSellerMenu(restaurantId) } returns
                TasstyResponse.Success(mockDetailListMenuDto , mockMeta)

        repository.getDetailBestSellerMenu(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getDetailBestSellerMenu - when failed - should emit loading then failed message`() = runTest {
        val restaurantId = "RES-123"
        coEvery { dataSource.getDetailBestSellerMenu(restaurantId)  } returns TasstyResponse.Error(errorMeta)

        repository.getDetailBestSellerMenu(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getDetailRecommendedMenu- when success - should emit loading then success data`() = runTest {
        val restaurantId = "RES-123"
        val expectedDomain = mockDetailListMenuDto.map {  it.toDomain() }
        coEvery { dataSource.getDetailRecommendedMenu(restaurantId) } returns
                TasstyResponse.Success(mockDetailListMenuDto , mockMeta)

        repository.getDetailRecommendedMenu(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getDetailRecommendedMenu - when failed - should emit loading then failed message`() = runTest {
        val restaurantId = "RES-123"
        coEvery { dataSource.getDetailRecommendedMenu(restaurantId)  } returns TasstyResponse.Error(errorMeta)

        repository.getDetailRecommendedMenu(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getDetailMenu- when success - should emit loading then success data`() = runTest {
        val restaurantId = "RES-123"
        val expectedDomain = mockDetailMenuDto.toDomain()
        coEvery { dataSource.getDetailMenu(restaurantId) } returns
                TasstyResponse.Success(mockDetailMenuDto , mockMeta)

        repository.getDetailMenu(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getDetailMenu - when failed - should emit loading then failed message`() = runTest {
        val restaurantId = "RES-123"
        coEvery { dataSource.getDetailMenu(restaurantId)  } returns TasstyResponse.Error(errorMeta)

        repository.getDetailMenu(restaurantId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }
}