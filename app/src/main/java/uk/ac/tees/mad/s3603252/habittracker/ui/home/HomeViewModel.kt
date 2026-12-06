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

data class HabitItem(val habit: Habit, val done: Boolean)

class HomeViewModel(private val repository: HabitRepository) : ViewModel() {

    private val today: LocalDate = LocalDate.now()
    private val todayEpochDay: Long = today.toEpochDay()

    val items: StateFlow<List<HabitItem>> = combine(
        repository.habits,
        repository.logsForDay(todayEpochDay)
    ) { habits, logs ->
        val doneIds = logs.map { it.habitId }.toSet()
        habits
            .filter { DayMask.isActive(it.daysMask, today.dayOfWeek) }
            .map { HabitItem(it, it.id in doneIds) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setDone(habit: Habit, done: Boolean) {
        viewModelScope.launch { repository.setCompleted(habit.id, todayEpochDay, done) }
    }

    fun addHabit(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.addHabit(Habit(name = name.trim())) }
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