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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlanViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val calendarManager = CalendarManager(context)
    private val settingsManager = CalendarSettingsManager(context)

    private val _events = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val events: StateFlow<List<CalendarEvent>> = _events.asStateFlow()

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
    val ongoingEvents: StateFlow<List<CalendarEvent>> = _events.map { eventList ->
        val currentTime = java.time.LocalDateTime.now()
        eventList.filter { event ->
            !event.isAllDay &&
            !event.start.isAfter(currentTime) &&
            !event.end.isBefore(currentTime)
        }
    }.flowOn(Dispatchers.Default)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 2. Today's Events (Day View)
    val todayEvents: StateFlow<List<CalendarEvent>> = _events.map { eventList ->
        val today = java.time.LocalDate.now()
        val startOfToday = today.atStartOfDay()
        val startOfTomorrow = today.plusDays(1).atStartOfDay()
        
        eventList.filter { event ->
            val eventStart = event.start
            val eventEnd = event.end
            eventStart.isBefore(startOfTomorrow) && eventEnd.isAfter(startOfToday)
        }
    }.flowOn(Dispatchers.Default)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 3. Grouped Schedule Events (Schedule View)
    // Returns a Map of Date -> (AllDayList, TimedList)
    val scheduleGroups: StateFlow<Map<java.time.LocalDate, Pair<List<CalendarEvent>, List<CalendarEvent>>>> = 
        combine(_events, ongoingEvents) { eventList, ongoing ->
            val today = java.time.LocalDate.now()
            val baseGroups = eventList.filter { it !in ongoing }
                .groupBy { it.start.toLocalDate() }
                .mapValues { (_, dayEvents) ->
                    dayEvents.partition { it.isAllDay }
                }
                .toMutableMap()
            
            if (!baseGroups.containsKey(today)) {
                baseGroups[today] = emptyList<CalendarEvent>() to emptyList<CalendarEvent>()
            }
            
            baseGroups.toSortedMap()
        }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    
    fun onPermissionGranted() {
        checkPermissionAndLoad()
    }
}
