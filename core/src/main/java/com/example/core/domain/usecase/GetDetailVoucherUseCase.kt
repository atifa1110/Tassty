package com.example.core.domain.usecase

import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.DetailVoucher
import com.example.core.domain.repository.VoucherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDetailVoucherUseCase @Inject constructor(
    private val repository: VoucherRepository
) {
    operator fun invoke(voucherId: String) : Flow<TasstyResponse<DetailVoucher>>{
        return repository.getDetailVoucher(voucherId)
    }
}