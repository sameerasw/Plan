package com.sameerasw.plan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sameerasw.plan.data.CalendarManager
import com.sameerasw.plan.data.CalendarSettingsManager
import com.sameerasw.plan.ui.components.RoundedCardContainer
import com.sameerasw.plan.utils.getCalendarShape

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlanSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val calendarManager = remember { CalendarManager(context) }
    val settingsManager = remember { CalendarSettingsManager(context) }

    var calendarsByAccount by remember {
        mutableStateOf<Map<String, List<CalendarManager.CalendarInfo>>>(
            emptyMap()
        )
    }
    var enabledIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val available = calendarManager.getAvailableCalendars()
            calendarsByAccount = available

            val allIds = available.values.flatten().map { it.id }
            settingsManager.initializeIfFirstTime(allIds)
            enabledIds = settingsManager.getEnabledCalendarIds()
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Schedule Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator()
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoundedCardContainer {
                        var fillEventCards by remember { mutableStateOf(settingsManager.getFillEventCards()) }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.extraSmall,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceBright
                            ),
                            onClick = {
                                fillEventCards = !fillEventCards
                                settingsManager.setFillEventCards(fillEventCards)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Fill Event Cards",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Show solid colors on calendar event cards",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = fillEventCards,
                                    onCheckedChange = {
                                        fillEventCards = it
                                        settingsManager.setFillEventCards(it)
                                    }
                                )
                            }
                        }
                    }
                }

                if (calendarsByAccount.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No calendars found")
                    }
                } else {
                    calendarsByAccount.forEach { (account, calendars) ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = account,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 16.dp)
                            )

                            RoundedCardContainer {
                                calendars.forEach { calendar ->
                                    val isChecked = enabledIds.contains(calendar.id)
                                    CalendarSettingItem(
                                        calendar = calendar,
                                        isChecked = isChecked,
                                        onCheckedChange = { enabled ->
                                            val newSet =
                                                if (enabled) enabledIds + calendar.id else enabledIds - calendar.id
                                            enabledIds = newSet
                                            settingsManager.updateEnabledCalendarIds(newSet)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarSettingItem(
    calendar: CalendarManager.CalendarInfo,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraSmall,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceBright
        ),
        onClick = { onCheckedChange(!isChecked) }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val shape = getCalendarShape(calendar.id)
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(shape)
                    .background(Color(calendar.color))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = calendar.displayName,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Medium
            )

            Checkbox(
                checked = isChecked,
                onCheckedChange = null
            )
        }
    }
}
