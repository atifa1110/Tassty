package com.example.tassty.screen.subscriptions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.domain.usecase.CreateSubscribePaymentStripeUseCase
import com.example.core.domain.usecase.GetSubscriptionsListUseCase
import com.example.core.domain.usecase.GetUserSubscriptionStatusUseCase
import com.example.core.ui.mapper.toUiModel
import com.example.core.utils.mapToResource
import com.example.core.utils.toImmutableListState
import com.example.tassty.R
import com.example.tassty.navigation.PaymentType
import com.example.tassty.screen.orders.OrderEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    getSubscriptionsListUseCase: GetSubscriptionsListUseCase,
    getUserSubscriptionStatusUseCase: GetUserSubscriptionStatusUseCase,
) : ViewModel(){

    private val _selectedId = MutableStateFlow<String?>(null)

    private val _navigation = MutableSharedFlow<SubscribeEvent>()
    val navigation = _navigation.asSharedFlow()


    val uiState: StateFlow<SubscriptionUiState> = combine(
        getSubscriptionsListUseCase(),
        getUserSubscriptionStatusUseCase(),
        _selectedId
    ) { response, userSubResponse, selectedId ->

        val userSubscription = userSubResponse.mapToResource { it.toUiModel() }
            .data
        val currentSubscriptionId = userSubscription?.subscriptionId
        val userStatus = userSubscription?.status


        // 1. Mapping list subscription card
        val resourceList = response.toImmutableListState { index, subscription ->
            val isSelected = when {
                selectedId != null ->
                    subscription.id == selectedId

                currentSubscriptionId != null ->
                    subscription.id == currentSubscriptionId

                else ->
                    index == 0
            }

            subscription.toUiModel().copy(isSelected = isSelected)
        }

//        val selectedSubscription = resourceList.data?.find { it.isSelected }
//        val isCurrentPlanActive = selectedSubscription?.id == currentSubscriptionId
//        val hasExistingSubscription = currentSubscriptionId!= null

        val selectedSubscription = resourceList.data
            ?.firstOrNull { it.isSelected }

        val isCurrentPlanActive =
            selectedSubscription?.id == currentSubscriptionId

        val hasSubscriptionHistory =
            currentSubscriptionId != null

        val (buttonResId, isEnabled, footerResId) = when {
            // Case A: This is the subscription plan currently active for the user
            isCurrentPlanActive -> {
                when (userStatus) {
                    "TRIALING" -> {
                        Triple(R.string.active_trial, false, R.string.your_7_day_trial_is_currently_active)
                    }
                    "ACTIVE" -> {
                        Triple(R.string.subscribed, false, R.string.cancel_anytime_with_plan)
                    }
                    "PAST_DUE" -> {
                        // Payment failure scenario: Button enabled to fix/complete payment
                        Triple(R.string.pay_now, true, R.string.past_due_payment_footer)
                    }
                    else -> {
                        // For expired / cancelled on that specific plan
                        Triple(R.string.subscribe_now, true, R.string.subscription_expired_footer)
                    }
                }
            }

            // ----------------------------------------------------
            // Case B: User is viewing ANOTHER plan (Switching plans)
            // ----------------------------------------------------
            // Check if the user has a prior active or trial subscription history
            hasSubscriptionHistory -> {
                when (userStatus) {
                    // If the user is currently active/trialing/past due but viewing a different plan (Switch Plan)
                    "ACTIVE", "TRIALING" , "PAST_DUE" -> {
                        Triple(
                            R.string.subscribe_now,
                            true,
                            R.string.cancel_anytime_with_plan,
                        )
                    }

                    // If the user has history but the status is EXPIRED, CANCELLED, etc.
                    else -> {
                        Triple(
                            R.string.subscribe_now,
                            true,
                            R.string.subscription_expired_footer,
                        )
                    }
                }
            }

            // ----------------------------------------------------
            // Case C: Brand new user with no subscription history
            // ----------------------------------------------------
            else -> {
                Triple(
                    R.string.start_7_day_trial,
                    true,
                    R.string.cancel_anytime_up_to_24
                )
            }
        }

        SubscriptionUiState(
            resource = resourceList,
            buttonTextResId = buttonResId,
            isButtonEnabled = isEnabled,
            footerMessage = footerResId
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SubscriptionUiState()
        )

    fun selectedSubscription(id: String){
        _selectedId.value = id
    }

    fun subscribeToPlan() {
        val selectedSubscription = uiState.value.resource.data
            ?.firstOrNull { it.isSelected }?: return

        val subscriptionId = selectedSubscription.id
        val price = selectedSubscription.price

        viewModelScope.launch {
            _navigation.emit(
                SubscribeEvent.NavigateToPayment(
                    subscriptionId,
                    price,
                    PaymentType.SUBSCRIPTION
                )
            )

        }
    }
}