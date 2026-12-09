package uk.ac.tees.mad.s3603252.habittracker.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.ThemeMode
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.ThemeStore

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val store = ThemeStore(application)

    val themeMode: StateFlow<ThemeMode> = store.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { store.set(mode) }
    }
}