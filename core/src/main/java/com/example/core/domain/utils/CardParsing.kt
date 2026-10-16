package com.example.core.domain.utils

import com.example.core.domain.model.CreditCardInfo

fun parseCardText(rawText: String): CreditCardInfo {
    // 1. Regex untuk Nomor Kartu (Biasanya 15 atau 16 digit angka, kadang dipisah spasi/dash)
    val cardNumberPattern = Regex("\\b\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{3,4}\\b")
    val cardNumber = cardNumberPattern.find(rawText)?.value?.replace(Regex("[\\s-]"), "")

    // 2. Regex untuk Tanggal Kedaluwarsa (Pola MM/YY atau MM/YYYY)
    val expiryPattern = Regex("\\b(0[1-9]|1[0-2])/([0-9]{2}(?:[0-9]{2})?)\\b")
    val expiryDate = expiryPattern.find(rawText)?.value

    // 3. Nama Pemegang Kartu (Biasanya huruf kapital semua, misal: A. MILLER)
    // Bisa dicari berdasarkan baris yang mengandung huruf kapital dan spasi, tapi hindari kata umum seperti "VISA", "GOLD"
    val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
    val cardHolder = lines.firstOrNull { line ->
        line.matches(Regex("^[A-Z\\.\\s]{3,}$")) &&
                !line.contains("VISA") &&
                !line.contains("GOLD") &&
                !line.contains("DEBIT") &&
                !line.contains("CREDIT")
    }

    return CreditCardInfo(
        cardNumber = cardNumber,
        expiryDate = expiryDate,
        cardHolder = cardHolder
    )
}

fun String.toFormattedPhone(): String {
    val trimmed = if (this.length > 13) this.substring(0, 13) else this

    val sb = StringBuilder()
    for (i in trimmed.indices) {
        sb.append(trimmed[i])
        if ((i == 3 || i == 7) && i != trimmed.lastIndex) {
            sb.append("-")
        }
    }
    return sb.toString()
}