package com.example.core.data.source.remote.datasource

import com.example.core.data.model.MenuDto
import com.example.core.data.source.remote.api.MenuApiService
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.network.safeApiCall
import javax.inject.Inject

class MenuNetworkDataSource @Inject constructor(
    private val service: MenuApiService
){
    suspend fun getRecommendedMenus(query: String, page: Int, limit: Int = 10) : TasstyResponse<List<MenuDto>>{
        return safeApiCall {
            service.getRecommendedMenus(query,page,limit)
        }
    }

    suspend fun getSuggestedMenus(page: Int, limit: Int = 10) : TasstyResponse<List<MenuDto>>{
        return safeApiCall {
            service.getSuggestedMenus(page,limit)
        }
    }
}