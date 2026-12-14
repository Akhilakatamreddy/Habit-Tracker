package uk.ac.tees.mad.s3603252.habittracker.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import uk.ac.tees.mad.s3603252.habittracker.HabitTrackerApp
import uk.ac.tees.mad.s3603252.habittracker.data.HabitRepository
import uk.ac.tees.mad.s3603252.habittracker.data.local.Habit
import uk.ac.tees.mad.s3603252.habittracker.ui.theme.HabitTrackerTheme
import uk.ac.tees.mad.s3603252.habittracker.util.DayMask
import uk.ac.tees.mad.s3603252.habittracker.util.StreakCalculator
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// ---------- Data shown on the screen ----------

data class InsightBar(val label: String, val count: Int, val isToday: Boolean)

data class InsightHabit(
    val habit: Habit,
    val rate30: Float,
    val current: Int,
    val best: Int
)

data class InsightsUi(
    val weekRate: Float = 0f,
    val weekDone: Int = 0,
    val weekScheduled: Int = 0,
    val bestStreak: Int = 0,
    val habitCount: Int = 0,
    val bars: List<InsightBar> = emptyList(),
    val habits: List<InsightHabit> = emptyList()
)

// ---------- ViewModel ----------

class InsightsViewModel(repository: HabitRepository) : ViewModel() {

    val ui: StateFlow<InsightsUi> = combine(
        repository.habits,
        repository.allLogs
    ) { habits, logs ->
        val today = LocalDate.now().toEpochDay()
        val logsByHabit = logs.groupBy { it.habitId }

        fun scheduled(day: Long, mask: Int) =
            DayMask.isActive(mask, LocalDate.ofEpochDay(day).dayOfWeek)

        val weekDays = (today - 6)..today
        val monthDays = (today - 29)..today

        // Bars: habits finished per day for the last 7 days
        val bars = weekDays.map { day ->
            val count = logs
                .filter { it.epochDay == day }
                .map { it.habitId }
                .distinct()
                .count { id -> habits.any { it.id == id } }
            InsightBar(
                label = LocalDate.ofEpochDay(day).dayOfWeek
                    .getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                count = count,
                isToday = day == today
            )
        }

        var weekScheduled = 0
        var weekDone = 0
        val habitStats = habits.map { habit ->
            val doneDays = logsByHabit[habit.id].orEmpty().map { it.epochDay }.toSet()

            weekScheduled += weekDays.count { scheduled(it, habit.daysMask) }
            weekDone += weekDays.count { it in doneDays }

            val scheduled30 = monthDays.count { scheduled(it, habit.daysMask) }
            val done30 = monthDays.count { it in doneDays }
            val streak = StreakCalculator.calculate(doneDays, habit.daysMask, today)

            InsightHabit(
                habit = habit,
                rate30 = if (scheduled30 == 0) 0f else (done30.toFloat() / scheduled30).coerceIn(0f, 1f),
                current = streak.current,
                best = streak.best
            )
        }

        InsightsUi(
            weekRate = if (weekScheduled == 0) 0f else (weekDone.toFloat() / weekScheduled).coerceIn(0f, 1f),
            weekDone = weekDone,
            weekScheduled = weekScheduled,
            bestStreak = habitStats.maxOfOrNull { it.best } ?: 0,
            habitCount = habits.size,
            bars = bars,
            habits = habitStats
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), InsightsUi())

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                        as HabitTrackerApp
                InsightsViewModel(app.container.habitRepository)
            }
        }
    }
}

// ---------- Screen ----------

@Composable
fun StatsScreen(viewModel: InsightsViewModel = viewModel(factory = InsightsViewModel.Factory)) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    StatsContent(ui)
}

@Composable
fun StatsContent(ui: InsightsUi) {
    if (ui.habitCount == 0) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No statistics yet", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Add a habit and tick it off to see your progress here.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { WeekRingCard(ui) }
        item { ChipsRow(ui) }
        item { BarChartCard(ui.bars) }
        item {
            Text(
                "Your habits",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        items(ui.habits, key = { it.habit.id }) { HabitRow(it) }
    }
}

@Composable
private fun WeekRingCard(ui: InsightsUi) {
    val track = MaterialTheme.colorScheme.surface
    val progress = MaterialTheme.colorScheme.primary
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    val topLeft = Offset(stroke / 2, stroke / 2)
                    drawArc(
                        color = track, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                        topLeft = topLeft, size = arcSize, style = Stroke(stroke)
                    )
                    drawArc(
                        color = progress, startAngle = -90f, sweepAngle = 360f * ui.weekRate,
                        useCenter = false, topLeft = topLeft, size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Text(
                    "${(ui.weekRate * 100).toInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text("This week", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${ui.weekDone} of ${ui.weekScheduled}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("habits completed", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ChipsRow(ui: InsightsUi) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatChip("\uD83D\uDD25 ${ui.bestStreak}", "Best streak", Modifier.weight(1f))
        StatChip("${ui.weekDone}", "Done this week", Modifier.weight(1f))
        StatChip("${ui.habitCount}", "Habits", Modifier.weight(1f))
    }
}

@Composable
private fun StatChip(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BarChartCard(bars: List<InsightBar>) {
    val maxCount = (bars.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)
    val chartHeight = 110.dp
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "Last 7 days",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                bars.forEach { bar ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.height(chartHeight),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Spacer(Modifier.height(chartHeight * 0f))
                                Text(
                                    "${bar.count}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Spacer(Modifier.height(2.dp))
                                Box(
                                    Modifier
                                        .width(22.dp)
                                        .height((chartHeight - 20.dp) * (bar.count.toFloat() / maxCount))
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(
                                            if (bar.isToday) MaterialTheme.colorScheme.tertiary
                                            else MaterialTheme.colorScheme.primary
                                        )
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            bar.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitRow(stat: InsightHabit) {
    val habitColor = Color(stat.habit.colorArgb)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(habitColor))
                Spacer(Modifier.width(10.dp))
                Text(
                    stat.habit.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "${(stat.rate30 * 100).toInt()}%",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { stat.rate30 },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = habitColor,
                trackColor = MaterialTheme.colorScheme.surface
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "30-day completion  ·  \uD83D\uDD25 ${stat.current} day streak  ·  best ${stat.best}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatsPreview() {
    HabitTrackerTheme {
        StatsContent(
            InsightsUi(
                weekRate = 0.72f, weekDone = 13, weekScheduled = 18,
                bestStreak = 9, habitCount = 2,
                bars = listOf(
                    InsightBar("Tue", 2, false), InsightBar("Wed", 1, false),
                    InsightBar("Thu", 2, false), InsightBar("Fri", 0, false),
                    InsightBar("Sat", 2, false), InsightBar("Sun", 1, false),
                    InsightBar("Mon", 2, true)
                ),
                habits = listOf(
                    InsightHabit(
                        Habit(id = 1, name = "Drink water", colorArgb = 0xFF2E7D6B.toInt(), daysMask = 127, reminderMinutes = null),
                        0.8f, 4, 9
                    ),
                    InsightHabit(
                        Habit(id = 2, name = "Read 20 pages", colorArgb = 0xFF3F51B5.toInt(), daysMask = 127, reminderMinutes = null),
                        0.45f, 0, 3
                    )
                )
            )
        )
    }
}