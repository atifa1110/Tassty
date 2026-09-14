package com.example.core.data.source.local.datasource

import android.database.sqlite.SQLiteDiskIOException
import android.database.sqlite.SQLiteFullException
import app.cash.turbine.test
import com.example.core.data.source.local.database.dao.CollectionDao
import com.example.core.data.source.local.database.dao.CollectionMenuDao
import com.example.core.data.source.local.database.dao.MenuDao
import com.example.core.data.source.local.database.dao.RestaurantDao
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test


class CollectionDataSourceTest {

    private val collectionDao : CollectionDao = mockk()
    private val collectionMenuDao: CollectionMenuDao = mockk()
    private val restaurantDao: RestaurantDao = mockk()
    private val menuDao : MenuDao = mockk()

    private lateinit var dataSource: CollectionDataSource

    @Before
    fun setup() {
        dataSource = CollectionDataSource(menuDao,restaurantDao, collectionMenuDao, collectionDao)
    }

    @Test
    fun `addCollection - success - should call collectionDao insert`() = runTest {
        val collectionId = "COL-001"
        val title = "Favoritku"
        coEvery { collectionDao.insert(any()) } just  Runs

        dataSource.addCollection(collectionId, title, isSystem = false)

        coVerify (exactly = 1) {
            collectionDao.insert(match {
                it.id == collectionId && it.title == title && !it.isSystem
            })
        }
    }

    @Test
    fun `addCollection - when SQLiteFullException occurs - should throw user friendly message`() = runTest {
        val mockDiskFullException = mockk<SQLiteFullException>()

        coEvery { collectionDao.insert(any()) } throws mockDiskFullException

        val exception = assertThrows(Exception::class.java) {
            runBlocking {
                dataSource.addCollection("COL-001", "Koleksi Baru", isSystem = false)
            }
        }

        assertEquals(
            "Memori HP penuh, silakan hapus beberapa file untuk melanjutkan.",
            exception.message
        )
    }

    @Test
    fun `updateName - success - should call collectionDao updateName`() = runTest {
        // Arrange
        val collectionId = "COL-001"
        val newName = "Folder Baru"
        coEvery { collectionDao.updateName(collectionId, newName) } just Runs

        // Act
        dataSource.updateName(collectionId, newName)

        // Assert & Verify
        coVerify(exactly = 1) { collectionDao.updateName(collectionId, newName) }
    }

    @Test
    fun `updateName - when SQLiteDiskIOException occurs - should throw user friendly disk error`() = runTest {
        // Arrange
        val mockDiskException = mockk<SQLiteDiskIOException>()
        coEvery { collectionDao.updateName(any(), any()) } throws mockDiskException

        // Act & Assert
        val exception = assertThrows(Exception::class.java) {
            runBlocking {
                dataSource.updateName("COL-001", "Folder Baru")
            }
        }

        assertEquals("Gagal mengakses penyimpanan HP. Coba lagi.", exception.message)
    }

    @Test
    fun `observeFavoriteMenuIds - success - should returns correct list`() = runTest {
        val mockList = listOf("menu1", "menu2")
        every { collectionMenuDao.observeFavoriteMenuIds() } returns flowOf(mockList)

        dataSource.observeFavoriteMenuIds().test {
            assertEquals(mockList, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `observeIsMenuFavorite - success - should true when menu is favorite`() = runTest {
        // GIVEN
        val menuId = "menu1"
        every { collectionMenuDao.observeIsMenuFavorite(menuId) } returns flowOf(true)

        // WHEN & THEN
        dataSource.observeIsMenuFavorite(menuId).test {
            assertEquals(true, awaitItem())
            awaitComplete()
        }
    }
}