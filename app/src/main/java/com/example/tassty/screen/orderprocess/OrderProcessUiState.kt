package com.example.tassty.screen.orderprocess

import com.example.core.data.source.remote.network.Resource
import com.example.core.domain.model.DriverLocation
import com.example.core.ui.model.DetailOrderUiModel
import com.example.core.ui.model.OrderStatus
import com.example.core.ui.model.RouteOrderUiModel
import com.example.tassty.navigation.RatingNavArg
import com.google.android.gms.maps.model.LatLng

data class OrderProcessUiState(
    val detail: Resource<DetailOrderUiModel> = Resource(),
    val route: Resource<RouteOrderUiModel> = Resource(),
    val driverLocation: List<DriverLocation> = emptyList(),
    val isArrivedModalVisible: Boolean = false
)

data class OrderProcessInternalUiState (
    val isArrivedModalVisible: Boolean = false
)

sealed interface OrderProcessEvent {
    data class NavigateToMessage(val channelId: String) : OrderProcessEvent
    data object NavigateBack : OrderProcessEvent
    data class ShowMessage(val message: String) : OrderProcessEvent
    data class NavigateToRatingDriver(val rating: RatingNavArg) : OrderProcessEvent
}
