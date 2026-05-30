package com.example.flexitrack.data.local.dao

import kotlinx.datetime.LocalDate

/**
 * Result row for heatmap / daily-progress SQL aggregation.
 */
data class HeatmapDayAggregate(
    val date: LocalDate,
    val avgCompleted: Double,
)
