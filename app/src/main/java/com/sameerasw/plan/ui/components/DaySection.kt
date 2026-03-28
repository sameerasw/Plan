package com.sameerasw.plan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sameerasw.plan.R
import com.sameerasw.plan.ui.models.ScheduleItem
import com.sameerasw.plan.utils.HapticUtil
import com.sameerasw.plan.utils.getAdjustedEventColor
import com.sameerasw.plan.utils.getCalendarShape
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun DaySection(
    date: LocalDate,
    partitionedEvents: Pair<List<ScheduleItem>, List<ScheduleItem>>,
    fillEventCards: Boolean,
    isDarkTheme: Boolean,
    onEventClick: (ScheduleItem) -> Unit,
    onToggleTaskDone: (com.sameerasw.plan.data.local.TaskEntity) -> Unit = {},
    nestedScrollConnection: NestedScrollConnection,
    isToday: Boolean = false
) {
    val (allDayEvents, timedEvents) = partitionedEvents
    val currentTime = LocalDateTime.now()
    val view = LocalView.current
    
    val (doneEvents, notDoneEvents) = if (isToday) {
        timedEvents.partition { it.endTime.isBefore(currentTime) }
    } else {
        emptyList<ScheduleItem>() to timedEvents
    }

    val (ongoingEvents, futureEvents) = if (isToday) {
        notDoneEvents.partition { !it.startTime.isAfter(currentTime) && !it.endTime.isBefore(currentTime) }
    } else {
        emptyList<ScheduleItem>() to notDoneEvents
    }

    val dayTitle = when {
        date == LocalDate.now() -> stringResource(R.string.today)
        date == LocalDate.now().plusDays(1) -> stringResource(R.string.tomorrow)
        else -> date.format(DateTimeFormatter.ofPattern("EEEE, d MMM"))
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = dayTitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        
        if (allDayEvents.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .nestedScroll(nestedScrollConnection)
                    .clip(RoundedCornerShape(48.dp)),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                items(allDayEvents, key = { it.itemId }) { event ->
                    val eventColor = event.itemColor?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
                    val adjustedColor = getAdjustedEventColor(eventColor, fillEventCards, isDarkTheme)
                    val contentColor = if (fillEventCards) {
                        if (adjustedColor.luminance() > 0.5f) Color.Black else Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                    
                    AssistChip(
                        onClick = { 
                            HapticUtil.performUIHaptic(view)
                            onEventClick(event) 
                        },
                        label = { Text(event.itemTitle) },
                        leadingIcon = {
                            val shape = getCalendarShape(event.itemId.hashCode().toLong())
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(shape)
                                    .background(if (fillEventCards) contentColor else eventColor)
                            )
                        },
                        colors = if (fillEventCards) {
                            AssistChipDefaults.assistChipColors(
                                containerColor = adjustedColor,
                                labelColor = contentColor,
                                leadingIconContentColor = contentColor
                            )
                        } else {
                            AssistChipDefaults.assistChipColors()
                        },
                        border = if (fillEventCards) null else AssistChipDefaults.assistChipBorder(enabled = true),
                        shape = MaterialTheme.shapes.large
                    )
                }
            }
             Spacer(modifier = Modifier.height(8.dp))
        }
        
        if (isToday) {
            if (doneEvents.isNotEmpty()) {
                RoundedCardContainer {
                    doneEvents.forEach { event ->
                        EventItem(
                            item = event,
                            onClick = { onEventClick(event) },
                            onToggleTaskDone = onToggleTaskDone,
                            fillEventCards = fillEventCards
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            NowDivider()
            Spacer(modifier = Modifier.height(16.dp))

            if (ongoingEvents.isNotEmpty()) {
                GlowingContainer {
                    RoundedCardContainer {
                        ongoingEvents.forEach { event ->
                            EventItem(
                                item = event,
                                onClick = { onEventClick(event) },
                                onToggleTaskDone = onToggleTaskDone,
                                isHighlighted = true,
                                fillEventCards = fillEventCards
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (futureEvents.isNotEmpty()) {
                RoundedCardContainer {
                    futureEvents.forEach { event ->
                        EventItem(
                            item = event,
                            onClick = { onEventClick(event) },
                            onToggleTaskDone = onToggleTaskDone,
                            fillEventCards = fillEventCards
                        )
                    }
                }
            } else if (doneEvents.isEmpty() && ongoingEvents.isEmpty()) {
                RoundedCardContainer {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraSmall,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceBright)
                    ) {
                        Box(
                            modifier = Modifier
                               .fillMaxWidth()
                               .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Nothing else today",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            if (timedEvents.isNotEmpty()) {
                RoundedCardContainer {
                    timedEvents.forEach { event ->
                        EventItem(
                            item = event,
                            onClick = { onEventClick(event) },
                            onToggleTaskDone = onToggleTaskDone,
                            fillEventCards = fillEventCards
                        )
                    }
                }
            }
        }
    }
}
