package com.example.flexitrack.domain.model

enum class HeatmapMonthsOption(val months: Int) {
    ONE(1),
    THREE(3),
    SIX(6),
    TWELVE(12),
    ;

    companion object {
        val choices: List<HeatmapMonthsOption> = entries

        fun fromMonths(months: Int): HeatmapMonthsOption =
            entries.find { it.months == months } ?: THREE
    }
}
