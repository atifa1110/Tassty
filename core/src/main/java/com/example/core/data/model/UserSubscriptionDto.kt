package com.example.core.data.model

import com.google.gson.annotations.SerializedName

data class UserSubscriptionDto(
    val id: String,
    @SerializedName("subscription_id")
    val subscriptionId: String,
    val status: String,
    @SerializedName("is_trial")
    val isTrial: Boolean,
    @SerializedName("end_date")
    val endDate: String,
)
