package uk.ac.tees.mad.s3603252.habittracker.util

import java.time.LocalDate

// Works out how many days in a row a habit has been done.
object StreakCalculator {

    data class Result(val current: Int, val best: Int)

    /**
     * @param doneDays  epoch days (see LocalDate.toEpochDay) the habit was ticked
     * @param daysMask  the weekdays the habit is scheduled for (see DayMask)
     * @param today     today as an epoch day
     *
     * Days the habit is not scheduled are skipped, so they never break a streak.
     * Today only breaks the streak once it is over, so an unticked today is still open.
     */
    fun calculate(doneDays: Set<Long>, daysMask: Int, today: Long): Result {
        if (doneDays.isEmpty()) return Result(0, 0)
        val start = doneDays.min()
        if (start > today) return Result(0, 0)

        var run = 0
        var best = 0
        var day = start
        while (day <= today) {
            val scheduled = DayMask.isActive(daysMask, LocalDate.ofEpochDay(day).dayOfWeek)
            when {
                day in doneDays -> {
                    run++
                    if (run > best) best = run
                }
                scheduled && day != today -> run = 0
                // not scheduled, or today still open: the streak carries on
            }
            day++
        }
        return Result(current = run, best = best)
    }
}