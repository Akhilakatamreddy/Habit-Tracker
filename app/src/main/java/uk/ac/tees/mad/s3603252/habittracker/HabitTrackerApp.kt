package uk.ac.tees.mad.s3603252.habittracker

import android.app.Application
import uk.ac.tees.mad.s3603252.habittracker.reminder.ReminderNotifier

class HabitTrackerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ReminderNotifier.createChannel(this)
    }
}