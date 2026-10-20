package com.example.core.domain.usecase

import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.SearchItem
import com.example.core.domain.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSearchPopularUseCase @Inject constructor(
    private val repository: SearchRepository
) {
    operator fun invoke () : Flow<TasstyResponse<List<SearchItem>>>{
        return repository.getSearchPopular()
    }
}