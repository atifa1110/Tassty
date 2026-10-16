package com.example.core.domain.repository


import com.example.core.data.model.OrderCalculationDto
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.request.CalculateOrderRequest
import com.example.core.data.source.remote.request.CreateOrderRequest
import com.example.core.domain.model.DetailOrder
import com.example.core.domain.model.DriverLocation
import com.example.core.domain.model.Order
import com.example.core.domain.model.OrderCalculate
import com.example.core.domain.model.PaymentChannel
import com.example.core.domain.model.Route
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun triggerOrderUpdate(orderId: String)
    fun getPaymentChannel() : Flow<TasstyResponse<List<PaymentChannel>>>

    fun createOrder(request: CreateOrderRequest): Flow<TasstyResponse<String>>

    fun getOrderCalculatePrice(request: CalculateOrderRequest) : Flow<TasstyResponse<OrderCalculate>>

    fun getUserOrder() : Flow<TasstyResponse<List<Order>>>

    fun paymentStripe(orderId: String, paymentMethod: String): Flow<TasstyResponse<String>>

    fun getDetailOrder(orderId: String) : Flow<TasstyResponse<DetailOrder>>

    fun getDriverLocation(orderId: String): Flow<DriverLocation>

    fun getDetailRoute(orderId: String): Flow<TasstyResponse<Route>>

    fun getOrderSummary(orderId: String) :  Flow<TasstyResponse<Order>>

    fun createChatChannel(orderId: String) : Flow<TasstyResponse<String>>
}