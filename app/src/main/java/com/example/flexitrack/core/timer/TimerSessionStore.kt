package com.example.flexitrack.core.timer

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.flexitrack.ui.components.TimerUiState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.timerSessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flexitrack_timer_session",
)

@Singleton
class TimerSessionStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.timerSessionDataStore

    val sessionFlow: Flow<PersistedTimerSession?> =
        dataStore.data.map { prefs -> prefs.toSession() }

    suspend fun get(): PersistedTimerSession? = sessionFlow.first()

    suspend fun save(session: PersistedTimerSession) {
        dataStore.edit { prefs ->
            prefs[Keys.ACTIVE] = true
            prefs[Keys.GOAL_ID] = session.goalId
            prefs[Keys.GOAL_NAME] = session.goalName
            prefs[Keys.TIMER_STATE] = session.timerState.name
            prefs[Keys.ACCUMULATED_SECONDS] = session.accumulatedSeconds
            prefs[Keys.SEGMENT_START_MILLIS] = session.segmentStartMillis ?: NO_SEGMENT
        }
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private fun Preferences.toSession(): PersistedTimerSession? {
        if (this[Keys.ACTIVE] != true) return null
        val goalId = this[Keys.GOAL_ID] ?: return null
        val goalName = this[Keys.GOAL_NAME] ?: return null
        val timerState = this[Keys.TIMER_STATE]?.toTimerUiState() ?: return null
        val accumulated = this[Keys.ACCUMULATED_SECONDS] ?: 0L
        val segmentRaw = this[Keys.SEGMENT_START_MILLIS] ?: NO_SEGMENT
        return PersistedTimerSession(
            goalId = goalId,
            goalName = goalName,
            timerState = timerState,
            accumulatedSeconds = accumulated,
            segmentStartMillis = segmentRaw.takeIf { it != NO_SEGMENT },
        )
    }

    private fun String.toTimerUiState(): TimerUiState? = when (this) {
        TimerUiState.RUNNING.name -> TimerUiState.RUNNING
        TimerUiState.PAUSED.name -> TimerUiState.PAUSED
        TimerUiState.IDLE.name -> TimerUiState.IDLE
        else -> null
    }

    private object Keys {
        val ACTIVE = booleanPreferencesKey("active")
        val GOAL_ID = longPreferencesKey("goal_id")
        val GOAL_NAME = stringPreferencesKey("goal_name")
        val TIMER_STATE = stringPreferencesKey("timer_state")
        val ACCUMULATED_SECONDS = longPreferencesKey("accumulated_seconds")
        val SEGMENT_START_MILLIS = longPreferencesKey("segment_start_millis")
    }

    companion object {
        private const val NO_SEGMENT = -1L
    }
}
