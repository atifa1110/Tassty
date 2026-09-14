package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.repository.NotificationRepositoryImpl
import com.example.core.data.source.local.database.entity.NotificationEntity
import com.example.core.data.source.local.datasource.NotificationDataSource
import com.example.core.data.source.remote.network.TasstyResponse
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class NotificationRepositoryTest {

    private val dataSource: NotificationDataSource = mockk()
    private lateinit var repository: NotificationRepositoryImpl

    @Before
    fun setUp() {
        repository = NotificationRepositoryImpl(dataSource)
    }

    @Test
    fun `getNotification should emit Loading then Success when data is available`() = runTest {
        val entities = listOf(
            NotificationEntity("1", "id1", "Title", "Message", "Type", false)
        )
        coEvery { dataSource.getNotifications() } returns flowOf(entities)

        repository.getNotification().test {
            val firstItem = awaitItem()
            assert(firstItem is TasstyResponse.Loading)

            val secondItem = awaitItem()
            assert(secondItem is TasstyResponse.Success)
            val data = (secondItem as TasstyResponse.Success).data
            assertEquals(1, data?.size)
            assertEquals("Title", data?.first()?.title)

            awaitComplete()
        }
    }

    @Test
    fun `getNotification should emit Loading then Error when source throws exception`() = runTest {
        // Arrange
        val errorMessage = "Database Error"
        coEvery { dataSource.getNotifications() } returns flow {
            throw Exception(errorMessage)
        }

        // Act & Assert
        repository.getNotification().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val secondItem = awaitItem()
            assert(secondItem is TasstyResponse.Error)
            assertEquals(errorMessage, (secondItem as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `insertNotification should call datasource correctly`() = runTest {
        // Arrange
        val id = "123"
        val title = "Promo"
        coEvery { dataSource.insertNotification(any()) } just  Runs

        // Act
        repository.insertNotification(id, title, "Message", "Type")

        // Assert
        coVerify(exactly = 1) {
            dataSource.insertNotification(match {
                it.relatedId == id && it.title == title
            })
        }
    }

    @Test
    fun `markAsRead should call datasource`() = runTest {
        coEvery { dataSource.markAsRead(any()) } just Runs

        repository.markAsRead("id_test")

        coVerify(exactly = 1) { dataSource.markAsRead("id_test") }
    }

    @Test
    fun `deleteAllNotifications should return number of deleted rows from datasource`() = runTest {
        // Arrange
        val expectedDeletedRows = 5
        coEvery { dataSource.deleteAllNotifications() } returns expectedDeletedRows

        // Act
        val actualResult = repository.deleteAllNotifications()

        // Assert
        assertEquals(expectedDeletedRows, actualResult)

        coVerify(exactly = 1) { dataSource.deleteAllNotifications() }
    }
}