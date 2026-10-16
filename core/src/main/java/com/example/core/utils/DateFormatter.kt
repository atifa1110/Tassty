package com.example.core.utils

import com.example.core.domain.utils.DateTimeDisplay
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

object DateFormatter {

    private val localeID = Locale.forLanguageTag("id-ID")

    private val timeFormatter =
        DateTimeFormatter.ofPattern("hh:mm a", localeID)

    private val voucherDateFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy", localeID)

    private val chatDateFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy", localeID)

    private val messageDateFormatter =
        DateTimeFormatter.ofPattern("MMM dd, yyyy", localeID)

    private val detailOrderDateFormatter =
        DateTimeFormatter.ofPattern("MMM dd, yyyy", localeID)


    fun formatChatTime(dateTime: LocalDateTime?): String {
        val messageTime = dateTime ?: LocalDateTime.now()

        val today = LocalDate.now()
        val messageDate = messageTime.toLocalDate()

        return if (messageDate == today) {
            messageTime.format(timeFormatter)
        } else {
            messageDate.format(chatDateFormatter)
        }
    }

    fun formatMessageTime(dateTime: LocalDateTime?): String {
        val messageTime = dateTime ?: LocalDateTime.now()
        return messageTime.format(timeFormatter)
    }

    fun formatDate(dateTime: LocalDateTime?): String {
        val messageTime = dateTime ?: LocalDateTime.now()
        return messageTime.format(detailOrderDateFormatter)
    }

    fun formatEndDate(dateTime: LocalDateTime?): String {
        val messageTime = dateTime ?: LocalDateTime.now()
        return messageTime.format(voucherDateFormatter)
    }

    fun formatMessageDate(dateTime: LocalDateTime?): String {
        val orderDate = dateTime?.toLocalDate()
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        val header = when (orderDate) {
            today -> "Today"
            yesterday -> "Yesterday"
            else -> orderDate?.format(messageDateFormatter)
        }
        return header ?: ""
    }

    fun utcToLocalDateTime(utc: String): LocalDateTime {
        // Normalisasi spasi menjadi 'T' agar sesuai standar ISO-8601
        val normalized = utc.replace(' ', 'T')

        return try {
            // Coba parse sebagai OffsetDateTime karena ada zona waktunya (+00)
            OffsetDateTime.parse(normalized)
                .atZoneSameInstant(ZoneId.systemDefault())
                .toLocalDateTime()
        } catch (e: Exception) {
            // Fallback jika string-nya murni LocalDateTime tanpa offset
            LocalDateTime.parse(normalized)
                .atZone(ZoneOffset.UTC)
                .withZoneSameInstant(ZoneId.systemDefault())
                .toLocalDateTime()
        }
    }

    fun fromTimestamp(timestamp: Long): LocalDateTime {
        return Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
    }

    fun fromDate(date: Date?): LocalDateTime {
        return fromTimestamp(date?.time ?: 0)
    }

    fun formatVoucherDate(dateTime: LocalDate?): String {
        val voucherTime = dateTime ?: LocalDate.now()
        return voucherTime.format(voucherDateFormatter)
    }

    fun formatOrderDate(dateTime: LocalDateTime?): String {
        val orderDateTime = dateTime ?: LocalDateTime.now()
        val orderDate = orderDateTime.toLocalDate()

        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        val header = when (orderDate) {
            today -> "Today, ${orderDateTime.format(timeFormatter)}"
            yesterday -> "Yesterday, ${orderDateTime.format(timeFormatter)}"
            else -> orderDate.format(detailOrderDateFormatter)
        }
        return header
    }

    fun getHeaderTimeAndDate(dateTime: LocalDateTime): DateTimeDisplay {
        val orderDate = dateTime.toLocalDate()
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        val header = when (orderDate) {
            today -> "Today"
            yesterday -> "Yesterday"
            else -> orderDate.format(messageDateFormatter)
        }

        val time = dateTime.format(timeFormatter)

        return DateTimeDisplay(
            header = header,
            time = time,
            localDate = orderDate
        )
    }
}