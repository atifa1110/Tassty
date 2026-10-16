package com.example.core.data.model

import com.example.core.data.source.remote.network.Meta
import com.google.gson.JsonElement

data class WebSocketMessage(
    val type: String,
    val meta: Meta? = null,
    val data: JsonElement? = null
)
