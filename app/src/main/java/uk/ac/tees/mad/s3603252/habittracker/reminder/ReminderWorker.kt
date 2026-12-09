package uk.ac.tees.mad.s3603252.habittracker.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import uk.ac.tees.mad.s3603252.habittracker.HabitTrackerApp
import uk.ac.tees.mad.s3603252.habittracker.util.DayMask

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val habitId = inputData.getLong(KEY_HABIT_ID, -1L)
        if (habitId < 0) return Result.failure()

        val repository = (applicationContext as HabitTrackerApp).container.habitRepository
        // Habit deleted, or reminder cleared: stop. Nothing more is scheduled.
        val habit = repository.habit(habitId).first() ?: return Result.success()
        val minutes = habit.reminderMinutes ?: return Result.success()

        val today = LocalDate.now()
        val dueToday = DayMask.isActive(habit.daysMask, today.dayOfWeek)
        val doneToday = repository.logsForDay(today.toEpochDay()).first().any { it.habitId == habitId }

        // Only nudge if the habit is due today and not already ticked.
        if (dueToday && !doneToday) {
            ReminderNotifier.show(applicationContext, habitId, habit.name)
        }

        // Plan tomorrow's reminder.
        ReminderScheduler(applicationContext).schedule(habitId, minutes)
        return Result.success()
    }

    companion object {
        const val KEY_HABIT_ID = "habit_id"
    }
}