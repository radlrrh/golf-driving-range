package com.elitefairway.golf.util

import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

/** Currency, date and time formatting helpers used throughout the UI layer. */
object Formatters {

    private val idLocale = Locale("in", "ID")

    /** 150000 -> "150.000" */
    fun groupedNumber(value: Int): String =
        NumberFormat.getInstance(idLocale).format(value)

    /** 150000 -> "Rp 150.000" */
    fun rupiah(value: Int): String = "Rp ${groupedNumber(value)}"

    /** 5_200_000 -> "IDR 5.2M" compact form for dashboard statistics. */
    fun compactRupiah(value: Long): String = when {
        value >= 1_000_000_000 -> "IDR ${trim(value / 1_000_000_000.0)}B"
        value >= 1_000_000 -> "IDR ${trim(value / 1_000_000.0)}M"
        value >= 1_000 -> "IDR ${trim(value / 1_000.0)}K"
        else -> "IDR $value"
    }

    private fun trim(value: Double): String {
        val rounded = Math.round(value * 10) / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }

    /** minutes-from-midnight (e.g. 480) -> "08:00". */
    fun minutesToClock(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return "%02d:%02d".format(h, m)
    }

    /** Formats a date range label like "Oct 14, 10:00 - 12:00". */
    fun bookingDateTimeLabel(dateMillis: Long, startMinutes: Int, durationHours: Int): String {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val month = cal.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.ENGLISH)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val start = minutesToClock(startMinutes)
        val end = minutesToClock(startMinutes + durationHours * 60)
        return "$month $day, $start - $end"
    }

    /** Formats a date like "Sat, Oct 14". */
    fun dayDateLabel(dateMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val weekday = cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.ENGLISH)
        val month = cal.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.ENGLISH)
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return "$weekday, $month $day"
    }

    /** Formats a time-of-day range like "08:00 - 10:00". */
    fun timeRangeLabel(startMinutes: Int, durationHours: Int): String {
        val start = minutesToClock(startMinutes)
        val end = minutesToClock(startMinutes + durationHours * 60)
        return "$start - $end"
    }
}
