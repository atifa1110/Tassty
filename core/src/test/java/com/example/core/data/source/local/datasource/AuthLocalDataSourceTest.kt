package com.example.core.data.source.local.datasource

import com.example.core.data.model.AppSession
import com.example.core.data.source.local.datastore.AppSessionDataStore

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthLocalDataSourceTest {

    private val authDataStore: AppSessionDataStore = mockk()
    private val mockAuthStatus = mockk<AppSession>()

    private lateinit var dataSource: AuthLocalDataSource

    @Before
    fun setup() {
        dataSource = AuthLocalDataSource(authDataStore)
    }

    @Test
    fun `getAccessToken - when token exists - should return accessToken string`() = runTest {
        // Arrange
        val expectedToken = "tassty_secret_token_123"

        every { mockAuthStatus.tokens.accessToken } returns expectedToken
        every { authDataStore.appSession } returns flowOf(mockAuthStatus)

        // Act
        val actualToken = dataSource.getAccessToken()

        // Assert
        assertEquals(expectedToken, actualToken)
    }

    @Test
    fun `getAccessToken - when token is null - should return null`() = runTest {
        // Arrange
        every { mockAuthStatus.tokens.accessToken } returns null
        every { authDataStore.appSession } returns flowOf(mockAuthStatus)

        // Act
        val actualToken = dataSource.getAccessToken()

        // Assert
        assertNull(actualToken)
    }

    @Test
    fun `getAccessToken - when DataStore is empty - should return null`() = runTest {
        every { authDataStore.appSession } returns flowOf()

        // Act
        val actualToken = dataSource.getAccessToken()

        // Assert
        assertNull(actualToken)
    }

}