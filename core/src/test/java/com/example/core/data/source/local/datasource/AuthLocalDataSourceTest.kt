package com.example.core.data.source.local.datasource

import com.example.core.data.model.AuthStatus
import com.example.core.data.source.local.datastore.AuthDataStore
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthLocalDataSourceTest {

    private val authDataStore: AuthDataStore = mockk()
    private val mockAuthStatus = mockk<AuthStatus>()

    private lateinit var dataSource: AuthLocalDataSource

    @Before
    fun setup() {
        dataSource = AuthLocalDataSource(authDataStore)
    }

    @Test
    fun `getAccessToken - when token exists - should return accessToken string`() = runTest {
        // Arrange
        val expectedToken = "tassty_secret_token_123"

        every { mockAuthStatus.accessToken } returns expectedToken
        every { authDataStore.authStatus } returns flowOf(mockAuthStatus)

        // Act
        val actualToken = dataSource.getAccessToken()

        // Assert
        assertEquals(expectedToken, actualToken)
    }

    @Test
    fun `getAccessToken - when token is null - should return null`() = runTest {
        // Arrange
        every { mockAuthStatus.accessToken } returns null
        every { authDataStore.authStatus } returns flowOf(mockAuthStatus)

        // Act
        val actualToken = dataSource.getAccessToken()

        // Assert
        assertNull(actualToken)
    }

    @Test
    fun `getAccessToken - when DataStore is empty - should return null`() = runTest {
        every { authDataStore.authStatus } returns flowOf()

        // Act
        val actualToken = dataSource.getAccessToken()

        // Assert
        assertNull(actualToken)
    }

}