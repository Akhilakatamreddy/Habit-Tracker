package uk.ac.tees.mad.s3603252.habittracker

import android.content.Context
import uk.ac.tees.mad.s3603252.habittracker.data.HabitRepository
import uk.ac.tees.mad.s3603252.habittracker.data.local.AppDatabase
import uk.ac.tees.mad.s3603252.habittracker.reminder.ReminderScheduler

// Simple manual dependency injection: build things once, share everywhere.
class AppContainer(context: Context) {
    private val database = AppDatabase.get(context)
    private val reminderScheduler = ReminderScheduler(context.applicationContext)
    val habitRepository = HabitRepository(database.habitDao(), reminderScheduler)
}