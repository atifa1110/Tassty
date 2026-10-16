package com.example.core.domain.usecase

import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.request.CalculateOrderRequest
import com.example.core.data.source.remote.request.OrderItemRequest
import com.example.core.domain.model.OrderCalculate
import com.example.core.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCalculatePriceCartUseCase @Inject constructor(
    private val repository: OrderRepository
) {
    operator fun invoke(
        restaurantId: String,
        voucherId: String?,
        addressId: String,
        items: List<OrderItemRequest>
    ) : Flow<TasstyResponse<OrderCalculate>> {

        val request = CalculateOrderRequest(
            restaurantId,voucherId,addressId,items
        )

        return repository.getOrderCalculatePrice(request)
    }
}