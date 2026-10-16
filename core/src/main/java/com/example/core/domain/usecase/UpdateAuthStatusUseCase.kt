package com.example.core.domain.usecase

import com.example.core.data.model.AppSession
import com.example.core.data.model.AuthStatus
import com.example.core.domain.repository.AuthRepository
import io.getstream.chat.android.models.App
import javax.inject.Inject

class UpdateAuthStatusUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(transform: (AppSession) -> AppSession) {
        authRepository.updateAuthStatus(transform)
    }
}
