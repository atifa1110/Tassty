package com.example.core.domain.model

import java.time.LocalDateTime


data class Notification(
    val id: String,
    val relatedId: String,
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean,
    val createdAt: LocalDateTime
)
