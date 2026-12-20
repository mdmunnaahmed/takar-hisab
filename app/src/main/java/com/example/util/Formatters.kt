package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
    fun format(amount: Double, symbol: String, showSign: Boolean = false): String {
        val absValue = abs(amount)
        val hasFraction = abs(absValue - absValue.toLong()) > 0.004
        val pattern = if (hasFraction) "#,##0.00" else "#,##0"
        val formatter = DecimalFormat(pattern, DecimalFormatSymbols(Locale.US))
        val formattedNumber = formatter.format(absValue)
        val prefix = when {
            amount < -0.004 -> "-"
            showSign && amount > 0.004 -> "+"
            else -> ""
        }
        return "$prefix$symbol$formattedNumber"
    }

    fun formatInput(amount: Double): String {
        val hasFraction = abs(amount - amount.toLong()) > 0.004
        return if (hasFraction) {
            String.format(Locale.US, "%.2f", amount)
        } else {
            amount.toLong().toString()
        }
    }
}

data class YearMonthKey(val year: Int, val month: Int) { // month: 1..12
    fun plusMonths(delta: Int): YearMonthKey {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun startIso(): String = String.format(Locale.US, "%04d-%02d-01", year, month)

    fun endIso(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val lastDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, lastDay)
    }

    fun shortLabel(): String = "${DateUtils.SHORT_MONTHS[(month - 1).coerceIn(0, 11)]} $year"

    companion object {
        fun current(): YearMonthKey {
            val cal = Calendar.getInstance()
            return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }
    }
}

object DateUtils {
    val SHORT_MONTHS = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun todayIso(): String = calendarToIso(Calendar.getInstance())

    fun yesterdayIso(): String {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return calendarToIso(cal)
    }

    fun calendarToIso(cal: Calendar): String = String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )

    fun isoToCalendar(iso: String): Calendar {
        val parts = iso.split("-")
        val cal = Calendar.getInstance()
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR)
            val m = (parts[1].toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)) - 1
            val d = parts[2].toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)
            cal.set(y, m.coerceIn(0, 11), d.coerceIn(1, 31), 12, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
        }
        return cal
    }

    /**
     * Converts YYYY-MM-DD to UTC midnight millis (Material3 DatePicker contract).
     */
    fun isoToUtcMillis(iso: String): Long {
        val parts = iso.split("-")
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.clear()
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: 2026
            val m = (parts[1].toIntOrNull() ?: 1) - 1
            val d = parts[2].toIntOrNull() ?: 1
            cal.set(y, m.coerceIn(0, 11), d.coerceIn(1, 31), 0, 0, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Converts Material3 DatePicker UTC midnight millis back to YYYY-MM-DD cleanly.
     */
    fun utcMillisToIso(millis: Long): String {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = millis
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatFriendlyDateHeader(iso: String): String {
        if (iso == todayIso()) return "Today"
        if (iso == yesterdayIso()) return "Yesterday"
        val parts = iso.split("-")
        if (parts.size != 3) return iso
        val year = parts[0].toIntOrNull() ?: return iso
        val month = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12)
        val day = parts[2].toIntOrNull() ?: 1
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        return if (year == currentYear) {
            "$day ${SHORT_MONTHS[month - 1]}"
        } else {
            "$day ${SHORT_MONTHS[month - 1]} $year"
        }
    }

    fun formatShortDate(iso: String): String {
        val parts = iso.split("-")
        if (parts.size != 3) return iso
        val year = parts[0].toIntOrNull() ?: return iso
        val month = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12)
        val day = parts[2].toIntOrNull() ?: 1
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        return if (year == currentYear) {
            "$day ${SHORT_MONTHS[month - 1]}"
        } else {
            "$day ${SHORT_MONTHS[month - 1]} '${year % 100}"
        }
    }

    private val SHORT_DAYS = arrayOf(
        "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
    )

    fun formatShortDateWithDay(iso: String): String {
        val cal = isoToCalendar(iso)
        val dayName = SHORT_DAYS[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
        return "$dayName ${formatShortDate(iso)}"
    }

    /**
     * Returns a strictly Saturday-to-Friday ISO date range (Sat .. Fri) shifted by [offsetWeeks].
     */
    fun weekRange(offsetWeeks: Int): Pair<String, String> {
        val cal = Calendar.getInstance()
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sun=1 .. Fri=6, Sat=7
        val daysSinceSaturday = (dayOfWeek - Calendar.SATURDAY + 7) % 7
        cal.add(Calendar.DAY_OF_YEAR, -daysSinceSaturday + (offsetWeeks * 7))
        val start = calendarToIso(cal)
        cal.add(Calendar.DAY_OF_YEAR, 6)
        val end = calendarToIso(cal)
        return start to end
    }

    fun formatWeekRangeLabel(startIso: String, endIso: String): String {
        return "${formatShortDateWithDay(startIso)} – ${formatShortDateWithDay(endIso)}"
    }

    fun formatRangeLabel(startIso: String, endIso: String): String {
        return "${formatShortDate(startIso)} – ${formatShortDate(endIso)}"
    }

    fun currentIsoTimestamp(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02dT%02d:%02d:%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            cal.get(Calendar.SECOND)
        )
    }

    fun isValidIsoDate(iso: String): Boolean {
        return Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(iso)
    }
}
