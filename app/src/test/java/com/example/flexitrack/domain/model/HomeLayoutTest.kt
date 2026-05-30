package com.example.flexitrack.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeLayoutTest {

    @Test
    fun `all layout presets expose non-empty widget order`() {
        HomeLayout.entries.forEach { layout ->
            assertTrue(
                "${layout.name} should define widgets",
                layout.defaultWidgetOrder().isNotEmpty(),
            )
        }
    }

    @Test
    fun `Minimalist preset contains only TodayList`() {
        assertEquals(
            listOf(HomeWidget.TodayList),
            HomeLayout.TODAY_LIST.defaultWidgetOrder(),
        )
    }

    @Test
    fun `Analyst preset contains heatmap and stats widgets`() {
        assertEquals(
            listOf(
                HomeWidget.Heatmap,
                HomeWidget.WeeklyChart,
                HomeWidget.QuickStats,
            ),
            HomeLayout.HEATMAP_FOCUSED.defaultWidgetOrder(),
        )
    }

    @Test
    fun `Streak hunter preset contains TopStreaks and TodayList`() {
        assertEquals(
            listOf(HomeWidget.TopStreaks, HomeWidget.TodayList),
            HomeLayout.STATS_FOCUSED.defaultWidgetOrder(),
        )
    }

    @Test
    fun `HEATMAP_FOCUSED prioritises Heatmap widget`() {
        assertEquals(HomeWidget.Heatmap, HomeLayout.HEATMAP_FOCUSED.defaultWidgetOrder().first())
    }

    @Test
    fun `STATS_FOCUSED prioritises TopStreaks widget`() {
        assertEquals(HomeWidget.TopStreaks, HomeLayout.STATS_FOCUSED.defaultWidgetOrder().first())
    }

    @Test
    fun `CUSTOM uses full widget catalog`() {
        assertEquals(HomeWidget.defaultCatalogOrder, HomeLayout.CUSTOM.defaultWidgetOrder())
    }

    @Test
    fun `preset display titles match product names`() {
        assertEquals("Minimalist", HomeLayout.TODAY_LIST.displayTitle())
        assertEquals("Analyst", HomeLayout.HEATMAP_FOCUSED.displayTitle())
        assertEquals("Streak hunter", HomeLayout.STATS_FOCUSED.displayTitle())
    }

    @Test
    fun `fromStorageKey migrates legacy values`() {
        assertEquals(HomeLayout.HEATMAP_FOCUSED, HomeLayout.fromStorageKey("HEATMAP"))
        assertEquals(HomeLayout.CUSTOM, HomeLayout.fromStorageKey("MIXED"))
        assertEquals(HomeLayout.STATS_FOCUSED, HomeLayout.fromStorageKey("STATS"))
        assertEquals(HomeLayout.TODAY_LIST, HomeLayout.fromStorageKey("UNKNOWN"))
    }
}
