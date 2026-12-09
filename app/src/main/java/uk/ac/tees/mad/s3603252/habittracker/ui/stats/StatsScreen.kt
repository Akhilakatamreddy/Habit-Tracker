package uk.ac.tees.mad.s3603252.habittracker.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit
import uk.ac.tees.mad.s3603252.habittracker.ui.theme.HabitTrackerTheme
import uk.ac.tees.mad.s3603252.habittracker.util.DayStatus
import uk.ac.tees.mad.s3603252.habittracker.util.History

// Connects the screen to the ViewModel. No drawing happens here.
@Composable
fun StatsScreen(viewModel: StatsViewModel = viewModel(factory = StatsViewModel.Factory)) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    StatsContent(stats = stats, onDelete = { habit -> viewModel.deleteHabit(habit) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsContent(stats: List<HabitStats>, onDelete: (Habit) -> Unit) {
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stats", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        if (stats.isEmpty()) {
            EmptyStats(modifier = Modifier.fillMaxSize().padding(padding))
        } else {
            val totalDone = stats.sumOf { it.history.doneCount }
            val totalScheduled = stats.sumOf { it.history.scheduledCount }
            val overall = if (totalScheduled > 0) totalDone * 100 / totalScheduled else 0

            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SummaryTile("Habits", "${stats.size}", Modifier.weight(1f))
                        SummaryTile("Completion", "$overall%", Modifier.weight(1f))
                        SummaryTile("Days done", "$totalDone", Modifier.weight(1f))
                    }
                }
                item { Legend() }
                items(stats, key = { it.habit.id }) { item ->
                    HabitStatsCard(item, onDeleteClick = { habitToDelete = item.habit })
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

@Composable
private fun SummaryTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun Legend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(MaterialTheme.colorScheme.primary, "Done")
        LegendItem(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f), "Missed")
        LegendItem(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), "Not scheduled")
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun HabitStatsCard(item: HabitStats, onDeleteClick: () -> Unit) {
    val habitColor = Color(item.habit.colorArgb)
    val h = item.history
    val percent = if (h.scheduledCount > 0) h.doneCount * 100 / h.scheduledCount else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(habitColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.habit.name.firstOrNull()?.uppercase() ?: "?",
                        color = habitColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = item.habit.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${h.doneCount} of ${h.scheduledCount} days · last 30 days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = habitColor
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete habit",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { percent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = habitColor,
                trackColor = habitColor.copy(alpha = 0.15f)
            )

            // 30 days as 3 rows of 10 squares that fill the card width.
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                h.days.chunked(10).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        week.forEach { status ->
                            val shape = RoundedCornerShape(6.dp)
                            val base = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(shape)
                            val cell = when (status) {
                                DayStatus.DONE -> base.background(habitColor)
                                DayStatus.MISSED ->
                                    base.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f))
                                DayStatus.OPEN -> base.border(2.dp, habitColor, shape)
                                DayStatus.NOT_SCHEDULED ->
                                    base.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            }
                            Box(modifier = cell)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStats(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.BarChart,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
        Text(
            text = "No habits yet",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = "Add one to see its history here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StatsContentPreview() {
    val days = List(30) { i ->
        when {
            i == 29 -> DayStatus.OPEN
            i < 6 -> DayStatus.NOT_SCHEDULED
            i % 4 == 0 -> DayStatus.MISSED
            else -> DayStatus.DONE
        }
    }
    val history = History(days, doneCount = days.count { it == DayStatus.DONE }, scheduledCount = 22)
    HabitTrackerTheme {
        StatsContent(
            stats = listOf(
                HabitStats(Habit(id = 1, name = "Read 10 pages", colorArgb = 0xFF6750A4.toInt()), history),
                HabitStats(Habit(id = 2, name = "Walk an hour", colorArgb = 0xFF1E88E5.toInt()), history)
            ),
            onDelete = {}
        )
    }
}