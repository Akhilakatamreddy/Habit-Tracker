package uk.ac.tees.mad.s3603252.habittracker.ui.add

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit
import uk.ac.tees.mad.s3603252.habittracker.ui.theme.HabitTrackerTheme
import uk.ac.tees.mad.s3603252.habittracker.util.DayMask
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val habitColors = listOf(
    0xFF2E7D6B, 0xFF1E88E5, 0xFFE53935, 0xFFFB8C00, 0xFF8E24AA, 0xFF43A047
).map { it.toInt() }

// Connects the form to the ViewModel and asks for the notification permission.
@Composable
fun AddHabitScreen(
    onSaved: () -> Unit,
    viewModel: AddHabitViewModel = viewModel(factory = AddHabitViewModel.Factory)
) {
    val context = LocalContext.current
    val habit by viewModel.habit.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    AddHabitContent(
        initial = habit,
        isEditing = viewModel.editingId != null,
        onSave = { name, color, mask, reminder ->
            viewModel.save(name, color, mask, reminder, onSaved)
        },
        onReminderChosen = {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitContent(
    initial: Habit?,
    isEditing: Boolean,
    onSave: (name: String, colorArgb: Int, daysMask: Int, reminderMinutes: Int?) -> Unit,
    onReminderChosen: () -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var color by remember(initial) { mutableIntStateOf(initial?.colorArgb ?: habitColors[0]) }
    var mask by remember(initial) { mutableIntStateOf(initial?.daysMask ?: DayMask.ALL) }
    var reminder by remember(initial) { mutableIntStateOf(initial?.reminderMinutes ?: -1) }
    var showErrors by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val is24Hour = remember { DateFormat.is24HourFormat(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit habit" else "New habit",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Name
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Name")
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. Read 10 pages") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    isError = showErrors && name.isBlank(),
                    supportingText = {
                        if (showErrors && name.isBlank()) Text("Please enter a name")
                    }
                )
            }

            // Colour
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionLabel("Colour")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    habitColors.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .clickable { color = c },
                            contentAlignment = Alignment.Center
                        ) {
                            if (c == color) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Repeat
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionLabel("Repeat", Modifier.weight(1f))
                    TextButton(onClick = { mask = DayMask.ALL }) { Text("Every day") }
                    TextButton(onClick = {
                        mask = DayOfWeek.values()
                            .filter { it.value <= 5 }
                            .fold(0) { acc, d -> acc or DayMask.bitFor(d) }
                    }) { Text("Weekdays") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayOfWeek.values().forEach { day ->
                        val selected = DayMask.isActive(mask, day)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .clickable { mask = mask xor DayMask.bitFor(day) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                if (showErrors && mask == 0) {
                    Text(
                        text = "Pick at least one day",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Reminder
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Reminder")
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPicker = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (reminder >= 0) formatTime(reminder, is24Hour)
                            else "No reminder",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp)
                        )
                        if (reminder >= 0) {
                            TextButton(onClick = { reminder = -1 }) { Text("Remove") }
                        } else {
                            Text(
                                text = "Set",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (name.isBlank() || mask == 0) {
                        showErrors = true
                    } else {
                        onSave(name, color, mask, if (reminder >= 0) reminder else null)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (isEditing) "Save changes" else "Save habit",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    if (showPicker) {
        val start = if (reminder >= 0) reminder else 8 * 60
        val timeState = rememberTimePickerState(start / 60, start % 60, is24Hour)
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Reminder time") },
            text = { TimeInput(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    reminder = timeState.hour * 60 + timeState.minute
                    showPicker = false
                    onReminderChosen()
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

private fun formatTime(minutes: Int, is24Hour: Boolean): String {
    val pattern = if (is24Hour) "HH:mm" else "h:mm a"
    return LocalTime.of(minutes / 60, minutes % 60).format(DateTimeFormatter.ofPattern(pattern))
}

@Preview(name = "Add - empty", showBackground = true, heightDp = 800)
@Composable
fun AddHabitEmptyPreview() {
    HabitTrackerTheme {
        AddHabitContent(initial = null, isEditing = false, onSave = { _, _, _, _ -> }, onReminderChosen = {})
    }
}

@Preview(name = "Edit - filled", showBackground = true, heightDp = 800)
@Composable
fun AddHabitEditPreview() {
    HabitTrackerTheme {
        AddHabitContent(
            initial = Habit(
                id = 1,
                name = "Read 10 pages",
                colorArgb = 0xFF1E88E5.toInt(),
                daysMask = 31,
                reminderMinutes = 20 * 60 + 30
            ),
            isEditing = true,
            onSave = { _, _, _, _ -> },
            onReminderChosen = {}
        )
    }
}