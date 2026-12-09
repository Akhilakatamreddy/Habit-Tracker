package uk.ac.tees.mad.s3603252.habittracker.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val Context.settingsDataStore by preferencesDataStore(name = "uk/ac/tees/mad/s3603252/habittracker/ui/settings")

// Saves the chosen theme so it is remembered after the app closes.
class ThemeStore(context: Context) {
    private val appContext = context.applicationContext
    private val key = stringPreferencesKey("theme_mode")

    val themeMode: Flow<ThemeMode> = appContext.settingsDataStore.data.map { prefs ->
        prefs[key]
            ?.let { saved -> runCatching { ThemeMode.valueOf(saved) }.getOrNull() }
            ?: ThemeMode.SYSTEM
    }

    suspend fun set(mode: ThemeMode) {
        appContext.settingsDataStore.edit { it[key] = mode.name }
    }
}