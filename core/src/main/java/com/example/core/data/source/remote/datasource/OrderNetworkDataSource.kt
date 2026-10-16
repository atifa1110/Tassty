package com.example.core.data.source.remote.datasource

import android.util.Log
import com.example.core.data.model.ChatChannelResponse
import com.example.core.data.model.DetailOrderDto
import com.example.core.data.model.OrderCalculationDto
import com.example.core.data.model.OrderData
import com.example.core.data.model.OrderDto
import com.example.core.data.model.PaymentChannelDto
import com.example.core.data.model.PaymentDto
import com.example.core.data.model.RouteDto
import com.example.core.data.model.WebSocketMessage
import com.example.core.data.source.remote.api.OrderApiService
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.network.safeApiCall
import com.example.core.data.source.remote.request.CalculateOrderRequest
import com.example.core.data.source.remote.request.CreateChannelRequest
import com.example.core.data.source.remote.request.CreateOrderRequest
import com.example.core.data.source.remote.request.PaymentRequest
import com.google.gson.Gson
import io.github.jan.supabase.SupabaseClient
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import javax.inject.Inject

class OrderNetworkDataSource @Inject constructor(
    private val apiService: OrderApiService,
    private val supabase: SupabaseClient,
    private val httpClient: HttpClient,
    private val gson: Gson
) {

    suspend fun getPaymentChannel() : TasstyResponse<List<PaymentChannelDto>>{
        return safeApiCall { apiService.getPaymentChannel() }
    }

    suspend fun createOrder(request: CreateOrderRequest) : TasstyResponse<OrderData>{
        return safeApiCall { apiService.createOrder(request) }
    }

    suspend fun getOrderCalculatePrice(request: CalculateOrderRequest) : TasstyResponse<OrderCalculationDto>{
        return safeApiCall { apiService.getOrderCalculatePrice(request) }
    }

    suspend fun getUserOrder() : TasstyResponse<List<OrderDto>>{
        return safeApiCall { apiService.getUserOrders() }
    }

    suspend fun paymentStripe(orderId: String, request: PaymentRequest) : TasstyResponse<PaymentDto>{
        return safeApiCall { apiService.paymentStripe(orderId,request)}
    }

    suspend fun getDetailOrder(orderId: String) : TasstyResponse<DetailOrderDto>{
        return safeApiCall { apiService.getDetailOrder(orderId) }
    }

    fun streamOrderUpdates(orderId: String): Flow<WebSocketMessage> = callbackFlow {
        val job = launch(Dispatchers.IO) {
            try {
                httpClient.webSocket(
                    urlString = "ws://10.0.2.2:3000/orders/$orderId"
                ) {
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val message = frame.readText()
                            val response = gson.fromJson(
                                message,
                                WebSocketMessage::class.java
                            )

                            trySend(response)
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "Order Data",
                    "WebSocket error: ${e.localizedMessage}",
                    e
                )
                close(e)
            }
        }

        awaitClose {
            job.cancel()
        }
    }.flowOn(Dispatchers.IO)

    suspend fun getDetailRoute(orderId: String): TasstyResponse<RouteDto>{
        return safeApiCall { apiService.getDetailRoute(orderId)}
    }

    suspend fun getOrderSummary(orderId: String) : TasstyResponse<OrderDto>{
        return safeApiCall { apiService.getOrderSummary(orderId) }
    }

    suspend fun createChatChannel(request: CreateChannelRequest) : TasstyResponse<ChatChannelResponse>{
        return safeApiCall { apiService.createChatChannel(request) }
    }
}