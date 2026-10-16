package com.example.core.data.source.remote.request

import com.google.gson.annotations.SerializedName

data class SubscribeRequest(
    @SerializedName("subscription_id")
    val subscriptionId: String,

    @SerializedName("card_id")
    val cardId: String,
)
