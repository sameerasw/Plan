package com.sameerasw.plan.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sameerasw.plan.data.CalendarManager
import com.sameerasw.plan.data.CalendarSettingsManager
import com.sameerasw.plan.ui.models.CalendarEvent
import com.sameerasw.plan.utils.PermissionUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.sameerasw.plan.data.local.PlanDatabase
import com.sameerasw.plan.data.local.TaskEntity
import com.sameerasw.plan.data.local.TaskStatus
import com.sameerasw.plan.data.repository.TaskRepository
import com.sameerasw.plan.ui.models.ScheduleItem
import com.sameerasw.plan.ui.models.TaskItemModel
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

class PlanViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val calendarManager = CalendarManager(context)
    private val settingsManager = CalendarSettingsManager(context)
    private val database = PlanDatabase.getDatabase(context)
    private val taskRepository = TaskRepository(database.taskDao(), database.taskListDao())

    private val _events = MutableStateFlow<List<CalendarEvent>>(emptyList())
    // Expose raw events optionally, but UI consumes scheduleItems
    val events: StateFlow<List<CalendarEvent>> = _events.asStateFlow()

    // Unified stream of ScheduleItems
    val scheduleItems: StateFlow<List<ScheduleItem>> = combine(
        _events,
        taskRepository.scheduledTasks
    ) { eventsList, tasksList ->
        val items = mutableListOf<ScheduleItem>()
        items.addAll(eventsList)
        // Only include tasks with a date-time in the Schedule view
        items.addAll(tasksList.filter { it.dateTime != null }.map { TaskItemModel(it) })
        // Sort by startTime
        items.sortBy { it.startTime }
        items
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _hasPermission = MutableStateFlow(false)
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()
    
    // Fill event cards preference
    private val _fillEventCards = MutableStateFlow(false)
    val fillEventCards: StateFlow<Boolean> = _fillEventCards.asStateFlow()

    init {
        checkPermissionAndLoad()
    }

    fun checkPermissionAndLoad() {
        val granted = PermissionUtil.isCalendarPermissionGranted(context)
        _hasPermission.value = granted
        if (granted) {
            loadEvents()
        }
    }

    fun loadEvents() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            try {
                // Refresh settings
                val fillCards = settingsManager.getFillEventCards()
                _fillEventCards.value = fillCards
                
                val enabledIds = settingsManager.getEnabledCalendarIds()
                val loadedEvents = calendarManager.getEventsForNextSevenDays(if (enabledIds.isEmpty()) null else enabledIds)
                _events.value = loadedEvents
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // --- Computed States ---

    // 1. Ongoing Events (Happening Now)
    val ongoingEvents: StateFlow<List<ScheduleItem>> = scheduleItems.map { itemList ->
        val currentTime = java.time.LocalDateTime.now()
        itemList.filter { item ->
            !item.isAllDayItem &&
            !item.startTime.isAfter(currentTime) &&
            !item.endTime.isBefore(currentTime)
        }
    }.flowOn(Dispatchers.Default)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. Today's Events (Day View)
    val todayEvents: StateFlow<List<ScheduleItem>> = scheduleItems.map { itemList ->
        val today = java.time.LocalDate.now()
        val startOfToday = today.atStartOfDay()
        val startOfTomorrow = today.plusDays(1).atStartOfDay()
        
        itemList.filter { item ->
            val eventStart = item.startTime
            val eventEnd = item.endTime
            eventStart.isBefore(startOfTomorrow) && eventEnd.isAfter(startOfToday)
        }
    }.flowOn(Dispatchers.Default)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 3. Grouped Schedule Events (Schedule View)
    // Returns a Map of Date -> (AllDayList, TimedList)
    val scheduleGroups: StateFlow<Map<java.time.LocalDate, Pair<List<ScheduleItem>, List<ScheduleItem>>>> = 
        combine(scheduleItems, ongoingEvents) { itemList, ongoing ->
            val today = java.time.LocalDate.now()
            val baseGroups = itemList.filter { it !in ongoing }
                .groupBy { it.startTime.toLocalDate() }
                .mapValues { (_, dayEvents) ->
                    dayEvents.partition { it.isAllDayItem }
                }
                .toMutableMap()
            
            if (!baseGroups.containsKey(today)) {
                baseGroups[today] = emptyList<ScheduleItem>() to emptyList<ScheduleItem>()
            }
            
            baseGroups.toSortedMap()
        }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    
    // 6. Tasks for specific list
    private val _selectedListId = MutableStateFlow<String?>(null)
    val selectedListId: StateFlow<String?> = _selectedListId.asStateFlow()
    
    private val _selectedTask = MutableStateFlow<com.sameerasw.plan.data.local.TaskEntity?>(null)
    val selectedTask: StateFlow<com.sameerasw.plan.data.local.TaskEntity?> = _selectedTask.asStateFlow()

    val allLists: StateFlow<List<com.sameerasw.plan.data.local.TaskListEntity>> = 
        taskRepository.allLists.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasksInSelectedList: StateFlow<List<TaskItemModel>> = combine(
        _selectedListId,
        taskRepository.allTasks
    ) { listId, allTasks ->
        if (listId == null) emptyList()
        else allTasks.filter { it.listId == listId }.map { TaskItemModel(it) }
    }.flowOn(Dispatchers.Default)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSelectedList(listId: String?) {
        _selectedListId.value = listId
    }

    fun selectTask(task: com.sameerasw.plan.data.local.TaskEntity?) {
        _selectedTask.value = task
    }

    fun toggleTaskDone(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val newStatus = if (task.status == TaskStatus.DONE) TaskStatus.PLANNED else TaskStatus.DONE
            taskRepository.updateTask(task.copy(status = newStatus, updatedAt = System.currentTimeMillis()))
        }
    }

    fun createTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepository.createTask(task)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepository.updateTask(task)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepository.deleteTaskSoft(taskId)
        }
    }

    fun createList(title: String) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepository.createList(
                com.sameerasw.plan.data.local.TaskListEntity(
                    title = title,
                    iconResName = "rounded_tasks_24",
                    colorHex = "#848484"
                )
            )
        }
    }

    fun deleteList(listId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepository.deleteListSoft(listId)
        }
    }

    fun onPermissionGranted() {
        checkPermissionAndLoad()
    }
}
