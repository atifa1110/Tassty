package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.repository.CollectionRepositoryImpl
import com.example.core.data.source.local.database.entity.CollectionEntity
import com.example.core.data.source.local.database.entity.MenuEntity
import com.example.core.data.source.local.database.entity.RestaurantEntity
import com.example.core.data.source.local.database.model.CollectionWithMenu
import com.example.core.data.source.local.database.model.MenuWithRestaurant
import com.example.core.data.source.local.datasource.CollectionDataSource
import com.example.core.data.source.local.mapper.toDomain
import com.example.core.domain.model.CollectionRestaurantWithMenu
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CollectionRepositoryTest {
    private val dataSource: CollectionDataSource = mockk(relaxed = true)
    private lateinit var repository: CollectionRepositoryImpl

    val mockCollectionWithMenu = listOf(
        CollectionWithMenu(
            collection = CollectionEntity(
                id="COL-001",
                title = "Collection"
            ),
            menuCount = 2
        )
    )

    val mockMenuWithRestaurant = listOf(
        MenuWithRestaurant(
            restaurant = RestaurantEntity(
                id = "RES-001", name = "REST", rating = 4.0,
                city = "", deliveryCost = 10000
            ),
            menu = MenuEntity(id = "MEN-001", restaurantId = "RES_001", name = "REST", imageUrl = "", description = "", price = 0,customizable = true)
        )
    )

    @Before
    fun setup() {
        repository = CollectionRepositoryImpl(dataSource)
    }

    @Test
    fun `addCollection - should generate UUID and call dataSource`() = runTest {
        val title = "Liburan"
        repository.addCollection(title)
        coVerify { dataSource.addCollection(any(), eq(title)) }
    }

    @Test
    fun `updateCollectionName - should call dataSource updateName`() = runTest {
        repository.updateCollectionName("ID-1", "Nama Baru")
        coVerify { dataSource.updateName("ID-1", "Nama Baru") }
    }

    @Test
    fun `initializeSystemCollections - should add collection if not exist`() = runTest {
        every { dataSource.getCollections() } returns flowOf(emptyList())
        repository.initializeSystemCollections()
        coVerify {
            dataSource.addCollection(
                collectionId = "system_favorite",
                title = "Favorites",
                isSystem = true
            )
        }
    }

    @Test
    fun `getCollections - should emit mapped domain list`() = runTest {
        val expectedDomain = mockCollectionWithMenu.map { it.toDomain() }
        every { dataSource.getCollections() } returns flowOf(mockCollectionWithMenu)

        repository.getCollections().test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals(expectedDomain, result)
            awaitComplete()
        }
    }

    @Test
    fun `getCollectionIdsByMenu - should return list of strings from dataSource`() = runTest {
        val menuId = "menu-123"
        val expectedIds = listOf("coll-1", "coll-2")

        coEvery { dataSource.getCollectionIdsByMenu(menuId) } returns expectedIds

        val result = repository.getCollectionIdsByMenu(menuId)
        coVerify { dataSource.getCollectionIdsByMenu(menuId) }
        assertEquals(expectedIds, result)
    }

    @Test
    fun `getMenuCollectionById - should emit mapped grouped domain models`() = runTest {
        val collectionId = "coll-1"
        every { dataSource.getMenuCollectionById(collectionId) } returns flowOf(mockMenuWithRestaurant)

        repository.getMenuCollectionById(collectionId).test {
            val result = awaitItem()
            assertEquals(1, result.size)

            awaitComplete()
        }

        verify { dataSource.getMenuCollectionById(collectionId) }
    }

    @Test
    fun `observeFavoriteMenuIds - should convert list to set`() = runTest {
        val listIds = listOf("1", "1", "2")
        every { dataSource.observeFavoriteMenuIds() } returns flowOf(listIds)

        repository.observeFavoriteMenuIds().test {
            val result = awaitItem()
            assertEquals(2, result.size)
            assert(result.contains("1"))
            awaitComplete()
        }
    }

    @Test
    fun `observeIsMenuFavorite - should emit boolean status from dataSource`() = runTest {
        val menuId = "menu-001"

        every { dataSource.observeIsMenuFavorite(menuId) } returns flowOf(true)

        repository.observeIsMenuFavorite(menuId).test {
            val result = awaitItem()
            assertEquals(true, result)
            awaitComplete()
        }

        verify { dataSource.observeIsMenuFavorite(menuId) }
    }

    @Test
    fun `addWishlist - should call dataSource addWishlist`() = runTest {
        val menu = mockk<MenuEntity>()
        val restaurant = mockk<RestaurantEntity>()
        val ids = listOf("C1")

        repository.addWishlist(menu, restaurant, ids)

        coVerify { dataSource.addWishlist(menu, restaurant, ids) }
    }

    @Test
    fun `removeWishlist - should delegate removal to dataSource`() = runTest {
        val menuId = "menu-123"
        val collectionIds = listOf("coll-A", "coll-B")
        coEvery { dataSource.removeWishlist(any(), any()) } just Runs

        repository.removeWishlist(menuId, collectionIds)
        coVerify(exactly = 1) {
            dataSource.removeWishlist(menuId, collectionIds)
        }
    }

    @Test
    fun `deleteCollectionById - should call dataSource delete`() = runTest {
        repository.deleteCollectionById("C1")
        coVerify { dataSource.deleteCollectionById("C1") }
    }
}