package com.example.tassty.screen.subscriptions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.SubscriptionUiModel
import com.example.tassty.R
import com.example.tassty.component.BackTopAppBar
import com.example.tassty.component.ButtonComponent
import com.example.tassty.component.DashedDivider
import com.example.tassty.component.Divider32
import com.example.tassty.component.EmptyAddressContent
import com.example.tassty.component.HeaderTitleScreen
import com.example.tassty.component.LoadingRowState
import com.example.tassty.component.SubscriptionCard
import com.example.tassty.navigation.PaymentType
import com.example.tassty.ui.theme.LocalCustomColors
import com.example.tassty.ui.theme.LocalCustomTypography
import com.example.tassty.ui.theme.Neutral100
import com.example.tassty.ui.theme.Neutral70
import com.example.tassty.ui.theme.Orange500
import com.example.tassty.ui.theme.Pink500
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.SubscriptionData
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Composable
fun SubscriptionScreen(
    onNavigateBack:() -> Unit,
    onNavigateToPayment: (String,String, PaymentType) -> Unit,
    viewModel: SubscriptionViewModel = hiltViewModel()
){
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect (viewModel.navigation) {
        viewModel.navigation.collect { event ->
            when (event) {
                is SubscribeEvent.NavigateToPayment -> {
                    onNavigateToPayment(event.subscriptionId,event.total,event.type)
                }
            }
        }
    }
    SubscriptionContent(
        uiState = uiState,
        onCardClick = viewModel::selectedSubscription,
        onNavigateBack = onNavigateBack,
        onNavigateToPayment = viewModel::subscribeToPlan
    )
}

@Composable
fun SubscriptionContent(
    uiState: SubscriptionUiState,
    onCardClick: (String) -> Unit,
    onNavigateBack:() -> Unit,
    onNavigateToPayment: () -> Unit,
) {

    val items = uiState.resource.data?.toImmutableList()
    val selectedSubscription = items?.find { it.isSelected } ?: items?.firstOrNull()

    Scaffold (
        containerColor = LocalCustomColors.current.background,
        topBar = {
            BackTopAppBar(onBackClick = onNavigateBack)
        },
        bottomBar = {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                ButtonComponent(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.isButtonEnabled,
                    labelResId = uiState.buttonTextResId,
                    onClick = onNavigateToPayment
                )

                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(id = uiState.footerMessage),
                    color = Neutral70,
                    textAlign = TextAlign.Center,
                    style = LocalCustomTypography.current.bodySmallRegular
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "header_section"){
                SubscriptionHeader()
                Divider32()
            }

            item(key = "subscription_section"){
                SubscriptionSection(
                    onCardClick = onCardClick,
                    resource = uiState.resource
                )
            }

            item(key = "benefit_section"){
                when {
                    uiState.resource.isLoading -> {
                        //LoadingRowState()
                    }
                    uiState.resource.errorMessage != null || selectedSubscription == null -> {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    else -> {
                        SubscriptionBenefitsSection(
                            orderQuota = selectedSubscription.orderVoucherQuota,
                            priorityQuota = selectedSubscription.priorityOrderQuota,
                            deliveryQuota = selectedSubscription.deliveryVoucherQuota,
                            maxSavings = selectedSubscription.maxSavings,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionHeader(
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier
        .fillMaxWidth()
        .padding(start = 24.dp, end = 24.dp, top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HeaderTitleScreen(
            modifier = modifier.fillMaxWidth(),
            title = "Tassty Unlimited !",
            highlight = "!"
        )

        Text(
            text = "Find answers to common questions in our FAQs.",
            color = Neutral70,
            style = LocalCustomTypography.current.bodyMediumRegular
        )
    }
}

@Composable
fun SubscriptionSection(
    onCardClick: (String) -> Unit,
    resource: Resource<ImmutableList<SubscriptionUiModel>>,
) {
    val items = resource.data.orEmpty()

    when {
        resource.isLoading -> {
            LoadingRowState()
        }

        resource.errorMessage != null || items.isEmpty() -> {
            EmptyAddressContent()
        }

        else -> {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = items) { subs ->
                    SubscriptionCard(
                        title = subs.planName,
                        price = subs.price,
                        isSelected = subs.isSelected,
                        isPopular = subs.isPopular,
                        onCardClick = {
                            onCardClick(subs.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SubscriptionBenefitsSection(
    orderQuota: Int,
    priorityQuota: Int,
    deliveryQuota: Int,
    maxSavings: String,
) {
    val totalVoucher = orderQuota + priorityQuota + deliveryQuota

    Column( modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Subscription benefits",
                style = LocalCustomTypography.current.h5Bold,
                color = Neutral100
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Save up to",
                    style = LocalCustomTypography.current.bodySmallRegular,
                    color = Neutral70
                )
                Text(
                    text = maxSavings,
                    style = LocalCustomTypography.current.bodySmallBold,
                    color = Orange500
                )
                Text(
                    text = "•",
                    style = LocalCustomTypography.current.bodySmallRegular,
                    color = Neutral70
                )
                Text(
                    text = "Total",
                    style = LocalCustomTypography.current.bodySmallRegular,
                    color = Neutral70
                )
                Text(
                    text = "$totalVoucher vouchers",
                    style = LocalCustomTypography.current.bodySmallSemiBold,
                    color = Neutral100
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val benefits = listOf(
            BenefitItemData("Order vouchers", "x$orderQuota", R.drawable.star),
            BenefitItemData("Priority orders", "x$priorityQuota", R.drawable.phone),
            BenefitItemData("Delivery vouchers", "x$deliveryQuota", R.drawable.ic_delivery)
        )

        benefits.forEachIndexed { index, item ->
            BenefitRow(
                title = item.title,
                count = item.count,
                iconRes = item.iconRes
            )
            
            if (index < benefits.size - 1) {
                DashedDivider()
            }
        }
    }
}

data class BenefitItemData(
    val title: String,
    val count: String,
    val iconRes: Int
)

@Composable
fun BenefitRow(
    title: String,
    count: String,
    iconRes: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = Color(0xFFFAD2E1),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    tint = Pink500,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = title,
                style = LocalCustomTypography.current.h6Regular,
                color = Neutral100
            )
        }

        Text(
            text = count,
            style = LocalCustomTypography.current.h6Regular,
            color = Neutral70
        )
    }
}


@Preview(showBackground = true, name = "Light Mode")
@Composable
fun SubscriptionPreview() {
    TasstyTheme  {
        SubscriptionContent(
            uiState = SubscriptionUiState(
                buttonTextResId = R.string.active_trial,
                footerMessage = R.string.your_7_day_trial_is_currently_active,
                isButtonEnabled = false,
                resource = Resource(data = SubscriptionData.subcription)
            ),
            onCardClick = {},
            onNavigateBack = {},
            onNavigateToPayment = {}
        )
    }
}