package com.example.tassty.screen.subscriptions

import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.SubscriptionUiModel
import com.example.tassty.R
import com.example.tassty.navigation.PaymentType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.serialization.StringFormat

data class SubscriptionUiState(
    val resource: Resource<ImmutableList<SubscriptionUiModel>> = Resource(isLoading = true),
    val buttonTextResId: Int = R.string.start_7_day_trial,
    val isButtonEnabled: Boolean = true,
    val footerMessage: Int = R.string.cancel_anytime_up_to_24,
)

sealed class SubscribeEvent {
    data class NavigateToPayment(val subscriptionId: String, val total: String, val type: PaymentType) : SubscribeEvent()
}