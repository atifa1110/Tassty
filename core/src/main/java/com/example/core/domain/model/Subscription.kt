package com.example.core.domain.model

data class Subscription(
    val id: String,
    val planName: String,
    val price: String,
    val durationDays: Int,
    val orderVoucherQuota: Int,
    val priorityOrderQuota : Int,
    val deliveryVoucherQuota : Int,
    val maxSavings: Int
)
