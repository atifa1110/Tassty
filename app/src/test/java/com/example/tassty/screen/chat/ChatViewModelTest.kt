package com.example.tassty.screen.chat

import app.cash.turbine.test
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.DeleteAllNotificationsUseCase
import com.example.core.domain.usecase.DeleteChatChannelUseCase
import com.example.core.domain.usecase.GetChatListChannelUseCase
import com.example.core.domain.usecase.GetNotificationsUseCase
import com.example.core.domain.usecase.MarkNotificationReadUseCase
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.utils.DataDummy
import com.example.tassty.utils.awaitState
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ChatViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val getChatListChannelUseCase: GetChatListChannelUseCase = mockk()
    private val deleteChatChannelUseCase: DeleteChatChannelUseCase = mockk()
    private val getNotificationsUseCase: GetNotificationsUseCase = mockk()
    private val markNotificationReadUseCase: MarkNotificationReadUseCase = mockk()
    private val deleteAllNotificationsUseCase: DeleteAllNotificationsUseCase = mockk()

    private lateinit var viewModel: ChatViewModel

    @Before
    fun setup(){

        every { getChatListChannelUseCase() } returns flowOf( DataDummy.chatResponse)
        every { getNotificationsUseCase() } returns flowOf(DataDummy.notificationResponse)

        viewModel = ChatViewModel(getChatListChannelUseCase,deleteChatChannelUseCase,
            getNotificationsUseCase,markNotificationReadUseCase, deleteAllNotificationsUseCase)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getChatListChannelUseCase emits success, ui state should update best seller menu state wit data correctly`() = runTest {
        val successFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.chatResponse)
        }

        every { getChatListChannelUseCase() } returns successFlow

        viewModel = ChatViewModel(getChatListChannelUseCase,deleteChatChannelUseCase,
            getNotificationsUseCase,markNotificationReadUseCase, deleteAllNotificationsUseCase)

        viewModel.uiState.test {
            awaitItem()

            val loadingState = awaitState { state ->
                state.chats.isLoading
            }
            assertTrue(loadingState.chats.isLoading)

            advanceUntilIdle()

            val successState = awaitState { state ->
                state.chats.data?.size == 2
            }
            assertFalse(successState.chats.isLoading)
            assertEquals(2, successState.chats.data?.size)

            coVerify(atLeast = 1){ getChatListChannelUseCase() }

            cancelAndIgnoreRemainingEvents()
        }

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getChatListChannelUseCase emits error, ui state should update best seller menu state with error message`() = runTest {
        val errorFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        every { getChatListChannelUseCase() } returns errorFlow

        viewModel = ChatViewModel(getChatListChannelUseCase,deleteChatChannelUseCase,
            getNotificationsUseCase,markNotificationReadUseCase, deleteAllNotificationsUseCase)

        viewModel.uiState.test {
            awaitItem()

            val loadingState = awaitState { state ->
                state.chats.isLoading
            }
            assertTrue(loadingState.chats.isLoading)

            advanceUntilIdle()

            val errorState = awaitState { state ->
                state.chats.errorMessage!= null
            }
            assertFalse(errorState.chats.isLoading)
            assertEquals("Network Error", errorState.chats.errorMessage)

            coVerify(atLeast = 1){ getChatListChannelUseCase() }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getNotificationsUseCase emits success, ui state should update best seller menu state wit data correctly`() = runTest {
        val successFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.notificationResponse)
        }

        every { getNotificationsUseCase() } returns successFlow

        viewModel = ChatViewModel(getChatListChannelUseCase,deleteChatChannelUseCase,
            getNotificationsUseCase,markNotificationReadUseCase, deleteAllNotificationsUseCase)

        viewModel.uiState.test {
            awaitItem()

            val loadingState = awaitState { state ->
                state.notifications.isLoading
            }
            assertTrue(loadingState.notifications.isLoading)

            advanceUntilIdle()

            val successState = awaitState { state ->
                state.notifications.data?.size == 3
            }
            assertFalse(successState.notifications.isLoading)
            assertEquals(3, successState.notifications.data?.size)

            coVerify(atLeast = 1){ getNotificationsUseCase() }

            cancelAndIgnoreRemainingEvents()
        }

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getNotificationsUseCase emits error, ui state should update best seller menu state with error message`() = runTest {
        val errorFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        every { getNotificationsUseCase() } returns errorFlow

        viewModel = ChatViewModel(getChatListChannelUseCase,deleteChatChannelUseCase,
            getNotificationsUseCase,markNotificationReadUseCase, deleteAllNotificationsUseCase)

        viewModel.uiState.test {
            awaitItem()

            val loadingState = awaitState { state ->
                state.notifications.isLoading
            }
            assertTrue(loadingState.notifications.isLoading)

            advanceUntilIdle()

            val errorState = awaitState { state ->
                state.notifications.errorMessage!= null
            }
            assertFalse(errorState.chats.isLoading)
            assertEquals("Network Error", errorState.notifications.errorMessage)

            coVerify(atLeast = 1){ getNotificationsUseCase() }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onSelectedTab is triggered, it should update selected tab in ui state`() = runTest{

    }

    @Test
    fun `when onSelectedChat is triggered, it should set selectedChat and show delete chat sheet`() = runTest{

    }

    @Test
    fun `when onNotificationClick is triggered, it should mark notification as read`() = runTest{

    }

    @Test
    fun `when onDismissDelete is triggered, it should hide delete notification sheet`() = runTest{

    }

    @Test
    fun `when onDismissDeleteChat is triggered, it should clear selected chat, hide delete chat sheet, and reset revealed chat ids`() = runTest{

    }
}