package com.example.habittracker.ui.screen.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.habittracker.R
import com.example.habittracker.ui.theme.AppShapes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale
import com.example.habittracker.domain.manager.LevelUpEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    viewModel: TasksViewModel,
    onNavigateAdd: () -> Unit,
    onTaskClick: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(false) }
    var eventData by remember { mutableStateOf<LevelUpEvent?>(null) }

    LaunchedEffect(Unit) {
        viewModel.levelUpEvent.collect { event ->
            eventData = event
            showDialog = true
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.TasksScreen_Header))
                        },
                actions = {
                    IconButton(onClick = onNavigateAdd) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить задачу")
                    }
                }
            )
        }
    ) { paddingValues ->

        eventData?.let { event ->
            AlertDialog(
                onDismissRequest = { eventData = null },
                title = { Text(stringResource(R.string.LevelUpAlert_Header)) },
                text = {
                    Text(
                        stringResource(
                            R.string.LevelUpAlertMessage_Text,
                            event.sphereName,
                            event.newLevel
                        )
                    )
                },
                confirmButton = {
                    TextButton(onClick = { eventData = null }) {
                        Text(stringResource(R.string.LevelUpAlertButton_Text))
                    }
                }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
//            Missed task section
            if (uiState.overdue.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.TaskDangerSection_Header)) }
                items(uiState.overdue, key = { it.task.id }) { tws ->
                    TaskCard(
                        data = tws,
                        onCardClick = { onTaskClick(tws.task.id) },
                        onDoneClick = { viewModel.completeTask(tws.task) }
                    )
                }
            }

//            Today tasks section
            if (uiState.today.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.TasksTodaySection_Header)) }
                items(uiState.today, key = { it.task.id }) { tws ->
                    TaskCard(
                        data = tws,
                        onCardClick = { onTaskClick(tws.task.id) },
                        onDoneClick = { viewModel.completeTask(tws.task) }
                    )
                }
            }

//            Tomorrow tasks section
            if (uiState.tomorrow.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.TasksTomorrowSection_Header)) }
                items(uiState.tomorrow, key = { it.task.id }) { tws ->
                    TaskCard(
                        data = tws,
                        onCardClick = { onTaskClick(tws.task.id) },
                        onDoneClick = { viewModel.completeTask(tws.task) }
                    )
                }
            }


//            Near future tasks section
            if (uiState.soon.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.UpcomingTasksSection_Header)) }
                items(uiState.soon, key = { it.task.id }) { tws ->
                    TaskCard(
                        data = tws,
                        onCardClick = { onTaskClick(tws.task.id) },
                        onDoneClick = { viewModel.completeTask(tws.task) }
                    )
                }
            }

            if (
                uiState.overdue.isEmpty() &&
                uiState.today.isEmpty() &&
                uiState.tomorrow.isEmpty() &&
                uiState.soon.isEmpty()
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(R.string.NoActiveTasks_Text),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun TaskCard(
    data: TaskWithSphere,
    onCardClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    val sphereColor = Color((data.sphere?.colorHex ?: "#7B5A43").toColorInt())

    val locale = LocalLocale.current.platformLocale
    val formatter = remember(locale) {
        DateTimeFormatter.ofPattern("dd.MM", locale)
    }

    val dateText = remember(data.task.deadline, formatter) {
        data.task.deadline?.let { millis ->
            Instant.ofEpochMilli(millis)
                .atZone(ZoneId.systemDefault())
                .format(formatter)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        onClick = onCardClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(12.dp),
                shape = androidx.compose.foundation.shape.CircleShape,
                color = sphereColor
            ) {}

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = data.task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    if (dateText != null) {
                        Spacer(modifier = Modifier.width(8.dp))

                        Text(text = dateText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (data.sphere?.name != null) {
                    Text(
                        text = data.sphere.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (data.task.targetQuantity > 1) {
                Text(
                    text = "${data.task.currentProgress}/${data.task.targetQuantity}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Text(
                    text = "+${data.task.importance * data.task.difficulty} XP",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(
                onClick = onDoneClick
            ) {
                Icon(Icons.Default.Check, contentDescription = "Выполнить задачу")
            }
        }
    }
}