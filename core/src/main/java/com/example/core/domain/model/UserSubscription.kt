package com.example.core.domain.model

import java.time.LocalDateTime

data class UserSubscription(
    val id: String,
    val subscriptionId: String,
    val status: String,
    val isTrial: Boolean,
    val endDate: LocalDateTime
)
