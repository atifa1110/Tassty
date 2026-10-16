package com.example.core.data.model

import com.google.gson.annotations.SerializedName

data class SubscriptionDto(
    val id: String,
    @SerializedName("plan_name")
    val planName: String,
    val price: String,
    @SerializedName("duration_days")
    val durationDays: Int,
    @SerializedName("order_voucher_quota")
    val orderVoucherQuota: Int,
    @SerializedName("priority_order_quota")
    val priorityOrderQuota : Int,
    @SerializedName("delivery_voucher_quota")
    val deliveryVoucherQuota : Int,
    @SerializedName("max_savings")
    val maxSavings: Int,
)
