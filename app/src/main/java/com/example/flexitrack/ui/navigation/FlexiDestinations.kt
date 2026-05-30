package com.example.flexitrack.ui.navigation

/**
 * Type-safe navigation destinations for FlexiTrack.
 */
sealed class FlexiDestination(val route: String) {

    data object Home : FlexiDestination(ROUTE_HOME)

    data class GoalDetails(val goalId: Long) : FlexiDestination("goal_details/$goalId") {
        companion object {
            const val pattern = "goal_details/{goalId}"
            const val argGoalId = "goalId"
        }
    }

    data class AddEditGoal(val goalId: Long?) : FlexiDestination(
        route = goalId?.let { "add_edit_goal/$it" } ?: ROUTE_ADD_EDIT_GOAL_NEW,
    ) {
        companion object {
            const val patternNew = ROUTE_ADD_EDIT_GOAL_NEW
            const val patternEdit = "add_edit_goal/{goalId}"
            const val argGoalId = "goalId"
        }
    }

    data object Stats : FlexiDestination(ROUTE_STATS)

    data object Settings : FlexiDestination(ROUTE_SETTINGS)

    data object Customize : FlexiDestination(ROUTE_CUSTOMIZE)

    companion object {
        const val ROUTE_HOME = "home"
        const val ROUTE_STATS = "stats"
        const val ROUTE_SETTINGS = "settings"
        const val ROUTE_CUSTOMIZE = "customize"
        const val ROUTE_ADD_EDIT_GOAL_NEW = "add_edit_goal"

        val bottomNavDestinations: List<FlexiDestination> = listOf(
            Home,
            Stats,
            Settings,
        )
    }
}
