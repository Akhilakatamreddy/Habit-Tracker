package uk.ac.tees.mad.s3603252.habittracker.util

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryCalculatorTest {

    // Monday 7 December 2026 is "today" in these tests.
    private val today = LocalDate.of(2026, 12, 7).toEpochDay()
    private val everyDay = DayMask.ALL
    private val monToFri = 31

    @Test
    fun windowHasThirtyDays_lastIsToday() {
        val h = HistoryCalculator.lastDays(setOf(today), everyDay, today)
        assertEquals(30, h.days.size)
        assertEquals(DayStatus.DONE, h.days.last())
    }

    @Test
    fun allDone_countsThirtyOfThirty() {
        val all = (0..29).map { today - it }.toSet()
        val h = HistoryCalculator.lastDays(all, everyDay, today)
        assertEquals(30, h.doneCount)
        assertEquals(30, h.scheduledCount)
    }

    @Test
    fun todayNotDone_isOpenAndNotCounted() {
        val h = HistoryCalculator.lastDays(emptySet(), everyDay, today)
        assertEquals(DayStatus.OPEN, h.days.last())
        assertEquals(0, h.doneCount)
        assertEquals(29, h.scheduledCount)
    }

    @Test
    fun pastDayNotDone_isMissed() {
        val h = HistoryCalculator.lastDays(setOf(today), everyDay, today)
        assertEquals(DayStatus.MISSED, h.days[28])
    }

    @Test
    fun weekend_isNotScheduledForMonToFriHabit() {
        val h = HistoryCalculator.lastDays(emptySet(), monToFri, today)
        assertEquals(DayStatus.NOT_SCHEDULED, h.days[28]) // Sunday 6 Dec
        assertEquals(DayStatus.NOT_SCHEDULED, h.days[27]) // Saturday 5 Dec
        assertEquals(DayStatus.MISSED, h.days[26])        // Friday 4 Dec
    }

    @Test
    fun doneOnUnscheduledDay_stillShowsDone() {
        val saturday = LocalDate.of(2026, 12, 5).toEpochDay()
        val h = HistoryCalculator.lastDays(setOf(saturday), monToFri, today)
        assertEquals(DayStatus.DONE, h.days[27])
    }

    @Test
    fun daysBeforeHabitExisted_areNotCountedAsMissed() {
        // Habit created 3 days ago, nothing ticked yet.
        val h = HistoryCalculator.lastDays(emptySet(), everyDay, today, startDay = today - 3)
        assertEquals(DayStatus.NOT_SCHEDULED, h.days[25]) // 4 days ago: before the habit
        assertEquals(DayStatus.MISSED, h.days[26])        // 3 days ago: first day
        assertEquals(3, h.scheduledCount)                 // 3, 2 and 1 days ago
    }
}