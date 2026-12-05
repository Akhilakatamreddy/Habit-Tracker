package uk.ac.tees.mad.s3603252.habittracker

import android.content.Context
import uk.ac.tees.mad.s3603252.habittracker.data.HabitRepository
import uk.ac.tees.mad.s3603252.habittracker.data.local.AppDatabase

// Simple manual dependency injection: build things once, share everywhere.
class AppContainer(context: Context) {
    private val database = AppDatabase.get(context)
    val habitRepository = HabitRepository(database.habitDao())
}