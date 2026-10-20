package com.example.core.data.repository

import com.example.core.data.mapper.toDomain
import com.example.core.data.source.local.datastore.SearchDataStore
import com.example.core.data.source.remote.datasource.SearchNetworkDataSource
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.FilterOptions
import com.example.core.domain.model.RestaurantWithMenu
import com.example.core.domain.model.SearchItem
import com.example.core.domain.repository.SearchRepository
import com.example.core.domain.utils.SearchFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
    private val dataSource: SearchNetworkDataSource,
    private val dataStore: SearchDataStore
): SearchRepository{

    override fun getSearchHistory(): Flow<List<String>> {
        return dataStore.searchHistoryFlow
    }

    override suspend fun saveSearchQuery(query: String) {
        return dataStore.saveSearchQuery(query)
    }

    override fun getSearchPopular(): Flow<TasstyResponse<List<SearchItem>>> = flow {
            emit(TasstyResponse.Loading())

            val result = dataSource.searchPopular()
            when(result){
                is TasstyResponse.Success -> emit(TasstyResponse.Success(
                    result.data?.map { it.toDomain() } ,result.meta)
                )
                is TasstyResponse.Error -> emit(result)
                is TasstyResponse.Loading -> emit(result)
            }
        }.flowOn(Dispatchers.IO)

    override fun getSearchRestaurants(filter: SearchFilter):
            Flow<TasstyResponse<List<RestaurantWithMenu>>> = flow {
        emit(TasstyResponse.Loading())

        val result = dataSource.searchRestaurants(filter)
        when(result){
            is TasstyResponse.Success -> emit(TasstyResponse.Success(
                result.data?.map { it.toDomain() },result.meta)
            )
            is TasstyResponse.Error -> emit(result)
            is TasstyResponse.Loading -> emit(result)
        }
    }.flowOn(Dispatchers.IO)

    override fun filterOption(): Flow<TasstyResponse<FilterOptions>> = flow {
        emit(TasstyResponse.Loading())

        val result = dataSource.filterOption()
        when(result){
            is TasstyResponse.Success -> emit(TasstyResponse.Success(
                result.data?.toDomain(),result.meta)
            )
            is TasstyResponse.Error -> emit(result)
            is TasstyResponse.Loading -> emit(result)
        }
    }.flowOn(Dispatchers.IO)
}