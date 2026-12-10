/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-05
 */
package com.example.gecbadminapp.domain.util

object TimeSlotParser {

    private const val MINUTES_PER_HOUR = 60
    private const val HALF_DAY_HOURS = 12
    private const val AFTERNOON_HOUR_LIMIT = 7

    private val startTimePattern = Regex("""^\s*(\d{1,2})(?:[:.](\d{1,2}))?\s*([AaPp])?""")

    fun startMinutes(timeSlot: String): Int {
        val match = startTimePattern.find(timeSlot) ?: return 0
        val hour = match.groupValues[1].toIntOrNull() ?: return 0
        val minute = match.groupValues[2].toIntOrNull() ?: 0
        val meridiem = match.groupValues[3].lowercase()

        val hourOfDay = when {
            meridiem == "p" -> hour % HALF_DAY_HOURS + HALF_DAY_HOURS
            meridiem == "a" -> hour % HALF_DAY_HOURS
            hour < AFTERNOON_HOUR_LIMIT -> hour + HALF_DAY_HOURS
            else -> hour
        }
        return hourOfDay * MINUTES_PER_HOUR + minute
    }
}
