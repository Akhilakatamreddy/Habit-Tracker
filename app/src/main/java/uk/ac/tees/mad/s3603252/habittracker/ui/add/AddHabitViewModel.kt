package uk.ac.tees.mad.s3603252.habittracker.ui.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3603252.habittracker.HabitTrackerApp
import uk.ac.tees.mad.s3603252.habittracker.data.HabitRepository
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit

class AddHabitViewModel(
    private val repository: HabitRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Null on the Add screen. Set on the Edit screen (route edit_habit/{habitId}).
    val editingId: Long? = savedStateHandle.get<Long>("habitId")

    val habit: StateFlow<Habit?> = (
            if (editingId == null) flowOf(null) else repository.habit(editingId)
            ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun save(
        name: String,
        colorArgb: Int,
        daysMask: Int,
        reminderMinutes: Int?,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val id = editingId
            if (id == null) {
                repository.addHabit(
                    Habit(
                        name = name.trim(),
                        colorArgb = colorArgb,
                        daysMask = daysMask,
                        reminderMinutes = reminderMinutes
                    )
                )
            } else {
                val existing = repository.habit(id).first()
                if (existing != null) {
                    repository.updateHabit(
                        existing.copy(
                            name = name.trim(),
                            colorArgb = colorArgb,
                            daysMask = daysMask,
                            reminderMinutes = reminderMinutes
                        )
                    )
                }
            }
            onDone()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as HabitTrackerApp
                AddHabitViewModel(app.container.habitRepository, createSavedStateHandle())
            }
        }
    }
}