package com.example.core.data.mapper

import com.example.core.data.model.SubscriptionDto
import com.example.core.domain.model.Subscription

fun SubscriptionDto.toDomain() : Subscription {
    return Subscription(
        id = this.id,
        planName = this.planName,
        price = this.price,
        durationDays = this.durationDays,
        orderVoucherQuota = this.orderVoucherQuota,
        priorityOrderQuota = this.priorityOrderQuota,
        deliveryVoucherQuota = this.deliveryVoucherQuota,
        maxSavings = this.maxSavings,
    )
}