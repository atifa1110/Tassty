package com.example.core.ui.mapper


import com.example.core.data.model.DetailVoucherDto
import com.example.core.domain.model.DetailVoucher
import com.example.core.domain.model.DiscountType
import com.example.core.domain.model.Voucher
import com.example.core.domain.model.VoucherScope
import com.example.core.domain.model.VoucherStatus
import com.example.core.domain.model.VoucherType
import com.example.core.ui.model.DetailVoucherUiModel
import com.example.core.ui.model.VoucherUiModel
import com.example.core.utils.DateFormatter
import java.time.LocalDate

fun Voucher.toUiModel(): VoucherUiModel {
    val now = LocalDate.now()
    val isUsable = status == VoucherStatus.AVAILABLE &&
            now.isAfter(startDate.minusDays(1)) &&
            now.isBefore(expiryDate.plusDays(1))

    return VoucherUiModel(
        id = this.id,
        code = this.code,
        title = this.title,
        description=this.description,
        discountType=this.discountType,
        discountValue=this.discountValue,
        minOrderValue=this.minOrderValue,
        minOrderLabel=this.minOrderLabel,
        startDate=this.startDate,
        expiryDate=this.expiryDate,
        expireLabel = DateFormatter.formatVoucherDate(this.expiryDate),
        header = if(this.status == VoucherStatus.AVAILABLE) "Available" else "Upcoming",
        status = this.status,
        isUsable = isUsable,
        isSelected = false
    )
}

fun DetailVoucher.toUiModel() : DetailVoucherUiModel{
    return DetailVoucherUiModel(
        id = this.id,
        code = this.code,
        title = this.title,
        description = this.description,
        type = this.type,
        scope =this.scope,
        maxDiscount = this.maxDiscount,
        discountType = this.discountType,
        discountValue = this.discountValue,
        minOrderValue = this.minOrderValue,
        minOrderLabel = this.minOrderLabel,
        startDate = this.startDate ,
        expiryDate =DateFormatter.formatVoucherDate(this.expiryDate),
        status = this.status,
        terms = this.terms
    )
}