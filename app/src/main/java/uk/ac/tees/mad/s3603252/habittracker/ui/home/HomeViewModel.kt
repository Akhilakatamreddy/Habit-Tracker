package uk.ac.tees.mad.s3603252.habittracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.time.LocalDate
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

data class HabitItem(
    val habit: Habit,
    val done: Boolean,
    val currentStreak: Int,
    val bestStreak: Int
)

class HomeViewModel(private val repository: HabitRepository) : ViewModel() {

    private val today: LocalDate = LocalDate.now()
    private val todayEpochDay: Long = today.toEpochDay()

    val items: StateFlow<List<HabitItem>> = combine(
        repository.habits,
        repository.logsForDay(todayEpochDay),
        repository.allLogs
    ) { habits, todayLogs, allLogs ->
        val doneIds = todayLogs.map { it.habitId }.toSet()
        val daysByHabit = allLogs.groupBy({ it.habitId }, { it.epochDay })
        habits
            .filter { DayMask.isActive(it.daysMask, today.dayOfWeek) }
            .map { habit ->
                val streak = StreakCalculator.calculate(
                    doneDays = (daysByHabit[habit.id] ?: emptyList()).toSet(),
                    daysMask = habit.daysMask,
                    today = todayEpochDay
                )
                HabitItem(habit, habit.id in doneIds, streak.current, streak.best)
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setDone(habit: Habit, done: Boolean) {
        viewModelScope.launch { repository.setCompleted(habit.id, todayEpochDay, done) }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HabitTrackerApp
                HomeViewModel(app.container.habitRepository)
            }
        }
    }
}