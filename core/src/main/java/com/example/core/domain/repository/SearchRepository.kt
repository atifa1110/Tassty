package com.example.core.domain.repository

import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.FilterOptions
import com.example.core.domain.model.RestaurantWithMenu
import com.example.core.domain.model.SearchItem
import com.example.core.domain.utils.SearchFilter
import kotlinx.coroutines.flow.Flow

interface SearchRepository {

    fun getSearchHistory(): Flow<List<String>>

    suspend fun saveSearchQuery(query: String)

    fun getSearchPopular(): Flow<TasstyResponse<List<SearchItem>>>

    fun getSearchRestaurants(filter: SearchFilter): Flow<TasstyResponse<List<RestaurantWithMenu>>>

    fun filterOption(): Flow<TasstyResponse<FilterOptions>>
}