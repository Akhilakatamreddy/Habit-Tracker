package uk.ac.tees.mad.s3603252.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.ThemeMode
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.ThemeStore
import uk.ac.tees.mad.s3603252.habittracker.ui.navigation.AppNavHost
import uk.ac.tees.mad.s3603252.habittracker.ui.theme.HabitTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val store = remember { ThemeStore(applicationContext) }
            val mode by store.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val darkTheme = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Keep the status bar icons readable in whichever theme is active.
            val view = LocalView.current
            SideEffect {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }

            HabitTrackerTheme(darkTheme = darkTheme) {
                AppNavHost()
            }
        }
    }
}