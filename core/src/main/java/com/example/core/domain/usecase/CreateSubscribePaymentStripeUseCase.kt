package com.example.core.domain.usecase

import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CreateSubscribePaymentStripeUseCase @Inject constructor(
    private val repository: SubscriptionRepository
) {
    operator fun invoke (
        subscriptionId: String,
        cardId : String
    ): Flow<TasstyResponse<String>>{
        return repository.createSubscribePayment(subscriptionId,cardId)
    }
}