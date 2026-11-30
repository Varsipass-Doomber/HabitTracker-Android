package com.example.habittracker.ui.screen.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.habittracker.R
import com.example.habittracker.domain.model.SphereEntity
import com.example.habittracker.domain.model.TaskEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    viewModel: AddTaskViewModel,
    onNavigateBack: () -> Unit
) {
    val spheres by viewModel.spheres.collectAsStateWithLifecycle()

    var selectedSphere: SphereEntity? by remember { mutableStateOf(null) }

    var title by remember { mutableStateOf("") }
    var importance by remember { mutableFloatStateOf(3f) }
    var difficulty by remember { mutableFloatStateOf(3f) }
    var repeatType by remember { mutableStateOf(TaskEntity.REPEAT_NONE) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.AddTaskScreen_Header)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                singleLine = true,
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.TaskNameParameter_FieldTitle)) },
                modifier = Modifier.fillMaxWidth()
            )

            SphereDropdown(
                 spheres = spheres,
                 selectedSphere = selectedSphere,
                 onSphereSelected = { selectedSphere = it }
             )

            Text(stringResource(R.string.ImportanceParameter_Header) + "${importance.toInt()}")
            Slider(
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                value = importance,
                onValueChange = { importance = it },
                valueRange = 1f..5f, steps = 3
            )

            Text(stringResource(R.string.DifficultyParameter_Header) + "${difficulty.toInt()}")
            Slider(
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                value = difficulty,
                onValueChange = { difficulty = it },
                valueRange = 1f..5f, steps = 3)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.RepeatParameter_Header), textAlign = TextAlign.Center)
                Switch(
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    checked = repeatType != TaskEntity.REPEAT_NONE,
                    onCheckedChange = { isChecked ->
                        repeatType = if (isChecked) TaskEntity.REPEAT_DAILY
                        else TaskEntity.REPEAT_NONE
                    }
                )
            }
            if (repeatType != TaskEntity.REPEAT_NONE) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    FilterChip(
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                        selected = repeatType == TaskEntity.REPEAT_DAILY,
                        onClick = { repeatType = TaskEntity.REPEAT_DAILY },
                        label = { Text("Каждый день") }
                    )
                    FilterChip(
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        selected = repeatType == TaskEntity.REPEAT_WEEKLY,
                        onClick = { repeatType = TaskEntity.REPEAT_WEEKLY },
                        label = { Text("По дням недели") }
                    )
                }
            }

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        viewModel.saveTask(
                            title = title,
                            sphereId = selectedSphere?.id,
                            importance = importance.toInt(),
                            difficulty = difficulty.toInt(),
                            repeatType = repeatType
                        )
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                enabled = title.isNotBlank()
            ) {
                Text(stringResource(R.string.SaveTask_Text))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SphereDropdown(
    spheres: List<SphereEntity>,
    selectedSphere: SphereEntity?,
    onSphereSelected: (SphereEntity?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            OutlinedTextField(
                value = selectedSphere?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Сфера") },
                trailingIcon = {
                    if (selectedSphere != null) {
                        IconButton(onClick = {
                            onSphereSelected(null)
                            expanded = false
                        }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Сбросить сферу"
                            )
                        }
                    } else {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    }
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                spheres.forEach { sphere ->
                    DropdownMenuItem(
                        text = { Text(sphere.name) },
                        onClick = {
                            onSphereSelected(sphere)
                            expanded = false
                        },
                        colors = MenuItemColors(
                            textColor = MaterialTheme.colorScheme.onSurface,
                            leadingIconColor = MaterialTheme.colorScheme.onSurface,
                            trailingIconColor = MaterialTheme.colorScheme.onSurface,
                            disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        leadingIcon = { Icon(imageVector = Icons.Default.Circle, tint = Color(sphere.colorHex.toColorInt()), contentDescription = null) }
                    )
                }
            }
        }
    }
}
