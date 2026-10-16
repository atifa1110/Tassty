package com.example.core.domain.model

import java.time.LocalDate

data class Voucher (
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
    val status: VoucherStatus
)

enum class VoucherType(val displayName: String) {
    DISCOUNT("Discount"),
    SHIPPING("Shipping"),
    CASHBACK("Cashback")
}

enum class DiscountType(val displayName: String) {
    PERCENTAGE("Percentage"),
    FIXED("Fixed"),
}

enum class VoucherScope {
    GLOBAL,
    RESTAURANT
}

enum class VoucherStatus { AVAILABLE, USED, EXPIRED, UPCOMING, OUT_OF_STOCK, CLOSED }