package uk.ac.tees.mad.s3603252.habittracker.ui.add

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import uk.ac.tees.mad.s3603252.habittracker.util.DayMask

private val habitColors = listOf(
    0xFF6750A4.toInt(), 0xFF1E88E5.toInt(), 0xFF43A047.toInt(),
    0xFFFB8C00.toInt(), 0xFFE53935.toInt(), 0xFF00897B.toInt()
)

// Shows 14:30 on a 24-hour phone and 2:30 PM on a 12-hour phone.
private fun formatTime(minutes: Int, is24Hour: Boolean): String {
    val pattern = if (is24Hour) "HH:mm" else "h:mm a"
    return LocalTime.of(minutes / 60, minutes % 60)
        .format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddHabitScreen(
    onSaved: () -> Unit,
    viewModel: AddHabitViewModel = viewModel(factory = AddHabitViewModel.Factory)
) {
    var name by rememberSaveable { mutableStateOf("") }
    var colorArgb by rememberSaveable { mutableIntStateOf(habitColors.first()) }
    var daysMask by rememberSaveable { mutableIntStateOf(DayMask.ALL) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    // Minutes after midnight, or -1 for "no reminder".
    var reminder by rememberSaveable { mutableIntStateOf(-1) }
    var showTimePicker by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val is24Hour = DateFormat.is24HourFormat(context)

    // Android 13+ asks the user for permission to show notifications.
    // Whatever they answer, we still let them pick a time.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { showTimePicker = true }

    val existing by viewModel.habit.collectAsStateWithLifecycle()
    val isEditing = viewModel.editingId != null

    // When editing, fill the form with the habit being edited.
    LaunchedEffect(existing) {
        existing?.let {
            name = it.name
            colorArgb = it.colorArgb
            daysMask = it.daysMask
            reminder = it.reminderMinutes ?: -1
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text(if (isEditing) "Edit habit" else "New habit") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("Habit name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Colour", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                habitColors.forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(c))
                            .then(
                                if (c == colorArgb)
                                    Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                else Modifier
                            )
                            .clickable { colorArgb = c }
                    )
                }
            }

            Text("Repeat on", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DayOfWeek.entries.forEach { day ->
                    FilterChip(
                        selected = DayMask.isActive(daysMask, day),
                        onClick = { daysMask = daysMask xor DayMask.bitFor(day); error = null },
                        label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault())) }
                    )
                }
            }

            Text("Reminder", style = MaterialTheme.typography.titleMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = {
                    val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context, Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                    if (needsPermission) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        showTimePicker = true
                    }
                }) {
                    Text(if (reminder >= 0) formatTime(reminder, is24Hour) else "Set reminder time")
                }
                if (reminder >= 0) {
                    TextButton(onClick = { reminder = -1 }) { Text("Clear") }
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    when {
                        name.isBlank() -> error = "Please enter a name."
                        daysMask == 0 -> error = "Pick at least one day."
                        else -> viewModel.save(
                            name, colorArgb, daysMask, reminder.takeIf { it >= 0 }
                        ) {
                            name = ""
                            colorArgb = habitColors.first()
                            daysMask = DayMask.ALL
                            reminder = -1
                            onSaved()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isEditing) "Save changes" else "Save habit") }
        }
    }

    if (showTimePicker) {
        val initial = if (reminder >= 0) reminder else 8 * 60
        val timeState = rememberTimePickerState(
            initialHour = initial / 60,
            initialMinute = initial % 60,
            is24Hour = is24Hour
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Reminder time") },
            text = { TimeInput(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    reminder = timeState.hour * 60 + timeState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}