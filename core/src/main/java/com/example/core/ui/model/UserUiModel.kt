package com.example.core.ui.model

data class UserUiModel(
    val id: String,
    val email: String,
    val name: String,
    val phoneNumber: String,
    val profileImage: String,
    val points : String,
    val membershipTier: String,
    val categoryIds: List<CategoryUiModel>
)
