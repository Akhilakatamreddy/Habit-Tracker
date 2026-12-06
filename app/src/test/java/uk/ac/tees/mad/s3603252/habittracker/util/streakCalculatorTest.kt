
package uk.ac.tees.mad.s3603252.habittracker.util

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {

    // Monday 7 December 2026 is "today" in these tests.
    private val today = LocalDate.of(2026, 12, 7).toEpochDay()
    private val everyDay = DayMask.ALL
    private val monToFri = 31 // bits 0 to 4

    private fun daysAgo(n: Int) = today - n

    @Test
    fun noLogs_givesZero() {
        val r = StreakCalculator.calculate(emptySet(), everyDay, today)
        assertEquals(0, r.current)
        assertEquals(0, r.best)
    }

    @Test
    fun doneTodayOnly_givesOne() {
        val r = StreakCalculator.calculate(setOf(today), everyDay, today)
        assertEquals(1, r.current)
        assertEquals(1, r.best)
    }

    @Test
    fun threeDaysInARow_endingToday() {
        val done = setOf(daysAgo(2), daysAgo(1), today)
        val r = StreakCalculator.calculate(done, everyDay, today)
        assertEquals(3, r.current)
        assertEquals(3, r.best)
    }

    @Test
    fun todayNotYetDone_doesNotBreakStreak() {
        val done = setOf(daysAgo(2), daysAgo(1))
        val r = StreakCalculator.calculate(done, everyDay, today)
        assertEquals(2, r.current)
        assertEquals(2, r.best)
    }

    @Test
    fun missedYesterday_resetsCurrentButKeepsBest() {
        val done = setOf(daysAgo(5), daysAgo(4), daysAgo(3))
        val r = StreakCalculator.calculate(done, everyDay, today)
        assertEquals(0, r.current)
        assertEquals(3, r.best)
    }

    @Test
    fun bestCanBeLongerThanCurrent() {
        val done = setOf(daysAgo(6), daysAgo(5), daysAgo(4), daysAgo(1), today)
        val r = StreakCalculator.calculate(done, everyDay, today)
        assertEquals(2, r.current)
        assertEquals(3, r.best)
    }

    @Test
    fun unscheduledWeekend_doesNotBreakStreak() {
        // Friday 4 Dec and Monday 7 Dec, habit is Mon to Fri only.
        val friday = LocalDate.of(2026, 12, 4).toEpochDay()
        val r = StreakCalculator.calculate(setOf(friday, today), monToFri, today)
        assertEquals(2, r.current)
        assertEquals(2, r.best)
    }
}