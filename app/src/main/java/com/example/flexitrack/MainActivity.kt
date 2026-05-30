package com.example.flexitrack

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.flexitrack.core.timer.TimerService
import com.example.flexitrack.core.timer.TimerSessionStore
import com.example.flexitrack.ui.FlexiTrackRoot
import com.example.flexitrack.ui.components.TimerUiState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var timerSessionStore: TimerSessionStore

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        restoreTimerServiceIfNeeded()
        enableEdgeToEdge()
        setContent {
            FlexiTrackRoot()
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun restoreTimerServiceIfNeeded() {
        lifecycleScope.launch {
            val session = timerSessionStore.get() ?: return@launch
            if (session.timerState == TimerUiState.RUNNING ||
                session.timerState == TimerUiState.PAUSED
            ) {
                TimerService.start(this@MainActivity)
            }
        }
    }
}
