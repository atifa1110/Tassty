package com.example.core.data.source.remote.api

import com.example.core.data.model.FilterOptionsDto
import com.example.core.data.model.RestaurantMenuDto
import com.example.core.data.model.SearchItemDto
import com.example.core.data.source.remote.network.BaseResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface SearchApiService {
    @GET("filters")
    suspend fun getFilterOption(
    ): BaseResponse<FilterOptionsDto>

    @GET("search/popular")
    suspend fun getSearchPopular(
    ): BaseResponse<List<SearchItemDto>>
}