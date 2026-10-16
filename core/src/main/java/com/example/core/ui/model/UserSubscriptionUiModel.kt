package com.example.core.ui.model

data class UserSubscriptionUiModel(
    val id: String,
    val subscriptionId: String,
    val status: String,
    val isTrial: Boolean,
    val endDate: String
)
