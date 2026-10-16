package com.example.core.domain.model

import java.time.LocalDateTime


data class Message(
    val id: String,
    val text: String,
    val senderName: String?,
    val senderImage: String?,
    val createdAt: LocalDateTime?,
    val createdLocallyAt: LocalDateTime?,
    val isMine: Boolean,
    val isSeen: Boolean,
    val imageAttachment: String?
)
