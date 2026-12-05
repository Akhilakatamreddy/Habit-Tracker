package uk.ac.tees.mad.s3603252.habittracker.ui.add

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun AddHabitScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Add Habit") }
}