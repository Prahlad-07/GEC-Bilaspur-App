/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2026-04-21
 */
package com.example.gecbadminapp.core.util

import java.util.Locale
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DateFormatterTest {

    private lateinit var originalLocale: Locale
    private lateinit var originalTimeZone: TimeZone

    @Before
    fun useFixedLocaleAndTimeZone() {
        originalLocale = Locale.getDefault()
        originalTimeZone = TimeZone.getDefault()
        Locale.setDefault(Locale.US)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun restoreLocaleAndTimeZone() {
        Locale.setDefault(originalLocale)
        TimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun dayMonthYearFormat() {
        assertEquals("15 Mar 2025", DateFormatter.formatDayMonthYear(MARCH_15_2025))
    }

    @Test
    fun monthDayYearFormat() {
        assertEquals("Mar 15, 2025", DateFormatter.formatMonthDayYear(MARCH_15_2025))
    }

    @Test
    fun epochTextIsFormattedWhenItIsANumber() {
        assertEquals("15 Mar 2025", DateFormatter.formatEpochText(MARCH_15_2025.toString()))
        assertEquals("15 Mar 2025", DateFormatter.formatEpochText(" $MARCH_15_2025 "))
    }

    @Test
    fun epochTextIsReturnedUnchangedWhenItIsNotANumber() {
        assertEquals("12 Jan 2025", DateFormatter.formatEpochText("12 Jan 2025"))
        assertEquals("", DateFormatter.formatEpochText(""))
    }

    @Test
    fun currentDayNameIsAWeekDay() {
        val days = setOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

        assertTrue(DateFormatter.currentDayName() in days)
    }

    private companion object {
        const val MARCH_15_2025 = 1_742_040_000_000L
    }
}
