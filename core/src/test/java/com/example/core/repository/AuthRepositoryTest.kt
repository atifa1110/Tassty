package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.mapper.toDomainOtp
import com.example.core.data.model.AuthDto
import com.example.core.data.model.AuthStatus
import com.example.core.data.repository.AuthRepositoryImpl
import com.example.core.data.source.local.datastore.AuthDataStore
import com.example.core.data.source.remote.datasource.AuthNetworkDataSource
import com.example.core.data.source.remote.datasource.ChatStreamDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.AddressType
import com.example.core.domain.model.UserAddress
import io.mockk.Ordering
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class AuthRepositoryTest {
    private val chatStream: ChatStreamDataSource = mockk(relaxed = true)
    private val authNetwork: AuthNetworkDataSource = mockk()
    private val authDataStore: AuthDataStore = mockk(relaxed = true)
    private lateinit var repository: AuthRepositoryImpl

    private val mockAuth = AuthDto(
        userId = "user123", email = "test@mail.com", name = "Luna",
        role = "USER", profileImage = "", addressName = "", accessToken = "access",
        refreshToken = "refresh", streamToken = "stream", expiresIn = 300, resendAvailableIn = 60
    )
    private val mockAddress = UserAddress(
        id = "Add-001",
        fullAddress = "",
        addressType = AddressType.PERSONAL,
        addressName = "",
        latitude = 0.0,
        longitude = 0.0,
        landmarkDetail = "",
        isPrimary = true
    )
    private val mockList = listOf("CUS-001", "CUS-002")

    @Before
    fun setup() {
        repository = AuthRepositoryImpl(chatStream, authNetwork, authDataStore)
    }

    @Test
    fun `register - when success - should loading, update dataStore and emit success`() = runTest {
        val mockResponse = TasstyResponse.Success(
            data = mockAuth,
            meta = Meta(200, "success", "Success", null)
        )
        coEvery { authNetwork.register(any(), any(), any(), any()) } returns mockResponse

        val expectedDomain = mockAuth.toDomainOtp()

        repository.register("test@mail.com", "pass123", "Luna", "user").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Success
            assertEquals(expectedDomain, result.data)
            assertEquals(300, result.data?.expireIn)
            assertEquals(60, result.data?.resendAvailableIn)
            assertNotNull(result.data)

            coVerify { authDataStore.updateAuthStatus(any()) }

            awaitComplete()
        }
    }

    @Test
    fun `register - when error - should loading and emit error message`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(404, "error", "Internal Server Error", null)
        )
        coEvery { authNetwork.register(any(), any(), any(), any()) } returns mockResponse

        repository.register("test@mail.com", "pass123", "Luna", "user").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `verify email otp - when success - should loading, update dataStore and emit success`() =
        runTest {
            val mockResponse = TasstyResponse.Success(
                data = mockAuth,
                meta = Meta(200, "success", "Success", null)
            )
            coEvery { authNetwork.verifyEmailOtp(any(), any()) } returns mockResponse

            repository.verifyEmailOtp("test@mail.com", "123456").test {
                assert(awaitItem() is TasstyResponse.Loading)

                val result = awaitItem() as TasstyResponse.Success
                assertEquals("Success", result.data)
                assertNotNull(result.data)

                coVerify { authDataStore.updateAuthStatus(any()) }

                awaitComplete()
            }
        }

    @Test
    fun `verify email otp - when error - should loading and emit error message`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(404, "error", "Internal Server Error", null)
        )
        coEvery { authNetwork.verifyEmailOtp(any(), any()) } returns mockResponse

        repository.verifyEmailOtp("test@mail.com", "123456").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `resend email otp - when success - should loading, update dataStore and emit success`() =
        runTest {
            val mockResponse = TasstyResponse.Success(
                data = mockAuth,
                meta = Meta(200, "success", "Success", null)
            )
            coEvery { authNetwork.resendEmailOtp(any()) } returns mockResponse

            repository.resendEmailOtp("test@mail.com").test {
                assert(awaitItem() is TasstyResponse.Loading)

                val result = awaitItem() as TasstyResponse.Success
                assertEquals("Success", result.data)
                assertNotNull(result.data)
                awaitComplete()
            }
        }

    @Test
    fun `resend email otp - when error - should loading and emit error message`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(404, "error", "Internal Server Error", null)
        )
        coEvery { authNetwork.resendEmailOtp(any()) } returns mockResponse

        repository.resendEmailOtp("test@mail.com").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `setup account - when success - should loading, update dataStore and emit success`() =
        runTest {
            val mockResponse = TasstyResponse.Success(
                data = mockAuth,
                meta = Meta(200, "success", "Success", null)
            )

            coEvery { authNetwork.setupAccount(any()) } returns mockResponse

            repository.setupAccount(mockAddress, mockList).test {
                assert(awaitItem() is TasstyResponse.Loading)

                val result = awaitItem() as TasstyResponse.Success
                assertEquals("Success", result.data)
                assertNotNull(result.data)

                coVerify { authDataStore.updateAuthStatus(any()) }

                awaitComplete()
            }
        }

    @Test
    fun `setup account - when error - should loading and emit error message`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(404, "error", "Internal Server Error", null)
        )
        coEvery { authNetwork.setupAccount(any()) } returns mockResponse

        repository.setupAccount(mockAddress, mockList).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `login - when success - should loading, update dataStore and emit success`() = runTest {
        val mockResponse = TasstyResponse.Success(
            data = mockAuth,
            meta = Meta(200, "success", "Success", null)
        )

        coEvery { authNetwork.login(any(), any()) } returns mockResponse

        repository.login("test@mail.com", "pass123").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Success
            assertEquals("Success", result.data)
            assertNotNull(result.data)

            coVerify { authDataStore.updateAuthStatus(any()) }

            awaitComplete()
        }
    }

    @Test
    fun `login - when error - should loading and emit error message`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(404, "error", "Internal Server Error", null)
        )
        coEvery { authNetwork.login(any(), any()) } returns mockResponse

        repository.login("test@mail.com", "pass123").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `refreshToken - when token is null or blank - should emit error 400`() = runTest {
        val emptyStatus = AuthStatus(refreshToken = "")
        every { authDataStore.authStatus } returns flowOf(emptyStatus)

        repository.refreshToken().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val errorResult = awaitItem() as TasstyResponse.Error
            assertEquals(400, errorResult.meta.code)

            coVerify(exactly = 0) { authNetwork.refreshToken(any()) }

            awaitComplete()
        }
    }

    @Test
    fun `refresh token - when success - should loading, update dataStore and emit success`() =
        runTest {
            val mockResponse = TasstyResponse.Success(
                data = mockAuth,
                meta = Meta(200, "success", "Success", null)
            )
            val refreshStatus = AuthStatus(refreshToken = "token")
            every { authDataStore.authStatus } returns flowOf(refreshStatus)
            coEvery { authNetwork.refreshToken(any()) } returns mockResponse

            repository.refreshToken().test {
                assert(awaitItem() is TasstyResponse.Loading)

                val result = awaitItem() as TasstyResponse.Success
                assertEquals("Success", result.data)
                assertNotNull(result.data)

                coVerify { authDataStore.updateAuthStatus(any()) }

                awaitComplete()
            }
        }

    @Test
    fun `refresh token - when error - should loading and emit error message`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(404, "error", "Internal Server Error", null)
        )
        val refreshStatus = AuthStatus(refreshToken = "token")
        every { authDataStore.authStatus } returns flowOf(refreshStatus)
        coEvery { authNetwork.refreshToken(any()) } returns mockResponse

        repository.refreshToken().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `forgot password - when success - should loading, update dataStore and emit success`() =
        runTest {
            val mockResponse = TasstyResponse.Success(
                data = mockAuth,
                meta = Meta(200, "success", "Success", null)
            )

            val expectDomain = mockAuth.toDomainOtp()
            coEvery { authNetwork.forgotPassword(any()) } returns mockResponse

            repository.forgotPassword("test@mail.com").test {
                assert(awaitItem() is TasstyResponse.Loading)

                val result = awaitItem() as TasstyResponse.Success
                assertEquals(expectDomain, result.data)
                assertEquals(300, result.data?.expireIn)
                assertEquals(60, result.data?.resendAvailableIn)
                assertNotNull(result.data)

                coVerify { authDataStore.updateAuthStatus(any()) }

                awaitComplete()
            }
        }

    @Test
    fun `forgot password - when error - should loading and emit error message`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(404, "error", "Internal Server Error", null)
        )

        coEvery { authNetwork.forgotPassword(any()) } returns mockResponse

        repository.forgotPassword("test@mail.com").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `verify reset  otp - when success - should loading, update dataStore and emit success`() = runTest {
            val mockResponse = TasstyResponse.Success(
                data = mockAuth,
                meta = Meta(200, "success", "Success", null)
            )
            coEvery { authNetwork.verifyResetOtp(any(), any()) } returns mockResponse

            repository.verifyResetOtp("test@mail.com", "123456").test {
                assert(awaitItem() is TasstyResponse.Loading)

                val result = awaitItem() as TasstyResponse.Success
                assertEquals("Success", result.data)
                assertNotNull(result.data)

                coVerify { authDataStore.updateAuthStatus(any()) }

                awaitComplete()
            }
        }

    @Test
    fun `verify reset  otp - when error - should loading and emit error message`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(404, "error", "Internal Server Error", null)
        )
        coEvery { authNetwork.verifyResetOtp(any(), any()) } returns mockResponse

        repository.verifyResetOtp("test@mail.com", "123456").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `reset password - when success - should loading, update dataStore and emit success`() = runTest {
        val mockResponse = TasstyResponse.Success(
            data = Unit,
            meta = Meta(200, "success", "Success", null)
        )
        coEvery { authNetwork.resetPassword(any()) } returns mockResponse

        repository.resetPassword("123456").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Success
            assertEquals("Success", result.data)
            assertNotNull(result.data)

            awaitComplete()
        }
    }

    @Test
    fun `reset password - when error - should loading and emit error message`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(200, "success", "Success", null)
        )
        coEvery { authNetwork.resetPassword(any()) } returns mockResponse

        repository.resetPassword( "123456").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `logout - when api success - should cleanup all resources and emit success`() = runTest {
        val mockResponse = TasstyResponse.Success(
            data = Unit,
            meta = Meta(200, "success", "Success", null)
        )
        coEvery { authNetwork.logout() } returns mockResponse

        repository.logout().test {
                awaitItem()
                awaitItem()

                coVerify(exactly = 1) { chatStream.removeAllDevices() }
                coVerify(exactly = 1) { authNetwork.logout() }
                coVerify(exactly = 1) { chatStream.disconnect() }
                coVerify(exactly = 1) { authDataStore.logout() }

            awaitComplete()
        }
    }

    @Test
    fun `logout - when api error - should still cleanup local resources and emit error`() = runTest {
        val mockResponse = TasstyResponse.Error(
            meta = Meta(200, "success", "Success", null)
        )
        coEvery { authNetwork.logout() } returns mockResponse

        repository.logout().test {
            assert(awaitItem() is TasstyResponse.Loading)

            assert(awaitItem() is TasstyResponse.Error)

            coVerify { chatStream.disconnect() }
            coVerify { authDataStore.logout() }

            awaitComplete()
        }
    }
}