package com.example.core.data.model

data class AppSettings(
    val isDarkMode: Boolean = false,
    val isBoardingCompleted: Boolean = false,
    val isLoggedIn: Boolean = false,
    val registrationStep: RegistrationStep = RegistrationStep.NONE,
    val isVerified: Boolean = false,
    val hasCompletedSetup: Boolean = false,
    val isSkipped : Boolean = false
)

data class UserProfile(
    val userId: String? = null,
    val role: String? = null,
    val email: String? = null,
    val name: String? = null,
    val phone: String? = null,
    val profileImage: String? = null,
    val addressName: String? = null,
    val points: Int = 0,
    val membershipTier: String = "REGULAR"
)

data class AuthTokens(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val streamToken: String? = null,
    val firebaseToken: String? = null
)

data class AppSession(
    val appSettings: AppSettings = AppSettings(),
    val user: UserProfile = UserProfile(),
    val tokens: AuthTokens = AuthTokens(),
    val isLoading: Boolean = false
)


data class AuthStatus(
    val isDarkMode : Boolean = false,
    val isBoardingCompleted: Boolean = false,
    val isLoggedIn: Boolean = false,
    val registrationStep: RegistrationStep = RegistrationStep.NONE,
    val isVerified: Boolean = false,
    val hasCompletedSetup: Boolean = false,
    val isLoading: Boolean = false,
    val userId: String? =null,
    val role: String? = null,
    val email: String? = null,
    val name: String? = null,
    val phone: String? = null,
    val profileImage: String?= null,
    val addressName: String? = null,
    val accessToken: String?=null,
    val refreshToken: String?=null,
    val streamToken: String?=null,
    val firebaseToken: String? = null
)

enum class RegistrationStep {
    NONE,
    REGISTERING,
    AWAITING_CONFIRMATION,
    REGISTERED,
    VERIFIED
}

