/**
 * @author Prahlad Yadav
 * @version 1.0
 * @since 2025-08-06
 */
package com.example.gecbadminapp.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeSlotParserTest {

    @Test
    fun morningSlotKeepsItsHour() {
        assertEquals(9 * 60, TimeSlotParser.startMinutes("9:00 - 10:00"))
        assertEquals(10 * 60 + 30, TimeSlotParser.startMinutes("10:30-11:30"))
    }

    @Test
    fun earlyHourWithoutMeridiemIsTreatedAsAfternoon() {
        assertEquals(13 * 60, TimeSlotParser.startMinutes("1:00 - 2:00"))
        assertEquals(14 * 60 + 15, TimeSlotParser.startMinutes("2:15 - 3:15"))
    }

    @Test
    fun explicitMeridiemWins() {
        assertEquals(14 * 60, TimeSlotParser.startMinutes("2:00 PM - 3:00 PM"))
        assertEquals(12 * 60, TimeSlotParser.startMinutes("12:00 pm"))
        assertEquals(0, TimeSlotParser.startMinutes("12:00 AM"))
        assertEquals(6 * 60, TimeSlotParser.startMinutes("6:00 AM"))
    }

    @Test
    fun dotSeparatorAndMissingMinutesAreAccepted() {
        assertEquals(11 * 60 + 45, TimeSlotParser.startMinutes("11.45 - 12.45"))
        assertEquals(8 * 60, TimeSlotParser.startMinutes("8 - 9"))
    }

    @Test
    fun unparseableTextSortsFirst() {
        assertEquals(0, TimeSlotParser.startMinutes(""))
        assertEquals(0, TimeSlotParser.startMinutes("Lunch break"))
    }

    @Test
    fun slotsSortInDayOrder() {
        val slots = listOf("2:00 - 3:00", "9:00 - 10:00", "12:00 - 1:00", "11:00 - 12:00")
        val sorted = slots.sortedBy(TimeSlotParser::startMinutes)
        assertEquals(listOf("9:00 - 10:00", "11:00 - 12:00", "12:00 - 1:00", "2:00 - 3:00"), sorted)
        assertTrue(TimeSlotParser.startMinutes("4:30") > TimeSlotParser.startMinutes("11:30"))
    }
}
