package com.example.core.domain.model


data class User(
    val id: String,
    val email: String,
    val name: String,
    val phoneNumber: String,
    val profileImage: String,
    val points : Int,
    val membershipTier: MembershipTier,
    val categoryIds: List<Category>
)

enum class MembershipTier(val displayName: String) {
    REGULAR("Regular"),
    SILVER("Silver"),
    GOLD("Gold"),
    PLATINUM("Platinum")
}