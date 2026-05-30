package com.example.flexitrack.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.flexitrack.domain.model.HomeWidgetCatalog
import com.example.flexitrack.ui.components.ConfettiOverlay
import com.example.flexitrack.ui.components.EmptyState
import com.example.flexitrack.ui.components.LoadingState
import com.example.flexitrack.ui.today.TodayUiState
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.todayIn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeState: HomeUiState,
    todayState: TodayUiState,
    heatmapWeeks: Int,
    onAddGoal: () -> Unit,
    onCustomizeHome: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onCelebrationFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { Clock.System.todayIn(TimeZone.currentSystemDefault()) }
    val dateLabel = todayState.dateLabel.ifEmpty {
        "${today.day}.${today.month.number.toString().padStart(2, '0')}.${today.year}"
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        androidx.compose.foundation.layout.Column {
                            Text(text = "FlexiTrack")
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    actions = {
                        TextButton(onClick = onCustomizeHome) {
                            Text("Układ")
                        }
                    },
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            when {
                homeState.isLoadingLayout -> LoadingState(
                    modifier = Modifier.padding(innerPadding),
                    message = "Wczytywanie układu…",
                )
                homeState.widgets.isEmpty() -> EmptyState(
                    title = "Brak widgetów",
                    message = "Włącz widgety w personalizacji ekranu głównego.",
                    actionLabel = "Dostosuj",
                    onAction = onCustomizeHome,
                    modifier = Modifier.padding(innerPadding),
                )
                else -> LazyColumn(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        items = homeState.widgets,
                        key = { widget -> HomeWidgetCatalog.storageKey(widget) },
                    ) { widget ->
                        HomeWidgetSlot(
                            widget = widget,
                            homeState = homeState,
                            heatmapWeeks = heatmapWeeks,
                            onAddGoal = onAddGoal,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        todayState.celebration?.let {
            ConfettiOverlay(
                visible = true,
                onFinished = onCelebrationFinished,
            )
        }
    }
}
