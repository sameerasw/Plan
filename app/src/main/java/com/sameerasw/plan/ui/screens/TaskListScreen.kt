package com.sameerasw.plan.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sameerasw.plan.data.local.TaskListEntity
import com.sameerasw.plan.data.repository.TaskRepository
import com.sameerasw.plan.ui.components.EventItem
import com.sameerasw.plan.ui.models.TaskItemModel
import com.sameerasw.plan.ui.viewmodels.PlanViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TaskListScreen(
    list: TaskListEntity,
    taskRepository: TaskRepository,
    planViewModel: PlanViewModel = viewModel()
) {
    val tasks by taskRepository.getTasksForList(list.id).collectAsState(initial = emptyList())
    
    Box(modifier = Modifier.fillMaxSize()) {
        if (tasks.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No tasks in this list",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp, 
                    end = 16.dp, 
                    top = 100.dp, 
                    bottom = 150.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = list.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                
                item {
                    com.sameerasw.plan.ui.components.RoundedCardContainer {
                        tasks.forEach { task ->
                            EventItem(
                                item = TaskItemModel(task),
                                onClick = { planViewModel.selectTask(task) },
                                onToggleTaskDone = { planViewModel.toggleTaskDone(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
