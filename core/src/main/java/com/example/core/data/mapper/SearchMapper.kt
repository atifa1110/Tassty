package com.example.core.data.mapper

import com.example.core.data.model.SearchItemDto
import com.example.core.domain.model.SearchItem

fun SearchItemDto.toDomain(): SearchItem{
    return SearchItem(
        id = this.id,
        keyword = this.keyword
    )
}