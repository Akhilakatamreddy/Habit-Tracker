package uk.ac.tees.mad.s3603252.habittracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3603252.habittracker.HabitTrackerApp
import uk.ac.tees.mad.s3603252.habittracker.data.HabitRepository
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit
import uk.ac.tees.mad.s3603252.habittracker.util.DayMask
import uk.ac.tees.mad.s3603252.habittracker.util.StreakCalculator
import java.time.LocalDate

data class HabitItem(
    val habit: Habit,
    val done: Boolean,
    val currentStreak: Int,
    val bestStreak: Int
)

class HomeViewModel(private val repository: HabitRepository) : ViewModel() {

    private val todayDate = LocalDate.now()
    private val today = todayDate.toEpochDay()

    val items: StateFlow<List<HabitItem>> = combine(
        repository.habits,
        repository.logsForDay(today),
        repository.allLogs
    ) { habits, todayLogs, allLogs ->
        val doneToday = todayLogs.map { it.habitId }.toSet()
        val logsByHabit = allLogs.groupBy { it.habitId }
        habits
            .filter { DayMask.isActive(it.daysMask, todayDate.dayOfWeek) }
            .map { habit ->
                val doneDays = logsByHabit[habit.id].orEmpty().map { it.epochDay }.toSet()
                val result = StreakCalculator.calculate(doneDays, habit.daysMask, today)
                HabitItem(
                    habit = habit,
                    done = habit.id in doneToday,
                    currentStreak = result.current,
                    bestStreak = result.best
                )
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setDone(habitId: Long, done: Boolean) {
        viewModelScope.launch { repository.setCompleted(habitId, today, done) }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as HabitTrackerApp
                HomeViewModel(app.container.habitRepository)
            }
        }
    }
}