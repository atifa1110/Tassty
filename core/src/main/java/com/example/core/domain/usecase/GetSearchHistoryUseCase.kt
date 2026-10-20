package com.example.core.domain.usecase

import com.example.core.domain.repository.SearchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSearchHistoryUseCase @Inject constructor(
    private val repository: SearchRepository
) {
    operator fun invoke () : Flow<List<String>>{
        return repository.getSearchHistory()
    }
}