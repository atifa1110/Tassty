package com.example.tassty.screen.address

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.DeleteUserAddressUseCase
import com.example.core.domain.usecase.GetUserAddressUseCase
import com.example.core.ui.mapper.toUiModel
import com.example.core.utils.toImmutableListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddressViewModel @Inject constructor(
    private val getUserAddressUseCase: GetUserAddressUseCase,
    private val deleteUserAddressUseCase: DeleteUserAddressUseCase
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AddressTab.ALL)

    private val _uiEvent = Channel<AddressEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private val _internalState = MutableStateFlow(AddressInternalState())

    private val addressDataFlow = getUserAddressUseCase().map { response ->
        response.toImmutableListState { address -> address.toUiModel() }
    }.flowOn(Dispatchers.Default)

    private val allAddressesFlow = combine(
        addressDataFlow,
        _internalState
            .map { Pair(it.revealedAddressIds, it.deletedAddressIds) }.distinctUntilChanged()
    ) { resourceState, (revealedIds, deletedIds) ->
        val updatedList = resourceState.data
            ?.filter { address -> !deletedIds.contains(address.id) }
            ?.map { address ->
                address.copy(
                    isSwipeActionVisible = revealedIds.contains(address.id)
                )
            }
            ?.toImmutableList()
        resourceState.copy(data = updatedList)
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val uiState = combine(
        allAddressesFlow,
        _selectedTab,
        _internalState
    ) { resource, tab, internal ->
        val filteredData = if (tab.type == null) {
            resource.data
        } else {
            resource.data?.filter { it.addressType == tab.type }?.toImmutableList()
        }
        AddressUiState(
            selectedTab = tab,
            addressResource = resource.copy(data = filteredData),
            selectedAddress = internal.selectedAddress,
            isDeleteCardSheetVisible = internal.isDeleteCardSheetVisible,
            revealedAddressIds = internal.revealedAddressIds
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AddressUiState()
    )

    fun onTabSelected(tab: AddressTab) {
        _selectedTab.value = tab
    }

    fun onRevealChange(addressId: String, isRevealed: Boolean) {
        _internalState.update { state ->
            state.copy(
                revealedAddressIds = if (isRevealed) {
                    setOf(addressId)
                } else {
                    emptySet()
                }
            )
        }
    }

    fun handleDeleteAddressById(addressId: String){
        viewModelScope.launch {
            deleteUserAddressUseCase(addressId = addressId).collect { result->
                when(result){
                    is TasstyResponse.Error -> {
                        _internalState.update {
                            it.copy(
                                selectedAddress = null,
                                isDeleteCardSheetVisible = false
                            )
                        }
                        _uiEvent.send(AddressEvent.ShowMessage(result.meta.message))
                    }
                    is TasstyResponse.Loading -> {}
                    is TasstyResponse.Success -> {
                        _internalState.update {
                            it.copy(
                                selectedAddress = null,
                                isDeleteCardSheetVisible = false,
                                revealedAddressIds = emptySet(),
                                deletedAddressIds = it.deletedAddressIds + addressId
                            )
                        }
                        _uiEvent.send(AddressEvent.ShowMessage(result.data?:""))
                    }
                }
            }
        }
    }

    fun onDismissDeleteAddress(){
        _internalState.update {
            it.copy(
                selectedAddress = null,
                isDeleteCardSheetVisible = false,
                revealedAddressIds = emptySet()
            )
        }
    }

    fun onSelectedAddress(addressId: String){
        _internalState.update { it.copy(selectedAddress = addressId, isDeleteCardSheetVisible = true) }
    }
}

