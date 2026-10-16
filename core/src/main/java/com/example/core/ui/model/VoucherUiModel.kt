package com.example.core.ui.model

import com.example.core.domain.model.DiscountType
import com.example.core.domain.model.VoucherScope
import com.example.core.domain.model.VoucherStatus
import com.example.core.domain.model.VoucherType
import com.example.core.domain.utils.toCleanRupiahFormat
import java.time.LocalDate

data class VoucherUiModel(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val discountType: DiscountType,
    val discountValue: Int,
    val minOrderValue: Int,
    val minOrderLabel: String,
    val startDate: LocalDate,
    val expiryDate: LocalDate,
    val expireLabel: String,
    val header: String,
    val status: VoucherStatus,
    val isUsable: Boolean,
    val isSelected: Boolean,
){
    val formatMinOrder : String
        get() = minOrderValue.toCleanRupiahFormat()
}
