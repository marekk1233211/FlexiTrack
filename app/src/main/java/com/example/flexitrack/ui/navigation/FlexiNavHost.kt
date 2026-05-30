package com.example.flexitrack.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.navArgument
import com.example.flexitrack.ui.goals.AddEditGoalRoute
import com.example.flexitrack.ui.goals.AddEditGoalViewModel
import com.example.flexitrack.ui.customize.CustomizeRoute
import com.example.flexitrack.ui.settings.SettingsRoute
import com.example.flexitrack.ui.stats.StatsRoute
import com.example.flexitrack.ui.home.HomeRoute

@Composable
fun FlexiNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                FlexiBottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = FlexiDestination.ROUTE_HOME,
            modifier         = Modifier.padding(innerPadding),
        ) {
            composable(route = FlexiDestination.ROUTE_HOME) {
                HomeRoute(
                    onAddGoal = {
                        navController.navigate(FlexiDestination.ROUTE_ADD_EDIT_GOAL_NEW)
                    },
                    onCustomizeHome = {
                        navController.navigate(FlexiDestination.ROUTE_CUSTOMIZE)
                    },
                )
            }

            composable(
                route = FlexiDestination.GoalDetails.pattern,
                arguments = listOf(
                    navArgument(FlexiDestination.GoalDetails.argGoalId) {
                        type = NavType.LongType
                    },
                ),
            ) { backStackEntry ->
                val goalId = backStackEntry.arguments
                    ?.getLong(FlexiDestination.GoalDetails.argGoalId)
                    ?: return@composable
                PlaceholderScreen(title = "Goal Details", subtitle = "ID: $goalId")
            }

            composable(route = FlexiDestination.AddEditGoal.patternNew) {
                AddEditGoalRoute(
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = FlexiDestination.AddEditGoal.patternEdit,
                arguments = listOf(
                    navArgument(FlexiDestination.AddEditGoal.argGoalId) {
                        type = NavType.LongType
                    },
                ),
            ) { backStackEntry ->
                AddEditGoalRoute(
                    onBack = { navController.popBackStack() },
                    viewModel = hiltViewModel<AddEditGoalViewModel>(backStackEntry),
                )
            }

            composable(route = FlexiDestination.ROUTE_STATS) {
                StatsRoute()
            }

            composable(route = FlexiDestination.ROUTE_SETTINGS) {
                SettingsRoute(
                    onAddGoal = {
                        navController.navigate(FlexiDestination.ROUTE_ADD_EDIT_GOAL_NEW)
                    },
                    onEditGoal = { goalId ->
                        navController.navigate(FlexiDestination.AddEditGoal(goalId).route)
                    },
                    onCustomizeHome = {
                        navController.navigate(FlexiDestination.ROUTE_CUSTOMIZE)
                    },
                )
            }

            composable(route = FlexiDestination.ROUTE_CUSTOMIZE) {
                CustomizeRoute(
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun FlexiBottomNavigationBar(
    currentRoute: String?,
    onNavigate: (FlexiDestination) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == FlexiDestination.ROUTE_HOME,
            onClick  = { onNavigate(FlexiDestination.Home) },
            icon     = { Text("⌂") },
            label    = { Text("Home") },
        )
        NavigationBarItem(
            selected = currentRoute == FlexiDestination.ROUTE_STATS,
            onClick  = { onNavigate(FlexiDestination.Stats) },
            icon     = { Text("▦") },
            label    = { Text("Stats") },
        )
        NavigationBarItem(
            selected = currentRoute == FlexiDestination.ROUTE_SETTINGS,
            onClick  = { onNavigate(FlexiDestination.Settings) },
            icon     = { Text("⚙") },
            label    = { Text("Settings") },
        )
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    subtitle: String? = null,
) {
    Box(
        modifier         = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text       = title,
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            if (subtitle != null) {
                Text(
                    text  = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private val bottomBarRoutes = setOf(
    FlexiDestination.ROUTE_HOME,
    FlexiDestination.ROUTE_STATS,
    FlexiDestination.ROUTE_SETTINGS,
)
