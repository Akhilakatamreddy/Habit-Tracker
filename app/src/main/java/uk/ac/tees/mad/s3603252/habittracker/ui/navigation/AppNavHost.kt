package uk.ac.tees.mad.s3603252.habittracker.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import uk.ac.tees.mad.s3603252.habittracker.ui.add.AddHabitScreen
import uk.ac.tees.mad.s3603252.habittracker.ui.auth.AuthScreen
import uk.ac.tees.mad.s3603252.habittracker.ui.home.HomeScreen
import uk.ac.tees.mad.s3603252.habittracker.ui.settings.SettingsScreen
import uk.ac.tees.mad.s3603252.habittracker.ui.splash.SplashScreen
import uk.ac.tees.mad.s3603252.habittracker.ui.stats.StatsScreen

private data class BottomItem(val screen: Screen, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Screen.Home, "Home", Icons.Filled.Home),
    BottomItem(Screen.AddHabit, "Add", Icons.Filled.Add),
    BottomItem(Screen.Stats, "Stats", Icons.Filled.BarChart),
    BottomItem(Screen.Settings, "Settings", Icons.Filled.Settings)
)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // No navigation on the splash and login screens.
    val showNav = currentRoute != null &&
            currentRoute != Screen.Splash.route &&
            currentRoute != Screen.Login.route

    // Wide screens (tablets, phones in landscape) get a side rail instead of a bottom bar.
    val isWide = LocalConfiguration.current.screenWidthDp >= 600

    val goTo: (Screen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        if (isWide && showNav) {
            NavigationRail {
                bottomItems.forEach { item ->
                    NavigationRailItem(
                        selected = currentRoute == item.screen.route,
                        onClick = { goTo(item.screen) },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            bottomBar = {
                if (!isWide && showNav) {
                    NavigationBar {
                        bottomItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentRoute == item.screen.route,
                                onClick = { goTo(item.screen) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            // Keep content in a readable centred column on wide screens.
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Splash.route,
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize()
                ) {
                    composable(Screen.Splash.route) {
                        SplashScreen(onFinished = {
                            val next = if (FirebaseAuth.getInstance().currentUser != null)
                                Screen.Home.route else Screen.Login.route
                            navController.navigate(next) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        })
                    }
                    composable(Screen.Login.route) {
                        AuthScreen(onAuthenticated = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        })
                    }
                    composable(Screen.Home.route) {
                        HomeScreen(onEdit = { id ->
                            navController.navigate(Screen.EditHabit.createRoute(id))
                        })
                    }
                    composable(Screen.AddHabit.route) {
                        AddHabitScreen(onSaved = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        })
                    }
                    composable(
                        route = Screen.EditHabit.route,
                        arguments = listOf(navArgument("habitId") { type = NavType.LongType })
                    ) {
                        AddHabitScreen(onSaved = { navController.popBackStack() })
                    }
                    composable(Screen.Stats.route) { StatsScreen() }
                    composable(Screen.Settings.route) {
                        SettingsScreen(onLoggedOut = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        })
                    }
                }
            }
        }
    }
}