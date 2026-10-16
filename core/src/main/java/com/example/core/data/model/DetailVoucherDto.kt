package com.example.core.data.model

import com.google.gson.annotations.SerializedName

data class DetailVoucherDto(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val type: String,

    @SerializedName("discount_type")
    val discountType: String,

    val scope: String,

    @SerializedName("discount_value")
    val discountValue: Int,

    @SerializedName("max_discount")
    val maxDiscount: Int,

    @SerializedName("min_order_value")
    val minOrderValue: Int,

    @SerializedName("min_order_label")
    val minOrderLabel: String,

    @SerializedName("start_date")
    val startDate: String?,

    @SerializedName("expiry_date")
    val expiryDate: String?,

    val status: String,
    val terms: String
)
