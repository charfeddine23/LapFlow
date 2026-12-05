package com.example.util

import java.util.Locale
import kotlin.math.abs

object TimeFormatters {

    /**
     * Parses a swimming time string into milliseconds (centisecond precision).
     * Supported inputs: "mm:ss.cc", "m:ss.cc", "ss.cc", "ss.c", "NT", or digits like "5432" -> 54.32s, "10245" -> 1:02.45.
     * Returns null if input represents NT / No Time or is invalid.
     */
    fun parseSwimTimeMs(raw: String): Long? {
        val cleaned = raw.trim().uppercase(Locale.US)
        if (cleaned.isEmpty() || cleaned == "NT" || cleaned == "NO TIME" || cleaned == "--" || cleaned == "-") {
            return null
        }

        if (":" in cleaned) {
            val parts = cleaned.split(":")
            if (parts.size != 2) return null
            val minutes = parts[0].toLongOrNull() ?: return null
            val secondsDouble = parts[1].toDoubleOrNull() ?: return null
            if (minutes < 0 || secondsDouble < 0 || secondsDouble >= 60.0) return null
            val centiseconds = Math.round(secondsDouble * 100.0)
            return (minutes * 60_000L) + (centiseconds * 10L)
        }

        if ("." in cleaned) {
            val secondsDouble = cleaned.toDoubleOrNull() ?: return null
            if (secondsDouble < 0) return null
            val centiseconds = Math.round(secondsDouble * 100.0)
            return centiseconds * 10L
        }

        // Pure numeric shorthand: 5432 -> 54.32, 10245 -> 1:02.45
        val digitsOnly = cleaned.filter { it.isDigit() }
        if (digitsOnly.isNotEmpty() && digitsOnly.length == cleaned.length) {
            val num = digitsOnly.toLongOrNull() ?: return null
            val centis = num % 100
            val secs = (num / 100) % 100
            val mins = num / 10000
            if (secs >= 60) return null
            return (mins * 60_000L) + (secs * 1_000L) + (centis * 10L)
        }

        return null
    }

    /**
     * Formats milliseconds into swimming display format:
     * - Under 60s -> "ss.cc" (e.g. "24.87")
     * - 60s+ -> "mm:ss.cc" (e.g. "1:54.08")
     * - null -> "NT"
     */
    fun formatSwimTime(timeMs: Long?, padMinutes: Boolean = false): String {
        if (timeMs == null || timeMs < 0L) return "NT"
        val totalCentis = (timeMs + 5L) / 10L
        val centis = totalCentis % 100L
        val totalSeconds = totalCentis / 100L
        val seconds = totalSeconds % 60L
        val minutes = totalSeconds / 60L
        return if (minutes > 0L || padMinutes) {
            if (padMinutes) {
                String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, centis)
            } else {
                String.format(Locale.US, "%d:%02d.%02d", minutes, seconds, centis)
            }
        } else {
            String.format(Locale.US, "%02d.%02d", seconds, centis)
        }
    }

    fun formatDelta(deltaMs: Long): String {
        val sign = if (deltaMs < 0) "-" else "+"
        return "$sign${formatSwimTime(abs(deltaMs))}"
    }

    /**
     * Calculates age in full years on the given ISO cutoff date (yyyy-MM-dd).
     */
    fun calculateAgeOnDate(birthDateIso: String, cutoffDateIso: String): Int {
        val bParts = birthDateIso.trim().split("-")
        val cParts = cutoffDateIso.trim().split("-")
        if (bParts.size != 3 || cParts.size != 3) return 18
        val bYear = bParts[0].toIntOrNull() ?: return 18
        val bMonth = bParts[1].toIntOrNull() ?: return 18
        val bDay = bParts[2].toIntOrNull() ?: return 18
        val cYear = cParts[0].toIntOrNull() ?: return 2026
        val cMonth = cParts[1].toIntOrNull() ?: return 1
        val cDay = cParts[2].toIntOrNull() ?: return 1

        var age = cYear - bYear
        if (cMonth < bMonth || (cMonth == bMonth && cDay < bDay)) {
            age--
        }
        return age.coerceAtLeast(5)
    }

    fun ageGroupCodeForAge(age: Int): String = when {
        age <= 10 -> "10&U"
        age <= 12 -> "11-12"
        age <= 14 -> "13-14"
        age <= 17 -> "15-17"
        else -> "SENIOR"
    }

    fun ageGroupLabel(code: String): String = when (code) {
        "10&U" -> "10 & Under"
        "11-12" -> "11-12 Years"
        "13-14" -> "13-14 Years"
        "15-17" -> "15-17 Years"
        "SENIOR" -> "Senior / Open"
        "OPEN" -> "Open"
        "MULTI" -> "Multi-Age"
        else -> code
    }
}
