package com.example.flexitrack.core.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.flexitrack.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalTime
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MotivationNotificationScheduler @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {

    suspend fun schedule(context: Context) {
        val reminderTime = settingsRepository.observeReminderTime().first()
        val initialDelayMs = computeInitialDelayMillis(reminderTime)

        val request = PeriodicWorkRequestBuilder<MotivationNotificationWorker>(
            repeatInterval = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS,
        )
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .addTag(WORK_TAG)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    fun enqueueMilestoneCheck(context: Context) {
        val request = OneTimeWorkRequestBuilder<MotivationNotificationWorker>()
            .addTag(WORK_TAG_MILESTONE)
            .setInputData(workDataOf(MotivationNotificationWorker.KEY_MILESTONE_ONLY to true))
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    private fun computeInitialDelayMillis(reminderTime: LocalTime): Long {
        val now = ZonedDateTime.now()
        var target = now
            .withHour(reminderTime.hour)
            .withMinute(reminderTime.minute)
            .withSecond(0)
            .withNano(0)

        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }

        return Duration.between(now, target).toMillis().coerceAtLeast(0L)
    }

    companion object {
        const val UNIQUE_WORK_NAME = "flexitrack_motivation_daily"
        const val WORK_TAG = "motivation_daily"
        const val WORK_TAG_MILESTONE = "motivation_milestone"
    }
}
