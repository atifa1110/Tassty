package com.example.core.ui.mapper

import com.example.core.domain.model.RestaurantReview
import com.example.core.domain.model.Review
import com.example.core.ui.model.RestaurantReviewUiModel
import com.example.core.ui.model.ReviewUiModel
import com.example.core.utils.DateFormatter

fun Review.toUiModel() = ReviewUiModel(
        id = this.id,
        username = username,
        profileImage = profileImage,
        rating = rating,
        comment = comment,
        date = DateFormatter.formatDate(this.date),
        orderItems = this.orderItems
)

fun RestaurantReview.toUiModel() = RestaurantReviewUiModel(
        summary = this.summary,
        reviews = this.reviews.map { it.toUiModel() }
)