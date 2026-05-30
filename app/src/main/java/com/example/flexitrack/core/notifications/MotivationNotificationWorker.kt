package com.example.flexitrack.core.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.flexitrack.data.preferences.MilestoneNotificationStore
import com.example.flexitrack.domain.repository.GoalRepository
import com.example.flexitrack.domain.repository.SettingsRepository
import com.example.flexitrack.domain.repository.StatsRepository
import com.example.flexitrack.domain.usecase.GetTodayGoalsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class MotivationNotificationWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val settingsRepository: SettingsRepository,
    private val getTodayGoalsUseCase: GetTodayGoalsUseCase,
    private val statsRepository: StatsRepository,
    private val goalRepository: GoalRepository,
    private val milestoneNotificationStore: MilestoneNotificationStore,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val milestoneOnly = inputData.getBoolean(KEY_MILESTONE_ONLY, false)

        if (!milestoneOnly) {
            runDailyIncompleteReminder()
        }
        runStreakMilestoneNotifications()

        return Result.success()
    }

    private suspend fun runDailyIncompleteReminder() {
        val reminderEnabled = settingsRepository.observeReminderEnabled().first()
        if (!reminderEnabled) return

        val todayGoals = getTodayGoalsUseCase().first()
        if (todayGoals.isEmpty()) return

        val incompleteCount = todayGoals.count { item ->
            item.entry?.completed != true
        }
        if (incompleteCount == 0) return

        MotivationNotificationHelper.showIncompleteGoalsReminder(
            context = appContext,
            incompleteCount = incompleteCount,
        )
    }

    private suspend fun runStreakMilestoneNotifications() {
        val globalStreak = statsRepository.observeGlobalStreak().first()
        notifyGlobalMilestoneIfNeeded(globalStreak.currentStreak)

        val goals = goalRepository.observeActiveGoals().first()
        goals.forEach { goal ->
            val streak = statsRepository.observeStreak(goal.id).first()
            notifyGoalMilestoneIfNeeded(
                goalId = goal.id,
                goalName = goal.name,
                currentStreak = streak.currentStreak,
            )
        }
    }

    private suspend fun notifyGlobalMilestoneIfNeeded(currentStreak: Int) {
        val lastNotified = milestoneNotificationStore.getLastNotifiedGlobalMilestone()

        if (currentStreak < lastNotified) {
            milestoneNotificationStore.setLastNotifiedGlobalMilestone(0)
            return
        }

        val milestone = STREAK_MILESTONES
            .filter { days -> days <= currentStreak && days > lastNotified }
            .maxOrNull()
            ?: return

        MotivationNotificationHelper.showGlobalStreakMilestone(
            context = appContext,
            streakDays = milestone,
        )
        milestoneNotificationStore.setLastNotifiedGlobalMilestone(milestone)
    }

    private suspend fun notifyGoalMilestoneIfNeeded(
        goalId: Long,
        goalName: String,
        currentStreak: Int,
    ) {
        val lastNotified = milestoneNotificationStore.getLastNotifiedGoalMilestone(goalId)

        if (currentStreak < lastNotified) {
            milestoneNotificationStore.setLastNotifiedGoalMilestone(goalId, 0)
            return
        }

        val milestone = STREAK_MILESTONES
            .filter { days -> days <= currentStreak && days > lastNotified }
            .maxOrNull()
            ?: return

        MotivationNotificationHelper.showGoalStreakMilestone(
            context = appContext,
            goalId = goalId,
            goalName = goalName,
            streakDays = milestone,
        )
        milestoneNotificationStore.setLastNotifiedGoalMilestone(goalId, milestone)
    }

    companion object {
        const val KEY_MILESTONE_ONLY = "milestone_only"

        val STREAK_MILESTONES = listOf(3, 7, 14, 30, 100)
    }
}
