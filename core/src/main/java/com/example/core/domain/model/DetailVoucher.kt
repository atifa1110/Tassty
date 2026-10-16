package com.example.core.domain.model

import java.time.LocalDate

data class DetailVoucher(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val type: VoucherType,
    val discountType: DiscountType,
    val scope: VoucherScope,
    val discountValue: Int,
    val maxDiscount: Int,
    val minOrderValue: Int,
    val minOrderLabel: String,
    val startDate: LocalDate,
    val expiryDate: LocalDate,
    val status: VoucherStatus,
    val terms: String
)
