package com.example.core.repository

import android.content.Context
import android.net.Uri
import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.repository.ChatRepositoryImpl
import com.example.core.data.source.remote.datasource.ChatStreamDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.utils.toFile
import io.getstream.chat.android.models.Channel
import io.getstream.chat.android.models.ConnectionData
import io.getstream.chat.android.models.User
import io.getstream.result.Error
import io.getstream.result.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File

class ChatRepositoryTest {

    private val dataSource: ChatStreamDataSource = mockk()
    private val context: Context = mockk()

    private lateinit var repository: ChatRepositoryImpl

    val mockMeta = Meta(200, "Success", "OK", null)
    val errorMeta = Meta(500, "error", "Internal Server Error", null)

    @Before
    fun setup() {
        mockkStatic("com.example.core.utils.UriKt")
        repository = ChatRepositoryImpl(context, dataSource)
    }

    @After
    fun tearDown() {
        unmockkAll()
        unmockkStatic("com.example.core.utils.UriKt")
    }

    @Test
    fun `connectStreamUser - should emit Error immediately when token is empty`() = runTest {
        // Act & Assert
        repository.connectStreamUser("id", "name", "url", "", "user").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val secondItem = awaitItem()
            assert(secondItem is TasstyResponse.Error)
            assertEquals("Stream Token is missing", (secondItem as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `connectStreamUser - should emit Loading then Success when token is valid`() = runTest {
        // Arrange
        val userId = "user123"
        val token = "valid_token"
        // Mocking Result dari Stream SDK
        coEvery { dataSource.connectStreamUser(any(), token) } returns Result.Success(
            ConnectionData(User(id = userId),"connectionId")
        )

        // Act & Assert menggunakan Turbine
        repository.connectStreamUser(userId, "Jaein", "url", token, "admin").test {
            // Cek emisi pertama harus Loading
            val firstItem = awaitItem()
            assert(firstItem is TasstyResponse.Loading)

            // Cek emisi kedua harus Success
            val secondItem = awaitItem()
            assert(secondItem is TasstyResponse.Success)
            assertEquals("Connect Stream Success", (secondItem as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `connectStreamUser - should emit Loading then Error when Stream SDK returns failure`() = runTest {
        // Arrange
        val userId = "user123"
        val token = "wrong_token"
        val errorMessage = "Invalid Token"

        // Mocking Result.Failure dari Stream
        coEvery {
            dataSource.connectStreamUser(any(), token)
        } returns Result.Failure(Error.NetworkError(errorMessage,0))

        // Act & Assert
        repository.connectStreamUser(userId, "Jaein", "url", token, "admin").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val secondItem = awaitItem()
            assert(secondItem is TasstyResponse.Error)
            assertEquals(errorMessage, (secondItem as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `connectStreamUser - should emit Error when dataSource throws exception`() = runTest {
        // Arrange
        coEvery { dataSource.connectStreamUser(any(), any()) } throws RuntimeException("Connection Timeout")

        // Act & Assert
        repository.connectStreamUser("id", "name", "url", "token", "user").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val secondItem = awaitItem()
            assert(secondItem is TasstyResponse.Error)
            assertEquals("Connection Timeout", (secondItem as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `sendMessage - should emit Error immediately when toFile returns null`() = runTest {
        // Arrange
        val channelId = "chan_123"
        val mockUri = mockk<Uri>()

        every { any<Uri>().toFile(any()) } returns null

        // Act & Assert
        repository.sendMessage(channelId, "Test message", mockUri).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val errorItem = awaitItem() as TasstyResponse.Error
            assertEquals("File tidak ditemukan", errorItem.meta.message)
            assertEquals(0, errorItem.meta.code)

            awaitComplete()
        }

        coVerify(exactly = 0) { dataSource.uploadFile(any(), any(), any()) }
        coVerify(exactly = 0) { dataSource.sendMessage(any(), any(), any()) }
    }

    @Test
    fun `sendMessage - text only - should emit Loading then Success`() = runTest {
        val channelId = "chan_123"
        val text = "Halo, pesan ini tanpa gambar"

        coEvery { dataSource.sendMessage(channelId, text, emptyList())
        } returns Result.Success("message_id_888")

        repository.sendMessage(channelId, text, null).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val success = awaitItem() as TasstyResponse.Success
            assertEquals("message_id_888", success.data)

            awaitComplete()
        }

        coVerify(exactly = 0) { dataSource.uploadFile(any(), any(), any()) }
        coVerify(exactly = 1) { dataSource.sendMessage(any(), any(), any()) }
    }

    @Test
    fun `sendMessage - with image - should emit Loading Progress then Success  `() = runTest {
        val channelId = "chan_123"
        val mockUri = mockk<Uri>()
        val mockFile = mockk<File>()

        every { mockUri.toFile(any()) } returns mockFile

        coEvery {
            dataSource.uploadFile(eq(channelId), eq(mockFile), any())
        } answers {
            val progressCallback = thirdArg<(Float) -> Unit>()
            progressCallback(50f)
            progressCallback(100f)
            Result.Success("https://image-url.com")
        }

        coEvery {
            dataSource.sendMessage(eq(channelId), any(), any())
        } returns Result.Success("msg_with_img_id")

        repository.sendMessage(channelId, "Ada gambarnya", mockUri).test {
            assert(awaitItem() is TasstyResponse.Loading)

            // Progress 50%
            val progress1 = awaitItem() as TasstyResponse.Loading
            assertEquals(50f, progress1.progress)

            // Progress 100%
            val progress2 = awaitItem() as TasstyResponse.Loading
            assertEquals(100f, progress2.progress)

            // Final Success
            assert(awaitItem() is TasstyResponse.Success)
            awaitComplete()
        }

        coVerify {
            dataSource.sendMessage(any(), any(), match { it.firstOrNull()?.imageUrl == "https://image-url.com" })
        }
    }

    @Test
    fun `sendMessage - should emit Error and not send message when upload fails`() = runTest {
        // Arrange
        val channelId = "chan_123"
        val mockUri = mockk<Uri>()
        val mockFile = mockk<File>()
        val uploadErrorMessage = "Koneksi internet terputus saat upload"

        every { any<Uri>().toFile(any()) } returns mockFile

        coEvery {
            dataSource.uploadFile(eq(channelId), eq(mockFile), any())
        } returns Result.Failure(Error.NetworkError(uploadErrorMessage,0))

        // Act & Assert
        repository.sendMessage(channelId, "Test with image", mockUri).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val errorItem = awaitItem() as TasstyResponse.Error
            assertEquals(uploadErrorMessage, errorItem.meta.message)
            assertEquals(400, errorItem.meta.code)

            awaitComplete()
        }

        coVerify(exactly = 0) {
            dataSource.sendMessage(any(), any(), any())
        }
    }

    @Test
    fun `sendMessage - should emit Error when upload success but send message fails`() = runTest {
        // Arrange
        val channelId = "chan_123"
        val mockUri = mockk<Uri>()
        val mockFile = mockk<File>()
        val sendErrorMessage = "API Key tidak valid atau Channel diblokir"

        every { any<Uri>().toFile(any()) } returns mockFile

        coEvery {
            dataSource.uploadFile(eq(channelId), eq(mockFile), any())
        } returns Result.Success("https://tassty-storage.com/img.jpg")

        coEvery {
            dataSource.sendMessage(eq(channelId), any(), any())
        } returns Result.Failure(Error.NetworkError(sendErrorMessage,0))

        // Act & Assert
        repository.sendMessage(channelId, "Makan yuk!", mockUri).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val errorItem = awaitItem() as TasstyResponse.Error
            assertEquals(sendErrorMessage, errorItem.meta.message)
            assertEquals(400, errorItem.meta.code)

            awaitComplete()
        }

        coVerify(exactly = 1) {
            dataSource.uploadFile(eq(channelId), eq(mockFile), any())
        }
        coVerify(exactly = 1) {
            dataSource.sendMessage(
                channelId = eq(channelId),
                text = "Makan yuk!",
                attachments = match { attachments ->
                    attachments.size == 1 &&
                            attachments.first().imageUrl == "https://tassty-storage.com/img.jpg" &&
                            attachments.first().type == "image"
                }
            )
        }
    }

    @Test
    fun `getChatChannels - should emit Loading then Success with mapped data`() = runTest {
        // Arrange
        val currentUserId = "jaein_123"
        val mockStreamChannel = Channel(id = "chan_1")
        val expected = mockStreamChannel.toDomain(currentUserId)

        every { dataSource.getCurrentUserId() } returns currentUserId
        every { dataSource.watchChannels() } returns flowOf(listOf(mockStreamChannel))

        // Act & Assert
        repository.getChatChannels().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Success
            assertEquals(200, result.meta.code)
            assertEquals(listOf(expected), result.data)

            awaitComplete()
        }
    }

    @Test
    fun `getChatChannels - should emit Loading then Error when datasource throws`() = runTest {
        val currentUserId = "jaein_123"
        val exception = RuntimeException("Fetch Error")

        every { dataSource.getCurrentUserId() } returns currentUserId
        every { dataSource.watchChannels() } returns flow { throw exception }

        repository.getChatChannels().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error
            assertEquals(500, result.meta.code)
            assertEquals("Error", result.meta.status)
            assertEquals("Fetch Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `deleteChannel should emit Loading then Success`() = runTest {
        val channelId = "channel_1"
        coEvery { dataSource.deleteChannel(channelId)} returns Result.Success(Channel(id=channelId))

        repository.deleteChannel(channelId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Success

            assertEquals("Success Delete Channel", result.data)
            assertEquals(200, result.meta.code)
            assertEquals("Success", result.meta.status)

            awaitComplete()
        }
    }

    @Test
    fun `deleteChannel should emit Loading then Error when delete fails`() = runTest {
        val channelId = "channel_1"
        coEvery{ dataSource.deleteChannel(channelId) } returns
                Result.Failure(Error.NetworkError("Network Error",500))

        repository.deleteChannel(channelId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem() as TasstyResponse.Error

            assertEquals(500, result.meta.code)
            assertEquals("error", result.meta.status)
            assertEquals("Network Error", result.meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getOtherUser should emit user from datasource`() = runTest {
        // Arrange
        val channelId = "channel_1"
        val expectedUser = User(
            id = "user_1",
            name = "Jaein"
        )

        every { dataSource.watchOtherUser(channelId) } returns flowOf(expectedUser)

        // Act & Assert
        repository.getOtherUser(channelId).test {
            val result = awaitItem()

            assertEquals(expectedUser, result)

            awaitComplete()
        }
    }

    @Test
    fun `getOtherUser should propagate exception`() = runTest {
        val channelId = "channel_1"

        every { dataSource.watchOtherUser(channelId) } returns flow {
            throw RuntimeException("Error")
        }

        repository.getOtherUser(channelId).test {
            val error = awaitError()

            assertEquals("Error", error.message)
        }
    }
}