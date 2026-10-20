package com.example.core.ui.mapper

import com.example.core.domain.model.SearchItem
import com.example.core.ui.model.SearchItemUiModel

fun String.toUiModel(): SearchItemUiModel {
    return SearchItemUiModel(
        keyword = this,
        isSelected = false
    )
}

fun SearchItem.toUiModel(): SearchItemUiModel{
    return SearchItemUiModel(
        id = this.id,
        keyword = this.keyword,
        isSelected = true
    )
}