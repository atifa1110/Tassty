package com.example.tassty.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.core.ui.model.DetailRestaurantUiModel
import com.example.core.ui.model.OperationalDayUi
import com.example.core.ui.model.RestaurantUiModel
import com.example.tassty.R
import com.example.tassty.ui.theme.Blue500
import com.example.tassty.ui.theme.Green500
import com.example.tassty.ui.theme.LocalCustomColors
import com.example.tassty.ui.theme.LocalCustomTypography
import com.example.tassty.ui.theme.Neutral10
import com.example.tassty.ui.theme.Orange500
import com.example.tassty.ui.theme.Pink500
import com.example.tassty.util.RestaurantPreviewData

@Composable
fun RestaurantSmallListCard (
    restaurant: RestaurantUiModel
){
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Neutral10),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RestaurantImageBox(
                restaurant = restaurant,
                modifier = Modifier.size(100.dp,80.dp)
            )

            RestaurantSmallListCardContent(restaurant = restaurant)
        }
    }
}

@Composable
fun RestaurantLargeListCard(
    restaurant: RestaurantUiModel,
    onClick: () -> Unit
){
    Card(
        modifier = Modifier.fillMaxWidth()
            .clickable(onClick = onClick).testTag("restaurant_large_list_card_${restaurant.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LocalCustomColors.current.cardBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RestaurantImageBox(
                restaurant = restaurant,
                modifier = Modifier.size(100.dp,112.dp)
            )

            RestaurantLargeListCardContent(restaurant = restaurant)
        }
    }
}

@Composable
fun RestaurantTinyGridCard (
    restaurant: RestaurantUiModel
){
    Card(
        modifier = Modifier.width(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LocalCustomColors.current.cardBackground)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RestaurantImageBox(
                restaurant = restaurant,
                modifier = Modifier.size(124.dp,120.dp)
            )

            RestaurantTinyGridCardContent(restaurant = restaurant)
        }
    }
}

@Composable
fun RestaurantGridCard (
    restaurant : RestaurantUiModel,
    onNavigateToDetail: () -> Unit,
){
    Card(
        modifier = Modifier.testTag("restaurant_grid_card")
            .width(156.dp)
            .clickable(onClick = onNavigateToDetail),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LocalCustomColors.current.cardBackground),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RestaurantImageBox(
                restaurant = restaurant,
                modifier = Modifier.size(140.dp,100.dp)
            )

            RestaurantGridCardContent(restaurant = restaurant)
        }
    }
}

@Composable
fun RestaurantLargeGridCard (
    restaurant : RestaurantUiModel,
    onClick: () -> Unit
){
    Card(
        modifier = Modifier
            .width(196.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LocalCustomColors.current.cardBackground)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RestaurantImageBox(
                restaurant = restaurant,
                modifier = Modifier.height(120.dp)
            )

            RestaurantLargeGridCardContent(restaurant = restaurant)
        }
    }
}

@Composable
fun RestaurantCloseStatus(
    statusMessage: String
){
    Box(
        modifier = Modifier
            .background(
                Pink500,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.clock),
                    tint = Neutral10,
                    contentDescription = "time open"
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.closed),
                    color = Neutral10,
                    style = LocalCustomTypography.current.bodySmallSemiBold
                )
            }

            Text(
                text = statusMessage,
                color = Color.White,
                style = LocalCustomTypography.current.bodySmallMedium
            )
        }
    }
}

@Composable
fun RestaurantInfoCard(
    restaurant: DetailRestaurantUiModel,
    operationalHour: String,
    onLocationClick:() -> Unit,
    onReviewsClick:() -> Unit,
    onScheduleClick:() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = LocalCustomColors.current.cardBackground2
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column (verticalArrangement = Arrangement.spacedBy(4.dp)){
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.shield_check),
                        contentDescription = stringResource(R.string.verified),
                        tint = Green500,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = stringResource(R.string.verified),
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                }
                Text(
                    text = stringResource(R.string.restaurant),
                    style = LocalCustomTypography.current.bodyXtraSmallMedium,
                    color = LocalCustomColors.current.text
                )
            }

            VerticalDivider(Modifier.height(24.dp))

            Column (
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.star),
                        contentDescription = stringResource(R.string.rating),
                        tint = Orange500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = restaurant.formatRating,
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                    Text(
                        text = restaurant.formatReviewCount,
                        style = LocalCustomTypography.current.h8Regular,
                        color = LocalCustomColors.current.text
                    )
                }

                SeeInfoButton(text = stringResource(R.string.see_reviews), onClick = onReviewsClick)
            }

            VerticalDivider(Modifier.height(24.dp))

            Column (
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.location),
                        contentDescription = "distance",
                        tint = Pink500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${restaurant.formatDistance} • ${restaurant.deliveryTime}",
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                }

                SeeInfoButton(text = stringResource(R.string.see_location), onClick = onLocationClick)
            }

            VerticalDivider(Modifier.height(24.dp))

            Column (
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.location),
                        contentDescription = "operational hour",
                        tint = Pink500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = operationalHour,
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                }

                SeeInfoButton(text = stringResource(R.string.see_schedule), onClick = onScheduleClick)
            }
        }
    }
}

@Composable
fun RestaurantShortInfoCard(
    rating: String,
    totalReviews: String,
    todayHour: String,
    onScheduleClick:() -> Unit = {},
    onReviewsClick:() -> Unit = {},
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = LocalCustomColors.current.background
        )
    ) {
        Row(modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column (verticalArrangement = Arrangement.spacedBy(4.dp)){
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.shield_check),
                        contentDescription = "Verified",
                        tint = Green500,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = stringResource(R.string.verified),
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                }
                Text(
                    text = stringResource(R.string.restaurant),
                    style = LocalCustomTypography.current.bodyXtraSmallMedium,
                    color = LocalCustomColors.current.text
                )
            }

            VerticalDivider(Modifier.height(24.dp))

            Column (
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.star),
                        contentDescription = "Rating",
                        tint = Orange500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = rating,
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                    Text(
                        text = totalReviews,
                        style = LocalCustomTypography.current.h8Regular,
                        color = LocalCustomColors.current.text
                    )
                }

                SeeInfoButton(text = stringResource(R.string.see_reviews), onClick = onReviewsClick)
            }

            VerticalDivider(Modifier.height(24.dp))

            Column (
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.location),
                        contentDescription = "Distance",
                        tint = Pink500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = todayHour,
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                }

                SeeInfoButton(text = stringResource(R.string.see_schedule), onClick = onScheduleClick)
            }
        }
    }
}

@Composable
fun RestaurantMenuInfoCard(
    rating: String,
    review: String,
    deliveryCost: String,
    deliveryTime: String,
    onReviewsClick:() -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = LocalCustomColors.current.cardBackground
        )
    ) {
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column (
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.star),
                        contentDescription = "Rating",
                        tint = Orange500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = rating,
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                    Text(
                        text = review,
                        style = LocalCustomTypography.current.h8Regular,
                        color = LocalCustomColors.current.text
                    )
                }

                SeeInfoButton(text = "See reviews", onClick = onReviewsClick)
            }

            VerticalDivider(Modifier.height(24.dp))

            Column (
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.star),
                        contentDescription = "delivery",
                        tint = Orange500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = deliveryCost,
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                }

                Text(
                    text = "Delivery",
                    style = LocalCustomTypography.current.bodyXtraSmallMedium,
                    color = LocalCustomColors.current.text
                )
            }

            VerticalDivider(Modifier.height(24.dp))

            Column (
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.clock),
                        contentDescription = "estimation time",
                        tint = Blue500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = deliveryTime,
                        style = LocalCustomTypography.current.h6Bold,
                        color = LocalCustomColors.current.headerText
                    )
                }

                Text(
                    text = "Estimation time",
                    style = LocalCustomTypography.current.bodyXtraSmallMedium,
                    color = LocalCustomColors.current.text
                )
            }
        }
    }
}

@Composable
fun RestaurantOperationalCard(day: OperationalDayUi) {
    val isToday = day.isToday
    val bgColor = if (isToday) LocalCustomColors.current.background else Color.Transparent
    val iconColor = if (isToday) Color(0xFF7251F8) else LocalCustomColors.current.iconDisable

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.calendar),
                contentDescription = "Day Icon",
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )

            Text(
                text = day.day,
                style = if (isToday) LocalCustomTypography.current.h6Bold else LocalCustomTypography.current.h6Regular,
                color = if(isToday) LocalCustomColors.current.headerText else LocalCustomColors.current.text
            )
        }

        Text(
            text = day.hours,
            style = if (isToday) LocalCustomTypography.current.bodySmallBold else LocalCustomTypography.current.bodySmallMedium,
            color = if(isToday) LocalCustomColors.current.headerText else LocalCustomColors.current.text
        )
    }
}

@Composable
fun SeeInfoButton(
    text : String,
    onClick:() -> Unit
){
    Row (
        modifier = Modifier.clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ){
        Text(
            text = text,
            style= LocalCustomTypography.current.bodyXtraSmallMedium,
            color = Orange500
        )
        Icon(
            painter = painterResource(R.drawable.arrow_left_up),
            contentDescription ="",
            tint = Orange500,
            modifier = Modifier.size(14.dp)
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//fun RestaurantListCardPreview() {
//    Column(
//        verticalArrangement = Arrangement.spacedBy(10.dp)
//    ) {
//        RestaurantSmallListCard(restaurant = RestaurantPreviewData.restaurantUiList[0])
//        RestaurantLargeListCard(restaurant = RestaurantPreviewData.restaurantUiList[0],
//            onClick = {})
//    }
//}

//@Preview(showBackground = true)
//@Composable
//fun RestaurantGridCardPreview() {
//    Column(
//        verticalArrangement = Arrangement.spacedBy(8.dp)
//    ) {
//        Row (horizontalArrangement = Arrangement.spacedBy(8.dp)){
//            RestaurantTinyGridCard(restaurant = RestaurantPreviewData.restaurantUiList[0])
//            RestaurantGridCard(restaurant = RestaurantPreviewData.restaurantUiList[0],
//                onNavigateToDetail = {})
//        }
//        RestaurantLargeGridCard(restaurant = RestaurantPreviewData.restaurantUiList[0], onClick = {})
//    }
//}