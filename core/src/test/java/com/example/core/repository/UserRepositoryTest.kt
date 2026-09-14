package com.example.core.repository

import android.content.Context
import android.net.Uri
import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.CardUserDto
import com.example.core.data.model.ProfileDto
import com.example.core.data.model.SetupDto
import com.example.core.data.model.UserAddressDto
import com.example.core.data.model.UserDto
import com.example.core.data.repository.UserRepositoryImpl
import com.example.core.data.source.local.datastore.AuthDataStore
import com.example.core.data.source.remote.datasource.UserNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.request.AddressRequest
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class UserRepositoryTest {

    private val userNetwork: UserNetworkDataSource = mockk()
    private val dataSource: AuthDataStore = mockk(relaxed = true)
    private lateinit var repository: UserRepositoryImpl

    private val mockMeta = Meta(200, "success", "Success", null)
    private val errorMeta = Meta(500, "error", "Internal Server Error", null)

    private val mockUserAddress = listOf(
        UserAddressDto(
            id="ADD-001",
            userId = "USER-001",
            fullAddress = "",
            addressName = "",
            addressType = "PERSONAL",
            latitude = 0.0,
            longitude = 0.0
        )
    )
    @Before
    fun setup() {
        repository = UserRepositoryImpl(userNetwork,dataSource)
    }


    @Test
    fun `getUserAddress - when success - should emit loading then success message`() = runTest {
        val expectedDomain = mockUserAddress.map { it.toDomain() }
        coEvery { userNetwork.getUserAddress() } returns
                TasstyResponse.Success(mockUserAddress, mockMeta)

        repository.getUserAddress().test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals(expectedDomain, result.data)
            awaitComplete()
        }
    }

    @Test
    fun `getUserAddress - when error - should emit loading then error`() = runTest {
        coEvery { userNetwork.getUserAddress() } returns TasstyResponse.Error(errorMeta)

        repository.getUserAddress().test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `deleteUserAddress - when success - should emit loading then success message`() = runTest {
        coEvery { userNetwork.deleteUserAddress("ADD-001") } returns
                TasstyResponse.Success(Unit, mockMeta)

        repository.deleteUserAddress("ADD-001").test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals("Success", result.data)
            awaitComplete()
        }
    }

    @Test
    fun `deleteUserAddress - when error - should emit loading then error`() = runTest {
        coEvery { userNetwork.deleteUserAddress("ADD-001") } returns
                TasstyResponse.Error(errorMeta)

        repository.deleteUserAddress("ADD-001").test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `createUserAddress - when success - should emit loading then success message`() = runTest {
        val request = AddressRequest("","","",0.0,0.0,"")
        coEvery { userNetwork.createUserAddress(request) } returns
                    TasstyResponse.Success(Unit, mockMeta)

            repository.createUserAddress(request).test {
                assert(awaitItem() is TasstyResponse.Loading)
                val result = awaitItem() as TasstyResponse.Success
                assertEquals("Success", result.data)
                awaitComplete()
            }
        }

    @Test
    fun `createUserAddress - when error - should emit loading then error`() = runTest {
        val request = AddressRequest("","","",0.0,0.0,"")
        coEvery { userNetwork.createUserAddress(request) } returns
                TasstyResponse.Error(errorMeta)

        repository.createUserAddress(request).test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `getUserProfile - when success - should emit loading then success message`() = runTest {
        val mockUser = UserDto(id = "USER-001", name = "User", email = "", profileImage = "", categoryIds = listOf())
        val expectedDomain = mockUser.toDomain()
        coEvery { userNetwork.getUserProfile() } returns TasstyResponse.Success(mockUser, mockMeta)

        repository.getUserProfile().test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals(expectedDomain, result.data)
            awaitComplete()
        }
    }

    @Test
    fun `getUserProfile - when error - should emit loading then error`() = runTest {
        coEvery { userNetwork.getUserProfile() } returns TasstyResponse.Error(errorMeta)

        repository.getUserProfile().test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `updateUserProfile - when success - should emit loading then success message`() = runTest {
        val mockUser = ProfileDto(name = "", profileImage = "")
        val mockContext = mockk<Context>()
        coEvery { userNetwork.updateUserProfile(any(),any(),any())} returns TasstyResponse.Success(mockUser, mockMeta)

        repository.updateUserProfile("", Uri.EMPTY, mockContext).test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals("Success", result.data)
            awaitComplete()
        }
    }

    @Test
    fun `updateUserProfile - when error - should emit loading then error`() = runTest {
        val mockContext = mockk<Context>()
        coEvery { userNetwork.updateUserProfile(any(),any(),any()) } returns TasstyResponse.Error(errorMeta)

        repository.updateUserProfile("", Uri.EMPTY, mockContext).test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `getSetupIntentSecret - when success - should emit loading then success message`() = runTest {
        val mockClient = SetupDto(clientSecret = "client")
        coEvery { userNetwork.createSetupIntent() } returns TasstyResponse.Success(mockClient, mockMeta)

        repository.getSetupIntentSecret().test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals("client", result.data)
            awaitComplete()
        }
    }

    @Test
    fun `getSetupIntentSecret - when error - should emit loading then error`() = runTest {
        coEvery { userNetwork.createSetupIntent() } returns TasstyResponse.Error(errorMeta)

        repository.getSetupIntentSecret().test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `saveCardInfo - when success - should emit loading then success message`() = runTest {
        coEvery { userNetwork.saveCardToBackend(any(),any(),any()) }returns TasstyResponse.Success(Unit, mockMeta)

        repository.saveCardInfo("","","").test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals("Success", result.meta.message)
            awaitComplete()
        }
    }

    @Test
    fun `saveCardInfo - when error - should emit loading then error`() = runTest {
        coEvery { userNetwork.saveCardToBackend(any(),
            any(),any()) } returns TasstyResponse.Error(errorMeta)

        repository.saveCardInfo("id","pink","pattern-1").test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `getUserCard - when success - should emit loading then success message`() = runTest {
        val mockCard= listOf(
            CardUserDto(
                id="Card", stripeId = "stripe", cardBrand = "brand", cardholderName = "card",
                maskedNumber = "", expYear = 10, expMonth = 9,
                themeColor = "", status = "", themeBackground = "background"
            )
        )
        val expectedDomain = mockCard.map { it.toDomain() }
        coEvery { userNetwork.getUserCard() } returns TasstyResponse.Success(mockCard, mockMeta)

        repository.getUserCard().test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals(expectedDomain, result.data)
            awaitComplete()
        }
    }

    @Test
    fun `getUserCard - when error - should emit loading then error`() = runTest {
        coEvery { userNetwork.getUserCard() } returns TasstyResponse.Error(errorMeta)

        repository.getUserCard().test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `deleteUserCard - when success - should emit loading then success message`() = runTest {
        coEvery { userNetwork.deleteUserCard("CARD-001") } returns
                TasstyResponse.Success(Unit, mockMeta)

        repository.deleteUserCard("CARD-001").test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals("Success", result.data)
            awaitComplete()
        }
    }

    @Test
    fun `deleteUserCard - when error - should emit loading then error`() = runTest {
        coEvery { userNetwork.deleteUserCard("CARD-001") } returns
                TasstyResponse.Error(errorMeta)

        repository.deleteUserCard("CARD-001").test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }
}