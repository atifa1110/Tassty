package com.example.tassty.screen.cart

import android.R
import com.example.core.domain.usecase.CreateOrderUseCase
import com.example.core.domain.usecase.GetCartsUseCase
import com.example.core.domain.usecase.GetUserAddressUseCase
import com.example.core.domain.usecase.RemoveAllCartMenuUseCase
import com.example.core.domain.usecase.RemoveCartMenuUseCase
import com.example.core.domain.usecase.UpdateCartHiddenUseCase
import com.example.core.domain.usecase.UpdateCartNotesUseCase
import com.example.core.domain.usecase.UpdateCartQuantityUseCase
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.utils.DataDummy
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import app.cash.turbine.test
import app.cash.turbine.turbineScope
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.OrderCalculate
import com.example.core.domain.usecase.GetCalculatePriceCartUseCase
import com.example.core.domain.usecase.GetUserAvailableVoucherUseCase
import com.example.core.ui.mapper.toUiModel
import com.example.tassty.util.RestaurantPreviewData
import com.example.tassty.utils.awaitState
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import okhttp3.internal.toImmutableList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue

class CartViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getCartsUseCase: GetCartsUseCase = mockk()
    private val getUserAvailableVoucherUseCase: GetUserAvailableVoucherUseCase = mockk()
    private val getUserAddressUseCase: GetUserAddressUseCase = mockk()
    private val removeCartMenuUseCase: RemoveCartMenuUseCase = mockk()
    private val removeAllCartMenuUseCase: RemoveAllCartMenuUseCase = mockk()
    private val updateCartQuantityUseCase: UpdateCartQuantityUseCase = mockk()
    private val createOrderUseCase: CreateOrderUseCase = mockk()
    private val updateCartHiddenUseCase: UpdateCartHiddenUseCase = mockk()
    private val updateCartNotesUseCase: UpdateCartNotesUseCase = mockk()
    private val getCalculatePriceCartUseCase : GetCalculatePriceCartUseCase = mockk()

    private lateinit var viewModel: CartViewModel

    private val cartFlow = MutableStateFlow(DataDummy.cartDomain)
    private val addressFlow = MutableStateFlow(DataDummy.addressResponse)

    @Before
    fun setUp(){
        every { getCartsUseCase() } returns cartFlow
        every { getUserAddressUseCase() } returns addressFlow
        every { getUserAvailableVoucherUseCase() } returns flowOf(DataDummy.voucherResponseSuccess)

        viewModel = CartViewModel(
            getCartsUseCase = getCartsUseCase,
            getUserAvailableVoucherUseCase = getUserAvailableVoucherUseCase,
            getUserAddressUseCase = getUserAddressUseCase,
            removeCartMenuUseCase = removeCartMenuUseCase,
            removeAllCartMenuUseCase = removeAllCartMenuUseCase,
            updateCartNotesUseCase = updateCartNotesUseCase,
            updateCartHiddenUseCase = updateCartHiddenUseCase,
            updateCartQuantityUseCase = updateCartQuantityUseCase,
            createOrderUseCase = createOrderUseCase,
            getCalculatePriceCartUseCase = getCalculatePriceCartUseCase
        )
    }

    @Test
    fun `when cart has items initially state should display carts correctly when data is available`() = runTest {
        viewModel.uiState.test {
            val state = expectMostRecentItem()

            assertEquals("Indah Cafe", state.carts?.restaurant?.name)
            assertEquals(2, state.carts?.menus?.size)
            assertEquals("Shabu Premium Set", state.carts?.menus[0]?.name)
            assertFalse(state.carts?.menus[0]?.isSelected == true)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when cart is initially empty should display empty view when no carts are available`() = runTest {
        val emptyCart = DataDummy.cartDomain.copy(
            menus = emptyList(),
            restaurant = RestaurantPreviewData.emptyRestaurant
        )

        every { getCartsUseCase() } returns flowOf(emptyCart)

        val viewModelEmpty = CartViewModel(
            getCartsUseCase = getCartsUseCase,
            getUserAvailableVoucherUseCase = getUserAvailableVoucherUseCase,
            getUserAddressUseCase = getUserAddressUseCase,
            removeCartMenuUseCase = removeCartMenuUseCase,
            removeAllCartMenuUseCase = removeAllCartMenuUseCase,
            updateCartNotesUseCase = updateCartNotesUseCase,
            updateCartHiddenUseCase = updateCartHiddenUseCase,
            updateCartQuantityUseCase = updateCartQuantityUseCase,
            createOrderUseCase = createOrderUseCase,
            getCalculatePriceCartUseCase = getCalculatePriceCartUseCase
        )

        viewModelEmpty.uiState.test {
            val state = awaitItem()
            assertEquals("",state.carts?.restaurant?.name)
            assertEquals(0,state.carts?.menus?.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnCartSelectionChange is called, selection toggles from false to true`() = runTest {
        val cartId = cartFlow.value.menus[0].cartId

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false,initialState.carts?.menus[0]?.isSelected)

            viewModel.onEvent(CartUiEvent.OnCartSelectionChange(cartId))

            val finalState = awaitItem()
            assertEquals(true, finalState.carts?.menus[0]?.isSelected)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnCartSelectionChange is called twice, selection toggles from false to true then back to false`() = runTest {
        val cartId = cartFlow.value.menus[0].cartId

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false,initialState.carts?.menus[0]?.isSelected)

            viewModel.onEvent(CartUiEvent.OnCartSelectionChange(cartId))

            val selectedState = awaitState { state ->
                state.carts?.menus?.find { it.cartId == cartId }?.isSelected == true
            }
            assertEquals(true, selectedState.carts?.menus[0]?.isSelected)

            viewModel.onEvent(CartUiEvent.OnCartSelectionChange(cartId))

            val deselectedState = awaitState { state ->
                state.carts?.menus?.find { it.cartId == cartId }?.isSelected == false
            }
            assertEquals(false, deselectedState.carts?.menus[0]?.isSelected)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnSelectAllClicked is called, selection toggles from false to true`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false,initialState.carts?.menus[0]?.isSelected)
            assertEquals(false,initialState.carts?.menus[1]?.isSelected)

            viewModel.onEvent(CartUiEvent.OnSelectAllClicked)

            val finalState = awaitState { state ->
                state.isSelectAll && state.carts?.menus?.all { it.isSelected } == true
            }

            assertEquals(true, finalState.carts?.menus[0]?.isSelected)
            assertEquals(true,finalState.carts?.menus[1]?.isSelected)
            assertEquals(true, finalState.isSelectAll)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnSelectAllClicked is called twice, selection toggles from false to true then back to false`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false,initialState.carts?.menus[0]?.isSelected)
            assertEquals(false,initialState.carts?.menus[1]?.isSelected)
            assertEquals(false, initialState.isSelectAll)

            viewModel.onEvent(CartUiEvent.OnSelectAllClicked)

            val selectedState = awaitState { state ->
                state.isSelectAll  && state.carts?.menus?.all { it.isSelected } == true
            }
            assertEquals(true, selectedState.carts?.menus[0]?.isSelected)
            assertEquals(true,selectedState.carts?.menus[1]?.isSelected)
            assertEquals(true, selectedState.isSelectAll)

            viewModel.onEvent(CartUiEvent.OnSelectAllClicked)

            val deselectedState = awaitState { state ->
                !state.isSelectAll && state.carts?.menus?.all { it.isSelected } == false
            }
            assertEquals(false, deselectedState.carts?.menus[0]?.isSelected)
            assertEquals(false,deselectedState.carts?.menus[1]?.isSelected)
            assertEquals(false, deselectedState.isSelectAll)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnIncrementQuantity is called then cart item quantity increases correctly by card id`() = runTest {
        val cartId = cartFlow.value.menus[0].cartId

        coEvery { updateCartQuantityUseCase(cartId = cartId, isIncrement = true ) } returns Unit

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(1, initialState.carts?.menus[0]?.quantity)

            viewModel.onEvent(CartUiEvent.OnIncrementQuantity(cartId = cartId))

            advanceUntilIdle()

            val currentCart = cartFlow.value
            val updatedList = currentCart.copy(menus = currentCart.menus.map { menu ->
                if (menu.cartId == cartId) menu.copy(quantity = 2) else menu }
            )
            cartFlow.value = updatedList

            coVerify(exactly = 1) { updateCartQuantityUseCase(cartId, true) }

            val finalState = awaitState { state ->
                state.carts?.menus?.find { it.cartId == cartId }?.quantity == 2
            }
            assertEquals(2, finalState.carts?.menus[0]?.quantity)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnDecrementQuantity is called then cart item quantity decreases correctly by card id`() = runTest {
        val cartId = cartFlow.value.menus[1].cartId

        coEvery { updateCartQuantityUseCase(cartId = cartId, isIncrement = false ) } returns Unit

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(2, initialState.carts?.menus[1]?.quantity)

            viewModel.onEvent(CartUiEvent.OnDecrementQuantity(cartId = cartId))

            advanceUntilIdle()

            val currentResponse = cartFlow.value
            val updatedList = currentResponse.copy(menus = currentResponse.menus.map { menu ->
                if (menu.cartId == cartId) menu.copy(quantity = 1) else menu }
            )
            cartFlow.value = updatedList

            coVerify(exactly = 1) { updateCartQuantityUseCase(cartId = cartId, isIncrement = false) }

            val finalState = awaitState { state ->
                state.carts?.menus?.find { it.cartId == cartId }?.quantity == 1
            }
            assertEquals(1, finalState.carts?.menus[1]?.quantity)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnNoteClicked is called for customizable item, then NavigateDetailMenu effect is sent`() = runTest {
        val cartId = cartFlow.value.menus[0].cartId
        val menuId = cartFlow.value.menus[0].menuId

        viewModel.uiEffect.test {
            viewModel.onEvent(CartUiEvent.OnNoteClicked(cartId))

            val emittedEffect = awaitItem()
            assertTrue(emittedEffect is CartUiEffect.NavigateDetailMenu)
            assertEquals(menuId, (emittedEffect as CartUiEffect.NavigateDetailMenu).id)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnNoteClicked is called for non-customizable item, then note sheet becomes visible and selected cart is set`() = runTest {
        val cartItem  = cartFlow.value.menus[1]
        val cartId = cartItem.cartId
        val cartUiModel = cartFlow.value.toUiModel().menus[1]

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isNoteSheetVisible)
            assertEquals("", initialState.note)
            assertEquals(null, initialState.selectedCart)

            viewModel.onEvent(CartUiEvent.OnNoteClicked(cartId))

            val finalState = awaitItem()
            assertEquals(true, finalState.isNoteSheetVisible)
            assertEquals(cartItem.notes, finalState.note)
            assertEquals(cartUiModel, finalState.selectedCart)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnNoteClicked is called for non-customizable cart item then note sheet opens and updates text correctly`() = runTest {
        val cartItem  = cartFlow.value.menus[1]
        val cartId = cartItem.cartId
        val cartUiModel = cartFlow.value.toUiModel().menus[1]
        val newNotes = "new notes"

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isNoteSheetVisible)
            assertEquals("", initialState.note)
            assertEquals(null, initialState.selectedCart)

            viewModel.onEvent(CartUiEvent.OnNoteClicked(cartId))

            val noteClickState = awaitItem()
            assertEquals(true, noteClickState.isNoteSheetVisible)
            assertEquals(cartItem.notes, noteClickState.note)
            assertEquals(cartUiModel, noteClickState.selectedCart)

            viewModel.onEvent(CartUiEvent.OnNoteTextChange(newNotes))

            val noteTextState = awaitState { state ->
                state.note == newNotes
            }
            assertEquals(newNotes, noteTextState.note)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnNoteTextChange is called, then note in uiState updates correctly`() = runTest {
        val newNoteText = "new notes"

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals("", initialState.note)

            viewModel.onEvent(CartUiEvent.OnNoteTextChange(newNoteText))

            val finalState = awaitState { state ->
                state.note == newNoteText
            }

            assertEquals(newNoteText, finalState.note)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnDismissNoteSheet is called, then isNoteSheetVisible becomes false and states are reset`() = runTest {
        val cartItem = cartFlow.value.menus[1]

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isNoteSheetVisible)

            viewModel.onEvent(CartUiEvent.OnNoteClicked(cartItem.cartId))

            val openState = awaitState { state ->
                state.isNoteSheetVisible && state.selectedCart != null
            }
            assertEquals(true, openState.isNoteSheetVisible)

            viewModel.onEvent(CartUiEvent.OnDismissNoteSheet)

            val dismissedState = awaitState { state ->
                !state.isNoteSheetVisible && state.note == "" && state.selectedCart == null
            }

            assertEquals(false, dismissedState.isNoteSheetVisible)
            assertEquals("", dismissedState.note)
            assertEquals(null, dismissedState.selectedCart)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnUpdateNoteItem is called, then cart item notes update correctly and sheet closes`() = runTest {
        val cartItem  = cartFlow.value.menus[1]
        val cartId = cartItem.cartId
        val initialNotes = cartItem.notes
        val newNotes = "new notes"

        coEvery { updateCartNotesUseCase(cartId = cartId, notes = newNotes) } returns Unit

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isNoteSheetVisible)

            viewModel.onEvent(CartUiEvent.OnNoteClicked(cartId))
            val openState = awaitState { state -> state.isNoteSheetVisible }
            assertEquals(true, openState.isNoteSheetVisible)
            assertEquals(initialNotes, openState.note)

            // change notes text
            viewModel.onEvent(CartUiEvent.OnNoteTextChange(newNotes))
            val notesChangeState = awaitState { state -> state.note == newNotes }
            assertEquals(newNotes, notesChangeState.note)

            // click update
            viewModel.onEvent(CartUiEvent.OnUpdateNoteItem(newNotes))
            advanceUntilIdle()

            // update flow
            val currentCart = cartFlow.value
            val updatedList = currentCart.copy(menus = currentCart.menus.map { menu ->
                if(menu.cartId == cartId) menu.copy(notes = newNotes) else menu}.toImmutableList()
            )
            cartFlow.value = updatedList

            coVerify(exactly = 1) { updateCartNotesUseCase(cartId = cartId, notes = newNotes) }

            // wait until sheet close and notes updates
            val finalState = awaitState { state ->
                !state.isNoteSheetVisible &&
                        state.carts?.menus?.find { it.cartId == cartId }?.notes == newNotes
            }
            assertEquals(false, finalState.isNoteSheetVisible)
            assertEquals(newNotes, finalState.carts?.menus?.find { it.cartId == cartId }?.notes)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnRevealChange is called with true, then cart item swipe action becomes visible`() = runTest {
        val cartItem = cartFlow.value.menus[0]
        val cartId = cartItem.cartId

        viewModel.uiState.test {
            val initiateState = awaitItem()
            assertEquals(false, initiateState.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible)

            viewModel.onEvent(CartUiEvent.OnRevealChange(cartItemId = cartId, isRevealed = true))

            val revealedState = awaitState { state ->
                state.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible == true
            }
            assertEquals(true, revealedState.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible)

        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnRevealChange is called with false, then cart item swipe action becomes invisible`() = runTest {
        val cartItem = cartFlow.value.menus[0]
        val cartId = cartItem.cartId

        viewModel.uiState.test {
            val initiateState = awaitItem()
            assertEquals(false, initiateState.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible)

            viewModel.onEvent(CartUiEvent.OnRevealChange(cartItemId = cartId, isRevealed = true))
            val revealedState = awaitState { state ->
                state.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible == true
            }
            assertEquals(true, revealedState.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible)


            viewModel.onEvent(CartUiEvent.OnRevealChange(cartItemId = cartId, isRevealed = false))
            val hiddenState = awaitState { state ->
                state.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible == false
            }
            assertEquals(false, hiddenState.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnShowRemoveItemSheet is called, then removeItemSheet becomes true and selectedCart is set`() = runTest {
        val cartItem = cartFlow.value.menus[0]
        val cartId = cartItem.cartId

        viewModel.uiState.test {
            val initiateState = awaitItem()
            assertEquals(false, initiateState.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible)

            viewModel.onEvent(CartUiEvent.OnRevealChange(cartItemId = cartId, isRevealed = true))
            val revealedState = awaitState { state ->
                state.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible == true
            }
            assertEquals(true, revealedState.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible)

            viewModel.onEvent(CartUiEvent.OnShowRemoveItemSheet(cartId))

            advanceUntilIdle()

            val finalState = awaitState { state ->
                state.isRemoveItemSheetVisible && state.selectedCart?.cartId == cartId
            }

            assertEquals(true, finalState.isRemoveItemSheetVisible)
            assertEquals(cartId, finalState.selectedCart?.cartId)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnDismissRemoveItemSheet is called, then removeItemSheet closes and selectedCart along with revealedCartIds are reset`() = runTest {
        val targetItem = cartFlow.value.menus[0]
        val cartId = targetItem.cartId

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isRemoveItemSheetVisible)
            assertEquals(null, initialState.selectedCart)

            viewModel.onEvent(CartUiEvent.OnShowRemoveItemSheet(cartId = cartId))

            val openState = awaitState { state -> state.isRemoveItemSheetVisible && state.selectedCart != null }
            assertEquals(true, openState.isRemoveItemSheetVisible)
            assertEquals(cartId, openState.selectedCart?.cartId)

            viewModel.onEvent(CartUiEvent.OnDismissRemoveItemSheet)

            advanceUntilIdle()

            val dismissedState = awaitState { state ->
                !state.isRemoveItemSheetVisible && state.selectedCart == null
            }

            assertEquals(false, dismissedState.isRemoveItemSheetVisible)
            assertEquals(null, dismissedState.selectedCart)
            assertEquals(false, dismissedState.carts?.menus?.find { it.cartId == cartId }?.isSwipeActionVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnRemoveCartItem is called, then removeCartMenuUseCase is invoked, sheet closes, and item is removed from cart list`() = runTest {
        val initialMenus = cartFlow.value.menus
        val targetItem = initialMenus[0]
        val cartId = targetItem.cartId

        coEvery { removeCartMenuUseCase(cartId = cartId) } returns Unit

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isRemoveItemSheetVisible)

            viewModel.onEvent(CartUiEvent.OnShowRemoveItemSheet(cartId = cartId))
            val openState = awaitState { state -> state.isRemoveItemSheetVisible }
            assertEquals(true, openState.isRemoveItemSheetVisible)

            viewModel.onEvent(CartUiEvent.OnRemoveCartItem(cartId = cartId))

            val currentCart = cartFlow.value
            val updatedMenus = currentCart.menus.filter { it.cartId != cartId }.toImmutableList()
            cartFlow.value = currentCart.copy(menus = updatedMenus)

            advanceUntilIdle()

            coVerify(exactly = 1) { removeCartMenuUseCase(cartId = cartId) }

            val finalState = awaitState { state ->
                !state.isRemoveItemSheetVisible &&
                        state.selectedCart == null &&
                        state.carts?.menus?.none { it.cartId == cartId } == true
            }

            assertEquals(false, finalState.isRemoveItemSheetVisible)
            assertEquals(null, finalState.selectedCart)
            assertEquals(true, finalState.carts?.menus?.none { it.cartId == cartId })

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnShowDeleteAllSheet is called and cart is empty, then ShowError effect is emitted`() = runTest {
        val emptyCart = cartFlow.value.copy(menus = persistentListOf())
        cartFlow.value = emptyCart

        viewModel.uiEffect.test {
            viewModel.onEvent(CartUiEvent.OnShowDeleteAllSheet)

            advanceUntilIdle()

            val emittedEffect = awaitItem()
            assertEquals(CartUiEffect.ShowError("There is no menu to delete"), emittedEffect)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnShowDeleteAllSheet is called and cart has items, then isDeleteAllSheetVisible becomes true`() = runTest {
        val hasMenus = cartFlow.value.menus.isNotEmpty()
        assertEquals(true, hasMenus)

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isDeleteAllSheetVisible)

            // Trigger event OnShowDeleteAllSheet
            viewModel.onEvent(CartUiEvent.OnShowDeleteAllSheet)

            advanceUntilIdle()

            val finalState = awaitState { state -> state.isDeleteAllSheetVisible }
            assertEquals(true, finalState.isDeleteAllSheetVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnDeleteAll is called, then removeAllCartMenuUseCase is invoked, sheet closes, selection resets, and cart list becomes empty`() = runTest {
        val currentCart = cartFlow.value
        val restaurantId = currentCart.restaurant.id

        coEvery { removeAllCartMenuUseCase(restaurantId = restaurantId) } returns Unit

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isDeleteAllSheetVisible)

            viewModel.onEvent(CartUiEvent.OnShowDeleteAllSheet)
            val openState = awaitState { state -> state.isDeleteAllSheetVisible }
            assertEquals(true, openState.isDeleteAllSheetVisible)

            viewModel.onEvent(CartUiEvent.OnDeleteAll)

            val emptyCart = currentCart.copy(menus = persistentListOf())
            cartFlow.value = emptyCart

            advanceUntilIdle()

            coVerify(exactly = 1) { removeAllCartMenuUseCase(restaurantId = restaurantId) }

            val finalState = awaitState { state ->
                !state.isDeleteAllSheetVisible &&
                        state.carts?.menus.isNullOrEmpty()
            }

            assertEquals(false, finalState.isDeleteAllSheetVisible)
            assertEquals(true, finalState.carts?.menus.isNullOrEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when OnDismissDeleteAllSheet is called, then isDeleteAllSheetVisible becomes false`() = runTest{
        val hasMenus = cartFlow.value.menus.isNotEmpty()
        assertEquals(true, hasMenus)

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isDeleteAllSheetVisible)

            // Trigger event OnShowDeleteAllSheet
            viewModel.onEvent(CartUiEvent.OnShowDeleteAllSheet)
            val openState = awaitState { state -> state.isDeleteAllSheetVisible }
            assertEquals(true, openState.isDeleteAllSheetVisible)

            viewModel.onEvent(CartUiEvent.OnDismissDeleteAllSheet)
            val closeState = awaitState { state -> !state.isDeleteAllSheetVisible }
            assertEquals(false, closeState.isDeleteAllSheetVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when onShowLocationSheet should make sheet visible and load address data`() = runTest {
        viewModel.onEvent(CartUiEvent.OnShowLocationSheet)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(true,state.isLocationSheetVisible)

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.addressState.test {
            val addressResult = awaitItem()
            assertNotNull(addressResult.data)
            assertEquals(2, addressResult.data?.size)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when onAddressSelectionChanged is called should update the selected address`() = runTest {
        val targetAddress = DataDummy.addressResponse.data?.get(0)
        val addressId = targetAddress?.id ?: ""

        viewModel.uiState.test {
            viewModel.onEvent(CartUiEvent.OnShowLocationSheet)

            val sheetState = awaitState { state -> state.isLocationSheetVisible }
            assertEquals(true, sheetState.isLocationSheetVisible)

            viewModel.onEvent(CartUiEvent.OnAddressSelectionChanged(addressId))

            advanceUntilIdle()

            val selectedState = awaitState { state ->
                state.selectedAddress != null && state.selectedAddress.id == addressId
            }

            assertEquals(true, selectedState.isLocationSheetVisible)
            assertEquals(addressId, selectedState.selectedAddress?.id)

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.addressState.test {
            viewModel.onEvent(CartUiEvent.OnAddressSelectionChanged(addressId))

            advanceUntilIdle()

            val finalState = awaitState { state ->
                state.data?.find { it.id == addressId }?.isSelected == true
            }

            assertEquals(true, finalState.data?.find { it.id == addressId }?.isSelected)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnAddressSelectionChanged and OnSetLocationClicked are called, then selectedAddress updates and sheet closes`() = runTest {
        val targetAddress = DataDummy.addressResponse.data?.get(0)
        val addressId = targetAddress?.id ?: ""

        viewModel.uiState.test {
            viewModel.onEvent(CartUiEvent.OnShowLocationSheet)

            val openState = awaitState { state -> state.isLocationSheetVisible }
            assertEquals(true, openState.isLocationSheetVisible)
            assertEquals(null, openState.selectedAddress)

            viewModel.onEvent(CartUiEvent.OnAddressSelectionChanged(addressId))

            val selectedState = awaitState { state ->
                state.isLocationSheetVisible && state.selectedAddress?.id == addressId
            }
            assertEquals(true, selectedState.isLocationSheetVisible)
            assertEquals(addressId, selectedState.selectedAddress?.id)

            viewModel.onEvent(CartUiEvent.OnSetLocationClicked)

            advanceUntilIdle()

            val finalState = awaitState { state ->
                !state.isLocationSheetVisible && state.selectedAddress?.id == addressId
            }

            assertEquals(false, finalState.isLocationSheetVisible)
            assertEquals(addressId, finalState.selectedAddress?.id)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnDismissLocationSheet is called, then isLocationSheetVisible becomes false and selectedAddressId is reset`() = runTest {
        val targetAddress = DataDummy.addressResponse.data?.get(0)
        val addressId = targetAddress?.id ?: ""

        viewModel.uiState.test {
            viewModel.onEvent(CartUiEvent.OnShowLocationSheet)
            val openState = awaitState { state -> state.isLocationSheetVisible }
            assertEquals(true, openState.isLocationSheetVisible)

            viewModel.onEvent(CartUiEvent.OnAddressSelectionChanged(addressId))
            val selectedState = awaitState { state -> state.selectedAddress?.id == addressId }
            assertEquals(addressId, selectedState.selectedAddress?.id)

            viewModel.onEvent(CartUiEvent.OnDismissLocationSheet)

            advanceUntilIdle()

            val dismissedState = awaitState { state ->
                !state.isLocationSheetVisible && state.selectedAddress == null
            }

            assertEquals(false, dismissedState.isLocationSheetVisible)
            assertEquals(null, dismissedState.selectedAddress)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onShowVoucherSheet should make voucher sheet visible and load vouchers`() = runTest {
        viewModel.onEvent(CartUiEvent.OnShowVoucherSheet)

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(true,state.isVoucherSheetVisible)

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.voucherState.test {
            val voucherResult = awaitItem()
            assertNotNull(voucherResult.data)
            assertEquals(3, voucherResult.data?.size)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnVoucherSelectionChanged is called should update the selected voucher`() = runTest {
        val targetVoucher = DataDummy.voucherResponseSuccess.data?.get(0)
        val voucherId = targetVoucher?.id ?: ""

        viewModel.uiState.test {
            viewModel.onEvent(CartUiEvent.OnShowVoucherSheet)

            val sheetState = awaitState { state -> state.isVoucherSheetVisible}
            assertEquals(true, sheetState.isVoucherSheetVisible)

            viewModel.onEvent(CartUiEvent.OnVoucherSelectionChanged(voucherId))

            advanceUntilIdle()

            val selectedState = awaitState { state ->
                state.selectedVoucher != null && state.selectedVoucher.id == voucherId
            }

            assertEquals(true, selectedState.isVoucherSheetVisible)
            assertEquals(voucherId, selectedState.selectedVoucher?.id)

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.voucherState.test {
            viewModel.onEvent(CartUiEvent.OnVoucherSelectionChanged(voucherId))

            advanceUntilIdle()

            val finalState = awaitState { state ->
                state.data?.find { it.id == voucherId }?.isSelected == true
            }

            assertEquals(true, finalState.data?.find { it.id == voucherId }?.isSelected)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnVoucherSelectionChanged and OnSetLocationClicked are called, then selectedVoucher updates and sheet closes`() = runTest {
        val targetVoucher = DataDummy.voucherResponseSuccess.data?.get(0)
        val voucherId = targetVoucher?.id ?: ""

        viewModel.uiState.test {
            viewModel.onEvent(CartUiEvent.OnShowVoucherSheet)

            val openState = awaitState { state -> state.isVoucherSheetVisible}
            assertEquals(true, openState.isVoucherSheetVisible)
            assertEquals(null, openState.selectedVoucher)

            viewModel.onEvent(CartUiEvent.OnVoucherSelectionChanged(voucherId))

            val selectedState = awaitState { state ->
                state.isVoucherSheetVisible && state.selectedVoucher?.id == voucherId
            }
            assertEquals(true, selectedState.isVoucherSheetVisible)
            assertEquals(voucherId, selectedState.selectedVoucher?.id)

            viewModel.onEvent(CartUiEvent.OnApplyVoucherClicked)

            advanceUntilIdle()

            val finalState = awaitState { state ->
                !state.isVoucherSheetVisible && state.selectedVoucher?.id == voucherId
            }

            assertEquals(false, finalState.isVoucherSheetVisible)
            assertEquals(voucherId, finalState.selectedVoucher?.id)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnDismissVoucherSheet is called, then isVoucherSheetVisible becomes false and selectedVoucherId is reset`() = runTest {
        val targetVoucher = DataDummy.voucherResponseSuccess.data?.get(0)
        val voucherId = targetVoucher?.id ?: ""

        viewModel.uiState.test {
            viewModel.onEvent(CartUiEvent.OnShowVoucherSheet)
            val openState = awaitState { state -> state.isVoucherSheetVisible }
            assertEquals(true, openState.isVoucherSheetVisible)

            viewModel.onEvent(CartUiEvent.OnVoucherSelectionChanged(voucherId))
            val selectedState = awaitState { state -> state.selectedVoucher?.id == voucherId }
            assertEquals(voucherId, selectedState.selectedVoucher?.id)

            viewModel.onEvent(CartUiEvent.OnDismissVoucherSheet)

            advanceUntilIdle()

            val dismissedState = awaitState { state ->
                !state.isVoucherSheetVisible && state.selectedVoucher == null
            }

            assertEquals(false, dismissedState.isVoucherSheetVisible)
            assertEquals(null, dismissedState.selectedVoucher)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when menus are selected and address is set without voucher, then price calculation succeeds and checkout is enabled`() = runTest {
        val targetMenu = cartFlow.value.menus[0]
        val targetAddress = DataDummy.addressResponse.data?.get(0)
        val addressId = targetAddress?.id ?: ""
        val restaurantId = cartFlow.value.restaurant.id
        val dummyPriceResponse = OrderCalculate(subtotal = 150000, deliveryFee = 0, discount = 0, finalAmount = 150000)

        coEvery {
            getCalculatePriceCartUseCase(
                restaurantId = restaurantId,
                voucherId = any(),
                addressId = any(),
                items = any()
            )
        } returns flowOf(TasstyResponse.Success(dummyPriceResponse, meta = Meta(200,"success", message = "success")))

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isCheckoutButtonEnabled)
            assertEquals(null, initialState.calculate)

            viewModel.onEvent(CartUiEvent.OnCartSelectionChange(targetMenu.cartId))

            viewModel.onEvent(CartUiEvent.OnShowLocationSheet)
            viewModel.onEvent(CartUiEvent.OnAddressSelectionChanged(addressId))
            viewModel.onEvent(CartUiEvent.OnSetLocationClicked)

            advanceUntilIdle()

            coVerify(atLeast = 1) {
                getCalculatePriceCartUseCase(restaurantId, any(), any(), any())
            }

            val finalState = awaitState { state ->
                state.calculate != null && state.isCheckoutButtonEnabled
            }

            assertEquals(0, finalState.calculate?.discount)
            assertEquals(150000, finalState.calculate?.finalAmount)
            assertEquals(true, finalState.isCheckoutButtonEnabled)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when menus are selected, address is set, and voucher is applied, then discounted price calculation succeeds`() = runTest {
        val targetMenu = cartFlow.value.menus[0]
        val targetAddress = DataDummy.addressResponse.data?.get(0)
        val targetVoucher = DataDummy.voucherResponseSuccess.data?.get(0)
        val addressId = targetAddress?.id ?: ""
        val voucherId = targetVoucher?.id ?: ""
        val restaurantId = cartFlow.value.restaurant.id
        val dummyPriceResponse = OrderCalculate(subtotal = 150000, deliveryFee = 0, discount = 10000, finalAmount = 140000)

        coEvery {
            getCalculatePriceCartUseCase(
                restaurantId = restaurantId,
                voucherId = voucherId,
                addressId = any(),
                items = any()
            )
        } returns flowOf(TasstyResponse.Success(dummyPriceResponse, meta = Meta(200,"success", message = "success")))

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isCheckoutButtonEnabled)
            assertEquals(null, initialState.calculate)

            viewModel.onEvent(CartUiEvent.OnCartSelectionChange(targetMenu.cartId))

            viewModel.onEvent(CartUiEvent.OnShowLocationSheet)
            viewModel.onEvent(CartUiEvent.OnAddressSelectionChanged(addressId))
            viewModel.onEvent(CartUiEvent.OnSetLocationClicked)

            viewModel.onEvent(CartUiEvent.OnShowVoucherSheet)
            viewModel.onEvent(CartUiEvent.OnVoucherSelectionChanged(voucherId))
            viewModel.onEvent(CartUiEvent.OnApplyVoucherClicked)

            advanceUntilIdle()

            coVerify(atLeast = 1) {
                getCalculatePriceCartUseCase(restaurantId, voucherId, any(), any())
            }

            val finalState = awaitState { state ->
                state.calculate != null && state.isCheckoutButtonEnabled
            }

            assertEquals(10000, finalState.calculate?.discount)
            assertEquals(140000, finalState.calculate?.finalAmount)
            assertEquals(true, finalState.isCheckoutButtonEnabled)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when menus are selected but address is not set, then price calculation remains null and checkout is disabled`() = runTest {
        val targetMenu = cartFlow.value.menus[0]

        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isCheckoutButtonEnabled)
            assertEquals(null, initialState.calculate)

            viewModel.onEvent(CartUiEvent.OnCartSelectionChange(targetMenu.cartId))

            advanceUntilIdle()

            val finalState = awaitState { state ->
                state.calculate == null && !state.isCheckoutButtonEnabled
            }

            assertEquals(null, finalState.calculate)
            assertEquals(false, finalState.isCheckoutButtonEnabled)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnShowDoubleCheckSheet is called, then isDoubleCheckSheetVisible becomes true`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isDoubleCheckSheetVisible)

            // Trigger event buka sheet
            viewModel.onEvent(CartUiEvent.OnShowDoubleCheckSheet)

            advanceUntilIdle()

            val openState = awaitState { state -> state.isDoubleCheckSheetVisible }
            assertEquals(true, openState.isDoubleCheckSheetVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnDismissDoubleCheckSheet is called, then isDoubleCheckSheetVisible becomes false`() = runTest {
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertEquals(false, initialState.isDoubleCheckSheetVisible)

            viewModel.onEvent(CartUiEvent.OnShowDoubleCheckSheet)
            val openState = awaitState { state -> state.isDoubleCheckSheetVisible }
            assertEquals(true, openState.isDoubleCheckSheetVisible)

            viewModel.onEvent(CartUiEvent.OnDismissDoubleCheckSheet)

            advanceUntilIdle()

            val closedState = awaitState { state -> !state.isDoubleCheckSheetVisible }
            assertEquals(false, closedState.isDoubleCheckSheetVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnCheckoutClicked is called with empty selected menus then ShowError effect is emitted and createOrder is not called`() = runTest{
        viewModel.uiEffect.test {
            viewModel.onEvent(CartUiEvent.OnCheckoutClicked)

            advanceUntilIdle()

            val emittedEffect = awaitItem()
            assertEquals(CartUiEffect.ShowError("Please select the menu first"), emittedEffect)

            coVerify(exactly = 0) { createOrderUseCase(any(), any(), any(), any(), any()) }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnCheckoutClicked is called with empty selected address then ShowError effect is emitted and createOrder is not called`() = runTest{
       val cartId = cartFlow.value.menus[0].cartId

        viewModel.uiEffect.test {
            viewModel.onEvent(CartUiEvent.OnCartSelectionChange(cartId))
            viewModel.onEvent(CartUiEvent.OnCheckoutClicked)

            advanceUntilIdle()

            val emittedEffect = awaitItem()
            assertEquals(CartUiEffect.ShowError("Please select an address"), emittedEffect)

            coVerify(exactly = 0) { createOrderUseCase(any(), any(), any(), any(), any()) }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnCheckoutClicked is called with valid data then it emits loading state first and then succeeds`() = runTest {
        val cartItems = cartFlow.value.menus[0]
        val restaurantId = cartFlow.value.restaurant.id
        val targetAddress = DataDummy.addressResponse.data?.get(0)
        val addressId = targetAddress?.id ?: ""
        val dummyPriceResponse = OrderCalculate(subtotal = 150000, deliveryFee = 0, discount = 0, finalAmount = 150000)

        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.orderResponseSuccess)
        }

        coEvery { createOrderUseCase(restaurantId, any(), any(), any(), any())
        } returns customFlow

        coEvery { updateCartHiddenUseCase(any(), any()) } returns Unit

        coEvery { getCalculatePriceCartUseCase(restaurantId = restaurantId, voucherId = any(), addressId = any(), items = any())
        } returns flowOf(TasstyResponse.Success(dummyPriceResponse, meta = Meta(200,"success", message = "success")))

        viewModel.uiState.test {
            viewModel.onEvent(CartUiEvent.OnCartSelectionChange(cartItems.cartId))

            viewModel.onEvent(CartUiEvent.OnShowLocationSheet)
            viewModel.onEvent(CartUiEvent.OnAddressSelectionChanged(addressId))
            viewModel.onEvent(CartUiEvent.OnSetLocationClicked)
            viewModel.onEvent(CartUiEvent.OnShowDoubleCheckSheet)

            advanceUntilIdle()

            val openSheet = awaitState { state ->
                state.calculate != null && state.isDoubleCheckSheetVisible
            }
            assertEquals(150000, openSheet.calculate?.finalAmount)
            assertEquals(true, openSheet.isDoubleCheckSheetVisible)

            coVerify(atLeast = 1) {
                getCalculatePriceCartUseCase(restaurantId, any(), any(), any())
            }

            viewModel.onEvent(CartUiEvent.OnCheckoutClicked)
            coVerify(exactly = 1) {
                createOrderUseCase(restaurantId, any(), any(), any(), any())
            }

            val loadingState = awaitState { state ->
                state.isLoading && !state.isDoubleCheckSheetVisible
            }
            assertEquals(true, loadingState.isLoading)

            advanceUntilIdle()

            val successState = awaitState { state ->
                !state.isLoading && !state.isDoubleCheckSheetVisible
            }
            assertEquals(false, successState.isLoading)

            coVerify(exactly = 1) { updateCartHiddenUseCase(any(), true) }

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.uiEffect.test {
            val emittedEffect = awaitItem()
            assertTrue(emittedEffect is CartUiEffect.CheckoutSuccess)

            val successEffect = emittedEffect as CartUiEffect.CheckoutSuccess
            assertNotNull(successEffect.id)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when OnCheckoutClicked is called with valid data then it emits loading state first and then error`() = runTest {
        val cartItems = cartFlow.value.menus[0]
        val restaurantId = cartFlow.value.restaurant.id
        val targetAddress = DataDummy.addressResponse.data?.get(0)
        val addressId = targetAddress?.id ?: ""
        val dummyPriceResponse = OrderCalculate(subtotal = 150000, deliveryFee = 0, discount = 0, finalAmount = 150000)

        val customFlow = flow {
            emit(TasstyResponse.Loading())
            delay(100)
            emit(DataDummy.errorResponse)
        }

        coEvery { createOrderUseCase(restaurantId, any(), any(), any(), any())
        } returns customFlow

        coEvery { updateCartHiddenUseCase(any(), any()) } returns Unit

        coEvery { getCalculatePriceCartUseCase(restaurantId = restaurantId, voucherId = any(), addressId = any(), items = any())
        } returns flowOf(TasstyResponse.Success(dummyPriceResponse, meta = Meta(200,"success", message = "success")))

        viewModel.uiState.test {
            viewModel.onEvent(CartUiEvent.OnCartSelectionChange(cartItems.cartId))

            viewModel.onEvent(CartUiEvent.OnShowLocationSheet)
            viewModel.onEvent(CartUiEvent.OnAddressSelectionChanged(addressId))
            viewModel.onEvent(CartUiEvent.OnSetLocationClicked)
            viewModel.onEvent(CartUiEvent.OnShowDoubleCheckSheet)

            advanceUntilIdle()

            val openSheet = awaitState { state ->
                state.calculate != null && state.isDoubleCheckSheetVisible
            }
            assertEquals(150000, openSheet.calculate?.finalAmount)
            assertEquals(true, openSheet.isDoubleCheckSheetVisible)

            coVerify(atLeast = 1) {
                getCalculatePriceCartUseCase(restaurantId, any(), any(), any())
            }

            viewModel.onEvent(CartUiEvent.OnCheckoutClicked)

            coVerify(exactly = 1) {
                createOrderUseCase(restaurantId, any(), any(), any(), any())
            }

            val loadingState = awaitState { state ->
                state.isLoading && !state.isDoubleCheckSheetVisible
            }
            assertEquals(true, loadingState.isLoading)

            advanceUntilIdle()

            val errorState = awaitState { state ->
                !state.isLoading && !state.isDoubleCheckSheetVisible
            }
            assertEquals(false, errorState.isLoading)

            cancelAndIgnoreRemainingEvents()
        }

        viewModel.uiEffect.test {
            val emittedEffect = awaitItem()
            assertTrue(emittedEffect is CartUiEffect.ShowError)

            val errorEffect = emittedEffect as CartUiEffect.ShowError
            assertNotNull(errorEffect.message)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
