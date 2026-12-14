package uk.ac.tees.mad.s3603252.habittracker.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit
import uk.ac.tees.mad.s3603252.habittracker.ui.theme.HabitTrackerTheme

@Composable
fun HomeScreen(
    onEdit: (Long) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    HomeContent(
        items = items,
        onEdit = onEdit,
        onSetDone = viewModel::setDone,
        onDelete = viewModel::deleteHabit
    )
}

@Composable
fun HomeContent(
    items: List<HabitItem>,
    onEdit: (Long) -> Unit,
    onSetDone: (Long, Boolean) -> Unit,
    onDelete: (Habit) -> Unit
) {
    var toDelete by remember { mutableStateOf<Habit?>(null) }
    val doneCount = items.count { it.done }

    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No habits for today", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Tap Add to create a habit.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Today's progress", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "$doneCount of ${items.size} done",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { doneCount.toFloat() / items.size },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                        )
                    }
                }
            }

            items(items, key = { it.habit.id }) { item ->
                val habitColor = Color(item.habit.colorArgb)
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onEdit(item.habit.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.width(6.dp).height(44.dp)
                                .clip(CircleShape).background(habitColor)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                item.habit.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (item.done) TextDecoration.LineThrough else null
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "\uD83D\uDD25 ${item.currentStreak} day streak  ·  best ${item.bestStreak}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (item.done) habitColor else Color.Transparent)
                                .border(BorderStroke(2.dp, habitColor), CircleShape)
                                .clickable { onSetDone(item.habit.id, !item.done) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.done) {
                                Icon(Icons.Filled.Check, contentDescription = "Done", tint = Color.White)
                            }
                        }
                        IconButton(onClick = { toDelete = item.habit }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete habit")
                        }
                    }
                }
            }
        }
    }

    toDelete?.let { habit ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Delete habit?") },
            text = { Text("\"${habit.name}\" and its history will be removed.") },
            confirmButton = {
                TextButton(onClick = { onDelete(habit); toDelete = null }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    HabitTrackerTheme {
        HomeContent(
            items = listOf(
                HabitItem(
                    Habit(id = 1, name = "Drink water", colorArgb = 0xFF2E7D6B.toInt(), daysMask = 127, reminderMinutes = null),
                    done = true, currentStreak = 4, bestStreak = 9
                ),
                HabitItem(
                    Habit(id = 2, name = "Read 20 pages", colorArgb = 0xFF3F51B5.toInt(), daysMask = 127, reminderMinutes = null),
                    done = false, currentStreak = 0, bestStreak = 3
                )
            ),
            onEdit = {}, onSetDone = { _, _ -> }, onDelete = {}
        )
    }
}