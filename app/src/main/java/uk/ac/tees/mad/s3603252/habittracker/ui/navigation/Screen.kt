package uk.ac.tees.mad.s3603252.habittracker.ui.navigation

// Every screen in the app has a route (its address).
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
}