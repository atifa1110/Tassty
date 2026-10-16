package com.example.core.ui.model

import com.example.core.domain.model.DiscountType
import com.example.core.domain.model.VoucherScope
import com.example.core.domain.model.VoucherStatus
import com.example.core.domain.model.VoucherType
import java.time.LocalDate

data class DetailVoucherUiModel (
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
    val expiryDate: String,
    val status: VoucherStatus,
    val terms: String
)