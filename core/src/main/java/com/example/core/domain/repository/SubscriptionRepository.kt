package com.example.core.domain.repository

import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.Subscription
import kotlinx.coroutines.flow.Flow

interface SubscriptionRepository {

    fun createSubscribePayment(subscriptionId: String, cardId : String): Flow<TasstyResponse<String>>
    fun getSubscriptions(): Flow<TasstyResponse<List<Subscription>>>
    fun cancelSubscriptions(): Flow<TasstyResponse<String>>
}