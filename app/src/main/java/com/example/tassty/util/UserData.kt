package com.example.tassty.util

import com.example.core.domain.model.AddressType
import com.example.core.domain.model.CardUser
import com.example.core.domain.model.FilterOption
import com.example.core.domain.model.FilterOptions
import com.example.core.domain.model.OptionType
import com.example.core.domain.model.UserAddress
import com.example.core.ui.mapper.FilterCategory
import com.example.core.ui.mapper.FilterIconKeys
import com.example.core.ui.mapper.toUiModel
import com.example.core.ui.model.FilterOptionUi
import kotlinx.collections.immutable.toImmutableList

object UserData {
    val addressesDomain = listOf(
        UserAddress(
            id = "address_1",
            fullAddress = "Jl. Sudirman No. 12, Kebayoran Baru, Jakarta Selatan",
            latitude = -6.2235,
            longitude = 106.8119,
            addressName = "Apartment 12A",
            landmarkDetail = "Near the fountain, 3rd floor, unit 12A",
            addressType = AddressType.PERSONAL,
            isPrimary = true,
        ),
        UserAddress(
            id = "address_2",
            fullAddress = "Komplek Perkantoran Mega Kuningan Blok E, Jakarta Selatan",
            latitude = -6.2274,
            longitude = 106.8378,
            addressName = "Head Office - Sinar Raya",
            landmarkDetail = "Gedung Tower 3, lantai 15 (samping lift B)",
            addressType = AddressType.PERSONAL,
            isPrimary = false,
        )
    )
    val addresses = addressesDomain.map { it.toUiModel() }.toImmutableList()

    val defaultFilter = listOf(
        FilterOptionUi(
            key = "DEFAULT_SORT",
            label = "Sort",
            category = FilterCategory.SORT,
            iconRes = FilterIconKeys.SORT
        ),
        FilterOptionUi(
            key = "DEFAULT_RATING",
            label = "Rating",
            category = FilterCategory.RATING,
            iconRes = FilterIconKeys.STAR
        ),
        FilterOptionUi(
            key = "DEFAULT_MODE",
            label = "Mode",
            category = FilterCategory.MODE,
            iconRes = FilterIconKeys.DELIVERY
        ),
        FilterOptionUi(
            key = "DEFAULT_PRICE",
            label = "Price",
            category = FilterCategory.PRICE,
            iconRes = FilterIconKeys.PRICE
        ),
        FilterOptionUi(
            key = "DEFAULT_CUISINE",
            label = "Cuisine",
            category = FilterCategory.CUISINE
        )
    )

    val cards = listOf(
        CardUser(
            id = "CARD-001",
            stripeId = "pm_123444243",
            maskedNumber = "**** **** **** 4242",
            cardBrand = "visa",
            expMonth = 11,
            expYear = 28,
            cardholderName = "Rafiq Daniel",
            themeColor = "pink",
            themeBackground = "pattern_1",
            status = "ACTIVE"
        ),
        CardUser(
            id = "CARD-002",
            stripeId = "pm_1323242",
            maskedNumber = "**** **** **** 4242",
            cardBrand = "mastercard",
            expMonth = 11,
            expYear = 28,
            cardholderName = "Rafiq Daniel",
            themeColor = "orange",
            themeBackground = "pattern_3",
            status = "ACTIVE"
        )
    )
    val cardList = cards.map { it.toUiModel() }.toImmutableList()

    val sortFilterOption = listOf(
        FilterOption(
            key = "RECOMMENDED",
            label = "Recommended",
            type = OptionType.RADIO
        ),
        FilterOption(
            key = "NEAREST",
            label = "Nearest",
            type = OptionType.RADIO
        ),
    )

    val sortFilterUi = sortFilterOption.map { it.toUiModel(FilterCategory.SORT) }

    val ratingFilterOption = listOf(
        FilterOption(
            key = "4.0",
            label = "Rated 4.0+",
            type = OptionType.CHIP
        ),
    )

    val ratingFilterUi = ratingFilterOption.map { it.toUiModel(FilterCategory.RATING) }

    val priceFilterOption = listOf(
        FilterOption(
            key = "Below 30000",
            label = "Di bawah Rp30.000",
            type = OptionType.RADIO
        ),
        FilterOption(
            key = "30000 - 50000",
            label = "Rp30.000 ~ Rp50.000",
            type = OptionType.RADIO
        ),
    )

    val priceFilterUi = priceFilterOption.map { it.toUiModel(FilterCategory.PRICE) }

    val modeFilterOption = listOf(
        FilterOption(
            key = "DELIVERY",
            label = "DELIVERY",
            type = OptionType.CHIP
        ),
    )

    val modeFilterUi = modeFilterOption.map { it.toUiModel(FilterCategory.MODE) }

    val cuisineFilterOption = listOf(
        FilterOption(
            key = "CAT-003",
            label = "Bakery",
            type = OptionType.RADIO
        ),
    )

    val cuisineFilterUi = cuisineFilterOption.map { it.toUiModel(FilterCategory.CUISINE) }

    val allFilter = FilterOptions(
        sortOptions = sortFilterOption,
        ratingOptions = ratingFilterOption,
        priceRangeOptions = priceFilterOption,
        cuisineOptions = cuisineFilterOption,
        modeOptions = modeFilterOption
    )
}