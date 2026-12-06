package uk.ac.tees.mad.s3603252.habittracker.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3603252.habittracker.HabitTrackerApp
import uk.ac.tees.mad.s3603252.habittracker.data.HabitRepository
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit

class AddHabitViewModel(private val repository: HabitRepository) : ViewModel() {

    fun save(name: String, colorArgb: Int, daysMask: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.addHabit(
                Habit(name = name.trim(), colorArgb = colorArgb, daysMask = daysMask)
            )
            onDone()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HabitTrackerApp
                AddHabitViewModel(app.container.habitRepository)
            }
        }
    }
}