package com.example.core.domain.usecase

import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.UserSubscription
import com.example.core.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserSubscriptionStatusUseCase @Inject constructor(
    private val repository: UserRepository
) {
    operator fun invoke(): Flow<TasstyResponse<UserSubscription>> {
        return repository.getUserSubscription()
    }
}