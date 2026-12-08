package com.example.tassty.component

import androidx.annotation.StringRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.core.domain.utils.toCleanRupiahFormat
import com.example.tassty.R
import com.example.tassty.ui.theme.LocalCustomColors
import com.example.tassty.ui.theme.LocalCustomTypography
import com.example.tassty.ui.theme.Neutral10
import com.example.tassty.ui.theme.Neutral100
import com.example.tassty.ui.theme.Neutral20
import com.example.tassty.ui.theme.Neutral30
import com.example.tassty.ui.theme.Neutral40
import com.example.tassty.ui.theme.Neutral70
import com.example.tassty.ui.theme.Neutral80
import com.example.tassty.ui.theme.Orange500
import com.example.tassty.ui.theme.Pink200
import com.example.tassty.ui.theme.Pink500
import kotlin.math.roundToInt

@Composable
fun LoadingButtonComponent(
    modifier: Modifier = Modifier,
    enabled : Boolean,
    @StringRes labelResId: Int,
    isLoading: Boolean = false,
    onClick:() -> Unit,
) {
    Button(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp),
        enabled = enabled,
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Orange500,
            contentColor = Neutral10,
            disabledContainerColor = LocalCustomColors.current.buttonDisableBackground,
            disabledContentColor = LocalCustomColors.current.buttonTextDisableBackground
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Neutral10,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = stringResource(labelResId),
                style = LocalCustomTypography.current.bodyMediumSemiBold,
            )
        }
    }
}

@Composable
fun ButtonComponent(
    modifier : Modifier = Modifier,
    enabled : Boolean = true,
    @StringRes labelResId: Int,
    icon: @Composable (() -> Unit)? = null,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = Orange500,
        contentColor = Neutral10,
        disabledContentColor = Neutral100,
        disabledContainerColor = Neutral40
    ),
    style : TextStyle = LocalCustomTypography.current.bodyMediumSemiBold,
    border : BorderStroke = BorderStroke(1.dp, Color.Transparent),
    onClick:() -> Unit,
) {
    Button(
        modifier = modifier.height(54.dp),
        enabled = enabled,
        onClick = onClick,
        border = border,
        colors = colors
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                icon()
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = stringResource(labelResId),
                style = style
            )
        }
    }
}

@Composable
fun ButtonLogin(){
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleImageIcon(
            boxColor = LocalCustomColors.current.cardBackground,
            icon = R.drawable.google,
            iconSize = 26.dp,
            contentDescription = "icon",
            modifier = Modifier.size(44.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        CircleImageIcon(
            boxColor = LocalCustomColors.current.cardBackground,
            icon = R.drawable.apple,
            iconSize = 26.dp,
            contentDescription = "icon",
            modifier = Modifier.size(44.dp),
            iconColor = LocalCustomColors.current.iconFocused
        )
        Spacer(modifier = Modifier.width(16.dp))
        CircleImageIcon(
            boxColor = LocalCustomColors.current.cardBackground,
            icon = R.drawable.facebook,
            iconSize = 26.dp,
            contentDescription = "icon",
            modifier = Modifier.size(44.dp)
        )
    }
}

@Composable
fun CartButtonBase(
    leftContent: @Composable RowScope.() -> Unit,
    totalPrice: Int,
    onClick: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = Orange500,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .then(
                if (onClick != null) Modifier.clickable { onClick() }
                else Modifier
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 19.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                content = leftContent
            )

            FoodPriceText(
                price = totalPrice.toCleanRupiahFormat(),
                color = Neutral10
            )
        }
    }
}

@Composable
fun CartAddItemButton(
    totalPrice: Int,
    itemCount: Int
) {
    CartButtonBase(
        totalPrice = totalPrice,
        leftContent = {
            Icon(
                painter = painterResource(R.drawable.shopping_bag),
                contentDescription = "Shopping Cart",
                tint = Neutral10
            )

            Text(
                text = "Cart",
                color = Neutral10,
                style = LocalCustomTypography.current.bodyMediumBold
            )

            Text(
                text = " • ",
                style = LocalCustomTypography.current.bodySmallMedium,
                color = Neutral10
            )

            Text(
                text = "$itemCount Item",
                color = Neutral10,
                style = LocalCustomTypography.current.bodyMediumMedium
            )
        }
    )
}

@Composable
fun CartAddButton(
    buttonText: String,
    totalPrice: Int,
    onClick: () -> Unit
) {
    CartButtonBase(
        totalPrice = totalPrice,
        onClick = onClick,
        leftContent = {
            Icon(
                painter = painterResource(R.drawable.shopping_bag),
                contentDescription = "Shopping Cart",
                tint = Neutral10
            )

            Text(
                text = buttonText,
                color = Neutral10,
                style = LocalCustomTypography.current.bodyMediumBold
            ) }
    )
}

@Composable
fun QuantityTextButton(
    quantity: Int,
    onDecreaseQuantity: ()-> Unit,
    onIncreaseQuantity: () -> Unit
){
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Quantity",
            style = LocalCustomTypography.current.h5Bold,
            color = LocalCustomColors.current.headerText,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            QuantityButton(
                onClick = onDecreaseQuantity,
                enabled = quantity >= 1,
                icons = Icons.Filled.Remove,
                contentDescription = "Decrease Quantity"
            )

            Text(
                text = quantity.toString(),
                style = LocalCustomTypography.current.h5Bold,
                color = LocalCustomColors.current.headerText,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            QuantityButton(
                onClick = onIncreaseQuantity,
                enabled = true,
                icons = Icons.Filled.Add,
                contentDescription = "Increase Quantity"
            )
        }
    }
}

@Composable
fun QuantityCartContent(
    cartId : String,
    itemCount: Int,
    enabled: Boolean,
    onIncrement:() -> Unit,
    onDecrement:() -> Unit
){
    Row(verticalAlignment = Alignment.CenterVertically) {

        QuantitySmallButton(
            modifier = Modifier.testTag("decrease_button_$cartId"),
            onClick = onDecrement,
            enabled = enabled,
            icons = Icons.Filled.Remove,
            contentDescription = "Decrease Quantity"
        )

        Text(
            text = itemCount.toString(),
            style = LocalCustomTypography.current.h6Regular,
            color = LocalCustomColors.current.headerText,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        QuantitySmallButton(
            modifier = Modifier.testTag("increase_button_$cartId"),
            onClick = onIncrement,
            enabled = true,
            icons = Icons.Filled.Add,
            contentDescription = "Increase Quantity"
        )
    }
}

@Composable
fun QuantityButton(
    onClick: () -> Unit,
    enabled: Boolean,
    icons : ImageVector,
    contentDescription: String
){
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(30.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Neutral80,
            contentColor = Color.White
        ),
        shape = CircleShape
    ) {
        Icon(imageVector = icons, contentDescription = contentDescription)
    }
}


@Composable
fun QuantitySmallButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean,
    icons : ImageVector,
    contentDescription: String
){
    Button(
        modifier = modifier.size(24.dp),
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = LocalCustomColors.current.text,
            contentColor = LocalCustomColors.current.background
        ),
        shape = CircleShape
    ) {
        Icon(imageVector = icons, contentDescription = contentDescription,
            modifier= Modifier.size(12.dp))
    }
}

@Composable
fun FloatingAddButton(
    actionSize: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier : Modifier = Modifier
){
    FloatingActionButton(
        modifier = modifier.size(actionSize),
        onClick = onClick,
        shape = CircleShape,
        containerColor = Neutral100,
        contentColor = Neutral10
    ) {
        Icon(imageVector = Icons.Default.Add,
            contentDescription = "Add to cart",
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun EditButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.clip(RoundedCornerShape(24.dp))
            .background( LocalCustomColors.current.background)
            .border(
                border = BorderStroke(1.dp, LocalCustomColors.current.border),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.pencil_alt),
            contentDescription = title,
            tint =  LocalCustomColors.current.headerText
        )

        Spacer(Modifier.width(4.dp))

        Text(
            text = title,
            style = LocalCustomTypography.current.h6Regular,
            color = LocalCustomColors.current.headerText
        )
    }
}


@Composable
fun FavoriteButton(
    modifier: Modifier = Modifier,
    isWishlist: Boolean,
    onClick: () -> Unit
){
    val borderColor = if(isWishlist) Color.Transparent else Pink200
    val iconColor = if(isWishlist) Neutral10 else Pink500
    val buttonColor = if(isWishlist) Pink500 else Neutral10

    CircleImageIcon(
        modifier = modifier
            .size(32.dp)
            .border(0.5.dp, borderColor, CircleShape)
            .clickable { onClick() },
        boxColor = buttonColor,
        icon = R.drawable.heart,
        iconColor = iconColor,
        iconSize = 16.dp,
        contentDescription = if (isWishlist) {
            "Remove from Favorites"
        } else {
            "Add to Favorites"
        },
    )
}

@Composable
fun RankBadgeIcon(
    rank: Int
){
    Row (modifier = Modifier.background(
                color = Color(0xFFEE8E1E).copy(0.8f),
                shape = RoundedCornerShape(20.dp)
            ).padding(10.dp,4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ){
        Icon(
            painter = painterResource(R.drawable.crown),
            contentDescription = "Rank Icon",
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )

        Text(
            text = buildAnnotatedString {
                withStyle(
                    style = LocalCustomTypography.current.bodyXtraSmallSemiBold.toSpanStyle()
                        .copy(color = Color.White)
                ) {
                    append("#")
                }
                withStyle(
                    style = LocalCustomTypography.current.bodySmallSemiBold.toSpanStyle()
                        .copy(color = Neutral10)
                ) {
                    append("$rank")
                }
            },
            textAlign = TextAlign.Center,
            color = Color.White,
            style = LocalCustomTypography.current.bodySmallSemiBold,
        )
    }
}

@Composable
fun RankBadge(
    rank: Int,
    horizontal : Dp,
    vertical : Dp,
    modifier: Modifier = Modifier
){
    Text(
        text = buildAnnotatedString {
            withStyle(style = LocalCustomTypography.current.bodyXtraSmallSemiBold.toSpanStyle().copy(color = Color.White)) {
                append("#")
            }
            withStyle(style = LocalCustomTypography.current.bodySmallSemiBold.toSpanStyle().copy(color = Color.White)) {
                append("$rank")
            }
        },
        textAlign = TextAlign.Center,
        color = Color.White,
        modifier = modifier
            .background(
                color = Color(0xFFEE8E1E).copy(0.8f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = horizontal, vertical = vertical)
    )
}

@Composable
fun TextButton(
    modifier: Modifier = Modifier,
    text : String,
    textColor: Color,
    onClick: () -> Unit
){
    TextButton(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            style = LocalCustomTypography.current.bodyMediumMedium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ResetButton(
    onClick: () -> Unit,
) {
    ButtonComponent(
        modifier = Modifier.height(44.dp).testTag("reset_button"),
        enabled = true,
        labelResId = R.string.reset,
        border = BorderStroke(1.dp, LocalCustomColors.current.divider),
        colors = ButtonDefaults.buttonColors(
            containerColor = LocalCustomColors.current.cardBackground,
            contentColor = LocalCustomColors.current.text,
            disabledContentColor = Neutral100,
            disabledContainerColor = Neutral30
        ),
        style = LocalCustomTypography.current.bodySmallSemiBold,
        onClick = onClick
    )
}

@Composable
fun PaymentSwipeButton(
    modifier: Modifier = Modifier,
    isEnabled: Boolean,
    disabledText: String = "choose your payment method",
    enabledText: String = "swipe to place order",
    onSwiped: () -> Unit
) {
    val height = 60.dp
    val thumbSize = 48.dp
    val internalPadding = 6.dp

    var offsetX by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = offsetX,
        label = "swipe_animation",
        animationSpec = spring(stiffness = Spring.StiffnessLow)
    )

    BoxWithConstraints (
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(if (isEnabled) LocalCustomColors.current.background else LocalCustomColors.current.cardBackground)
            .border(width = 1.dp, color = Neutral40, shape = CircleShape),
        contentAlignment = Alignment.CenterStart
    ) {
        val maxWidthPx = constraints.maxWidth.toFloat()
        val thumbSizePx = with(LocalDensity.current) { thumbSize.toPx() }
        val paddingPx = with(LocalDensity.current) { internalPadding.toPx() }
        val maxRange = maxWidthPx - thumbSizePx - (paddingPx * 2)

        if (isEnabled && offsetX > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(with(LocalDensity.current) {
                        if (offsetX >= maxRange) maxWidthPx.toDp()
                        else (animatedOffset + thumbSizePx + paddingPx).toDp()
                    })
                    .background(Orange500)
            )
        }

        Text(
            text = if (isEnabled) enabledText else disabledText,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    alpha = (1f - (animatedOffset / (maxRange * 0.5f))).coerceIn(0f, 1f)
                },
            color = if (isEnabled) LocalCustomColors.current.headerText else LocalCustomColors.current.text,
            style = LocalCustomTypography.current.bodySmallRegular
        )

        if (isEnabled) {
            Box(
                modifier = Modifier
                    .padding(start = internalPadding)
                    .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(if (offsetX >= maxRange) Color.Transparent else Orange500)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                if (offsetX > maxRange * 0.8f) {
                                    offsetX = maxRange
                                    onSwiped()
                                } else {
                                    offsetX = 0f
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val newOffset = offsetX + dragAmount.x
                                offsetX = newOffset.coerceIn(0f, maxRange)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = LocalCustomColors.current.background
                )
            }
        }
    }

    LaunchedEffect(isEnabled) {
        if (!isEnabled) offsetX = 0f
    }
}

@Composable
fun BottomModalButton(
    modifier: Modifier = Modifier,
    noText: String,
    yesText: String,
    onNoClick: () -> Unit,
    onYesClick: () -> Unit,
    noTextColor: Color = Pink500,
    yesTextColor: Color = LocalCustomColors.current.text
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        TextButton(
            modifier = Modifier.weight(0.5f).testTag("no_button"),
            text = noText,
            textColor = noTextColor,
            onClick = onNoClick,
        )

        TextButton(
            modifier = Modifier.weight(0.5f).testTag("yes_button"),
            text = yesText,
            textColor = yesTextColor,
            onClick = onYesClick,
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//fun ButtonPreview(){
//    Column (
//        modifier = Modifier.fillMaxSize(),
//        verticalArrangement = Arrangement.spacedBy(10.dp)
//    ){
//        ResetButton {  }
//        TextButton(
//            text = "Add",
//            textColor = Neutral100,
//            onClick = {}
//        )
//        RankBadge(
//            rank = 2,
//            horizontal = 20.dp,
//            vertical = 16.dp
//        )
//        RankBadgeIcon(
//            rank = 1
//        )
//        FavoriteButton(isWishlist = false) { }
//        EditButton(
//            title = "Edit",
//            onClick = {}
//        )
//        FloatingAddButton(
//            actionSize = 40.dp,
//            iconSize = 16.dp,
//            onClick = {}
//        )
//        QuantityCartContent(
//            itemCount = 2,
//            enabled = true,
//            onIncrement = {}
//        ) { }
//        QuantityTextButton(
//            quantity = 2,
//            onIncreaseQuantity = {},
//            onDecreaseQuantity = {}
//        )
//        ButtonLogin()
//        ButtonComponent(
//            modifier = Modifier.width(220.dp),
//            enabled = true,
//            labelResId = R.string.logout,
//            onClick = {}
//        )
//
//        ButtonComponent(
//            modifier = Modifier.fillMaxWidth(),
//            enabled = true,
//            labelResId = R.string.logout,
//            onClick = {}
//        )
//    }
//}



