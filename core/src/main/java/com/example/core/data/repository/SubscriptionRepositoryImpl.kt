package com.example.core.data.repository

import com.example.core.data.mapper.toDomain
import com.example.core.data.source.remote.datasource.SubscriptionNetworkDataSource
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.request.SubscribeRequest
import com.example.core.domain.model.Subscription
import com.example.core.domain.repository.SubscriptionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class SubscriptionRepositoryImpl @Inject constructor(
    private val dataSource: SubscriptionNetworkDataSource
) : SubscriptionRepository{

    override fun createSubscribePayment(
        subscriptionId: String,
        cardId : String
    ): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val request = SubscribeRequest(subscriptionId,cardId)
        val result = dataSource.createSubscribePayment(request)
        when(result){
            is TasstyResponse.Success -> emit(TasstyResponse.Success(
                data = result.meta.message, meta = result.meta)
            )
            is TasstyResponse.Error -> emit(result)
            is TasstyResponse.Loading -> emit(result)
        }
    }

    override fun getSubscriptions(): Flow<TasstyResponse<List<Subscription>>> = flow {
        emit(TasstyResponse.Loading())

        val result = dataSource.getSubscriptions()
        when(result){
            is TasstyResponse.Success -> emit(TasstyResponse.Success(
                result.data?.map { it.toDomain() },result.meta)
            )
            is TasstyResponse.Error -> emit(result)
            is TasstyResponse.Loading -> emit(result)
        }
    }.flowOn(Dispatchers.IO)

    override fun cancelSubscriptions(): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val result = dataSource.cancelSubscriptions()
        when(result){
            is TasstyResponse.Success -> emit(TasstyResponse.Success(
                result.meta.message,result.meta)
            )
            is TasstyResponse.Error -> emit(result)
            is TasstyResponse.Loading -> emit(result)
        }
    }
}