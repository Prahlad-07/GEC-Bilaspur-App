/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-06-10
 */
package com.example.gecbadminapp.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateFormatter {

    private const val PATTERN_DAY_MONTH_YEAR = "dd MMM yyyy"
    private const val PATTERN_MONTH_DAY_YEAR = "MMM dd, yyyy"
    private const val PATTERN_WEEKDAY_MONTH_DAY = "EEEE, MMM dd"
    private const val FALLBACK_DAY = "Monday"

    private val weekDays = mapOf(
        Calendar.MONDAY to "Monday",
        Calendar.TUESDAY to "Tuesday",
        Calendar.WEDNESDAY to "Wednesday",
        Calendar.THURSDAY to "Thursday",
        Calendar.FRIDAY to "Friday",
        Calendar.SATURDAY to "Saturday",
        Calendar.SUNDAY to "Sunday"
    )

    fun formatDayMonthYear(epochMillis: Long): String = format(PATTERN_DAY_MONTH_YEAR, epochMillis)

    fun formatMonthDayYear(epochMillis: Long): String = format(PATTERN_MONTH_DAY_YEAR, epochMillis)

    fun formatEpochText(value: String): String {
        val epochMillis = value.trim().toLongOrNull() ?: return value
        return formatDayMonthYear(epochMillis)
    }

    fun todayLabel(): String = format(PATTERN_WEEKDAY_MONTH_DAY, System.currentTimeMillis())

    fun currentDayName(): String =
        weekDays[Calendar.getInstance().get(Calendar.DAY_OF_WEEK)] ?: FALLBACK_DAY

    private fun format(pattern: String, epochMillis: Long): String =
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(epochMillis))
}
