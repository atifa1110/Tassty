package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.repository.FavoriteRepositoryImpl
import com.example.core.data.source.local.database.entity.FavoriteRestaurantEntity
import com.example.core.data.source.local.datasource.FavoriteDataSource
import com.example.core.data.source.local.mapper.toDatabase
import com.example.core.domain.model.DetailRestaurant
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FavoriteRepositoryTest {

    private val dataSource: FavoriteDataSource = mockk()
    private lateinit var repository: FavoriteRepositoryImpl

    @Before
    fun setup() {
        repository = FavoriteRepositoryImpl(dataSource)
    }

    @Test
    fun `observeIsFavorite should emit correct boolean status`() = runTest {
        val id = "res_1"
        coEvery{ dataSource.observeIsFavorite(id) } returns flowOf(true, false)

        repository.observeIsFavorite(id).test {
            assertEquals(true, awaitItem())
            assertEquals(false, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `observeFavoriteIds should emit set of strings`() = runTest {
        val mockIds = setOf("1", "2", "3")
        coEvery { dataSource.observeFavoriteIds() } returns flowOf(mockIds)

        repository.observeFavoriteIds().test {
            val result = awaitItem()
            assertEquals(3, result.size)
            assert(result.contains("1"))
            awaitComplete()
        }
    }

    @Test
    fun `getFavorites should map entities to domain model`() = runTest {
        val entities = listOf(
            FavoriteRestaurantEntity(
                restaurantId = "REST-001",
                name = "Restaurant",
                imageUrl = "image",
                categories = "categories",
                city = "city",
                distance = 1100,
                rating = 4.5
            ),
        )
        coEvery { dataSource.getFavorites() } returns flowOf(entities)

        repository.getFavorites().test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals("Restaurant", result[0].name)
            awaitComplete()
        }
    }

    @Test
    fun `addFavorite should convert to database entity and call data source`() = runTest {
        val restaurant = DetailRestaurant(
            id = "res_1",
            name = "Resto A",
            categories = listOf("Fast Food"),
            imageUrl = "",
            isVerified = true,
            city = "",
            fullAddress = "address",
            longitude = 0.0,
            latitude = 0.0,
            rating = 3.5,
            rank = 2,
            totalReviews = 10,
            distance = 100,
            deliveryTime = "",
            deliveryCost = 100,
            operationalHours = listOf(),
            isOpen = true,
            closingTimeServer = "",
            currentDay = "current"
        )
        val expectedEntity = restaurant.toDatabase()

        coEvery { dataSource.addFavorite(any()) } returns Unit

        repository.addFavorite(restaurant)

        coVerify(exactly = 1) { dataSource.addFavorite(expectedEntity) }
    }

    @Test
    fun `removeFavorite should call delete on data source`() = runTest {
        val id = "res_123"
        coEvery { dataSource.deleteFavorite(id) } returns Unit

        repository.removeFavorite(id)

        coVerify(exactly = 1) { dataSource.deleteFavorite(id) }
    }
}