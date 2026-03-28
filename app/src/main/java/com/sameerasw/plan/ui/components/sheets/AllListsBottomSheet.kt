package com.sameerasw.plan.ui.components.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.sameerasw.plan.data.local.TaskListEntity
import com.sameerasw.plan.ui.components.RoundedCardContainer
import com.sameerasw.plan.utils.HapticUtil
import com.sameerasw.plan.utils.getCalendarShape
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllListsBottomSheet(
    lists: List<TaskListEntity>,
    onDismissRequest: () -> Unit,
    onCreateList: (String) -> Unit,
    onDeleteList: (String) -> Unit
) {
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState()
    var showAddDialog by remember { mutableStateOf(false) }
    var newListTitle by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Lists",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                
                IconButton(onClick = { 
                    HapticUtil.performUIHaptic(view)
                    showAddDialog = true 
                }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add List")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lists, key = { it.id }) { list ->
                    RoundedCardContainer(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentPadding = 12.dp,
                        cornerRadius = 20.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // List Indicator
                            val shape = getCalendarShape(list.id.hashCode().toLong())
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(shape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.List,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp).align(Alignment.Center),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Text(
                                text = list.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            
                            IconButton(onClick = { 
                                HapticUtil.performVirtualKeyHaptic(view)
                                onDeleteList(list.id) 
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete, 
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New List") },
            text = {
                OutlinedTextField(
                    value = newListTitle,
                    onValueChange = { newListTitle = it },
                    label = { Text("List Title") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newListTitle.isNotBlank()) {
                        HapticUtil.performUIHaptic(view)
                        onCreateList(newListTitle)
                        newListTitle = ""
                        showAddDialog = false
                    }
                }) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
