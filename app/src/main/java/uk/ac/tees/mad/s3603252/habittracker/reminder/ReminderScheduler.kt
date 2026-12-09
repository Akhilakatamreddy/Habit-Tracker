package uk.ac.tees.mad.s3603252.habittracker.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

// Plans the next reminder for a habit. After each reminder fires, the worker plans the next one.
class ReminderScheduler(private val context: Context) {

    fun schedule(habitId: Long, minutesAfterMidnight: Int) {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(minutesAfterMidnight / 60, minutesAfterMidnight % 60)
        if (!next.isAfter(now)) next = next.plusDays(1)   // time already passed today: use tomorrow
        val delayMs = Duration.between(now, next).toMillis()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_HABIT_ID to habitId))
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(workName(habitId), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(habitId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(habitId))
    }

    private fun workName(habitId: Long) = "reminder_$habitId"
}