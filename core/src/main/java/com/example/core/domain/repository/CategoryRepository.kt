package com.example.core.domain.repository

import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.Category
import com.example.core.domain.model.RestaurantWithMenu
import com.example.core.domain.utils.SearchFilter
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getAllCategories(fetchFromRemote: Boolean): Flow<TasstyResponse<List<Category>>>

    fun getSearchRestaurantsByCategory(id: String, filter: SearchFilter): Flow<TasstyResponse<List<RestaurantWithMenu>>>
}