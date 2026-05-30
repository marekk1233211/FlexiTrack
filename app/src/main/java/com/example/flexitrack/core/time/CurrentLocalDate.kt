package com.example.flexitrack.core.time

import kotlin.time.Clock
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

/**
 * Emits the device-local calendar date whenever it may have changed (e.g. at midnight).
 */
object CurrentLocalDate {

    private const val POLL_INTERVAL_MS = 60_000L

    fun flow(): Flow<LocalDate> = flow {
        var lastEmitted: LocalDate? = null
        while (currentCoroutineContext().isActive) {
            val today = today()
            if (today != lastEmitted) {
                lastEmitted = today
                emit(today)
            }
            delay(POLL_INTERVAL_MS)
        }
    }.distinctUntilChanged()

    fun today(): LocalDate =
        Clock.System.todayIn(TimeZone.currentSystemDefault())
}
