package uk.ac.tees.mad.s3603252.habittracker.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit
import uk.ac.tees.mad.s3603252.habittracker.ui.theme.HabitTrackerTheme

// Connects the screen to the ViewModel. No drawing happens here.
@Composable
fun HomeScreen(
    onEdit: (Long) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    HomeContent(
        items = items,
        onEdit = onEdit,
        onSetDone = { habit, done -> viewModel.setDone(habit, done) },
        onDelete = { habit -> viewModel.deleteHabit(habit) }
    )
}

// Only draws what it is given, so it can be previewed.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    items: List<HabitItem>,
    onEdit: (Long) -> Unit,
    onSetDone: (Habit, Boolean) -> Unit,
    onDelete: (Habit) -> Unit
) {
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text("Today") }) }) { padding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { Text("No habits for today. Use the Add tab to create one.") }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items, key = { it.habit.id }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEdit(item.habit.id) }
                    ) {
                        ListItem(
                            leadingContent = {
                                Checkbox(
                                    checked = item.done,
                                    onCheckedChange = { onSetDone(item.habit, it) }
                                )
                            },
                            headlineContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(Color(item.habit.colorArgb))
                                    )
                                    Text(
                                        text = item.habit.name,
                                        modifier = Modifier.padding(start = 8.dp),
                                        textDecoration = if (item.done) TextDecoration.LineThrough else null
                                    )
                                }
                            },
                            supportingContent = {
                                Text("Streak: ${item.currentStreak}  ·  Best: ${item.bestStreak}")
                            },
                            trailingContent = {
                                IconButton(onClick = { habitToDelete = item.habit }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete habit")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    habitToDelete?.let { habit ->
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = { Text("Delete habit?") },
            text = { Text("\"${habit.name}\" and its history will be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(habit)
                    habitToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { habitToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeContentPreview() {
    HabitTrackerTheme {
        HomeContent(
            items = listOf(
                HabitItem(
                    habit = Habit(id = 1, name = "Read 10 pages", colorArgb = 0xFF6750A4.toInt()),
                    done = true,
                    currentStreak = 5,
                    bestStreak = 9
                ),
                HabitItem(
                    habit = Habit(id = 2, name = "Walk an hour", colorArgb = 0xFF1E88E5.toInt()),
                    done = false,
                    currentStreak = 0,
                    bestStreak = 3
                )
            ),
            onEdit = {},
            onSetDone = { _, _ -> },
            onDelete = {}
        )
    }
}