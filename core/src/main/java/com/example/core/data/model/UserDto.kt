package com.example.core.data.model

import com.google.gson.annotations.SerializedName

data class UserDto (
    val id: String,
    val email: String,
    val name: String,
    @SerializedName("phone_number")
    val phoneNumber: String,
    @SerializedName("profile_image")
    val profileImage: String,
    val points : Int,
    @SerializedName("membership_tier")
    val membershipTier: String,
    @SerializedName("category_ids")
    val categoryIds: List<CategoryDto>
)

data class ProfileDto (
    val name: String,
    val profileImage: String,
    val phoneNumber: String
)