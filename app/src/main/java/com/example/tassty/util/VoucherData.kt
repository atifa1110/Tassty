package com.example.tassty.util

import com.example.core.domain.model.DiscountType
import com.example.core.domain.model.Voucher
import com.example.core.domain.model.VoucherScope
import com.example.core.domain.model.VoucherStatus
import com.example.core.domain.model.VoucherType
import com.example.core.ui.mapper.toUiModel
import com.example.core.ui.model.VoucherUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import java.time.LocalDate

object VoucherData {
    val voucherDomain = listOf(
        Voucher(
            id = "VOU-001",
            code = "Voucher1",
            title = "Diskon 20% Semua Restoran",
            description = "Use with GoPay or 7 other options, \nmax Rp15K discount.",
            discountType = DiscountType.PERCENTAGE,
            discountValue = 20,
            minOrderValue = 75000,
            minOrderLabel = "Min. order Rp75.000",
            startDate = LocalDate.of(2025,6,10),
            expiryDate = LocalDate.of(2025,10,10),
            status = VoucherStatus.AVAILABLE,
        ),
        Voucher(
            id = "VOU-002",
            code = "Voucher3",
            title = "Chef's Special 15% Off",
            description = "Valid only at 'The Spice Garden' \nrestaurant.",
            discountType = DiscountType.PERCENTAGE,
            discountValue = 15,
            minOrderValue = 40000,
            minOrderLabel = "Min. order Rp40.000",
            startDate = LocalDate.of(2025,6,10),
            expiryDate = LocalDate.of(2025,10,10),
            status = VoucherStatus.UPCOMING,
        ),
        Voucher(
            id = "VOU-003",
            code = "Voucher3",
            title = "Diskon 20% Semua Restoran",
            description = "Use with GoPay or 7 other options, \nmax Rp15K discount.",
            discountType = DiscountType.PERCENTAGE,
            discountValue = 20,
            minOrderValue = 75000,
            minOrderLabel = "Min. order Rp75.000",
            startDate = LocalDate.of(2025,6,10),
            expiryDate = LocalDate.of(2025,10,10),
            status = VoucherStatus.AVAILABLE
        ),
    )

    val voucherUiModel: ImmutableList<VoucherUiModel>
        get() = voucherDomain.map { it.toUiModel() }.toImmutableList()

    val groupedVouchers: ImmutableMap<String, ImmutableList<VoucherUiModel>>
        get() = voucherUiModel
            .groupBy { it.header }
            .mapValues { (_, vouchers) -> vouchers.toImmutableList() }
            .toImmutableMap()
}