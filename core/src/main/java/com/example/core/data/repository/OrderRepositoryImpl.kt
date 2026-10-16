package com.example.core.data.repository

import android.util.Log
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.DetailOrderDto
import com.example.core.data.model.OrderCalculationDto
import com.example.core.data.model.OrderDto
import com.example.core.data.source.remote.datasource.OrderNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.request.CalculateOrderRequest
import com.example.core.data.source.remote.request.CreateChannelRequest
import com.example.core.data.source.remote.request.CreateOrderRequest
import com.example.core.data.source.remote.request.PaymentRequest
import com.example.core.domain.model.DetailOrder
import com.example.core.domain.model.DriverLocation
import com.example.core.domain.model.Order
import com.example.core.domain.model.OrderCalculate
import com.example.core.domain.model.PaymentChannel
import com.example.core.domain.model.Route
import com.example.core.domain.repository.OrderRepository
import com.example.core.ui.model.OrderStatus
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.map

class OrderRepositoryImpl @Inject constructor(
    private val dataSource: OrderNetworkDataSource
) : OrderRepository{

    private val refreshSignal = MutableSharedFlow<String>(extraBufferCapacity = 1)

    override fun triggerOrderUpdate(orderId: String) {
        refreshSignal.tryEmit(orderId)
    }

    override fun getPaymentChannel(): Flow<TasstyResponse<List<PaymentChannel>>> = flow {
        emit(TasstyResponse.Loading())

        val result = dataSource.getPaymentChannel()
        when(result){
            is TasstyResponse.Success -> {
                emit(TasstyResponse.Success(result.data?.map { it.toDomain() }, result.meta))
            }
            is TasstyResponse.Error -> {
                emit(TasstyResponse.Error(result.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun createOrder(request: CreateOrderRequest): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val result = dataSource.createOrder(request)
        when(result){
            is TasstyResponse.Success -> {
                emit(TasstyResponse.Success(result.data?.orderId, result.meta))
            }
            is TasstyResponse.Error -> {
                emit(TasstyResponse.Error(result.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun getOrderCalculatePrice(request: CalculateOrderRequest): Flow<TasstyResponse<OrderCalculate>> = flow {
        emit(TasstyResponse.Loading())

        val result = dataSource.getOrderCalculatePrice(request)
        when(result){
            is TasstyResponse.Success -> {
                emit(TasstyResponse.Success(result.data?.toDomain(), result.meta))
            }
            is TasstyResponse.Error -> {
                emit(TasstyResponse.Error(result.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun getUserOrder(): Flow<TasstyResponse<List<Order>>> = flow {
        emit(TasstyResponse.Loading())

        val result = dataSource.getUserOrder()
        when(result){
            is TasstyResponse.Success -> {
                emit(TasstyResponse.Success(result.data?.map { it.toDomain() }, result.meta))
            }
            is TasstyResponse.Error -> {
                emit(TasstyResponse.Error(result.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun paymentStripe(
        orderId: String,
        paymentMethod: String
    ): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())
        val request = PaymentRequest(paymentMethod)
        val result = dataSource.paymentStripe(orderId, request)
        when(result){
            is TasstyResponse.Success -> {
                emit(TasstyResponse.Success(result.data?.receiptUrl, result.meta))
            }
            is TasstyResponse.Error -> {
                emit(TasstyResponse.Error(result.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun getDetailOrder(
        orderId: String
    ): Flow<TasstyResponse<DetailOrder>> = callbackFlow {
        Log.d("OrderRepository", "========== GET DETAIL ORDER ==========")
        Log.d("OrderRepository", "orderId = $orderId")

        try {
            trySend(TasstyResponse.Loading())

            Log.d("OrderRepository", "Calling API...")

            val initialResult = dataSource.getDetailOrder(orderId)

            Log.d("OrderRepository", "API RESULT = $initialResult")

            when (initialResult) {

                is TasstyResponse.Success -> {
                    Log.d("OrderRepository", "API SUCCESS")
                    Log.d("OrderRepository", "API DATA = ${initialResult.data}")

                    val domainData = initialResult.data?.toDomain()

                    Log.d("OrderRepository", "DOMAIN DATA = $domainData")

                    trySend(
                        TasstyResponse.Success(
                            domainData,
                            initialResult.meta
                        )
                    )

                    Log.d("OrderRepository", "API SUCCESS SENT TO FLOW")
                }

                is TasstyResponse.Error -> {
                    Log.e(
                        "OrderRepository",
                        "API ERROR = ${initialResult.meta}"
                    )

                    trySend(
                        TasstyResponse.Error(initialResult.meta)
                    )
                }

                else -> {
                    Log.d(
                        "OrderRepository",
                        "API RESULT OTHER = $initialResult"
                    )
                }
            }

        } catch (e: Exception) {
            Log.e(
                "OrderRepository",
                "API EXCEPTION",
                e
            )
        }

        Log.d("OrderRepository", "Starting WebSocket...")
        val job = launch(Dispatchers.IO) {
            dataSource.streamOrderUpdates(orderId)
                .filter { it.type == "ORDER_UPDATE" }
                .collect { message ->

                    Log.d(
                        "OrderRepository",
                        "WS DATA RECEIVED = $message"
                    )

                    try {

                        val response = message.data?.let {
                            Gson().fromJson(
                                it,
                                DetailOrderDto::class.java
                            )
                        }

                        Log.d(
                            "OrderRepository",
                            "WS PARSED = $response"
                        )

                        if (response != null) {

                            trySend(
                                TasstyResponse.Success(
                                    response.toDomain(),
                                    message.meta ?: Meta(
                                        code = 200,
                                        status = "success",
                                        message = "success",
                                        traceId = ""
                                    )
                                )
                            )

                            Log.d(
                                "OrderRepository",
                                "WS SUCCESS SENT TO FLOW"
                            )
                        }

                    } catch (e: Exception) {

                        Log.e(
                            "OrderRepository",
                            "WS PARSING ERROR",
                            e
                        )

                        trySend(
                            TasstyResponse.Error(
                                Meta(
                                    code = 500,
                                    status = "error",
                                    message = e.localizedMessage
                                        ?: "Parsing error",
                                    traceId = ""
                                )
                            )
                        )
                    }
                }
        }

        awaitClose {
            Log.d("OrderRepository", "Flow closed")
            job.cancel()
        }

    }.flowOn(Dispatchers.IO)

    override fun getDriverLocation(orderId: String): Flow<DriverLocation> {
        return dataSource.streamOrderUpdates(orderId)
            .onStart {
                Log.d(
                    "OrderRepository",
                    "Start tracking driver location: orderId=$orderId"
                )
            }
            .filter { it.type == "DRIVER_LOCATION" }
            .mapNotNull { message ->
                message.data?.let {
                    Gson().fromJson(
                        it,
                        DriverLocation::class.java
                    )
                }
            }
            .onEach { location ->
                Log.d(
                    "OrderRepository",
                    "Driver location: orderId=$orderId, " +
                            "lat=${location.latitude}, " +
                            "lng=${location.longitude}, " +
                            "routeIndex=${location.routeIndex}"
                )
            }
            .catch { error ->
                Log.e(
                    "OrderRepository",
                    "Tracking error: orderId=$orderId",
                    error
                )
                throw error
            }
            .onCompletion{ cause ->
                Log.d(
                    "OrderRepository",
                    "Flow closed: orderId=$orderId, cause=$cause"
                )
            }
            .flowOn(Dispatchers.IO)
    }

    override fun getDetailRoute(orderId: String): Flow<TasstyResponse<Route>>  =
        refreshSignal
            .filter { it == orderId }
            .onStart { emit(orderId) }
            .transform { id ->
                emit(TasstyResponse.Loading())
                val result = dataSource.getDetailRoute(orderId = id)
                emit(when(result) {
                    is TasstyResponse.Success -> TasstyResponse.Success(result.data?.toDomain(), result.meta)
                    is TasstyResponse.Error -> TasstyResponse.Error(result.meta)
                    else -> TasstyResponse.Loading()
                })
            }.flowOn(Dispatchers.IO)


    override fun getOrderSummary(orderId: String): Flow<TasstyResponse<Order>> =
        refreshSignal
            .filter { id -> id == orderId }
            .onStart { emit(orderId) }
            .transform { id ->
                emit(TasstyResponse.Loading())
                val response = dataSource.getOrderSummary(id)
                val result = handleResponse(response)
                emit(result)

                if ((result as? TasstyResponse.Success)?.data?.status == OrderStatus.COMPLETED) {
                    return@transform
                }
            }
            .distinctUntilChanged { old, new ->
                val oldStatus = (old as? TasstyResponse.Success)?.data?.status
                val newStatus = (new as? TasstyResponse.Success)?.data?.status
                if (old is TasstyResponse.Success && new is TasstyResponse.Success) {
                    oldStatus == newStatus
                } else false
            }
            .flowOn(Dispatchers.IO)

    override fun createChatChannel(orderId: String): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val request = CreateChannelRequest(orderId)
        val result = dataSource.createChatChannel(request)
        when(result){
            is TasstyResponse.Success -> {
                emit(TasstyResponse.Success(result.data?.channel, result.meta))
            }
            is TasstyResponse.Error -> {
                emit(TasstyResponse.Error(result.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)
}

private fun handleResponse(response: TasstyResponse<OrderDto>): TasstyResponse<Order> {
    return when (response) {
        is TasstyResponse.Success -> {
            TasstyResponse.Success(response.data?.toDomain(), response.meta)
        }
        is TasstyResponse.Error -> {
            TasstyResponse.Error(response.meta)
        }
        is TasstyResponse.Loading -> {
            TasstyResponse.Loading()
        }
    }
}