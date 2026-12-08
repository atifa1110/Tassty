package com.example.tassty.screen.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.Resource
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.CreateOrderUseCase
import com.example.core.domain.usecase.GetCalculatePriceCartUseCase
import com.example.core.domain.usecase.GetCartsUseCase
import com.example.core.domain.usecase.GetUserAddressUseCase
import com.example.core.domain.usecase.GetUserAvailableVoucherUseCase
import com.example.core.domain.usecase.RemoveAllCartMenuUseCase
import com.example.core.domain.usecase.RemoveCartMenuUseCase
import com.example.core.domain.usecase.UpdateCartHiddenUseCase
import com.example.core.domain.usecase.UpdateCartNotesUseCase
import com.example.core.domain.usecase.UpdateCartQuantityUseCase
import com.example.core.domain.utils.toCleanRupiahFormat
import com.example.core.ui.mapper.toRequest
import com.example.core.ui.mapper.toUiModel
import com.example.core.ui.model.CartItemUiModel
import com.example.core.utils.toImmutableListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.map

@HiltViewModel
class CartViewModel @Inject  constructor(
    val getCartsUseCase: GetCartsUseCase,
    private val removeCartMenuUseCase: RemoveCartMenuUseCase,
    private val removeAllCartMenuUseCase: RemoveAllCartMenuUseCase,
    val getUserAvailableVoucherUseCase: GetUserAvailableVoucherUseCase,
    val getUserAddressUseCase: GetUserAddressUseCase,
    private val updateCartQuantityUseCase: UpdateCartQuantityUseCase,
    private val createOrderUseCase: CreateOrderUseCase,
    private val updateCartHiddenUseCase: UpdateCartHiddenUseCase,
    private val updateCartNotesUseCase: UpdateCartNotesUseCase,
    private val getCalculatePriceCartUseCase: GetCalculatePriceCartUseCase
): ViewModel(){

    // Internal state holder for mutable UI flags and selections
    private val _internalState = MutableStateFlow(CartInternalState())

    // Flow for mapping available user vouchers into UI models
    val voucherFlow = getUserAvailableVoucherUseCase().map { voucher ->
        voucher.toImmutableListState { it.toUiModel() }
    }

    // Combined state for vouchers, handling selection updates
    val voucherState = combine(
        voucherFlow,
        _internalState.map { it.selectedVoucherId }.distinctUntilChanged()
    ){ resource , selectedId ->
        val currentData = resource.data

        val updatedData = currentData?.map { voucher ->
            if(selectedId != null){
                voucher.copy(isSelected = voucher.id == selectedId)
            }else{
                voucher
            }
        }?.toImmutableList()

        resource.copy(data = updatedData)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(500),
        initialValue = Resource()
    )

    // Flow for mapping user addresses into UI models
    val addressFlow = getUserAddressUseCase().map { address ->
        address.toImmutableListState { it.toUiModel() }
    }

    // Combined state for addresses, handling selection updates
    val addressState = combine(
        addressFlow,
        _internalState.map { it.selectedAddressId }.distinctUntilChanged()
    ){ resource , selectedId ->
        val currentData = resource.data

        val updatedData = currentData?.map { address ->
            if (selectedId!= null) {
                address.copy(isSelected = address.id == selectedId)
            } else {
                address
            }
        }?.toImmutableList()
        resource.copy(data = updatedData)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(500),
        initialValue = Resource()
    )

    // UI effects channel for one-time events (e.g., error messages, navigation)
    private val _uiEffect = Channel<CartUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    // Base cart flow mapped to UI model
    private val cartFlow = getCartsUseCase().map { cart -> cart.toUiModel() }

    // Selected menus flow combined with selection and reveal states
    private val selectedMenusFlow = combine(
        cartFlow,
        _internalState.map { it.selectedCartIds }.distinctUntilChanged(),
        _internalState.map { it.revealedCartIds }.distinctUntilChanged()
    ) { cartRes, selectedIds, revealedIds ->
        cartRes.menus.withUiState(selectedIds,revealedIds)
    }

    // Currently selected address reference
    private val selectedAddressFlow = addressState.map { resource ->
        resource.data?.find { it.isSelected }
    }.distinctUntilChanged()

    // Currently selected voucher reference
    private val selectedVoucherFlow = voucherState.map { resource ->
        resource.data?.find { it.isSelected }
    }.distinctUntilChanged()

    // Filtered list of menus that are currently checked/selected
    private val selectedMenus = selectedMenusFlow.map { menus ->
        menus.filter { it.isSelected }
    }.distinctUntilChanged { old, new ->
        old.map { it.cartId to it.quantity } == new.map { it.cartId to it.quantity }
    }

    // Combine all triggers needed for price calculation (Menus, Address, Voucher, Restaurant ID)
    private val calculationTriggerFlow = combine(
        selectedMenus,
        selectedAddressFlow,
        selectedVoucherFlow,
        cartFlow.map { it.restaurant.id }.distinctUntilChanged()
    ) { selectedMenus, address, voucher, restaurantId ->
        if (selectedMenus.isEmpty() || address == null) {
            null
        } else {
            Triple(
                restaurantId,
                address.id,
                voucher?.id
            ) to selectedMenus.map { it.toRequest() }
        }
    }.distinctUntilChanged()

    // Calculated price state fetched from server using debounced triggers
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val calculatedPriceState = calculationTriggerFlow
        .debounce(400L)
        .flatMapLatest { pair ->
            if (pair == null) {
                flowOf(null)
            } else {
                val (meta, items) = pair
                val (restaurantId, addressId, voucherId) = meta

                getCalculatePriceCartUseCase(
                    restaurantId = restaurantId,
                    voucherId = voucherId,
                    addressId = addressId,
                    items = items
                ).map { response ->
                    (response as? TasstyResponse.Success)?.data
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Flow for internal UI flag states
    private val uiFlagsFlow = _internalState
        .map {
            UiFlags(
                isLocationSheetVisible = it.isLocationSheetVisible,
                isVoucherSheetVisible = it.isVoucherSheetVisible,
                isRemoveItemSheetVisible = it.isRemoveItemSheetVisible,
                isDoubleCheckSheetVisible = it.isDoubleCheckSheetVisible,
                isNoteSheetVisible = it.isNoteSheetVisible,
                isDeleteAllSheetVisible = it.isDeleteAllSheetVisible,
                selectedCart = it.selectedCart,
                note = it.note,
                isLoading = it.isLoading
            )
        }
        .distinctUntilChanged()

    // Combined selection state containing menus, vouchers, and addresses
    val selectionFlow = combine(
        selectedMenusFlow,
        selectedVoucherFlow,
        selectedAddressFlow
    ) { menus, vouchers, addresses ->
        Triple(menus, vouchers, addresses)
    }

    // Final exposed UI state combining all flows
    val uiState: StateFlow<CartUiState> = combine(
            cartFlow,
            selectionFlow,
            uiFlagsFlow,
        calculatedPriceState
        ) { carts, selection, internal, calculatePrice ->
            val (menus, selectedVoucher, selectedAddress) = selection

            CartUiState(
                carts = carts.copy(menus = menus),
                isSelectAll = menus.isNotEmpty() && menus.all { it.isSelected },
                selectedAddress = selectedAddress,
                selectedVoucher = selectedVoucher,
                isLocationSheetVisible = internal.isLocationSheetVisible,
                isVoucherSheetVisible = internal.isVoucherSheetVisible,
                isRemoveItemSheetVisible = internal.isRemoveItemSheetVisible,
                isDoubleCheckSheetVisible = internal.isDoubleCheckSheetVisible,
                isDeleteAllSheetVisible = internal.isDeleteAllSheetVisible,
                selectedCart = internal.selectedCart,
                isNoteSheetVisible = internal.isNoteSheetVisible,
                calculate = calculatePrice,
                note = internal.note,
                isLoading = internal.isLoading,
                isCheckoutButtonEnabled = calculatePrice != null &&
                        calculatePrice.finalAmount > 0 &&
                        selectedAddress != null
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            CartUiState()
        )

    /**
     * Main function to process all incoming UI events (user interactions).
     * It routes the event to the appropriate handler function.
     */
    fun onEvent(event: CartUiEvent) {
        when(event) {
            // Logic Cart
            is CartUiEvent.OnCartSelectionChange -> handleCartSelection(event.cartId)
            is CartUiEvent.OnSelectAllClicked -> handleSelectAll()

            // Delete All
            is CartUiEvent.OnDismissDeleteAllSheet -> _internalState.update { it.copy(isDeleteAllSheetVisible = false) }
            is CartUiEvent.OnShowDeleteAllSheet -> handleShowDeleteAllSheet()
            is CartUiEvent.OnDeleteAll-> handleDeleteAll()

            // Increment & Decrement
            is CartUiEvent.OnDecrementQuantity -> handleDecrementQuantity(event.cartId)
            is CartUiEvent.OnIncrementQuantity -> handleIncrementQuantity(event.cartId)

            // Remove Item
            is CartUiEvent.OnShowRemoveItemSheet -> handleShowRemoveSheet(event.cartId)
            is CartUiEvent.OnDismissRemoveItemSheet -> _internalState.update { it.copy(isRemoveItemSheetVisible = false, selectedCart = null, revealedCartIds = emptySet()) }
            is CartUiEvent.OnRemoveCartItem -> handleRemoveItem(event.cartId)
            is CartUiEvent.OnRevealChange -> handleOnRevealChange(event.cartItemId,event.isRevealed)

            // Location (Open/Close/Set from sheet)
            is CartUiEvent.OnShowLocationSheet-> { _internalState.update { it.copy(isLocationSheetVisible = true) } }
            is CartUiEvent.OnDismissLocationSheet -> _internalState.update { it.copy(isLocationSheetVisible = false, selectedAddressId = null) }
            is CartUiEvent.OnAddressSelectionChanged -> handleAddressSelectionChanged(event.addressId)
            is CartUiEvent.OnSetLocationClicked -> handleSetLocationClicked()

            // Voucher (Open/Close/Set from sheet)
            is CartUiEvent.OnShowVoucherSheet -> { _internalState.update { it.copy(isVoucherSheetVisible = true) } }
            is CartUiEvent.OnDismissVoucherSheet -> _internalState.update { it.copy(isVoucherSheetVisible = false, selectedVoucherId = null) }
            is CartUiEvent.OnApplyVoucherClicked -> handleApplyVoucherClicked()
            is CartUiEvent.OnVoucherSelectionChanged -> handleVoucherSelectionChanged(event.voucherId)

            // Checkout
            is CartUiEvent.OnCheckoutClicked -> handleCheckOutClicked()
            is CartUiEvent.OnDismissDoubleCheckSheet -> _internalState.update { it.copy(isDoubleCheckSheetVisible = false) }
            is CartUiEvent.OnShowDoubleCheckSheet -> _internalState.update { it.copy(isDoubleCheckSheetVisible = true) }

            // Update Menu
            is CartUiEvent.OnDismissNoteSheet -> handleDismissEditNote()
            is CartUiEvent.OnUpdateNoteItem-> handleUpdateNotesById(event.notes)
            is CartUiEvent.OnNoteTextChange -> onNoteTextChanged(event.newNote)
            is CartUiEvent.OnNoteClicked -> handleClickEditNote(event.cartId)
        }
    }

    // Toggles the 'isChecked' status of a single cart item.
    private fun handleCartSelection(cartId: String) {
        _internalState.update { current ->
            val newSelected = if (current.selectedCartIds.contains(cartId)) {
                current.selectedCartIds - cartId
            } else {
                current.selectedCartIds + cartId
            }
            current.copy(selectedCartIds = newSelected)
        }
    }

    // Toggles the global 'Select All' status for all items in the cart.
    private fun handleSelectAll() = viewModelScope.launch {
        val menus = cartFlow.first().menus
        val allIds = menus.map { it.cartId }.toSet()

        _internalState.update { current ->
            val isAlreadyAllSelected = current.selectedCartIds.size == menus.size

            current.copy(
                selectedCartIds = if (isAlreadyAllSelected) emptySet() else allIds
            )
        }
    }

    // Stores the specific Cart item into state and sets the flag to display the removal confirmation sheet.
    private fun handleShowRemoveSheet(cartId: String) {
        val cartItem = uiState.value.carts?.menus?.find { it.cartId == cartId }
        _internalState.update { it.copy(isRemoveItemSheetVisible = true, selectedCart = cartItem) }
    }

    // Removes a specific item from the cart list and updates the global 'Select All' status.
    private fun handleRemoveItem(cartId: String) {
        viewModelScope.launch {
            removeCartMenuUseCase(cartId)
            _internalState.update { it.copy(isRemoveItemSheetVisible = false, selectedCart = null, revealedCartIds = emptySet()) }
        }
    }

    // Validates if cart has items before showing the delete-all confirmation sheet.
    private fun handleShowDeleteAllSheet() {
        viewModelScope.launch {
            val currentCart = cartFlow.first()
            if(currentCart.menus.isEmpty()){
                _uiEffect.send(CartUiEffect.ShowError("There is no menu to delete"))
            }else {
                _internalState.update { it.copy(isDeleteAllSheetVisible = true) }
            }
        }
    }

    // Clears all items from the current restaurant's cart
    private fun handleDeleteAll() {
        viewModelScope.launch {
            val currentCart = cartFlow.first()
            val id = currentCart.restaurant.id
            removeAllCartMenuUseCase(id)
            _internalState.update { it.copy(selectedCartIds = emptySet(), isDeleteAllSheetVisible = false) }
        }
    }

    // Updates the 'isSelected' status of addresses within the modal (radio button behavior).
    private fun handleAddressSelectionChanged(selectedId: String) {
        _internalState.update { currentState ->
            currentState.copy(selectedAddressId = selectedId)
        }
    }

    // Finalizes the address selection, setting the chosen address to 'selectedAddress' and dismissing the modal.
    private fun handleSetLocationClicked() {
        _internalState.update { currentState ->
            currentState.copy(
                isLocationSheetVisible = false
            )
        }
    }

    // Increments the quantity of a specific cart item, limiting it by stock count.
    private fun handleIncrementQuantity(cartId: String) {
        viewModelScope.launch {
            updateCartQuantityUseCase(cartId, isIncrement = true)
        }
    }

    // Decrements the quantity of a specific cart item, preventing it from dropping below 1.
    private fun handleDecrementQuantity(cartId: String) {
        viewModelScope.launch {
            updateCartQuantityUseCase(cartId, isIncrement = false)
        }
    }

    // Updates the 'isSelected' status of vouchers within the modal (radio button behavior).
    private fun handleVoucherSelectionChanged(selectedId: String) {
        _internalState.update { currentState ->
            currentState.copy(selectedVoucherId = selectedId)
        }
    }

    // Setting the chosen voucher to 'selectedVoucher' and dismissing the modal.
    private fun handleApplyVoucherClicked() {
        _internalState.update { currentState ->
            currentState.copy(
                isVoucherSheetVisible = false
            )
        }
    }

    // Validates inputs and handles the checkout process.
    private fun handleCheckOutClicked() {
        viewModelScope.launch {
            val selectedMenus = selectedMenusFlow.first().filter { it.isSelected }
            val selectedAddress = selectedAddressFlow.first()
            val selectedVoucher = selectedVoucherFlow.first()
            val cart = cartFlow.first()
            val totalOrder = uiState.value.calculate?.finalAmount?:0

            if (selectedMenus.isEmpty()) {
                _uiEffect.send(CartUiEffect.ShowError("Please select the menu first"))
                return@launch
            }

            if (selectedAddress == null) {
                _uiEffect.send(CartUiEffect.ShowError("Please select an address"))
                return@launch
            }

            createOrderUseCase(
                restaurantId = cart.restaurant.id,
                voucherId = selectedVoucher?.id ?:"",
                addressId = selectedAddress.id,
                totalOrder = totalOrder,
                items = selectedMenus.map { it.toRequest() }
            ).collect { result->
                when(result){
                    is TasstyResponse.Error -> {
                        _internalState.update { it.copy(isLoading = false, isDoubleCheckSheetVisible = false) }
                        _uiEffect.send(CartUiEffect.ShowError(result.meta.message))
                    }
                    is TasstyResponse.Loading -> {
                        _internalState.update { it.copy(isLoading = true, isDoubleCheckSheetVisible = false) }
                    }
                    is TasstyResponse.Success -> {
                        val selectedIds = selectedMenus.map { it.cartId }
                        updateCartHiddenUseCase(cartIds = selectedIds, isHidden = true)

                        _internalState.update {
                            it.copy(
                                isLoading = false,
                                isDoubleCheckSheetVisible = false,
                                selectedCartIds = it.selectedCartIds - selectedIds.toSet()
                            )
                        }
                        _uiEffect.send(CartUiEffect.CheckoutSuccess(id = result.data.toString(),
                            total = totalOrder.toCleanRupiahFormat())
                        )
                    }
                }
            }
        }
    }

    // Manages swipe action reveal state for cart items.
    private fun handleOnRevealChange(cartId: String, isRevealed: Boolean) {
        _internalState.update { state ->
            state.copy(
                revealedCartIds = if (isRevealed) {
                    setOf(cartId)
                } else {
                    emptySet()
                }
            )
        }
    }

    // Handles note editing or redirects to menu customization if applicable.
    private fun handleClickEditNote(cartId: String) = viewModelScope.launch {
        val currentCart = cartFlow.first()
        val currentCartItem = currentCart.menus.find { it.cartId == cartId } ?: return@launch
        if(currentCartItem.customizable){
            _uiEffect.send(CartUiEffect.NavigateDetailMenu(currentCartItem.menuId))
        }else {
            _internalState.update {
                it.copy(
                    isNoteSheetVisible = true,
                    note = currentCartItem.notes,
                    selectedCart = currentCartItem
                )
            }
        }
    }

    // Dismisses the edit note sheet.
    private fun handleDismissEditNote(){
        _internalState.update { it.copy(isNoteSheetVisible = false, note = "", selectedCart = null) }
    }

    // Updates temporary note text in state as the user types.
    private fun onNoteTextChanged(text: String) {
        _internalState.update { it.copy(note = text)}
    }

    // Updates cart notes through use case and dismisses sheet.
    private fun handleUpdateNotesById(notes: String){
        val cartId = _internalState.value.selectedCart?.cartId?:""

        viewModelScope.launch {
            updateCartNotesUseCase(cartId, notes)
            _internalState.update { it.copy(isNoteSheetVisible = false) }
        }
    }
}

/**
 * Extension function to apply selection and swipe reveal states to list of cart items.
 */
fun List<CartItemUiModel>.withUiState(
    selectedIds: Set<String>,
    revealedIds: Set<String>
): List<CartItemUiModel> {
    return map { item ->
        item.copy(
            isSelected = item.cartId in selectedIds,
            isSwipeActionVisible = item.cartId in revealedIds
        )
    }
}
