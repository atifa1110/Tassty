package com.example.tassty.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.usecase.CancelSubscriptionUseCase
import com.example.core.domain.usecase.GetAuthStatusUseCase
import com.example.core.domain.usecase.GetUserProfileUseCase
import com.example.core.domain.usecase.GetUserSubscriptionStatusUseCase
import com.example.core.domain.usecase.LogoutUseCase
import com.example.core.domain.usecase.UpdateAuthStatusUseCase
import com.example.core.ui.mapper.toUiModel
import com.example.core.ui.model.UserUiModel
import com.example.core.utils.mapToResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val updateAuthStatusUseCase: UpdateAuthStatusUseCase,
    private val getAuthStatusUseCase: GetAuthStatusUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getUserSubscriptionStatusUseCase: GetUserSubscriptionStatusUseCase,
    private val cancelSubscriptionUseCase: CancelSubscriptionUseCase
) : ViewModel(){

    private val _internalState = MutableStateFlow(ProfileInternalState())
    private val _uiEffect = Channel<ProfileEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    private val profileFlow = getUserProfileUseCase()
        .map { resource -> resource.mapToResource { it.toUiModel() } }

    private val subscribeFlow = getUserSubscriptionStatusUseCase()
        .map { resource -> resource.mapToResource { it.toUiModel() } }

    val uiState = combine(
        _internalState,
        profileFlow,
        getAuthStatusUseCase(),
        subscribeFlow
    ){ internal , profile , status, subscribe ->

        val user = profile.data ?: UserUiModel("","Guest@email.com","Guest","Guest Number","",
            "", "",emptyList())

        ProfileUiState(
            profile = user,
            isDarkMode = status.appSettings.isDarkMode,
            isLogoutSheetVisible = internal.isLogoutSheetVisible,
            isCancelSubscribeSheetVisible = internal.isCancelSubscribeSheetVisible,
            isLoading = internal.isLoading,
            endDate = subscribe.data?.endDate.orEmpty()
        )
    }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileUiState()
    )

    fun handleShowLogoutSheet(visible: Boolean){
        _internalState.update { it.copy(isLogoutSheetVisible = visible) }
    }

    fun handleShowCancelSubscribeSheet(visible: Boolean){
        _internalState.update { it.copy(isCancelSubscribeSheetVisible = visible) }
    }

    fun onLogout() = viewModelScope.launch {
        logoutUseCase().collect { result->
            when(result){
                is TasstyResponse.Error -> {
                    _internalState.update { it.copy(isLoading = false) }
                    _uiEffect.send(ProfileEffect.NavigateToLogin)
                }
                is TasstyResponse.Loading -> {
                    _internalState.update {
                        it.copy(
                            isLogoutSheetVisible = false,
                            isLoading = true
                        )
                    }
                }
                is TasstyResponse.Success-> {
                    _internalState.update { it.copy(isLoading = false) }
                   _uiEffect.send(ProfileEffect.NavigateToLogin)
                }
            }
        }
    }

    fun onCancelSubscribe() = viewModelScope.launch {
        cancelSubscriptionUseCase().collect { result->
            when(result){
                is TasstyResponse.Error -> {
                    _internalState.update { it.copy(isCancelSubscribeSheetVisible = false, isLoading = false) }
                    _uiEffect.send(ProfileEffect.ShowMessage(result.meta.message))
                }
                is TasstyResponse.Loading -> {
                    _internalState.update {
                        it.copy(
                            isCancelSubscribeSheetVisible = false,
                            isLoading = true
                        )
                    }
                }
                is TasstyResponse.Success-> {
                    _internalState.update { it.copy(isCancelSubscribeSheetVisible = false, isLoading = false) }
                    _uiEffect.send(ProfileEffect.ShowMessage(result.data.toString()))
                }
            }
        }
    }

    fun onDarkMode(isDarkMode: Boolean){
        viewModelScope.launch {
            updateAuthStatusUseCase { currentSession ->
                currentSession.copy(
                    appSettings = currentSession.appSettings.copy(
                        isDarkMode = isDarkMode
                    ),
                )
            }
        }
    }


}