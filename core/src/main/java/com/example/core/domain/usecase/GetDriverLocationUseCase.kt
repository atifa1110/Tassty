package com.example.core.domain.usecase

import com.example.core.data.model.DriverLocationDto
import com.example.core.domain.model.DriverLocation
import com.example.core.domain.repository.OrderRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDriverLocationUseCase @Inject constructor(
    private val repository: OrderRepository
){
    operator fun invoke(orderId:String) : Flow<DriverLocation>{
        return repository.getDriverLocation(orderId)
    }
}