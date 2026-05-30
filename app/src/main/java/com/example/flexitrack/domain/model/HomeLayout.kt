package com.example.flexitrack.domain.model

/**
 * Preset arrangement of the home screen.
 *
 * [CUSTOM] keeps the user-defined [HomeWidget] order from DataStore;
 * other variants apply [defaultWidgetOrder] when selected.
 */
enum class HomeLayout {
    /** Today's goal list as the primary focus. */
    TODAY_LIST,

    /** Heatmap and weekly activity chart up front. */
    HEATMAP_FOCUSED,

    /** Summary stats and charts as the primary focus. */
    STATS_FOCUSED,

    /** Fully user-customised widget order. */
    CUSTOM;

    fun defaultWidgetOrder(): List<HomeWidget> = when (this) {
        TODAY_LIST -> listOf(HomeWidget.TodayList)
        HEATMAP_FOCUSED -> listOf(
            HomeWidget.Heatmap,
            HomeWidget.WeeklyChart,
            HomeWidget.QuickStats,
        )
        STATS_FOCUSED -> listOf(
            HomeWidget.TopStreaks,
            HomeWidget.TodayList,
        )
        CUSTOM -> HomeWidget.defaultCatalogOrder
    }

    fun displayTitle(): String = when (this) {
        TODAY_LIST -> "Minimalist"
        HEATMAP_FOCUSED -> "Analyst"
        STATS_FOCUSED -> "Streak hunter"
        CUSTOM -> "Własny"
    }

    fun displaySubtitle(): String = when (this) {
        TODAY_LIST -> "Tylko lista zadań na dziś"
        HEATMAP_FOCUSED -> "Heatmapa i statystyki"
        STATS_FOCUSED -> "Top streaki i lista zadań"
        CUSTOM -> "Własna kolejność widgetów"
    }

    companion object {
        val presets: List<HomeLayout> = listOf(TODAY_LIST, HEATMAP_FOCUSED, STATS_FOCUSED)

        fun fromStorageKey(key: String): HomeLayout =
            when (key) {
                "HEATMAP" -> HEATMAP_FOCUSED
                "MIXED"   -> CUSTOM
                "STATS"   -> STATS_FOCUSED
                else      -> entries.find { it.name == key } ?: TODAY_LIST
            }
    }
}
