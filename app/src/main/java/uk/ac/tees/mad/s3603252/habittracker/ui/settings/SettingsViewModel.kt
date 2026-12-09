package uk.ac.tees.mad.s3603252.habittracker.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.LockStore
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.ThemeMode
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.ThemeStore

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val themeStore = ThemeStore(application)
    private val lockStore = LockStore(application)

    val themeMode: StateFlow<ThemeMode> = themeStore.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    val lockEnabled: StateFlow<Boolean> = lockStore.enabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { themeStore.set(mode) }
    }

    fun setLockEnabled(enabled: Boolean) {
        viewModelScope.launch { lockStore.set(enabled) }
    }
}