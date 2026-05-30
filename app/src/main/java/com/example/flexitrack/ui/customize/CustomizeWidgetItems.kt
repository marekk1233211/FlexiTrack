package com.example.flexitrack.ui.customize

import com.example.flexitrack.domain.model.HomeWidget

object CustomizeWidgetItems {

    fun fromSavedOrder(savedOrder: List<HomeWidget>): List<WidgetCustomizeItem> {
        val enabledSet = savedOrder.toSet()
        val enabledItems = savedOrder.map { widget ->
            WidgetCustomizeItem(widget = widget, enabled = true)
        }
        val disabledItems = HomeWidget.defaultCatalogOrder
            .filter { widget -> widget !in enabledSet }
            .map { widget -> WidgetCustomizeItem(widget = widget, enabled = false) }
        return enabledItems + disabledItems
    }

    fun enabledWidgets(items: List<WidgetCustomizeItem>): List<HomeWidget> =
        items.filter(WidgetCustomizeItem::enabled).map(WidgetCustomizeItem::widget)

    fun moveItem(
        items: List<WidgetCustomizeItem>,
        fromIndex: Int,
        toIndex: Int,
    ): List<WidgetCustomizeItem> {
        if (fromIndex == toIndex || fromIndex !in items.indices || toIndex !in items.indices) {
            return items
        }
        val mutable = items.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        return mutable
    }
}
