package com.sameerasw.plan.ui.components.sheets

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sameerasw.plan.R
import com.sameerasw.plan.data.local.TaskEntity
import com.sameerasw.plan.data.local.TaskPriority
import com.sameerasw.plan.data.local.TaskListEntity
import com.sameerasw.plan.ui.components.RoundedCardContainer
import com.sameerasw.plan.utils.HapticUtil
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailBottomSheet(
    task: TaskEntity,
    allLists: List<TaskListEntity>,
    onDismissRequest: () -> Unit,
    onUpdateTask: (TaskEntity) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    var title by remember { mutableStateOf(task.title) }
    var details by remember { mutableStateOf(task.details ?: "") }
    var priority by remember { mutableStateOf(task.priority) }
    
    val initialDateTime = Instant.ofEpochMilli(task.dateTime ?: System.currentTimeMillis())
        .atZone(ZoneId.systemDefault())
    
    var selectedDate by remember { mutableStateOf(initialDateTime.toLocalDate()) }
    var selectedTime by remember { mutableStateOf(initialDateTime.toLocalTime()) }
    var selectedListId by remember { mutableStateOf(task.listId) }
    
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.edit_task),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                
                IconButton(onClick = {
                    HapticUtil.performUIHaptic(view)
                    onDeleteTask(task.id)
                    onDismissRequest()
                }) {
                    Icon(
                        painter = painterResource(id = R.drawable.rounded_delete_24),
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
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
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Metadata Block (Detached Card Pattern)
            Text(
                text = stringResource(R.string.properties),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
            )
            
            RoundedCardContainer(
                containerColor = Color.Transparent,
                contentPadding = 8.dp,
                cornerRadius = 24.dp
            ) {
                // List Selector Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraSmall,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceBright,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    ExposedDropdownMenuBox(
                        expanded = listExpanded,
                        onExpandedChange = { listExpanded = it },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val currentListTitle = allLists.find { it.id == selectedListId }?.title ?: stringResource(R.string.list)
                        ListItem(
                            headlineContent = { Text(currentListTitle) },
                            overlineContent = { Text(stringResource(R.string.list)) },
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.rounded_tasks_24), contentDescription = null, modifier = Modifier.size(20.dp)) },
                            trailingContent = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = listExpanded) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = listExpanded,
                            onDismissRequest = { listExpanded = false }
                        ) {
                            allLists.forEach { list ->
                                DropdownMenuItem(
                                    text = { Text(list.title) },
                                    onClick = {
                                        HapticUtil.performUIHaptic(view)
                                        selectedListId = list.id
                                        listExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                // Date/Time Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Card(
                        onClick = { 
                            HapticUtil.performUIHaptic(view)
                            showDatePicker = true 
                        },
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.extraSmall,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceBright
                        )
                    ) {
                        ListItem(
                            headlineContent = { Text(selectedDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))) },
                            overlineContent = { Text(stringResource(R.string.date)) },
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.rounded_calendar_24), contentDescription = null, modifier = Modifier.size(20.dp)) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                    
                    Card(
                        onClick = { 
                            HapticUtil.performUIHaptic(view)
                            showTimePicker = true 
                        },
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.extraSmall,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceBright
                        )
                    ) {
                        ListItem(
                            headlineContent = { Text(selectedTime.format(DateTimeFormatter.ofPattern("hh:mm a"))) },
                            overlineContent = { Text(stringResource(R.string.time)) },
                            leadingContent = { Icon(painter = painterResource(id = R.drawable.rounded_schedule_24), contentDescription = null, modifier = Modifier.size(20.dp)) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Priority Selector
            Text(stringResource(R.string.priority), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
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
                        val dateTimeMillis = selectedDate.atTime(selectedTime).atZone(zoneId).toInstant().toEpochMilli()
                        
                        onUpdateTask(task.copy(
                            title = title,
                            details = details,
                            priority = priority,
                            listId = selectedListId,
                            dateTime = dateTimeMillis,
                            updatedAt = System.currentTimeMillis()
                        ))
                        onDismissRequest()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = title.isNotBlank(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text(stringResource(R.string.save_changes))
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