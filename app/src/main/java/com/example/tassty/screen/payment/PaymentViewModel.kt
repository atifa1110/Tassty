package com.example.tassty.screen.payment

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.CreateOrderPaymentStripeUseCase
import com.example.core.domain.usecase.CreateSubscribePaymentStripeUseCase
import com.example.core.domain.usecase.GetPaymentChannelUseCase
import com.example.core.domain.usecase.GetUserCardUseCase
import com.example.core.domain.usecase.RemoveHiddenCardUseCase
import com.example.core.utils.toListState
import com.example.core.ui.mapper.toUiModel
import com.example.core.utils.toImmutableListState
import com.example.tassty.navigation.PaymentDestination
import com.example.tassty.navigation.PaymentType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getUserCardUseCase: GetUserCardUseCase,
    private val getPaymentChannelUseCase: GetPaymentChannelUseCase,
    private val createOrderPaymentStripeUseCase: CreateOrderPaymentStripeUseCase,
    private val createSubscribePaymentStripeUseCase: CreateSubscribePaymentStripeUseCase,
    private val removeHiddenCardUseCase: RemoveHiddenCardUseCase
): ViewModel(){

    val id = PaymentDestination.getId(savedStateHandle)
    val type = PaymentDestination.getPaymentType(savedStateHandle)

    private val _navigation = MutableSharedFlow<PaymentEvent>()
    val navigation = _navigation.asSharedFlow()
    private val _internalState = MutableStateFlow(PaymentInternalState())
    val cardFlow = combine(
        getUserCardUseCase(),
        _internalState.map { it.selectedCardId }.distinctUntilChanged()
    ) { resource, selectedId ->
        resource.toImmutableListState { card ->
            card.toUiModel().copy(
                isSelected = card.id == selectedId
            )
        }
    }.flowOn(Dispatchers.Default)

    val paymentContent = getPaymentChannelUseCase().map { it.toListState { it.toUiModel() } }

    val uiState: StateFlow<PaymentUiState> = combine(
        cardFlow,
        paymentContent,
        _internalState
    ){card, payment, internal->
        val canProceed = internal.selectedCardId != null || internal.selectedChannelId != null
        val updatedChannels = payment.copy(
            data = payment.data?.map {
                it.copy(isSelected = it.channelCode == internal.selectedChannelId)
            }
        )

        PaymentUiState(
            cardPayment = card,
            paymentChannel = updatedChannels,
            selectedCardId = internal.selectedCardId,
            selectedChannelId = internal.selectedChannelId,
            isButtonEnabled = canProceed,
            isLoading = internal.isLoading
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PaymentUiState()
    )

    fun onCardSelected(cardId: String) {
        _internalState.update { it.copy(selectedCardId = cardId, selectedChannelId = null) }
    }

    fun onChannelSelected(channelId: String) {
        _internalState.update { it.copy(selectedCardId = null, selectedChannelId = channelId) }
    }

    fun onSwipeToPayment(){
        if(type == PaymentType.ORDER.name){
            onPaymentForOrder()
        }else{
            onPaymentForSubscribe()
        }
    }

    fun onPaymentForSubscribe(){
        val state = uiState.value
        val selectedCard = state.selectedCardId?: return
        val paymentMethodId = state.cardPayment.data?.find { it.id == selectedCard }?.id?:""

        viewModelScope.launch {
            Log.d("PaymentViewModel","Create Payment Subscription")
            createSubscribePaymentStripeUseCase(subscriptionId = id, cardId = paymentMethodId).collect { result ->
                when(result){
                    is TasstyResponse.Error -> {
                        _internalState.update { it.copy(isLoading = false) }
                        _navigation.emit(PaymentEvent.OnShowError(result.meta.message))
                        Log.d("PaymentViewModel",result.meta.message)
                    }
                    is TasstyResponse.Loading -> {_internalState.update { it.copy(isLoading = true) }}
                    is TasstyResponse.Success -> {
                        _internalState.update { it.copy(isLoading = false) }
                        Log.d("PaymentViewModel",result.data.toString())
                        _navigation.emit(PaymentEvent.ShowSuccessPayment(id))
                    }
                }
            }
        }
    }

    fun onPaymentForOrder(){
        val state = uiState.value
        val selectedCard = state.selectedCardId?: return
        val paymentMethodId = state.cardPayment.data?.find { it.id == selectedCard }?.id?:""

        viewModelScope.launch {
            createOrderPaymentStripeUseCase(orderId = id, paymentMethod = paymentMethodId).collect { result ->
                when(result){
                    is TasstyResponse.Error -> {
                        _internalState.update { it.copy(isLoading = false) }
                        _navigation.emit(PaymentEvent.OnShowError(result.meta.message))
                    }
                    is TasstyResponse.Loading -> {_internalState.update { it.copy(isLoading = true) }}
                    is TasstyResponse.Success -> {
                        removeHiddenCardUseCase()
                        _internalState.update { it.copy(isLoading = false) }
                        _navigation.emit(PaymentEvent.ShowSuccessPayment(id))
                    }
                }
            }
        }
    }
}