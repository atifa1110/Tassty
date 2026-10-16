package com.example.tassty.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.star
import com.example.tassty.R
import com.example.tassty.ui.theme.LocalCustomTypography
import com.example.tassty.ui.theme.Neutral10
import com.example.tassty.ui.theme.Neutral100
import com.example.tassty.ui.theme.Neutral20
import com.example.tassty.ui.theme.Neutral30
import com.example.tassty.ui.theme.Neutral60
import com.example.tassty.ui.theme.Neutral70
import com.example.tassty.ui.theme.Orange100
import com.example.tassty.ui.theme.Orange50
import com.example.tassty.ui.theme.Orange500
import com.example.tassty.ui.theme.Orange900
import com.example.tassty.ui.theme.TasstyTheme

@Composable
fun SubscriptionCard(
    title: String,
    price: String,
    isSelected: Boolean = false,
    isPopular: Boolean = false,
    onCardClick: () -> Unit = {}
) {

    val backgroundColor = if (isSelected) Orange50 else Neutral20
    val borderColor = if (isSelected) Orange500 else Color.Transparent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .size(height = 150.dp, width = 250.dp)
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable (onClick = onCardClick),
        shape = RoundedCornerShape(20.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()
                .background(backgroundColor)
        ) {

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .align(Alignment.BottomEnd)
            ) {
                Icon(
                    modifier = Modifier.fillMaxSize(),
                    painter = painterResource(R.drawable.logo_white),
                    contentDescription = "logo",
                    tint = if (isSelected) Orange100 else Neutral30
                )
            }

            Column(
                modifier = Modifier.fillMaxHeight().padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween){
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isPopular) {
                            Row(
                                modifier = Modifier
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFFF03F94),
                                                Color(0xFFD429AF)
                                            ),
                                        ),
                                        shape = RoundedCornerShape(50.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.star),
                                    contentDescription = "Fire",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Popular!",
                                    color = Neutral10,
                                    style = LocalCustomTypography.current.h8Bold
                                )
                            }
                        }

                        Text(
                            text = title,
                            style = LocalCustomTypography.current.h3Bold,
                            color = Color.Black
                        )
                    }

                    if (isSelected) {
                        Box(
                            modifier = Modifier.size(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                modifier = Modifier.size(30.dp),
                                painter = painterResource(R.drawable.check_circle),
                                contentDescription = "checked",
                                tint = Orange500
                            )
                        }
                    }
                }

                Row (
                    modifier = Modifier.fillMaxWidth().padding(start = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ){
                    FoodPriceBigText(
                        price = price,
                        color = if (isSelected) Orange900 else Neutral70
                    )
                    Text(
                        text = "/day",
                        color = if (isSelected) Orange900 else Neutral70,
                        style = LocalCustomTypography.current.h4Regular
                    )
                }
            }

        }
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun SubscriptionLightPreview() {
    TasstyTheme {
        Column (modifier = Modifier.fillMaxSize().padding(24.dp)){
            SubscriptionCard(
                title = "Tassty Weekly",
                price = "Rp14.000",
                isSelected = true,
                isPopular = false
            )
        }
    }
}