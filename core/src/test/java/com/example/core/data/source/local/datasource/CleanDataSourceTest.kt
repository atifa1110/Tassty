package com.example.core.data.source.local.datasource

import com.example.core.data.source.local.database.dao.CleanupDao
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class CleanDataSourceTest {

    // 1. Mock dependency
    private val cleanupDao: CleanupDao = mockk()

    private lateinit var dataSource: CleanDataSource

    @Before
    fun setup() {
        dataSource = CleanDataSource(cleanupDao)
    }

    @Test
    fun `cleanupOrphanedData - should call both delete orphaned menus and restaurants`() = runTest {
        coEvery { cleanupDao.deleteOrphanedMenus() } just Runs
        coEvery { cleanupDao.deleteOrphanedRestaurants() } just Runs

        // Act
        dataSource.cleanupOrphanedData()

        // Assert & Verify
        coVerify(exactly = 1) { cleanupDao.deleteOrphanedMenus() }
        coVerify(exactly = 1) { cleanupDao.deleteOrphanedRestaurants() }
    }
}