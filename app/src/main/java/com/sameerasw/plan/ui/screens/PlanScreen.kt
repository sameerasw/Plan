package com.sameerasw.plan.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sameerasw.plan.R
import com.sameerasw.plan.ui.components.DaySection
import com.sameerasw.plan.ui.components.cards.CalendarPermissionCard
import com.sameerasw.plan.ui.components.sheets.EventDetailBottomSheet
import com.sameerasw.plan.ui.models.CalendarEvent
import com.sameerasw.plan.ui.models.ScheduleItem
import com.sameerasw.plan.ui.models.TaskItemModel
import com.sameerasw.plan.ui.viewmodels.PlanViewModel
import com.sameerasw.plan.utils.HapticUtil
import com.sameerasw.plan.ui.modifiers.BlurDirection
import com.sameerasw.plan.ui.modifiers.progressiveBlur
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlanScreen(
    viewModel: PlanViewModel = viewModel(),
    onSettingsClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current
    val events by viewModel.scheduleItems.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val hasPermission by viewModel.hasPermission.collectAsState()
    val fillEventCards by viewModel.fillEventCards.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.onPermissionGranted()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (!hasPermission) {
                     viewModel.checkPermissionAndLoad()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val ongoingEvents by viewModel.ongoingEvents.collectAsState()
    val groupedEvents by viewModel.scheduleGroups.collectAsState()
    val todayEvents by viewModel.todayEvents.collectAsState()
    
    val isDarkTheme = isSystemInDarkTheme()

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                return if (available.x != 0f) {
                    Offset(available.x, 0f)
                } else {
                    Offset.Zero
                }
            }
        }
    }

    var selectedItem by remember { mutableStateOf<ScheduleItem?>(null) }

    selectedItem?.let { item ->
        when (item) {
            is CalendarEvent -> {
                EventDetailBottomSheet(
                    event = item,
                    onDismissRequest = { selectedItem = null }
                )
            }
            is TaskItemModel -> {
                // Task Detail Sheet to be implemented in Phase 4.
                // For now, dismiss immediately.
                selectedItem = null
            }
        }
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(groupedEvents) {
        if (!isLoading && events.isNotEmpty()) {
            val today = java.time.LocalDate.now()
            val pastDaysCount = groupedEvents.keys.count { it.isBefore(today) }
            listState.scrollToItem(index = pastDaysCount)
        }
    }
    
    val today = java.time.LocalDate.now()
    val sortedDates = remember(groupedEvents) { groupedEvents.keys.sorted() }
    val pastDates = remember(sortedDates) { sortedDates.filter { it.isBefore(today) } }
    val futureDates = remember(sortedDates) { sortedDates.filter { !it.isBefore(today) } }

    val density = androidx.compose.ui.platform.LocalDensity.current
    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val statusBarHeightPx = with(density) {
        topPadding.toPx()
    }
    val topBlurHeightPx = statusBarHeightPx + with(density) { 64.dp.toPx() }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .progressiveBlur(
                    blurRadius = 40f,
                    height = topBlurHeightPx,
                    direction = BlurDirection.TOP
                ),
            state = listState,
            contentPadding = PaddingValues(
                start = 16.dp, 
                end = 16.dp, 
                top = topPadding + 64.dp,
                bottom = 150.dp // Extra space for FAB/Toolbar
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(pastDates, key = { it }) { date ->
                 val partitioned = groupedEvents[date]!!
                 DaySection(
                    date = date,
                    partitionedEvents = partitioned,
                    fillEventCards = fillEventCards,
                    isDarkTheme = isDarkTheme,
                    onEventClick = { selectedItem = it },
                    onToggleTaskDone = viewModel::toggleTaskDone,
                    nestedScrollConnection = nestedScrollConnection
                 )
            }
        
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) { LoadingIndicator() }
            }
        } else if (!hasPermission) {
             item {
                 Spacer(modifier = Modifier.height(24.dp))
                 CalendarPermissionCard(
                    onGrantClick = {
                        permissionLauncher.launch(android.Manifest.permission.READ_CALENDAR)
                    }
                )
             }
        } else if (events.filter { it !in ongoingEvents }.isEmpty() && !groupedEvents.containsKey(today)) {
             item {
                 Text(
                    text = "No events scheduled",
                    modifier = Modifier.padding(32.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
             }
        } else {
            items(futureDates, key = { it }) { date ->
                 val isToday = date == today
                 val partitioned = if (isToday) {
                     todayEvents.partition { it.isAllDayItem }
                 } else {
                     groupedEvents[date]!!
                 }

                 DaySection(
                    date = date,
                    partitionedEvents = partitioned,
                    fillEventCards = fillEventCards,
                    isDarkTheme = isDarkTheme,
                    onEventClick = { selectedItem = it },
                    onToggleTaskDone = viewModel::toggleTaskDone,
                    nestedScrollConnection = nestedScrollConnection,
                    isToday = isToday
                 )
            }
        }
        
        item { 
            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedIconButton(
                onClick = onSettingsClick,
                modifier = Modifier.padding(bottom = 16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Schedule Settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
             Spacer(modifier = Modifier.height(100.dp))
        }
    }
    
    val visibleDate by remember(pastDates, futureDates, ongoingEvents) {
        derivedStateOf {
            if (!isLoading && events.isNotEmpty()) {
                val firstIndex = listState.firstVisibleItemIndex
                val pastCount = pastDates.size
                
                if (firstIndex < pastCount) {
                    pastDates.getOrNull(firstIndex) ?: today
                } else {
                    val nowSectionCount = if (ongoingEvents.isNotEmpty()) 1 else 0
                    val futureStartIndex = pastCount + nowSectionCount
                    
                    if (firstIndex < futureStartIndex) {
                        today
                    } else {
                        val futureIndex = firstIndex - futureStartIndex
                        futureDates.getOrNull(futureIndex) ?: futureDates.lastOrNull() ?: today
                    }
                }
            } else {
                today
            }
        }
    }

    LaunchedEffect(visibleDate) {
        if (listState.isScrollInProgress) {
            HapticUtil.performUIHaptic(view)
        }
    }

    AnimatedVisibility(
        visible = !isLoading && events.isNotEmpty(),
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = Modifier
            .align(Alignment.TopCenter)
            .statusBarsPadding()
            .padding(top = 8.dp)
            .zIndex(1f)
    ) {
        Surface(
            onClick = {
                val pastDaysCount = groupedEvents.keys.count { it.isBefore(today) }
                scope.launch {
                    listState.animateScrollToItem(index = pastDaysCount)
                }
            },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
        ) {
             Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
             ) {
                val icon = when {
                    visibleDate.isBefore(today) -> Icons.Rounded.KeyboardArrowDown
                    visibleDate.isAfter(today) -> Icons.Rounded.KeyboardArrowUp
                    else -> Icons.Rounded.Today
                }
                
                AnimatedContent(
                    targetState = icon,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "IconAnimation"
                ) { targetIcon ->
                    Icon(
                        imageVector = targetIcon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(24.dp)
                            .padding(end = 4.dp)
                    )
                }
                
                Spacer(modifier = Modifier.size(4.dp))

                AnimatedContent(
                    targetState = visibleDate,
                    transitionSpec = {
                        if (targetState.isAfter(initialState)) {
                            (slideInVertically { height -> height } + 
                             fadeIn()).togetherWith(
                                slideOutVertically { height -> -height } + 
                                fadeOut())
                        } else {
                            (slideInVertically { height -> -height } + 
                             fadeIn()).togetherWith(
                                slideOutVertically { height -> height } + 
                                fadeOut())
                        }
                    },
                    label = "DateAnimation"
                ) { date ->
                    val dateString = remember(date) {
                        date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))
                    }
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
             }
        }
    }
    }
}
