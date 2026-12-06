package uk.ac.tees.mad.s3603252.habittracker.util

import java.time.DayOfWeek

object DayMask {
    const val ALL = 127

    fun bitFor(day: DayOfWeek): Int = 1 shl (day.value - 1)

    fun isActive(mask: Int, day: DayOfWeek): Boolean = (mask and bitFor(day)) != 0
}