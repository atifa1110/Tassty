package com.example.core.data.source.remote.datasource

import com.example.core.data.model.FilterOptionsDto
import com.example.core.data.model.RestaurantMenuDto
import com.example.core.data.model.SearchItemDto
import com.example.core.data.source.remote.api.SearchApiService
import com.example.core.data.source.remote.api.SearchLocationApiService
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.network.safeApiCall
import com.example.core.domain.utils.SearchFilter
import javax.inject.Inject

class SearchNetworkDataSource @Inject constructor(
    private val searchApiService: SearchApiService,
    private val searchLocationApiService: SearchLocationApiService
) {
    suspend fun searchRestaurants(
        filter: SearchFilter
    ): TasstyResponse<List<RestaurantMenuDto>> {
        return safeApiCall {
            searchLocationApiService.searchRestaurants(
                keyword = filter.keyword?:"",
                minRating = filter.minRating,
                priceRange = filter.priceRange,
                mode = filter.mode,
                cuisineId = filter.cuisineId,
                sorting = filter.sorting
            )
        }
    }
    
    suspend fun filterOption(): TasstyResponse<FilterOptionsDto> {
        return safeApiCall{
           searchApiService.getFilterOption()
        }
    }

    suspend fun searchPopular(): TasstyResponse<List<SearchItemDto>> {
        return safeApiCall{
            searchApiService.getSearchPopular()
        }
    }
}
