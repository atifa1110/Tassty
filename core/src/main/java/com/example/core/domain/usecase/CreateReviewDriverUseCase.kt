package com.example.core.domain.usecase

import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.repository.ReviewRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CreateReviewDriverUseCase @Inject constructor(
    private val repository: ReviewRepository
) {
    operator fun invoke(
        orderId: String,
        driverId: String,
        rating: Int,
        comment: String
    ): Flow<TasstyResponse<String>>{
        return repository.createReviewDriver(orderId,driverId,rating,comment)
    }
}