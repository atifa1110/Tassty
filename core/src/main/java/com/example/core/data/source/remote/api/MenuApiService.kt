package com.example.core.data.source.remote.api

import com.example.core.data.model.MenuDto
import com.example.core.data.source.remote.network.BaseResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MenuApiService {

    @GET("menus/recommended")
    suspend fun getRecommendedMenus(
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int = 10
    ): BaseResponse<List<MenuDto>>

    @GET("menus/suggested")
    suspend fun getSuggestedMenus(
        @Query("page") page: Int,
        @Query("limit") limit: Int = 10
    ): BaseResponse<List<MenuDto>>
}