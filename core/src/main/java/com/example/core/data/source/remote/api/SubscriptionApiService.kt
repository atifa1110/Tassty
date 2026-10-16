package com.example.core.data.source.remote.api

import com.example.core.data.model.SubscriptionDto
import com.example.core.data.source.remote.network.BaseResponse
import com.example.core.data.source.remote.request.SubscribeRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST

interface SubscriptionApiService {

    @POST("/subscriptions")
    suspend fun createSubscribePayment(
        @Body request: SubscribeRequest
    ): BaseResponse<String>

    @GET("/subscriptions")
    suspend fun getSubscriptions(): BaseResponse<List<SubscriptionDto>>

    @PATCH("/subscriptions/cancel-auto-renew")
    suspend fun cancelSubscriptions(): BaseResponse<String>
}