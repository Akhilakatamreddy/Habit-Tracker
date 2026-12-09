package uk.ac.tees.mad.s3603252.habittracker

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.LockStore
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.ThemeMode
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.ThemeStore
import uk.ac.tees.mad.s3603252.habittracker.ui.lock.LockScreen
import uk.ac.tees.mad.s3603252.habittracker.ui.navigation.AppNavHost
import uk.ac.tees.mad.s3603252.habittracker.ui.theme.HabitTrackerTheme

// FragmentActivity is needed by BiometricPrompt. It still works with Compose.
class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeStore = remember { ThemeStore(applicationContext) }
            val lockStore = remember { LockStore(applicationContext) }

            val mode by themeStore.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            // null while the saved setting is still loading.
            val lockEnabled by lockStore.enabled.collectAsStateWithLifecycle<Boolean?>(initialValue = null)
            var unlocked by rememberSaveable { mutableStateOf(false) }

            val darkTheme = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            val view = LocalView.current
            SideEffect {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }

            // No lock set: the app counts as unlocked.
            LaunchedEffect(lockEnabled) {
                if (lockEnabled == false) unlocked = true
            }
            // Lock again when the user leaves the app (but not on screen rotation).
            LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
                if (!isChangingConfigurations && lockEnabled == true) unlocked = false
            }

            HabitTrackerTheme(darkTheme = darkTheme) {
                when {
                    lockEnabled == null -> Box(
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    )
                    lockEnabled == false || unlocked -> AppNavHost()
                    else -> LockScreen(onUnlock = { showBiometricPrompt { unlocked = true } })
                }
            }
        }
    }

    private fun showBiometricPrompt(onSuccess: () -> Unit) {
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Habit Tracker")
            .setSubtitle("Confirm it's you")
            .setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
            .build()
        prompt.authenticate(info)
    }
}