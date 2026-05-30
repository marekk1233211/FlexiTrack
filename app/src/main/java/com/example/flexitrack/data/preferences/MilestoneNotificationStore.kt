package com.example.flexitrack.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private val Context.milestoneNotificationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flexitrack_milestone_notifications",
)

@Singleton
class MilestoneNotificationStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore = context.milestoneNotificationDataStore

    suspend fun getLastNotifiedGlobalMilestone(): Int =
        dataStore.data.first()[Keys.LAST_GLOBAL_MILESTONE] ?: 0

    suspend fun setLastNotifiedGlobalMilestone(milestone: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_GLOBAL_MILESTONE] = milestone
        }
    }

    suspend fun getLastNotifiedGoalMilestone(goalId: Long): Int {
        val raw = dataStore.data.first()[Keys.GOAL_MILESTONES].orEmpty()
        return raw.parseGoalMilestone(goalId)
    }

    suspend fun setLastNotifiedGoalMilestone(goalId: Long, milestone: Int) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.GOAL_MILESTONES].orEmpty().parseAll()
            val updated = current + (goalId to milestone)
            prefs[Keys.GOAL_MILESTONES] = updated.toStorageString()
        }
    }

    private object Keys {
        val LAST_GLOBAL_MILESTONE = intPreferencesKey("last_global_milestone")
        val GOAL_MILESTONES = stringPreferencesKey("goal_milestones")
    }

    private companion object {
        const val ENTRY_SEPARATOR = ";"
        const val PAIR_SEPARATOR = ":"

        fun String.parseGoalMilestone(goalId: Long): Int =
            parseAll().firstOrNull { it.first == goalId }?.second ?: 0

        fun String.parseAll(): List<Pair<Long, Int>> =
            split(ENTRY_SEPARATOR)
                .mapNotNull { entry ->
                    val parts = entry.split(PAIR_SEPARATOR)
                    if (parts.size != 2) return@mapNotNull null
                    val id = parts[0].toLongOrNull() ?: return@mapNotNull null
                    val milestone = parts[1].toIntOrNull() ?: return@mapNotNull null
                    id to milestone
                }

        fun List<Pair<Long, Int>>.toStorageString(): String =
            joinToString(ENTRY_SEPARATOR) { (goalId, milestone) ->
                "$goalId$PAIR_SEPARATOR$milestone"
            }
    }
}
