package com.example.tassty.util

import com.example.core.ui.model.SubscriptionUiModel
import kotlinx.collections.immutable.toImmutableList

object SubscriptionData {
    val subcription = listOf(
        SubscriptionUiModel(
            id = "SUB-001",
            planName = "Tassty Weekly",
            price = "Rp14000",
            durationDays = 7,
            orderVoucherQuota = 2,
            priorityOrderQuota = 1,
            deliveryVoucherQuota = 2,
            maxSavings = "Rp 200.000",
            isPopular = false,
            isSelected = true
        ),
        SubscriptionUiModel(
            id = "SUB-002",
            planName = "Tassty Monthly",
            price = "Rp14000",
            durationDays = 7,
            orderVoucherQuota = 2,
            priorityOrderQuota = 1,
            deliveryVoucherQuota = 2,
            maxSavings = "Rp 200.000",
            isPopular = false,
            isSelected = false
        ),
    ).toImmutableList()
}