package com.example.core.ui.model

import com.google.android.gms.location.Priority

data class SubscriptionUiModel(
    val id: String,
    val planName: String,
    val price: String,
    val durationDays: Int,
    val orderVoucherQuota: Int,
    val priorityOrderQuota : Int,
    val deliveryVoucherQuota : Int,
    val maxSavings: String,
    val isPopular: Boolean,
    val isSelected: Boolean
)
