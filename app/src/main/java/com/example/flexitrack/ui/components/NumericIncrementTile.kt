package com.example.flexitrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.flexitrack.core.theme.GoalNumericColor

@Composable
fun NumericIncrementTile(
    title: String,
    current: Double,
    target: Double,
    unit: String?,
    step: Double,
    onIncrement: (Double) -> Unit,
    onDecrement: (Double) -> Unit,
    quickEntryValue: String = "",
    onQuickEntryChange: (String) -> Unit = {},
    onQuickEntrySubmit: () -> Unit = {},
    modifier: Modifier = Modifier,
    accentColor: Color = GoalNumericColor,
) {
    val unitLabel = unit?.let { " $it" }.orEmpty()

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            GoalProgressBar(
                current = current,
                target = target,
                unit = unit,
                progressColor = accentColor,
                modifier = Modifier.padding(vertical = 12.dp),
            )
            Text(
                text = "Step: ${formatStep(step)}$unitLabel",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = { onDecrement(step) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "−")
                }
                FilledTonalButton(
                    onClick = { onIncrement(step) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "+")
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = quickEntryValue,
                    onValueChange = onQuickEntryChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Szybkie wpisanie") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                TextButton(onClick = onQuickEntrySubmit) {
                    Text("Ustaw")
                }
            }
        }
    }
}

private fun formatStep(step: Double): String =
    if (step % 1.0 == 0.0) step.toLong().toString() else "%.1f".format(step)
