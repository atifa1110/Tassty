package com.example.core.data.source.remote.network

import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse<T>(
    val meta: Meta,
    val data: T? = null
)

@Serializable
data class Meta(
    val code: Int,
    val status: String,
    val message: String,
    val traceId: String? = null
)
