package com.example.core.domain.usecase

import com.example.core.domain.repository.SearchRepository
import javax.inject.Inject

class SaveSearchQueryUseCase @Inject constructor(
    private val repository: SearchRepository
) {
    suspend operator fun invoke(query: String){
        return repository.saveSearchQuery(query)
    }
}