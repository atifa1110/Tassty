package com.example.core.data.source.remote.datasource

import com.example.core.data.model.SubscriptionDto
import com.example.core.data.source.remote.api.SubscriptionApiService
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.network.safeApiCall
import com.example.core.data.source.remote.request.SubscribeRequest
import javax.inject.Inject

class SubscriptionNetworkDataSource @Inject constructor(
    private val subscriptionApiService: SubscriptionApiService,
) {

    suspend fun createSubscribePayment(
        request: SubscribeRequest
    ): TasstyResponse<String> {
        return safeApiCall {
            subscriptionApiService.createSubscribePayment(request)
        }
    }

    suspend fun getSubscriptions(
    ): TasstyResponse<List<SubscriptionDto>> {
        return safeApiCall {
            subscriptionApiService.getSubscriptions()
        }
    }

    suspend fun cancelSubscriptions(
    ): TasstyResponse<String> {
        return safeApiCall {
            subscriptionApiService.cancelSubscriptions()
        }
    }
}
