package uk.ac.tees.mad.s3603252.habittracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val colorArgb: Int = 0xFF6750A4.toInt(),
    // Bit mask of the days this habit is active: bit 0 = Monday ... bit 6 = Sunday.
    // 127 (0b1111111) means every day.
    val daysMask: Int = 127,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    // Reminder time as minutes after midnight (8:30am = 510). null = no reminder.
    val reminderMinutes: Int? = null
)