package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object CurrencyFormat {
    private val numberFormat: NumberFormat
        get() = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }

    /** Formats cents as fictional FunCredits ("FC 1,250.00") so it is never confused with real currency. */
    fun formatCredits(cents: Long): String {
        val absolute = abs(cents) / 100.0
        val prefix = if (cents < 0) "-FC " else "FC "
        return "$prefix${numberFormat.format(absolute)}"
    }

    fun formatSignedCredits(cents: Long, isPositive: Boolean): String {
        val sign = if (isPositive) "+" else "-"
        return "$sign${formatCredits(abs(cents))}"
    }

    /** Parses user-entered decimal text like "250" or "125.50" into cents. Returns null if invalid. */
    fun parseToCents(raw: String): Long? {
        val cleaned = raw.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        val regex = Regex("^\\d{1,7}(\\.\\d{1,2})?$")
        if (!regex.matches(cleaned)) return null
        return try {
            val parts = cleaned.split(".")
            val whole = parts[0].toLong()
            val frac = if (parts.size == 2) parts[1].padEnd(2, '0').toLong() else 0L
            whole * 100L + frac
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatDateHeader(millis: Long): String {
        val todayFmt = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val nowKey = todayFmt.format(Date())
        val txKey = todayFmt.format(Date(millis))
        if (nowKey == txKey) return "Today"
        val yesterdayKey = todayFmt.format(Date(System.currentTimeMillis() - 86_400_000L))
        if (yesterdayKey == txKey) return "Yesterday"
        return SimpleDateFormat("EEEE, dd MMM", Locale.getDefault()).format(Date(millis))
    }

    fun formatTime(millis: Long): String {
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(millis))
    }
}
