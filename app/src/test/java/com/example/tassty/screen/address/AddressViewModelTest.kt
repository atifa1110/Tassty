package com.example.tassty.screen.address

import app.cash.turbine.test
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.DeleteUserAddressUseCase
import com.example.core.domain.usecase.GetUserAddressUseCase
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.util.UserData
import com.example.tassty.utils.DataDummy
import com.example.tassty.utils.awaitState
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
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


class AddressViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val getUserAddressUseCase: GetUserAddressUseCase = mockk()
    private val deleteUserAddressUseCase : DeleteUserAddressUseCase= mockk()

    private lateinit var viewModel: AddressViewModel

    private val addressResponseFlow = MutableStateFlow(DataDummy.addressResponse)

    @Before
    fun setup(){
        every { getUserAddressUseCase() } returns addressResponseFlow
        viewModel = AddressViewModel(getUserAddressUseCase,deleteUserAddressUseCase)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getUserAddressUseCase emits success, ui state should update address user state with data correctly`() = runTest {
        val addressCustomFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.addressResponse)
        }

        every { getUserAddressUseCase() } returns addressCustomFlow

        viewModel = AddressViewModel(getUserAddressUseCase,deleteUserAddressUseCase)

        viewModel.uiState.test {
            awaitItem()

            val loadingState = awaitState{ state ->
                state.addressResource.isLoading
            }
            assertTrue(loadingState.addressResource.isLoading)

            advanceUntilIdle()

            val successState = awaitState { state ->
                state.addressResource.data?.size == 2
            }
            assertFalse(successState.addressResource.isLoading)
            assertEquals(2, successState.addressResource.data?.size)

            coVerify(atLeast = 1){ getUserAddressUseCase() }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when getUserAddressUseCase emits error, ui state should update address user state with error message`() = runTest {
        val addressCustomFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        every { getUserAddressUseCase() } returns addressCustomFlow

        viewModel = AddressViewModel(getUserAddressUseCase,deleteUserAddressUseCase)

        viewModel.uiState.test {
            awaitItem()

            val loadingState = awaitState{ state ->
                state.addressResource.isLoading
            }
            assertTrue(loadingState.addressResource.isLoading)

            advanceUntilIdle()

            val errorState = awaitState { state ->
                state.addressResource.errorMessage!= null
            }
            assertFalse(errorState.addressResource.isLoading)
            assertEquals("Network Error", errorState.addressResource.errorMessage)

            coVerify(atLeast = 1){ getUserAddressUseCase() }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onTabSelected is called, uiState should update selectedTab and filter addresses by addressType`() = runTest {
        val targetTab = AddressTab.PERSONAL

        viewModel.uiState.test {
            val initialState = awaitState { state -> state.addressResource.data?.size == 2 }
            assertEquals(AddressTab.ALL, initialState.selectedTab)
            assertEquals(2, initialState.addressResource.data?.size)

            viewModel.onTabSelected(targetTab)

            val filteredState = awaitState { state -> state.selectedTab == targetTab }
            assertEquals(targetTab, filteredState.selectedTab)
            assertTrue(
                filteredState.addressResource.data?.all { it.addressType == targetTab.type } == true
            )

            viewModel.onTabSelected(AddressTab.ALL)

            val resetState = awaitState { state ->
                state.selectedTab == AddressTab.ALL && state.addressResource.data?.size == 2
            }
            assertEquals(AddressTab.ALL, resetState.selectedTab)
            assertEquals(2, resetState.addressResource.data?.size)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onRevealChange sets isSwipeActionVisible true for specified address`() = runTest{
        val addressIdSwipe = UserData.addresses[0].id
        val addressAnotherIdSwipe = UserData.addresses[1].id

        viewModel.uiState.test {
            val initialState = awaitState { state ->
                state.addressResource.data?.size == 2
            }
            assertFalse(initialState.addressResource.data?.find { it.id == addressIdSwipe }?.isSwipeActionVisible == true)
            assertFalse(initialState.addressResource.data?.find { it.id == addressAnotherIdSwipe }?.isSwipeActionVisible == true)

            viewModel.onRevealChange(addressId = addressIdSwipe, isRevealed = true)

            val revealedState = awaitState { state ->
                state.addressResource.data?.find { it.id == addressIdSwipe }?.isSwipeActionVisible == true
            }

            assertTrue(revealedState.addressResource.data?.find { it.id == addressIdSwipe }?.isSwipeActionVisible == true)
            assertFalse(revealedState.addressResource.data?.find { it.id == addressAnotherIdSwipe }?.isSwipeActionVisible == true)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onRevealChange sets isSwipeActionVisible false for specified address`() = runTest{
        val addressIdSwipe = UserData.addresses[0].id
        viewModel.uiState.test {
            val initialState = awaitState { state ->
                state.addressResource.data?.size == 2
            }

            assertFalse(initialState.addressResource.data?.find { it.id == addressIdSwipe }?.isSwipeActionVisible == true)

            viewModel.onRevealChange(addressId = addressIdSwipe, isRevealed = true)

            val revealedState = awaitState { state ->
                state.addressResource.data?.find { it.id == addressIdSwipe }?.isSwipeActionVisible == true
            }

            assertTrue(revealedState.addressResource.data?.find { it.id == addressIdSwipe }?.isSwipeActionVisible == true)

            viewModel.onRevealChange(addressId = addressIdSwipe, isRevealed = false)

            val hiddenState = awaitState { state ->
                state.addressResource.data?.find { it.id == addressIdSwipe }?.isSwipeActionVisible == false
            }
            assertFalse(hiddenState.addressResource.data?.find { it.id == addressIdSwipe }?.isSwipeActionVisible == true)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onSelectedCard is called, should show delete sheet and set selected address`() = runTest {
        val targetAddressId = UserData.addresses[0].id

        viewModel = AddressViewModel(getUserAddressUseCase,deleteUserAddressUseCase)

        viewModel.uiState.test {
            awaitState { state -> state.addressResource.data?.size == 2 }

            viewModel.onSelectedAddress(targetAddressId)

            val selectedState = awaitState { state ->
                state.isDeleteCardSheetVisible && state.selectedAddress == targetAddressId
            }

            assertTrue(selectedState.isDeleteCardSheetVisible)
            assertEquals(targetAddressId, selectedState.selectedAddress)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when handleDeleteAddressById success, card should be removed from list and show success message`() = runTest {
        val targetAddressId = UserData.addresses[0].id
        val errorMessage = "Card deleted successfully"

        every { deleteUserAddressUseCase(addressId = targetAddressId) } returns flowOf(DataDummy.cardDeleteeResponse)

        viewModel = AddressViewModel(getUserAddressUseCase,deleteUserAddressUseCase)

        viewModel.uiState.test {
            val initialState = awaitState { state -> state.addressResource.data?.size == 2 }
            assertEquals(2, initialState.addressResource.data?.size)

            viewModel.onSelectedAddress(targetAddressId)

            val selected = awaitState {
                    state -> state.isDeleteCardSheetVisible &&
                    state.selectedAddress == targetAddressId
            }

            assertEquals(targetAddressId, selected.selectedAddress)
            assertTrue(selected.isDeleteCardSheetVisible)

            viewModel.handleDeleteAddressById(targetAddressId)

            val finalState = awaitState { state ->
                !state.isDeleteCardSheetVisible &&
                        state.selectedAddress == null &&
                        state.addressResource.data?.size == 1
            }

            assertFalse(finalState.isDeleteCardSheetVisible)
            assertEquals(null, finalState.selectedAddress)
            assertTrue(finalState.addressResource.data?.none { it.id == targetAddressId} == true)

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.uiEvent.test {
            val effect = awaitItem()
            assertEquals(AddressEvent.ShowMessage(errorMessage), effect)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when handleDeleteAddressById error, should close sheet and send error message event`() = runTest {
        val targetAddressId = UserData.addresses[0].id
        val errorResponse = DataDummy.errorResponse

        every { deleteUserAddressUseCase(addressId = targetAddressId) } returns flowOf(errorResponse)

        viewModel = AddressViewModel(getUserAddressUseCase, deleteUserAddressUseCase)

        viewModel.uiState.test {
            val initialState = awaitState { state -> state.addressResource.data?.size == 2 }
            assertEquals(2, initialState.addressResource.data?.size)

            viewModel.onSelectedAddress(targetAddressId)
            val selected = awaitState { state ->
                state.isDeleteCardSheetVisible && state.selectedAddress == targetAddressId
            }
            assertTrue(selected.isDeleteCardSheetVisible)

            viewModel.handleDeleteAddressById(targetAddressId)

            val finalState = awaitState { state ->
                !state.isDeleteCardSheetVisible && state.selectedAddress == null
            }
            assertFalse(finalState.isDeleteCardSheetVisible)
            assertEquals(null, finalState.selectedAddress)
            assertEquals(2, finalState.addressResource.data?.size)

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.uiEvent.test {
            val effect = awaitItem()
            assertEquals(AddressEvent.ShowMessage(errorResponse.meta.message), effect)

            cancelAndIgnoreRemainingEvents()
        }
    }
}