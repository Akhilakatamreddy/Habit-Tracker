package uk.ac.tees.mad.s3603252.habittracker.ui.stats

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
import uk.ac.tees.mad.s3603252.habittracker.HabitTrackerApp
import uk.ac.tees.mad.s3603252.habittracker.data.HabitRepository
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit
import uk.ac.tees.mad.s3603252.habittracker.util.History
import uk.ac.tees.mad.s3603252.habittracker.util.HistoryCalculator

data class HabitStats(val habit: Habit, val history: History)

class StatsViewModel(repository: HabitRepository) : ViewModel() {

    private val todayEpochDay: Long = LocalDate.now().toEpochDay()

    val stats: StateFlow<List<HabitStats>> = combine(
        repository.habits,
        repository.allLogs
    ) { habits, logs ->
        val daysByHabit = logs.groupBy({ it.habitId }, { it.epochDay })
        habits.map { habit ->
            HabitStats(
                habit,
                HistoryCalculator.lastDays(
                    doneDays = (daysByHabit[habit.id] ?: emptyList()).toSet(),
                    daysMask = habit.daysMask,
                    today = todayEpochDay
                )
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HabitTrackerApp
                StatsViewModel(app.container.habitRepository)
            }
        }
    }
}