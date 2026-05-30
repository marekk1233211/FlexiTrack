package com.example.flexitrack.ui.components

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.number

object CompletionPeriodLabels {

    fun weekRange(start: LocalDate, end: LocalDate): String =
        if (start.month == end.month) {
            "${start.day}–${end.day} ${monthShort(start.month)}"
        } else {
            "${start.day}.${start.month.number.toString().padStart(2, '0')}–" +
                "${end.day}.${end.month.number.toString().padStart(2, '0')}"
        }

    fun monthYear(month: Month, year: Int): String =
        "${monthShort(month)} $year"

    private fun monthShort(month: Month): String = when (month) {
        Month.JANUARY   -> "sty"
        Month.FEBRUARY  -> "lut"
        Month.MARCH     -> "mar"
        Month.APRIL     -> "kwi"
        Month.MAY       -> "maj"
        Month.JUNE      -> "cze"
        Month.JULY      -> "lip"
        Month.AUGUST    -> "sie"
        Month.SEPTEMBER -> "wrz"
        Month.OCTOBER   -> "paź"
        Month.NOVEMBER  -> "lis"
        Month.DECEMBER  -> "gru"
    }
}
