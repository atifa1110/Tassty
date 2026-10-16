package com.example.core.data.source.remote.request


data class ReviewDriverRequest (
    val driverId: String,
    val rating: Int,
    val comment: String,
)