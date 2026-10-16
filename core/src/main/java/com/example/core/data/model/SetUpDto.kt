package com.example.core.data.model

import com.google.gson.annotations.SerializedName

data class SetupDto(
    val clientSecret: String
)

data class OrderData(
    @SerializedName("order_id")
    val orderId: String
)

data class OrderCalculationDto(
    val subtotal : Int,
    @SerializedName("deliver_fee")
    val deliveryFee : Int,
    val discount : Int,
    @SerializedName("final_amount")
    val finalAmount : Int
)