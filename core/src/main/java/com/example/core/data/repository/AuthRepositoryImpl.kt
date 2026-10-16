package com.example.core.data.repository

import android.util.Log
import com.example.core.data.mapper.toDomainOtp
import com.example.core.data.model.AppSession
import com.example.core.data.model.RegistrationStep
import com.example.core.data.source.local.datastore.AppSessionDataStore
import com.example.core.data.source.remote.datasource.AuthNetworkDataSource
import com.example.core.data.source.remote.datasource.ChatStreamDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.OtpTimer
import com.example.core.domain.model.UserAddress
import com.example.core.domain.repository.AuthRepository
import com.example.core.ui.mapper.toRequestDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val chatStream: ChatStreamDataSource,
    private val authNetworkDataSource: AuthNetworkDataSource,
    private val appDataStore: AppSessionDataStore,
) : AuthRepository{

    override val authStatus: Flow<AppSession> = appDataStore.appSession

    override suspend fun updateAuthStatus(transform: (AppSession) -> AppSession) {
        appDataStore.updateAppSession(transform)
    }

    override fun register(
        email: String,
        password: String,
        fullName: String,
        role: String
    ): Flow<TasstyResponse<OtpTimer>> = flow {
        emit(TasstyResponse.Loading())
        val response = authNetworkDataSource.register(email, password, fullName, role)
        when (response) {
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                val authData = response.data
                if (authData != null) {
                    appDataStore.updateAppSession { currentSession ->
                        currentSession.copy(
                            appSettings = currentSession.appSettings.copy(
                                registrationStep = RegistrationStep.AWAITING_CONFIRMATION
                            ),
                            user = currentSession.user.copy(
                                userId = authData.userId,
                                email = authData.email,
                                name = authData.name,
                                role = authData.role
                            )
                        )
                    }
                }
                emit(TasstyResponse.Success(response.data?.toDomainOtp(), response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun verifyEmailOtp(
        email: String,
        verifyCode: String
    ): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())
        val response = authNetworkDataSource.verifyEmailOtp(email,verifyCode)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                val authData = response.data

                if (authData != null) {
                    appDataStore.updateAppSession{ currentSession ->
                        currentSession.copy(
                            appSettings = currentSession.appSettings.copy(
                                registrationStep = RegistrationStep.VERIFIED,
                                isVerified = true,
                            ),
                            tokens = currentSession.tokens.copy(
                                accessToken = authData.accessToken,
                                refreshToken = authData.refreshToken,
                            )
                        )
                    }
                }
                emit(TasstyResponse.Success(response.meta.message, response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun resendEmailOtp(email: String): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())
        val response = authNetworkDataSource.resendEmailOtp(email)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                emit(TasstyResponse.Success(response.meta.message, response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun setupAccount(address: UserAddress, cuisines: List<String>): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val request = address.toRequestDto(cuisines)
        val response = authNetworkDataSource.setupAccount(request)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                val data = response.data
                appDataStore.updateAppSession{ currentSessions ->
                    currentSessions.copy(
                        appSettings = currentSessions.appSettings.copy(
                            hasCompletedSetup = true,
                        ),
                        user = currentSessions.user.copy(
                            addressName = data?.addressName
                        ),
                        tokens = currentSessions.tokens.copy(
                            streamToken = data?.streamToken,
                        ),
                    )
                }
                emit(TasstyResponse.Success(response.meta.message,response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun login(
        email: String,
        password: String
    ): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())
        val response = authNetworkDataSource.login(email,password)
        when(response) {
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                val authData = response.data
                if (authData != null) {
                    appDataStore.updateAppSession { currentSession ->
                        currentSession.copy(
                            appSettings = currentSession.appSettings.copy(
                                isLoggedIn = true,
                            ),
                            user = currentSession.user.copy(
                                userId = authData.userId,
                                name = authData.name,
                                email = authData.email,
                                role = authData.role,
                                profileImage = authData.profileImage,
                                addressName = authData.addressName,
                            ),
                            tokens = currentSession.tokens.copy(
                                accessToken = authData.accessToken,
                                streamToken = authData.streamToken,
                                refreshToken = authData.refreshToken
                            ),
                        )
                    }
                }
                emit(TasstyResponse.Success(response.meta.message, response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun refreshToken(): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())

        val currentStatus = appDataStore.appSession.first()
        val refreshToken = currentStatus.tokens.refreshToken
        Log.d("RefreshToken",refreshToken.toString())

        if (refreshToken.isNullOrBlank()) {
            emit(TasstyResponse.Error(Meta(code = 400, status = "error", message = "Refresh token tidak ditemukan")))
            return@flow
        }

        val response = authNetworkDataSource.refreshToken(refreshToken)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                val authData = response.data
                appDataStore.updateAppSession { currentSession ->
                    currentSession.copy(
                        tokens = currentSession.tokens.copy(
                            accessToken = authData?.accessToken,
                            refreshToken = authData?.refreshToken
                        ),
                    )
                }
                emit(TasstyResponse.Success(response.meta.message, response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun forgotPassword(email: String): Flow<TasstyResponse<OtpTimer>> = flow {
        emit(TasstyResponse.Loading())
        val response = authNetworkDataSource.forgotPassword(email)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                appDataStore.updateAppSession { currentSession ->
                    currentSession.copy(
                        user = currentSession.user.copy(
                            email = email
                        ),
                    )
                }
                emit(TasstyResponse.Success(response.data?.toDomainOtp(), response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun verifyResetOtp(
        email: String,
        code: String
    ): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())
        val response = authNetworkDataSource.verifyResetOtp(email,code)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                val authData = response.data
                if (authData != null) {
                    appDataStore.updateAppSession{ currentSession ->
                        currentSession.copy(
                            tokens = currentSession.tokens.copy(
                                accessToken = authData.accessToken,
                                refreshToken = authData.refreshToken
                            ),
                        )
                    }
                }
                emit(TasstyResponse.Success(response.meta.message, response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override fun resetPassword(newPassword: String): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())
        val response = authNetworkDataSource.resetPassword(newPassword)
        when(response){
            is TasstyResponse.Error -> emit(TasstyResponse.Error(response.meta))
            is TasstyResponse.Success -> {
                appDataStore.updateAppSession { currentSession->
                    currentSession.copy(
                        user = currentSession.user.copy(
                            email = "",
                        ),
                        tokens = currentSession.tokens.copy(
                            accessToken = "",
                            refreshToken = ""
                        )
                    )
                }
                emit(TasstyResponse.Success(response.meta.message, response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun logout(): Flow<TasstyResponse<String>> = flow {
        emit(TasstyResponse.Loading())
        chatStream.removeAllDevices()
        val response = authNetworkDataSource.logout()

        when(response) {
            is TasstyResponse.Error -> {
                chatStream.disconnect()
                appDataStore.logout()
                emit(TasstyResponse.Error(response.meta))
            }
            is TasstyResponse.Success -> {
                chatStream.disconnect()
                appDataStore.logout()
                emit(TasstyResponse.Success(response.meta.message, response.meta))
            }
            else -> {}
        }
    }.flowOn(Dispatchers.IO)
}

