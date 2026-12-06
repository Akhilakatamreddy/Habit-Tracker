package uk.ac.tees.mad.s3603252.habittracker.data

import kotlinx.coroutines.flow.Flow
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit
import uk.ac.tees.mad.s3603252.habittracker.data.local.HabitDao
import uk.ac.tees.mad.s3603252.habittracker.data.local.HabitLog

class HabitRepository(private val dao: HabitDao) {

    val habits: Flow<List<Habit>> = dao.observeHabits()

    val allLogs: Flow<List<HabitLog>> = dao.observeAllLogs()

    fun habit(id: Long): Flow<Habit?> = dao.observeHabit(id)

    fun logs(habitId: Long): Flow<List<HabitLog>> = dao.observeLogs(habitId)

    fun logsForDay(epochDay: Long): Flow<List<HabitLog>> = dao.observeLogsForDay(epochDay)

    suspend fun addHabit(habit: Habit): Long = dao.insertHabit(habit)

    suspend fun updateHabit(habit: Habit) = dao.updateHabit(habit)

    suspend fun deleteHabit(habit: Habit) = dao.deleteHabit(habit)

    // Tick or untick a habit for one day.
    suspend fun setCompleted(habitId: Long, epochDay: Long, completed: Boolean) {
        if (completed) dao.insertLog(HabitLog(habitId = habitId, epochDay = epochDay))
        else dao.deleteLog(habitId, epochDay)
    }
}