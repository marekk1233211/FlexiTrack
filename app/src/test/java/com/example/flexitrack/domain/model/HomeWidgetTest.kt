package com.example.flexitrack.domain.model

import com.example.flexitrack.domain.model.HomeWidget.Companion.toStorageString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeWidgetTest {

    @Test
    fun `catalog contains all five widget types`() {
        assertEquals(5, HomeWidget.defaultCatalogOrder.size)
        assertEquals(
            setOf(
                HomeWidget.TodayList,
                HomeWidget.Heatmap,
                HomeWidget.WeeklyChart,
                HomeWidget.TopStreaks,
                HomeWidget.QuickStats,
            ),
            HomeWidget.defaultCatalogOrder.toSet(),
        )
    }

    @Test
    fun `storage round-trip preserves order`() {
        val order = listOf(
            HomeWidget.QuickStats,
            HomeWidget.Heatmap,
            HomeWidget.TodayList,
        )
        val raw = order.toStorageString()
        assertEquals("QuickStats,Heatmap,TodayList", raw)
        assertEquals(order, HomeWidget.parseOrderFromStorage(raw))
    }

    @Test
    fun `parseOrderFromStorage drops unknown keys`() {
        val parsed = HomeWidget.parseOrderFromStorage("TodayList,Unknown,Heatmap")
        assertEquals(listOf(HomeWidget.TodayList, HomeWidget.Heatmap), parsed)
    }

    @Test
    fun `parseOrderFromStorage deduplicates entries`() {
        val parsed = HomeWidget.parseOrderFromStorage("TodayList,TodayList,Heatmap")
        assertEquals(listOf(HomeWidget.TodayList, HomeWidget.Heatmap), parsed)
    }

    @Test
    fun `parseOrderFromStorage returns catalog when blank`() {
        assertEquals(HomeWidget.defaultCatalogOrder, HomeWidget.parseOrderFromStorage(null))
        assertEquals(HomeWidget.defaultCatalogOrder, HomeWidget.parseOrderFromStorage(""))
    }

    @Test
    fun `fromStorageKey resolves each variant`() {
        assertEquals(HomeWidget.TodayList, HomeWidget.fromStorageKey("TodayList"))
        assertEquals(HomeWidget.Heatmap, HomeWidget.fromStorageKey("Heatmap"))
        assertEquals(HomeWidget.WeeklyChart, HomeWidget.fromStorageKey("WeeklyChart"))
        assertEquals(HomeWidget.TopStreaks, HomeWidget.fromStorageKey("TopStreaks"))
        assertEquals(HomeWidget.QuickStats, HomeWidget.fromStorageKey("QuickStats"))
        assertNull(HomeWidget.fromStorageKey("Invalid"))
    }

    @Test
    fun `each widget exposes non-empty display title`() {
        HomeWidget.defaultCatalogOrder.forEach { widget ->
            assertTrue(HomeWidgetCatalog.displayTitle(widget).isNotBlank())
        }
    }
}
