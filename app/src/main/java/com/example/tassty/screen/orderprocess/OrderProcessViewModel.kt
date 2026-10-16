package com.example.tassty.screen.orderprocess

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.DriverLocation
import com.example.core.domain.usecase.CreateChatChannelUseCase
import com.example.core.domain.usecase.GetDetailOrderRouteUseCase
import com.example.core.domain.usecase.GetDetailOrderUseCase
import com.example.core.domain.usecase.GetDriverLocationUseCase
import com.example.core.ui.mapper.toUiModel
import com.example.core.ui.mapper.toUiOrderModel
import com.example.core.ui.model.OrderItemUiModel
import com.example.core.ui.model.OrderStatus
import com.example.core.utils.mapToResource
import com.example.tassty.RatingType
import com.example.tassty.navigation.OrderProcessDestination
import com.example.tassty.navigation.RatingNavArg
import com.example.tassty.screen.detailorder.DetailOrderEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderProcessViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getDetailOrderUseCase: GetDetailOrderUseCase,
    private val createChatChannelUseCase: CreateChatChannelUseCase,
    private val getDetailOrderRouteUseCase: GetDetailOrderRouteUseCase,
    private val getDriverLocationUseCase: GetDriverLocationUseCase
) : ViewModel() {

    val orderId = OrderProcessDestination.getId(savedStateHandle)

    private val _internalState = MutableStateFlow(OrderProcessInternalUiState())
    private val _events = MutableSharedFlow<OrderProcessEvent>()
    val events: SharedFlow<OrderProcessEvent> = _events.asSharedFlow()

    private var arrivedModalJob: Job? = null

    val driverLocations = getDriverLocationUseCase(orderId)
            .runningFold(emptyList<DriverLocation>()) { locations, location ->
                locations + location
            }

    private val detailOrder = getDetailOrderUseCase(orderId)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                TasstyResponse.Loading()
            )

    val uiState: StateFlow<OrderProcessUiState> = combine(
        detailOrder,
        getDetailOrderRouteUseCase(orderId),
        driverLocations,
        _internalState
    ) { detailResource, routeResource, driverLocation, internal ->

        val detailUi = detailResource.mapToResource { it.toUiModel() }
        val baseRouteUi = routeResource.mapToResource { it.toUiOrderModel() }

        OrderProcessUiState(
            detail = detailUi,
            route = baseRouteUi,
            driverLocation = driverLocation,
            isArrivedModalVisible = internal.isArrivedModalVisible
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OrderProcessUiState()
    )

    init {
        observeOrderCompleted()
    }

    private fun observeOrderCompleted() {
        viewModelScope.launch {
            detailOrder
                .map { it.mapToResource { order -> order.toUiModel() }.data?.status }
                .distinctUntilChanged()
                .collect { status ->
                    if (status == OrderStatus.COMPLETED) {
                        showArrivedModal()
                    }
                }
        }
    }

    private fun showArrivedModal() {
        arrivedModalJob?.cancel()
        arrivedModalJob = viewModelScope.launch {
            delay(3000)
            _internalState.update {
                it.copy(
                    isArrivedModalVisible = true
                )
            }
        }
    }

    fun onDismissModal() = viewModelScope.launch {
        _events.emit(OrderProcessEvent.NavigateBack)
        _internalState.update { it.copy(isArrivedModalVisible = false) }
    }

    fun onChatClicked() = viewModelScope.launch {
        val currentDetail = uiState.value.detail.data
        val currentCid = currentDetail?.chatChannelId

        if (!currentCid.isNullOrEmpty()) {
            _events.emit(OrderProcessEvent.NavigateToMessage(currentCid))
            return@launch
        }

        createChatChannelUseCase(orderId).collect { resource ->
            when (resource) {
                is TasstyResponse.Loading -> {}
                is TasstyResponse.Success -> {
                    val channelId = resource.data ?: ""
                    _events.emit(OrderProcessEvent.NavigateToMessage(channelId))
                }
                is TasstyResponse.Error -> {
                    _events.emit(OrderProcessEvent.ShowMessage(resource.meta.message))
                }
            }
        }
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
        _events.emit(OrderProcessEvent.NavigateToRatingDriver(data))
    }
}