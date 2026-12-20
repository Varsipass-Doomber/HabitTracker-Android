package com.example.habittracker.ui.screen.tasks

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    viewModel: AddTaskViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Load params if editing
    var title by remember(uiState) { mutableStateOf(uiState.title) }
    var importance by remember(uiState) { mutableFloatStateOf(uiState.importance.toFloat()) }
    var difficulty by remember(uiState) { mutableFloatStateOf(uiState.difficulty.toFloat()) }
    var repeatType by remember(uiState) { mutableStateOf(uiState.repeatType) }
    var deadline by remember(uiState) { mutableStateOf(uiState.deadline) }
    var targetQuantity by remember(uiState) { mutableIntStateOf(uiState.targetQuantity) }
    var selectedSphere by remember(uiState) { mutableStateOf(uiState.sphere) }
    var selectedDays by remember(uiState) { mutableStateOf(uiState.repeatDays) }

//    TODO: Recover selected Sphere and selected days of the week
    var showDatePicker by remember { mutableStateOf(false) }
    val daysOfWeek = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (!uiState.isEditing) {
                        Text(stringResource(R.string.AddTaskScreen_Header))
                    } else {
                        Text(stringResource(R.string.EditTaskScreen_Header))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (uiState.isEditing) {
                        IconButton(onClick = {
                            viewModel.deleteTask()
                            onNavigateBack()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val repeatDaysString = if (repeatType == TaskEntity.REPEAT_WEEKLY) {
                            selectedDays.sorted().joinToString(",")
                        } else null

                        viewModel.saveTask(
                            title = title.trim(),
                            sphereId = selectedSphere?.id,
                            importance = importance.toInt(),
                            difficulty = difficulty.toInt(),
                            repeatType = repeatType,
                            deadline = if (repeatType == TaskEntity.REPEAT_NONE) deadline else null,
                            targetQuantity = targetQuantity,
                            repeatDays = repeatDaysString
                        )
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                enabled = title.isNotBlank() &&
                        (repeatType != TaskEntity.REPEAT_WEEKLY || selectedDays.isNotEmpty())
            ) {
                Text(stringResource(R.string.SaveTask_Text))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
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
                 spheres = uiState.allSpheres,
                 selectedSphere = selectedSphere,
                 onSphereSelected = { selectedSphere = it }
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.ImportanceParameter_Header), style = MaterialTheme.typography.titleSmall)
                        Text("${importance.toInt()}", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        value = importance,
                        onValueChange = { importance = it },
                        valueRange = 1f..5f, steps = 3,
                        modifier = Modifier.height(24.dp)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.DifficultyParameter_Header), style = MaterialTheme.typography.titleSmall)
                        Text("${difficulty.toInt()}", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        value = difficulty,
                        onValueChange = { difficulty = it },
                        valueRange = 1f..5f, steps = 3,
                        modifier = Modifier.height(24.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.TaskTimesPerDay_Header), style = MaterialTheme.typography.titleSmall)
                        NumberCounter(
                            value = targetQuantity,
                            onValueChange = { targetQuantity = it }
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.RepeatParameter_Header), style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        checked = repeatType != TaskEntity.REPEAT_NONE,
                        onCheckedChange = { isChecked ->
                            repeatType = if (isChecked) TaskEntity.REPEAT_DAILY else TaskEntity.REPEAT_NONE
                        }
                    )
                }


                if (repeatType != TaskEntity.REPEAT_NONE) {
                    Row(
                        modifier = Modifier
                            .wrapContentHeight()
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FilterChip(
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            selected = repeatType == TaskEntity.REPEAT_DAILY,
                            onClick = { repeatType = TaskEntity.REPEAT_DAILY },
                            label = { Text(stringResource(R.string.RepeatTaskEveryday_Text)) }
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
                            label = { Text(stringResource(R.string.RepeatTaskByDay_Text)) }
                        )
                    }


                    if (repeatType == TaskEntity.REPEAT_WEEKLY) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            daysOfWeek.forEachIndexed { index, day ->
                                val dayNum = index + 1
                                val isSelected = selectedDays.contains(dayNum)
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .size(30.dp) ,
                                    onClick = {
                                        selectedDays = if (isSelected) selectedDays - dayNum else selectedDays + dayNum
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = day.take(1),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (repeatType == TaskEntity.REPEAT_NONE) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (deadline != null) SimpleDateFormat("dd.MM.yyyy", LocalLocale.current.platformLocale).format(Date(deadline!!))
                        else stringResource(R.string.SelectTaskDeadline_Text)
                    )
                }
            }

            if (showDatePicker) {
                val datePickerColors = DatePickerDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surface
                )

                val datePickerState = rememberDatePickerState(initialSelectedDateMillis = deadline)
                DatePickerDialog(
                    colors = datePickerColors,
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            deadline = datePickerState.selectedDateMillis
                            showDatePicker = false
                        }) { Text(stringResource(R.string.DatePickerConfirm_Text)) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.DatePickerCancel_Text)) }
                    }
                ) {
                    DatePicker(
                        state = datePickerState,
                        colors = datePickerColors
                    )
                }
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
                .menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryEditable)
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

@Composable
fun NumberCounter(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(
            onClick = { if (value > 1) onValueChange(value - 1) },
            enabled = value > 1,
            colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Remove, contentDescription = "Уменьшить")
        }
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.widthIn(min = 24.dp),
            textAlign = TextAlign.Center
        )
        IconButton(
            onClick = { onValueChange(value + 1) },
            colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Увеличить")
        }
    }
}
