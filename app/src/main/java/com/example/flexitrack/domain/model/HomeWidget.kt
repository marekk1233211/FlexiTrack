package com.example.flexitrack.domain.model

/**
 * Identifies a composable block on the home screen.
 */
sealed class HomeWidget {
    data object TodayList : HomeWidget()
    data object Heatmap : HomeWidget()
    data object WeeklyChart : HomeWidget()
    data object TopStreaks : HomeWidget()
    data object QuickStats : HomeWidget()

    companion object {
        val defaultCatalogOrder: List<HomeWidget>
            get() = HomeWidgetCatalog.defaultOrder

        fun fromStorageKey(key: String): HomeWidget? = HomeWidgetCatalog.fromStorageKey(key)

        fun parseOrderFromStorage(raw: String?): List<HomeWidget> =
            HomeWidgetCatalog.parseOrderFromStorage(raw)

        fun deduplicatePreservingOrder(order: List<HomeWidget>): List<HomeWidget> =
            HomeWidgetCatalog.deduplicatePreservingOrder(order)

        fun List<HomeWidget>.toStorageString(): String =
            HomeWidgetCatalog.toStorageString(this)
    }
}

object HomeWidgetCatalog {
    const val STORAGE_SEPARATOR = ","

    val defaultOrder: List<HomeWidget> = listOf(
        HomeWidget.TodayList,
        HomeWidget.Heatmap,
        HomeWidget.WeeklyChart,
        HomeWidget.TopStreaks,
        HomeWidget.QuickStats,
    )

    fun storageKey(widget: HomeWidget): String = when (widget) {
        HomeWidget.TodayList    -> "TodayList"
        HomeWidget.Heatmap      -> "Heatmap"
        HomeWidget.WeeklyChart  -> "WeeklyChart"
        HomeWidget.TopStreaks   -> "TopStreaks"
        HomeWidget.QuickStats   -> "QuickStats"
    }

    fun displayTitle(widget: HomeWidget): String = when (widget) {
        HomeWidget.TodayList    -> "Lista na dziś"
        HomeWidget.Heatmap      -> "Heatmapa"
        HomeWidget.WeeklyChart  -> "Wykres tygodniowy"
        HomeWidget.TopStreaks   -> "Top streaki"
        HomeWidget.QuickStats   -> "Szybkie statystyki"
    }

    fun fromStorageKey(key: String): HomeWidget? = when (key) {
        "TodayList"    -> HomeWidget.TodayList
        "Heatmap"      -> HomeWidget.Heatmap
        "WeeklyChart"  -> HomeWidget.WeeklyChart
        "TopStreaks"   -> HomeWidget.TopStreaks
        "QuickStats"   -> HomeWidget.QuickStats
        else           -> null
    }

    fun parseOrderFromStorage(raw: String?): List<HomeWidget> {
        if (raw.isNullOrBlank()) return defaultOrder
        val parsed = raw
            .split(STORAGE_SEPARATOR)
            .mapNotNull { segment ->
                segment.trim().takeIf { it.isNotEmpty() }?.let(::fromStorageKey)
            }
        return deduplicatePreservingOrder(parsed).ifEmpty { defaultOrder }
    }

    fun toStorageString(order: List<HomeWidget>): String =
        deduplicatePreservingOrder(order)
            .joinToString(STORAGE_SEPARATOR) { widget -> storageKey(widget) }

    fun deduplicatePreservingOrder(order: List<HomeWidget>): List<HomeWidget> {
        val seen = linkedSetOf<HomeWidget>()
        order.forEach { widget -> seen.add(widget) }
        return seen.toList()
    }
}
