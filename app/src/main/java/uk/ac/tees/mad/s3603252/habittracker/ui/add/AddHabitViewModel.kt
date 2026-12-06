package uk.ac.tees.mad.s3603252.habittracker.ui.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3603252.habittracker.HabitTrackerApp
import uk.ac.tees.mad.s3603252.habittracker.data.HabitRepository
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit

class AddHabitViewModel(
    private val repository: HabitRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // null = adding a new habit; a number = editing that habit.
    val editingId: Long? = savedStateHandle.get<Long>("habitId")

    private val _habit = MutableStateFlow<Habit?>(null)
    val habit: StateFlow<Habit?> = _habit

    init {
        editingId?.let { id ->
            viewModelScope.launch { _habit.value = repository.habit(id).first() }
        }
    }

    fun save(
        name: String,
        colorArgb: Int,
        daysMask: Int,
        reminderMinutes: Int?,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val existing = _habit.value
            if (editingId != null && existing != null) {
                repository.updateHabit(
                    existing.copy(
                        name = name.trim(),
                        colorArgb = colorArgb,
                        daysMask = daysMask,
                        reminderMinutes = reminderMinutes
                    )
                )
            } else {
                repository.addHabit(
                    Habit(
                        name = name.trim(),
                        colorArgb = colorArgb,
                        daysMask = daysMask,
                        reminderMinutes = reminderMinutes
                    )
                )
            }
            onDone()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HabitTrackerApp
                AddHabitViewModel(app.container.habitRepository, createSavedStateHandle())
            }
        }
    }
}