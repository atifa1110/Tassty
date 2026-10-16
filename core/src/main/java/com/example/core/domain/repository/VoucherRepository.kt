package com.example.core.domain.repository

import com.example.core.data.model.DetailVoucherDto
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.network.safeApiCall
import com.example.core.domain.model.DetailVoucher
import com.example.core.domain.model.Voucher
import kotlinx.coroutines.flow.Flow

interface VoucherRepository {
    fun getTodayVouchers(fetchFromRemote: Boolean): Flow<TasstyResponse<List<Voucher>>>

    fun getRestaurantVouchers(id: String): Flow<TasstyResponse<List<Voucher>>>

    fun getUserVouchers(): Flow<TasstyResponse<List<Voucher>>>

    fun getDetailVoucher(voucherId: String): Flow<TasstyResponse<DetailVoucher>>
}