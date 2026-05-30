package com.example.flexitrack.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flexitrack.core.backup.BackupSafContracts
import com.example.flexitrack.domain.model.Goal
import com.example.flexitrack.domain.model.GoalType
import com.example.flexitrack.domain.model.ThemeMode
import com.example.flexitrack.ui.components.EmptyState
import com.example.flexitrack.ui.components.LoadingState
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsRoute(
    onAddGoal: () -> Unit,
    onEditGoal: (Long) -> Unit,
    onCustomizeHome: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var goalToDelete by remember { mutableStateOf<Goal?>(null) }
    var goalToArchive by remember { mutableStateOf<Goal?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showRestoreBackupDialog by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingExportContent by remember { mutableStateOf<String?>(null) }
    var pendingRestoreBackup by remember { mutableStateOf<Pair<String?, String>?>(null) }

    val createFullBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(BackupSafContracts.FULL_BACKUP_MIME_TYPE),
    ) { uri ->
        val content = pendingExportContent
        pendingExportContent = null
        if (uri != null && content != null) {
            scope.launch {
                viewModel.writeBackupToUri(uri, content)
                    .onSuccess { snackbarHostState.showSnackbar("Kopia zapasowa zapisana") }
                    .onFailure { viewModel.reportExportError(it.message ?: "Błąd zapisu kopii") }
            }
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            viewModel.readBackupFromUri(uri)
                .onSuccess { document ->
                    pendingRestoreBackup = document.displayName to document.text
                    showRestoreBackupDialog = true
                }
                .onFailure { error ->
                    viewModel.reportExportError(error.message ?: "Nie udało się odczytać kopii")
                }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val content = pendingExportContent
        pendingExportContent = null
        if (uri != null && content != null) {
            scope.launch {
                viewModel.writeBackupToUri(uri, content)
                    .onSuccess { snackbarHostState.showSnackbar("Zapisano JSON") }
                    .onFailure { viewModel.reportExportError(it.message ?: "Błąd zapisu") }
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        val content = pendingExportContent
        pendingExportContent = null
        if (uri != null && content != null) {
            scope.launch {
                viewModel.writeBackupToUri(uri, content)
                    .onSuccess { snackbarHostState.showSnackbar("Zapisano CSV") }
                    .onFailure { viewModel.reportExportError(it.message ?: "Błąd zapisu") }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            viewModel.readBackupFromUri(uri)
                .onSuccess { document -> viewModel.importFromFile(document.displayName, document.text) }
                .onFailure { error ->
                    viewModel.reportExportError(error.message ?: "Nie udało się odczytać pliku")
                }
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearError()
    }

    LaunchedEffect(uiState.successMessage) {
        val message = uiState.successMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearSuccess()
    }

    goalToDelete?.let { goal ->
        AlertDialog(
            onDismissRequest = { goalToDelete = null },
            title = { Text("Usunąć cel?") },
            text = { Text("Cel \"${goal.name}\" zostanie trwale usunięty wraz z historią.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onDeleteGoal(goal.id)
                        goalToDelete = null
                    },
                ) {
                    Text("Usuń")
                }
            },
            dismissButton = {
                TextButton(onClick = { goalToDelete = null }) {
                    Text("Anuluj")
                }
            },
        )
    }

    goalToArchive?.let { goal ->
        AlertDialog(
            onDismissRequest = { goalToArchive = null },
            title = { Text("Zarchiwizować cel?") },
            text = {
                Text(
                    "Cel \"${goal.name}\" zniknie z ekranu Dzisiaj, ale historia pozostanie w Statystykach.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onArchiveGoal(goal.id)
                        goalToArchive = null
                    },
                ) {
                    Text("Archiwizuj")
                }
            },
            dismissButton = {
                TextButton(onClick = { goalToArchive = null }) {
                    Text("Anuluj")
                }
            },
        )
    }

    if (showRestoreBackupDialog) {
        AlertDialog(
            onDismissRequest = {
                showRestoreBackupDialog = false
                pendingRestoreBackup = null
            },
            title = { Text("Przywrócić kopię zapasową?") },
            text = {
                Text(
                    "Ta operacja zastąpi wszystkie cele, wpisy i ustawienia danymi z wybranego pliku. " +
                        "Nie można jej cofnąć.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pending = pendingRestoreBackup
                        showRestoreBackupDialog = false
                        pendingRestoreBackup = null
                        if (pending != null) {
                            viewModel.restoreFullBackup(pending.first, pending.second)
                        }
                    },
                ) {
                    Text("Przywróć")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRestoreBackupDialog = false
                        pendingRestoreBackup = null
                    },
                ) {
                    Text("Anuluj")
                }
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Resetować wszystkie dane?") },
            text = {
                Text(
                    "Ta operacja usunie wszystkie cele, wpisy i przywróci domyślne ustawienia. " +
                        "Nie można jej cofnąć.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        viewModel.resetAllData()
                    },
                ) {
                    Text("Resetuj", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Anuluj")
                }
            },
        )
    }

    if (showTimePicker) {
        ReminderTimePickerDialog(
            initialTime = uiState.reminderTime,
            onConfirm = { time ->
                viewModel.onReminderTimeSelected(time)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ustawienia") },
                actions = {
                    TextButton(onClick = onCustomizeHome) {
                        Text("Układ")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddGoal) {
                Text(text = "+", style = MaterialTheme.typography.headlineMedium)
            }
        },
    ) { innerPadding ->
        if (uiState.isLoadingGoals) {
            LoadingState(
                modifier = Modifier.padding(innerPadding),
                message = "Wczytywanie ustawień…",
            )
            return@Scaffold
        }

        BoxWithProcessingOverlay(
            isProcessing = uiState.isProcessingData,
            modifier = Modifier.padding(innerPadding),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "appearance") {
                    SettingsSectionCard(title = "Wygląd") {
                        Text(
                            text = "Motyw",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = uiState.themeMode == mode,
                                    onClick = { viewModel.onThemeModeSelected(mode) },
                                    label = { Text(mode.displayTitle()) },
                                )
                            }
                        }
                        SettingsToggleRow(
                            title = "Dynamiczne kolory",
                            subtitle = "Dopasuj paletę do tapety (Android 12+)",
                            checked = uiState.dynamicColor,
                            onCheckedChange = viewModel::onDynamicColorChanged,
                        )
                    }
                }

                item(key = "calendar") {
                    SettingsSectionCard(title = "Kalendarz") {
                        Text(
                            text = "Początek tygodnia",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = uiState.weekStart == DayOfWeek.MONDAY,
                                onClick = { viewModel.onWeekStartSelected(DayOfWeek.MONDAY) },
                                label = { Text("Poniedziałek") },
                            )
                            FilterChip(
                                selected = uiState.weekStart == DayOfWeek.SUNDAY,
                                onClick = { viewModel.onWeekStartSelected(DayOfWeek.SUNDAY) },
                                label = { Text("Niedziela") },
                            )
                        }
                    }
                }

                item(key = "reminder") {
                    SettingsSectionCard(title = "Przypomnienie dzienne") {
                        SettingsToggleRow(
                            title = "Włączone",
                            subtitle = "Powiadomienie o niedokończonych celach",
                            checked = uiState.reminderEnabled,
                            onCheckedChange = viewModel::onReminderEnabledChanged,
                        )
                        TextButton(
                            onClick = { showTimePicker = true },
                            enabled = uiState.reminderEnabled,
                        ) {
                            Text("Godzina: ${formatTime(uiState.reminderTime)}")
                        }
                    }
                }

                item(key = "backup") {
                    SettingsSectionCard(title = "Kopia zapasowa (SAF)") {
                        Text(
                            text = "Zapisz lub przywróć pełną kopię aplikacji (cele, wpisy i ustawienia) " +
                                "do lokalnego pliku przez menedżer plików.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SettingsActionButton(
                            label = "Utwórz kopię zapasową",
                            onClick = {
                                scope.launch {
                                    viewModel.loadFullBackupJson()
                                        .onSuccess { content ->
                                            pendingExportContent = content
                                            createFullBackupLauncher.launch(
                                                BackupSafContracts.FULL_BACKUP_FILE_NAME,
                                            )
                                        }
                                        .onFailure { error ->
                                            viewModel.reportExportError(
                                                error.message ?: "Błąd tworzenia kopii zapasowej",
                                            )
                                        }
                                }
                            },
                        )
                        SettingsActionButton(
                            label = "Przywróć kopię zapasową",
                            onClick = {
                                restoreBackupLauncher.launch(BackupSafContracts.OPEN_BACKUP_MIME_TYPES)
                            },
                        )
                    }
                }

                item(key = "data") {
                    SettingsSectionCard(title = "Eksport i import danych") {
                        SettingsActionButton(
                            label = "Eksportuj JSON",
                            onClick = {
                                scope.launch {
                                    viewModel.loadExportJson()
                                        .onSuccess { content ->
                                            pendingExportContent = content
                                            exportJsonLauncher.launch("flexitrack-backup.json")
                                        }
                                        .onFailure { error ->
                                            viewModel.reportExportError(
                                                error.message ?: "Błąd eksportu JSON",
                                            )
                                        }
                                }
                            },
                        )
                        SettingsActionButton(
                            label = "Eksportuj CSV",
                            onClick = {
                                scope.launch {
                                    viewModel.loadExportCsv()
                                        .onSuccess { content ->
                                            pendingExportContent = content
                                            exportCsvLauncher.launch("flexitrack-backup.csv")
                                        }
                                        .onFailure { error ->
                                            viewModel.reportExportError(
                                                error.message ?: "Błąd eksportu CSV",
                                            )
                                        }
                                }
                            },
                        )
                        SettingsActionButton(
                            label = "Importuj dane",
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/csv", "text/*")) },
                        )
                        SettingsActionButton(
                            label = "Resetuj wszystkie dane",
                            onClick = { showResetDialog = true },
                            destructive = true,
                        )
                    }
                }

                item(key = "goals_header") {
                    Text(
                        text = "Zarządzanie celami",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (uiState.activeGoals.isEmpty() && uiState.archivedGoals.isEmpty()) {
                    item(key = "goals_empty") {
                        EmptyState(
                            title = "Brak celów",
                            message = "Dodaj pierwszy cel, aby zacząć śledzenie nawyków.",
                            actionLabel = "Dodaj cel",
                            onAction = onAddGoal,
                        )
                    }
                } else {
                    items(uiState.activeGoals, key = { goal -> goal.id }) { goal ->
                        GoalManageListItem(
                            goal = goal,
                            onEdit = { onEditGoal(goal.id) },
                            onArchive = { goalToArchive = goal },
                            onDelete = { goalToDelete = goal },
                        )
                    }

                    if (uiState.archivedGoals.isNotEmpty()) {
                        item(key = "archived_header") {
                            Text(
                                text = "Zarchiwizowane",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        items(uiState.archivedGoals, key = { goal -> "archived-${goal.id}" }) { goal ->
                            GoalManageListItem(
                                goal = goal,
                                onEdit = { onEditGoal(goal.id) },
                                onArchive = null,
                                onDelete = { goalToDelete = goal },
                            )
                        }
                    }
                }

                item(key = "bottom_spacer") {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 72.dp))
                }
            }
        }
    }
}

@Composable
private fun BoxWithProcessingOverlay(
    isProcessing: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        content()
        if (isProcessing) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsActionButton(
    label: String,
    onClick: () -> Unit,
    destructive: Boolean = false,
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            color = if (destructive) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimePickerDialog(
    initialTime: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = true,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Godzina przypomnienia") },
        text = { TimePicker(state = timePickerState) },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(LocalTime(timePickerState.hour, timePickerState.minute))
                },
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        },
    )
}

@Composable
private fun GoalManageListItem(
    goal: Goal,
    onEdit: () -> Unit,
    onArchive: (() -> Unit)?,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = goal.icon.orEmpty().ifEmpty { "🎯" },
                modifier = Modifier.padding(end = 10.dp),
                style = MaterialTheme.typography.titleLarge,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp),
            ) {
                Text(
                    text = goal.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = goalTypeLabel(goal.type),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(
                onClick = onEdit,
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Text("Edytuj")
            }
            if (onArchive != null) {
                TextButton(
                    onClick = onArchive,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    Text("Archiw.")
                }
            }
            TextButton(
                onClick = onDelete,
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Text("Usuń", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun goalTypeLabel(type: GoalType): String = when (type) {
    GoalType.BINARY  -> "Binarne"
    GoalType.NUMERIC -> "Liczbowe"
    GoalType.TIMER   -> "Czasowe"
}

private fun formatTime(time: LocalTime): String =
    "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"
