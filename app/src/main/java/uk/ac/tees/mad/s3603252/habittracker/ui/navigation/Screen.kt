package uk.ac.tees.mad.s3603252.habittracker.ui.navigation

// Every screen in the app has a route (its address).
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object AddHabit : Screen("add_habit")
    data object Stats : Screen("stats")
    data object Settings : Screen("uk/ac/tees/mad/s3603252/habittracker/ui/settings")

    // The edit screen needs to know which habit to open.
    data object EditHabit : Screen("edit_habit/{habitId}") {
        fun createRoute(habitId: Long) = "edit_habit/$habitId"
    }
}