package uk.ac.tees.mad.s3603252.habittracker.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek

class DayMaskTest {

    @Test
    fun all_days_mask_is_127() {
        assertEquals(127, DayMask.ALL)
    }

    @Test
    fun monday_is_the_first_bit() {
        assertEquals(1, DayMask.bitFor(DayOfWeek.MONDAY))
    }

    @Test
    fun sunday_is_the_last_bit() {
        assertEquals(64, DayMask.bitFor(DayOfWeek.SUNDAY))
    }

    @Test
    fun every_day_is_active_when_mask_is_all() {
        assertTrue(DayOfWeek.values().all { DayMask.isActive(DayMask.ALL, it) })
    }

    @Test
    fun day_not_in_mask_is_not_active() {
        val mondayOnly = DayMask.bitFor(DayOfWeek.MONDAY)
        assertTrue(DayMask.isActive(mondayOnly, DayOfWeek.MONDAY))
        assertFalse(DayMask.isActive(mondayOnly, DayOfWeek.TUESDAY))
    }

    @Test
    fun weekday_mask_excludes_the_weekend() {
        val weekdays = DayOfWeek.values()
            .filter { it.value <= 5 }
            .fold(0) { acc, day -> acc or DayMask.bitFor(day) }
        assertTrue(DayMask.isActive(weekdays, DayOfWeek.FRIDAY))
        assertFalse(DayMask.isActive(weekdays, DayOfWeek.SATURDAY))
        assertFalse(DayMask.isActive(weekdays, DayOfWeek.SUNDAY))
    }
}