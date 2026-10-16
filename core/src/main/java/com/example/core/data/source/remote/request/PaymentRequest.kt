package com.example.core.data.source.remote.request

import com.google.gson.annotations.SerializedName

data class PaymentRequest(
    @SerializedName("card_id")
    val cardId: String
)
