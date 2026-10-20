package com.example.tassty.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.core.ui.mapper.FilterCategory
import com.example.core.ui.model.FilterOptionUi
import com.example.core.ui.model.SearchItemUiModel
import com.example.tassty.R
import com.example.tassty.model.FilterUiMapper
import com.example.tassty.ui.theme.LocalCustomColors
import com.example.tassty.ui.theme.LocalCustomTypography
import com.example.tassty.ui.theme.Neutral20
import com.example.tassty.ui.theme.Neutral40
import com.example.tassty.ui.theme.Orange500
import com.example.tassty.ui.theme.TasstyTheme
import kotlin.collections.forEach

@Composable
fun ChipFilterSection(
    title: String,
    options: List<FilterOptionUi<FilterCategory>>,
    onToggleOption: (String) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            text = title,
            style = LocalCustomTypography.current.h5Bold,
            color = LocalCustomColors.current.headerText
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                CustomBorderChip(
                    label = option.label,
                    icon = FilterUiMapper.getDrawable(option.iconRes)?:0,
                    selected = option.isSelected,
                    onClick = { onToggleOption(option.key) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchKeywordSection(
    title: String,
    items: List<SearchItemUiModel>,
    maxVisibleItems: Int = Int.MAX_VALUE,
    onItemClick: (String) -> Unit,
    onExpandClick: (() -> Unit)? = null
) {
    if (items.isNotEmpty()) {
        val displayedItems = items.take(maxVisibleItems)
        val hasMoreItems = items.size > maxVisibleItems

        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HeaderListBlackTitle(title = title)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                displayedItems.forEach { item ->
                    AssistChip(
                        shape = CircleShape,
                        onClick = { onItemClick(item.keyword) },
                        label = {
                            Text(
                                modifier = Modifier.padding(vertical = 12.dp),
                                text = item.keyword,
                                color = if (item.isSelected) LocalCustomColors.current.headerText
                                else LocalCustomColors.current.text,
                                style = LocalCustomTypography.current.bodyMediumMedium,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.history),
                                contentDescription = null,
                                tint = if (item.isSelected) Orange500
                                else LocalCustomColors.current.text,
                                modifier = Modifier
                                    .padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                                    .size(20.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (item.isSelected) LocalCustomColors.current.selectedOrangeBackground
                            else LocalCustomColors.current.cardBackground
                        ),
                        border = AssistChipDefaults.assistChipBorder(
                            enabled = true,
                            borderWidth = 1.dp,
                            borderColor = if (item.isSelected) LocalCustomColors.current.selectedOrangeStroke
                            else Color.Transparent
                        )
                    )
                }

                if (hasMoreItems) {
                    Surface(
                        shape = CircleShape,
                        onClick = { onExpandClick?.invoke() },
                        color = LocalCustomColors.current.selectedOrangeBackground,
                        border = BorderStroke(1.dp, LocalCustomColors.current.selectedOrangeStroke),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.arrow_down),
                                contentDescription = "Show more",
                                tint = Orange500,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShimmerListSearchChip() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth(0.4f)
                .height(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .shimmerLoadingAnimation()
        )

        FlowRow(modifier = Modifier
                .fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val chipWidths = listOf(100.dp, 100.dp, 120.dp, 100.dp, 100.dp)

            chipWidths.forEach { itemWidth ->
                Spacer(
                    modifier = Modifier
                        .width(itemWidth)
                        .height(36.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .shimmerLoadingAnimation()
                )
            }
        }
    }
}

@Composable
fun RadioFilterTitleSection(
    title: String = "",
    isTitleShown: Boolean = true,
    options: List<FilterOptionUi<FilterCategory>>,
    onOptionSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal=24.dp),
    ) {
        if(isTitleShown) {
            Text(
                text = title,
                style = LocalCustomTypography.current.h5Bold,
                color = LocalCustomColors.current.headerText
            )
            Spacer(Modifier.height(24.dp))
        }
        options.forEachIndexed { index, option ->
            RadioFilterItem(
                label = option.label,
                isSelected = option.isSelected,
                onSelect = { onOptionSelected(option.key) }
            )
            if (index < options.lastIndex) {
                DashedDivider(
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        }
    }
}

@Composable
fun RadioFilterItem(
    label : String,
    isSelected: Boolean,
    onSelect: () -> Unit
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = LocalCustomColors.current.headerText,
            style = LocalCustomTypography.current.h6Regular,
            modifier = Modifier.weight(1f)
        )

        RadioButton(
            selected = isSelected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(
                selectedColor = Orange500,
                unselectedColor = Neutral40
            ),
            modifier = Modifier.padding(0.dp).size(24.dp)
        )
    }
}

@Preview
@Composable
fun PreviewOption(){
    TasstyTheme {
        Column (modifier = Modifier.background(LocalCustomColors.current.background)){
            ShimmerListSearchChip()
        }
    }
}