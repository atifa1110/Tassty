package com.example.core.domain.repository

import androidx.paging.PagingData
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.Menu
import kotlinx.coroutines.flow.Flow

interface MenuRepository {
    fun getRecommendedMenusForHome(fetchFromRemote: Boolean): Flow<TasstyResponse<List<Menu>>>

    fun getRecommendedMenusPaged(query: String): Flow<PagingData<Menu>>

    fun getSuggestedMenus(fetchFromRemote: Boolean): Flow<PagingData<Menu>>

    suspend fun runDatabaseMaintenance()
}