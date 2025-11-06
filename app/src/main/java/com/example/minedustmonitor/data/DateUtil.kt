package com.example.minedustmonitor.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtil {
    // Formato ISO 8601 que espera Django (UTC/Zulu)
    private val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    /**
     * Convierte un timestamp (Long) a un String ISO 8601 (ej: "2025-10-30T05:20:01.123Z")
     */
    fun toIsoString(timestamp: Long): String {
        return isoFormatter.format(Date(timestamp))
    }
}
