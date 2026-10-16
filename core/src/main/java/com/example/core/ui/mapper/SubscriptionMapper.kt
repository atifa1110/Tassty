package com.example.core.ui.mapper

import com.example.core.domain.model.Subscription
import com.example.core.domain.utils.toCleanRupiahFormat
import com.example.core.ui.model.SubscriptionUiModel

fun Subscription.toUiModel() : SubscriptionUiModel {
    return SubscriptionUiModel(
        id = this.id,
        planName = this.planName,
        price = this.price,
        durationDays = this.durationDays,
        orderVoucherQuota = this.orderVoucherQuota,
        priorityOrderQuota = this.priorityOrderQuota,
        deliveryVoucherQuota = this.deliveryVoucherQuota,
        maxSavings = this.maxSavings.toCleanRupiahFormat(),
        isPopular = false,
        isSelected = false
    )
}