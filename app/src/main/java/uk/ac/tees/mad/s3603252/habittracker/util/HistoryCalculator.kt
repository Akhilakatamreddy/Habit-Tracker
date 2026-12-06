package uk.ac.tees.mad.s3603252.habittracker.util

import java.time.LocalDate

enum class DayStatus {
    DONE,           // ticked that day
    MISSED,         // scheduled, in the past, not ticked
    OPEN,           // scheduled today, not ticked yet
    NOT_SCHEDULED   // not scheduled that weekday, or before the habit existed
}

data class History(
    val days: List<DayStatus>,   // oldest first, last item is today
    val doneCount: Int,
    val scheduledCount: Int      // days that could count: done or missed (today open is excluded)
)

object HistoryCalculator {

    /**
     * @param startDay first day the habit existed (epoch day). Earlier days never count as missed.
     */
    fun lastDays(
        doneDays: Set<Long>,
        daysMask: Int,
        today: Long,
        length: Int = 30,
        startDay: Long = Long.MIN_VALUE
    ): History {
        val days = (length - 1 downTo 0).map { offset ->
            val day = today - offset
            val scheduled = DayMask.isActive(daysMask, LocalDate.ofEpochDay(day).dayOfWeek)
            when {
                day in doneDays -> DayStatus.DONE
                day < startDay -> DayStatus.NOT_SCHEDULED
                scheduled && day == today -> DayStatus.OPEN
                scheduled -> DayStatus.MISSED
                else -> DayStatus.NOT_SCHEDULED
            }
        }
        val done = days.count { it == DayStatus.DONE }
        val scheduled = days.count { it == DayStatus.DONE || it == DayStatus.MISSED }
        return History(days, done, scheduled)
    }
}