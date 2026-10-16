package com.example.tassty.screen.profile

import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.UserUiModel

data class ProfileUiState(
    val profile : UserUiModel = UserUiModel("","","","","","", "",emptyList()),
    val isDarkMode: Boolean = false,
    val isLogoutSheetVisible: Boolean = false,
    val isCancelSubscribeSheetVisible: Boolean = false,
    val isLoading : Boolean = false,
    val endDate: String = ""
)

data class ProfileInternalState(
    val isLogoutSheetVisible: Boolean = false,
    val isCancelSubscribeSheetVisible: Boolean = false,
    val isLoading : Boolean = false
)

sealed class ProfileEffect {
    data class ShowMessage(val message: String) : ProfileEffect()
    data object NavigateToLogin : ProfileEffect()
}