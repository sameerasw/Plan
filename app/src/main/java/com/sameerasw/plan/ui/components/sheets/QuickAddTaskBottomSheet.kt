package com.sameerasw.plan.ui.components.sheets

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.sameerasw.plan.data.local.TaskEntity
import com.sameerasw.plan.data.local.TaskPriority
import com.sameerasw.plan.utils.HapticUtil
import java.time.LocalDateTime
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddTaskBottomSheet(
    onDismissRequest: () -> Unit,
    onTaskCreated: (TaskEntity) -> Unit,
    initialListId: String? = null
) {
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState()
    
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.SHOULD_DO) }
    
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "New Task",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                label = { Text("Details (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Priority Selector
            Text("Priority", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskPriority.entries.forEach { p ->
                    FilterChip(
                        selected = priority == p,
                        onClick = { 
                            HapticUtil.performVirtualKeyHaptic(view)
                            priority = p 
                        },
                        label = { Text(p.name.replace("_", " ")) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        HapticUtil.performUIHaptic(view)
                        val newTask = TaskEntity(
                            title = title,
                            details = details,
                            priority = priority,
                            listId = initialListId ?: "default", // We'll handle proper list selection later
                            dateTime = System.currentTimeMillis() // Default to today for now
                        )
                        onTaskCreated(newTask)
                        onDismissRequest()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = title.isNotBlank()
            ) {
                Text("Create Task")
            }
        }
    }
}
