package com.example.flexitrack.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ReorderControls(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.width(44.dp)) {
        IconButton(onClick = onMoveUp, enabled = canMoveUp) {
            Text("↑", style = MaterialTheme.typography.titleMedium)
        }
        IconButton(onClick = onMoveDown, enabled = canMoveDown) {
            Text("↓", style = MaterialTheme.typography.titleMedium)
        }
    }
}
