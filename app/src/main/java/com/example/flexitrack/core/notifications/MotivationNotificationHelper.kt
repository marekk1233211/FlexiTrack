package com.example.flexitrack.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.flexitrack.MainActivity
import com.example.flexitrack.R

object MotivationNotificationHelper {

    const val CHANNEL_ID = "flexitrack_motivation"

    private const val NOTIFICATION_ID_DAILY_REMINDER = 2001
    private const val NOTIFICATION_ID_GLOBAL_MILESTONE = 2002
    private const val NOTIFICATION_ID_GOAL_MILESTONE_BASE = 3000

    fun ensureChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.motivation_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.motivation_channel_description)
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    fun showIncompleteGoalsReminder(
        context: Context,
        incompleteCount: Int,
    ) {
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(context.getString(R.string.motivation_daily_title))
            .setContentText(
                context.getString(R.string.motivation_daily_message, incompleteCount),
            )
            .setContentIntent(openAppPendingIntent(context))
            .setAutoCancel(true)
            .build()

        context.getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID_DAILY_REMINDER, notification)
    }

    fun showGlobalStreakMilestone(
        context: Context,
        streakDays: Int,
    ) {
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(context.getString(R.string.motivation_global_milestone_title))
            .setContentText(
                context.getString(R.string.motivation_global_milestone_message, streakDays),
            )
            .setContentIntent(openAppPendingIntent(context))
            .setAutoCancel(true)
            .build()

        context.getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID_GLOBAL_MILESTONE, notification)
    }

    fun showGoalStreakMilestone(
        context: Context,
        goalId: Long,
        goalName: String,
        streakDays: Int,
    ) {
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(context.getString(R.string.motivation_goal_milestone_title, goalName))
            .setContentText(
                context.getString(R.string.motivation_goal_milestone_message, streakDays),
            )
            .setContentIntent(openAppPendingIntent(context))
            .setAutoCancel(true)
            .build()

        val notificationId = NOTIFICATION_ID_GOAL_MILESTONE_BASE + (goalId % 1000).toInt()
        context.getSystemService(NotificationManager::class.java)
            .notify(notificationId, notification)
    }

    private fun openAppPendingIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
