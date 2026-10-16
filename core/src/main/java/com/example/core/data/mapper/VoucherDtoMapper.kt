package com.example.core.data.mapper

import com.example.core.data.model.DetailVoucherDto
import com.example.core.data.model.VoucherDto
import com.example.core.domain.model.DetailVoucher
import com.example.core.domain.model.DiscountType
import com.example.core.domain.model.Voucher
import com.example.core.domain.model.VoucherScope
import com.example.core.domain.model.VoucherStatus
import com.example.core.domain.model.VoucherType
import java.time.LocalDate

fun VoucherDto.toDomain() : Voucher{
    return Voucher(
        id = this.id,
        code = this.code,
        title = this.title,
        description = this.description,
        discountType = DiscountType.valueOf(this.discountType),
        discountValue = this.discountValue,
        minOrderValue = this.minOrderValue,
        minOrderLabel = this.minOrderLabel,
        startDate = LocalDate.parse(this.startDate ?: "1970-01-01"),
        expiryDate = LocalDate.parse(this.expiryDate ?: "1970-01-01"),
        status = VoucherStatus.valueOf(this.status)
    )
}

fun DetailVoucherDto.toDomain() : DetailVoucher{
    return DetailVoucher(
        id = this.id,
        code = this.code,
        title = this.title,
        description = this.description,
        type = VoucherType.valueOf(this.type),
        scope = VoucherScope.valueOf(this.scope),
        maxDiscount = this.maxDiscount,
        discountType = DiscountType.valueOf(this.discountType),
        discountValue = this.discountValue,
        minOrderValue = this.minOrderValue,
        minOrderLabel = this.minOrderLabel,
        startDate = LocalDate.parse(this.startDate ?: "1970-01-01"),
        expiryDate = LocalDate.parse(this.expiryDate ?: "1970-01-01"),
        status = VoucherStatus.valueOf(this.status),
        terms = this.terms
    )
}