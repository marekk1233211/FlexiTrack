package com.example.flexitrack.ui.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.ui.components.LoadingState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditGoalRoute(
    onBack: () -> Unit,
    viewModel: AddEditGoalViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AddEditGoalScreen(
        uiState = uiState,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onTypeChange = viewModel::onTypeChange,
        onTargetValueChange = viewModel::onTargetValueChange,
        onUnitChange = viewModel::onUnitChange,
        onIconSelected = viewModel::onIconSelected,
        onColorSelected = viewModel::onColorSelected,
        onSave = { viewModel.onSave(onSuccess = onBack) },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditGoalScreen(
    uiState: AddEditGoalUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onTypeChange: (GoalType) -> Unit,
    onTargetValueChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onIconSelected: (String) -> Unit,
    onColorSelected: (String) -> Unit,
    onSave: () -> Unit,
) {
    if (uiState.isLoading) {
        LoadingState()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = if (uiState.isEditMode) "Edit Goal" else "Add Goal")
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                label = { Text("Goal name") },
                isError = uiState.nameError != null,
                supportingText = uiState.nameError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Text(
                text = "Goal type",
                style = MaterialTheme.typography.titleSmall,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                GoalType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = uiState.type == type,
                        onClick = { onTypeChange(type) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = GoalType.entries.size,
                        ),
                    ) {
                        Text(text = goalTypeLabel(type))
                    }
                }
            }

            when (uiState.type) {
                GoalType.BINARY -> Unit
                GoalType.NUMERIC -> {
                    OutlinedTextField(
                        value = uiState.targetValueInput,
                        onValueChange = onTargetValueChange,
                        label = { Text("Daily target") },
                        isError = uiState.targetError != null,
                        supportingText = uiState.targetError?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Text(
                        text = "Unit",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AddEditGoalUiState.presetUnits.forEach { preset ->
                            FilterChip(
                                selected = uiState.unit == preset,
                                onClick = { onUnitChange(preset) },
                                label = { Text(preset) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = uiState.unit,
                        onValueChange = onUnitChange,
                        label = { Text("Custom unit") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }
                GoalType.TIMER -> {
                    OutlinedTextField(
                        value = uiState.targetValueInput,
                        onValueChange = onTargetValueChange,
                        label = { Text("Daily target (minutes)") },
                        isError = uiState.targetError != null,
                        supportingText = uiState.targetError?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }
            }

            Text(
                text = "Icon",
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AddEditGoalUiState.presetIcons.forEach { icon ->
                    val selected = uiState.selectedIcon == icon
                    Text(
                        text = icon,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                            )
                            .clickable { onIconSelected(icon) }
                            .padding(10.dp),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
            }

            Text(
                text = "Color",
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AddEditGoalUiState.presetColors.forEach { hex ->
                    val color = parseColorHex(hex)
                    val selected = uiState.selectedColorHex.equals(hex, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 3.dp else 0.dp,
                                color = MaterialTheme.colorScheme.onSurface,
                                shape = CircleShape,
                            )
                            .clickable { onColorSelected(hex) },
                    ) {}
                }
            }

            Button(
                onClick = onSave,
                enabled = uiState.isFormValid && !uiState.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(text = if (uiState.isEditMode) "Save changes" else "Create goal")
                }
            }
        }
    }
}

private fun goalTypeLabel(type: GoalType): String = when (type) {
    GoalType.BINARY  -> "Binarne"
    GoalType.NUMERIC -> "Liczbowe"
    GoalType.TIMER   -> "Czasowe"
}

private fun parseColorHex(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val colorLong = when (cleaned.length) {
        6    -> 0xFF000000L or cleaned.toLong(16)
        8    -> cleaned.toLong(16)
        else -> 0xFF9E9E9EL
    }
    return Color(colorLong)
}
