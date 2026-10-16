package com.example.tassty.screen.detailorder

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.Resource
import com.example.core.domain.usecase.GetDetailOrderUseCase
import com.example.core.utils.mapToResource
import com.example.core.ui.mapper.toUiModel
import com.example.core.ui.model.OrderItemUiModel
import com.example.tassty.RatingType
import com.example.tassty.navigation.OrderDetailDestination
import com.example.tassty.navigation.RatingNavArg
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailOrderViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getDetailOrderUseCase: GetDetailOrderUseCase
) : ViewModel() {

    val orderId = OrderDetailDestination.getId(savedStateHandle)

    private val _internalState = MutableStateFlow(DetailOrderInternalState())

    private val _uiEffect = Channel<DetailOrderEvent>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    val uiState: StateFlow<DetailOrderUiState> = combine(
        getDetailOrderUseCase(orderId),
        _internalState
    ) { resource, internal ->

        val orderModel = resource.mapToResource { it.toUiModel() }
        val isDriverDone = internal.markDriverAsReviewed || orderModel.data?.driverReviewId?.isNotEmpty() == true
        val isRestaurantDone = internal.markRestaurantAsReviewed || orderModel.data?.restaurantReviewId?.isNotEmpty() == true

        val updatedItems = orderModel.data?.orderItems?.map { item ->
            val isThisMenuReviewed = internal.reviewedMenuIds.contains(item.id) || item.menuReviewId.isNotEmpty()
            Log.d("OrderDetailViewModel", item.id)
            item.copy(isReviewed = isThisMenuReviewed)
        }


        DetailOrderUiState(
            detail = resource.mapToResource { it.toUiModel().copy(orderItems = updatedItems ?: emptyList()) },
            markDriverAsReviewed = isDriverDone,
            markRestaurantAsReviewed = isRestaurantDone
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetailOrderUiState()
    )

    fun onRatingMenuClick(orderItem : OrderItemUiModel) = viewModelScope.launch {
        val state = uiState.value.detail.data?: return@launch
        val data = RatingNavArg(
            orderId = state.id,
            orderNumber = state.orderNumber,
            createdAt = state.createdAt,
            menuId = orderItem.id,
            imageUrl = orderItem.imageUrl,
            name = orderItem.menuName,
            ratingType = RatingType.MENU,
            restaurantId = "",
            driverId = ""
        )
        _uiEffect.send(DetailOrderEvent.NavigateToRating(data))
    }

    fun onRatingRestClick() = viewModelScope.launch {
        val state = uiState.value.detail.data?: return@launch
        val data = RatingNavArg(
            orderId = state.id,
            orderNumber = state.orderNumber,
            createdAt = state.createdAt,
            menuId = "",
            imageUrl = state.restaurant.imageUrl,
            name = state.restaurant.name,
            ratingType = RatingType.RESTAURANT,
            restaurantId = state.restaurant.id,
            driverId = ""
        )
        _uiEffect.send(DetailOrderEvent.NavigateToRating(data))
    }

    fun onRatingDriverClick() = viewModelScope.launch {
        val state = uiState.value.detail.data?: return@launch
        val data = RatingNavArg(
            orderId = state.id,
            orderNumber = state.orderNumber,
            createdAt = state.createdAt,
            menuId = "",
            imageUrl = state.driver.profileImage,
            name = state.restaurant.name,
            ratingType = RatingType.DRIVER,
            restaurantId = "",
            driverId = state.driver.id
        )
        _uiEffect.send(DetailOrderEvent.NavigateToRating(data))
    }

    fun markDriverAsReviewed() {
       _internalState.update { it.copy(markDriverAsReviewed = true) }
    }

    fun markRestaurantAsReviewed() {
        _internalState.update { it.copy(markRestaurantAsReviewed = true) }
    }

    fun markMenuAsReviewed(menuId: String) {
        Log.d("OrderDetailViewModel", menuId)
        _internalState.update { currentState ->
            currentState.copy(
                reviewedMenuIds = currentState.reviewedMenuIds + menuId
            )
        }
    }
}