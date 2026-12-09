package uk.ac.tees.mad.s3603252.habittracker.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.s3603252.habittracker.data.prefs.ThemeMode
import uk.ac.tees.mad.s3603252.habittracker.ui.auth.AuthViewModel
import uk.ac.tees.mad.s3603252.habittracker.ui.theme.HabitTrackerTheme

@Composable
fun SettingsScreen(
    onLoggedOut: () -> Unit,
    authViewModel: AuthViewModel = viewModel<AuthViewModel>(),
    settingsViewModel: SettingsViewModel = viewModel<SettingsViewModel>()
) {
    val context = LocalContext.current
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
    val lockEnabled by settingsViewModel.lockEnabled.collectAsStateWithLifecycle()

    // The lock only works if the phone has a screen lock or a biometric set up.
    val lockAvailable = remember {
        BiometricManager.from(context)
            .canAuthenticate(BIOMETRIC_STRONG or DEVICE_CREDENTIAL) ==
                BiometricManager.BIOMETRIC_SUCCESS
    }

    SettingsContent(
        email = authViewModel.email,
        themeMode = themeMode,
        lockEnabled = lockEnabled,
        lockAvailable = lockAvailable,
        onThemeChange = { settingsViewModel.setThemeMode(it) },
        onLockChange = { settingsViewModel.setLockEnabled(it) },
        onOpenNotificationSettings = {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            context.startActivity(intent)
        },
        onLogout = {
            authViewModel.logout()
            onLoggedOut()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    email: String?,
    themeMode: ThemeMode,
    lockEnabled: Boolean,
    lockAvailable: Boolean,
    onThemeChange: (ThemeMode) -> Unit,
    onLockChange: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onLogout: () -> Unit
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val rowColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings", fontWeight = FontWeight.Bold) }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Account
            SectionHeader("Account")
            ListItem(
                colors = rowColors,
                leadingContent = {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = email?.firstOrNull()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                headlineContent = { Text(email ?: "Unknown") },
                supportingContent = { Text("Signed in") }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Preferences
            SectionHeader("Preferences")
            ListItem(
                modifier = Modifier.clickable { showThemeDialog = true },
                colors = rowColors,
                leadingContent = { RowIcon { Icon(Icons.Filled.Palette, contentDescription = null) } },
                headlineContent = { Text("Appearance") },
                supportingContent = { Text(themeLabel(themeMode)) }
            )
            ListItem(
                modifier = Modifier.clickable(enabled = lockAvailable) {
                    onLockChange(!lockEnabled)
                },
                colors = rowColors,
                leadingContent = { RowIcon { Icon(Icons.Filled.Lock, contentDescription = null) } },
                headlineContent = { Text("App lock") },
                supportingContent = {
                    Text(
                        if (lockAvailable) "Ask for fingerprint, face or PIN when opening the app"
                        else "Set a screen lock on your phone first"
                    )
                },
                trailingContent = {
                    Switch(
                        checked = lockEnabled && lockAvailable,
                        onCheckedChange = onLockChange,
                        enabled = lockAvailable
                    )
                }
            )
            ListItem(
                modifier = Modifier.clickable(onClick = onOpenNotificationSettings),
                colors = rowColors,
                leadingContent = { RowIcon { Icon(Icons.Filled.Notifications, contentDescription = null) } },
                headlineContent = { Text("Notifications") },
                supportingContent = { Text("Manage habit reminders") }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // About
            SectionHeader("About")
            ListItem(
                colors = rowColors,
                leadingContent = { RowIcon { Icon(Icons.Filled.Info, contentDescription = null) } },
                headlineContent = { Text("Version") },
                supportingContent = { Text("Habit Tracker 1.0") }
            )
            ListItem(
                colors = rowColors,
                leadingContent = { RowIcon { Icon(Icons.Filled.Lock, contentDescription = null) } },
                headlineContent = { Text("Privacy") },
                supportingContent = { Text("Your habits are stored on this device") }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Log out
            ListItem(
                modifier = Modifier.clickable { showLogoutDialog = true },
                colors = rowColors,
                leadingContent = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                headlineContent = {
                    Text("Log out", color = MaterialTheme.colorScheme.error)
                }
            )
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Appearance") },
            text = {
                Column {
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onThemeChange(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = themeMode == mode,
                                onClick = {
                                    onThemeChange(mode)
                                    showThemeDialog = false
                                }
                            )
                            Text(themeLabel(mode), modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Close") }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log out?") },
            text = { Text("You will need to log in again to use the app.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text("Log out") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun RowIcon(content: @Composable () -> Unit) {
    Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) { content() }
}

private fun themeLabel(mode: ThemeMode) = when (mode) {
    ThemeMode.SYSTEM -> "System default"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}

@Preview(showBackground = true, heightDp = 800)
@Composable
fun SettingsContentPreview() {
    HabitTrackerTheme {
        SettingsContent(
            email = "akhila@example.com",
            themeMode = ThemeMode.SYSTEM,
            lockEnabled = true,
            lockAvailable = true,
            onThemeChange = {},
            onLockChange = {},
            onOpenNotificationSettings = {},
            onLogout = {}
        )
    }
}