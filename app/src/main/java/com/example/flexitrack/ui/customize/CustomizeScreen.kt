package com.example.flexitrack.ui.customize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.HeatmapMonthsOption
import com.example.flexitrack.domain.model.HomeLayout
import com.example.flexitrack.domain.model.HomeWidget
import com.example.flexitrack.domain.model.HomeWidgetCatalog
import com.example.flexitrack.ui.components.ReorderControls

@Composable
fun CustomizeRoute(
    onBack: () -> Unit,
    viewModel: CustomizeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CustomizeScreen(
        uiState = uiState,
        heatmapWeeks = viewModel.previewHeatmapWeeks(),
        onBack = onBack,
        onWidgetToggled = viewModel::onWidgetToggled,
        onWidgetReordered = viewModel::onWidgetReordered,
        onGoalReordered = viewModel::onGoalReordered,
        onHeatmapMonthsSelected = viewModel::onHeatmapMonthsSelected,
        onPresetSelected = viewModel::onPresetSelected,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizeScreen(
    uiState: CustomizeUiState,
    heatmapWeeks: Int,
    onBack: () -> Unit,
    onWidgetToggled: (HomeWidget, Boolean) -> Unit,
    onWidgetReordered: (Int, Int) -> Unit,
    onGoalReordered: (Int, Int) -> Unit,
    onHeatmapMonthsSelected: (HeatmapMonthsOption) -> Unit,
    onPresetSelected: (HomeLayout) -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabledWidgets = CustomizeWidgetItems.enabledWidgets(uiState.widgetItems)
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Dostosuj ekran główny") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CustomizeSectionTitle(
                    title = "Szablony",
                    subtitle = "Szybko ustaw układ ekranu głównego.",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HomeLayout.presets.forEach { preset ->
                        FilterChip(
                            selected = uiState.selectedLayout == preset,
                            onClick = { onPresetSelected(preset) },
                            label = { Text(preset.displayTitle()) },
                        )
                    }
                }
                val layoutDescription = when (uiState.selectedLayout) {
                    HomeLayout.CUSTOM -> HomeLayout.CUSTOM.displaySubtitle()
                    else -> uiState.selectedLayout.displaySubtitle()
                }
                Text(
                    text = layoutDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                CustomizeSectionTitle(
                    title = "Kolejność widgetów",
                    subtitle = "Włącz przełącznikiem. Kolejność na Home: ↑↓ (tylko tutaj).",
                )
                uiState.widgetItems.forEachIndexed { index, item ->
                    WidgetToggleRow(
                        item = item,
                        canMoveUp = index > 0,
                        canMoveDown = index < uiState.widgetItems.lastIndex,
                        onMoveUp = { onWidgetReordered(index, index - 1) },
                        onMoveDown = { onWidgetReordered(index, index + 1) },
                        onCheckedChange = { enabled -> onWidgetToggled(item.widget, enabled) },
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                CustomizeSectionTitle(
                    title = "Kolejność zadań",
                    subtitle = "Kolejność listy na dziś i w widgecie „Lista na dziś”: ↑↓.",
                )
                if (uiState.activeGoals.isEmpty()) {
                    Text(
                        text = "Brak aktywnych celów. Dodaj cele w ustawieniach.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    uiState.activeGoals.forEachIndexed { index, goal ->
                        GoalOrderRow(
                            goal = goal,
                            canMoveUp = index > 0,
                            canMoveDown = index < uiState.activeGoals.lastIndex,
                            onMoveUp = { onGoalReordered(index, index - 1) },
                            onMoveDown = { onGoalReordered(index, index + 1) },
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                CustomizeSectionTitle(
                    title = "Rozmiar heatmapy",
                    subtitle = null,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeatmapMonthsOption.choices.forEach { option ->
                        FilterChip(
                            selected = uiState.heatmapMonths == option,
                            onClick = { onHeatmapMonthsSelected(option) },
                            label = {
                                Text(
                                    when (option.months) {
                                        1 -> "1 mies."
                                        12 -> "12 mies."
                                        else -> "${option.months} mies."
                                    },
                                )
                            },
                        )
                    }
                }
            }

            HorizontalDivider()

            Column(
                modifier = Modifier
                    .weight(0.85f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Podgląd na żywo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                if (enabledWidgets.isEmpty()) {
                    Text(
                        text = "Włącz co najmniej jeden widget, aby zobaczyć podgląd.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    enabledWidgets.forEach { widget ->
                        HomeWidgetPreview(
                            widget = widget,
                            uiState = uiState,
                            heatmapWeeks = heatmapWeeks,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomizeSectionTitle(
    title: String,
    subtitle: String?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WidgetToggleRow(
    item: WidgetCustomizeItem,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = HomeWidgetCatalog.displayTitle(item.widget),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = if (item.enabled) "Włączony na Home" else "Wyłączony",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = item.enabled,
                onCheckedChange = onCheckedChange,
            )
            ReorderControls(
                canMoveUp = canMoveUp,
                canMoveDown = canMoveDown,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
            )
        }
    }
}

@Composable
private fun GoalOrderRow(
    goal: Goal,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = goal.icon.orEmpty().ifEmpty { "🎯" },
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(end = 10.dp),
            )
            Text(
                text = goal.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            ReorderControls(
                canMoveUp = canMoveUp,
                canMoveDown = canMoveDown,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
            )
        }
    }
}
