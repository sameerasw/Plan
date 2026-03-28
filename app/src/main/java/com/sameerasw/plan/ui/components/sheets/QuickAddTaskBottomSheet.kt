package com.sameerasw.plan.ui.components.sheets

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sameerasw.plan.R
import androidx.compose.ui.unit.dp
import com.sameerasw.plan.data.local.TaskEntity
import com.sameerasw.plan.data.local.TaskPriority
import com.sameerasw.plan.data.local.TaskListEntity
import com.sameerasw.plan.utils.HapticUtil
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddTaskBottomSheet(
    onDismissRequest: () -> Unit,
    onTaskCreated: (TaskEntity) -> Unit,
    initialListId: String? = null,
    allLists: List<TaskListEntity> = emptyList()
) {
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState()
    
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.SHOULD_DO) }
    
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedTime by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0)) }
    var selectedListId by remember { mutableStateOf(initialListId ?: allLists.firstOrNull()?.id ?: "default") }
    
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var listExpanded by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
    
    val timePickerState = rememberTimePickerState(
        initialHour = selectedTime.hour,
        initialMinute = selectedTime.minute
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = stringResource(R.string.new_task),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.title)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                label = { Text(stringResource(R.string.details_optional)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Scheduling Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Date Picker Button
                InputChip(
                    selected = true,
                    onClick = { showDatePicker = true },
                    label = { Text(selectedDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))) },
                    leadingIcon = { Icon(painter = painterResource(id = R.drawable.rounded_calendar_24), contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                
                // Time Picker Button
                InputChip(
                    selected = true,
                    onClick = { showTimePicker = true },
                    label = { Text(selectedTime.format(DateTimeFormatter.ofPattern("hh:mm a"))) },
                    leadingIcon = { Icon(painter = painterResource(id = R.drawable.rounded_schedule_24), contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // List Selector
            if (allLists.isNotEmpty()) {
                Text(stringResource(R.string.target_list), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = listExpanded,
                    onExpandedChange = { listExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val currentListTitle = allLists.find { it.id == selectedListId }?.title ?: stringResource(R.string.list)
                    OutlinedTextField(
                        value = currentListTitle,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = listExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        leadingIcon = { Icon(painter = painterResource(id = R.drawable.rounded_tasks_24), contentDescription = null, modifier = Modifier.size(20.dp)) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = listExpanded,
                        onDismissRequest = { listExpanded = false }
                    ) {
                        allLists.forEach { list ->
                            DropdownMenuItem(
                                text = { Text(list.title) },
                                onClick = {
                                    selectedListId = list.id
                                    listExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Priority Selector
            Text(stringResource(R.string.priority), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskPriority.entries.forEach { p ->
                    FilterChip(
                        selected = priority == p,
                        onClick = { 
                            HapticUtil.performVirtualKeyHaptic(view)
                            priority = p 
                        },
                        label = { Text(p.name.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        HapticUtil.performUIHaptic(view)
                        val zoneId = ZoneId.systemDefault()
                        val dateTime = selectedDate.atTime(selectedTime).atZone(zoneId).toInstant().toEpochMilli()
                        
                        val newTask = TaskEntity(
                            title = title,
                            details = details,
                            priority = priority,
                            listId = selectedListId,
                            dateTime = dateTime
                        )
                        onTaskCreated(newTask)
                        onDismissRequest()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = title.isNotBlank(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text(stringResource(R.string.create_task))
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        selectedDate = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Time Picker Dialog
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.cancel)) }
            },
            text = {
                TimePicker(state = timePickerState)
            }
        )
    }
}
