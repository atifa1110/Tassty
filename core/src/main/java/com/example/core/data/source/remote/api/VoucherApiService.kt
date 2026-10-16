package com.example.core.data.source.remote.api

import com.example.core.data.model.DetailVoucherDto
import com.example.core.data.model.VoucherDto
import com.example.core.data.source.remote.network.BaseResponse
import com.example.core.domain.model.DetailVoucher
import retrofit2.http.GET
import retrofit2.http.Path

interface VoucherApiService{
    @GET("vouchers/todays")
    suspend fun getTodayVoucher()
    : BaseResponse<List<VoucherDto>>

    @GET("vouchers/restaurant/{restId}")
    suspend fun getRestaurantVoucher(
        @Path("restId") restId: String
    ): BaseResponse<List<VoucherDto>>

    @GET("vouchers/user")
    suspend fun getUserVoucher(
    ): BaseResponse<List<VoucherDto>>

    @GET("vouchers/{voucherId}")
    suspend fun getDetailVoucher(
        @Path("voucherId") voucherId: String
    ): BaseResponse<DetailVoucherDto>
}
