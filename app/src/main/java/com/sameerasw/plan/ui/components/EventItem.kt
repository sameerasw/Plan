package com.sameerasw.plan.ui.components

import android.provider.CalendarContract
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sameerasw.plan.ui.models.CalendarEvent
import com.sameerasw.plan.ui.models.ScheduleItem
import com.sameerasw.plan.ui.models.TaskItemModel
import com.sameerasw.plan.data.local.TaskStatus
import com.sameerasw.plan.data.local.TaskPriority
import androidx.compose.material3.Checkbox
import com.sameerasw.plan.data.local.TaskEntity
import com.sameerasw.plan.utils.HapticUtil
import com.sameerasw.plan.utils.TimeUtils
import com.sameerasw.plan.utils.getAdjustedEventColor
import com.sameerasw.plan.utils.getCalendarShape

@Composable
fun EventItem(
    item: ScheduleItem,
    onClick: () -> Unit = {},
    onToggleTaskDone: (TaskEntity) -> Unit = {},
    isHighlighted: Boolean = false,
    fillEventCards: Boolean = false,
    showIndicator: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val view = androidx.compose.ui.platform.LocalView.current
    val timeFormatter = remember(context) { TimeUtils.getTimeFormatter(context) }
    val isDarkTheme = isSystemInDarkTheme()
    
    val isTask = item is TaskItemModel
    val taskEntity = (item as? TaskItemModel)?.task
    val calendarEvent = item as? CalendarEvent

    val eventColor = item.itemColor?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
    
    val adjustedColor = remember(eventColor, fillEventCards, isDarkTheme) {
        getAdjustedEventColor(eventColor, fillEventCards, isDarkTheme)
    }

    val isDeclined = calendarEvent?.selfAttendeeStatus == CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED
    val isTaskDone = taskEntity?.status == TaskStatus.DONE
    val isStrikethrough = isDeclined || isTaskDone
    
    val containerColor = when {
        isHighlighted -> MaterialTheme.colorScheme.primary
        fillEventCards -> adjustedColor
        else -> MaterialTheme.colorScheme.surfaceBright
    }
    
    val contentColor = when {
        isHighlighted -> MaterialTheme.colorScheme.onPrimary
        fillEventCards -> {
            if (adjustedColor.luminance() > 0.5f) Color.Black else Color.White
        }
        else -> MaterialTheme.colorScheme.onSurface
    }
    
    val secondaryContentColor = contentColor.copy(alpha = 0.8f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                HapticUtil.performUIHaptic(view)
                onClick()
            },
        shape = MaterialTheme.shapes.extraSmall,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showIndicator) {
                val shape = getCalendarShape(item.itemId.hashCode().toLong())
                val indicatorBg = if (isHighlighted) eventColor else if (fillEventCards) contentColor else eventColor
                
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(shape)
                        .background(indicatorBg)
                ) {
                    if (isTask && taskEntity != null) {
                        val priorityColor = when (taskEntity.priority) {
                            TaskPriority.MUST_DO -> Color.Red
                            TaskPriority.SHOULD_DO -> Color.Yellow
                            TaskPriority.WILL_DO -> Color.Green
                        }
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(priorityColor)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.itemTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (isStrikethrough) TextDecoration.LineThrough else null
                    ),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                if (!isTask || taskEntity?.dateTime != null) {
                    val timeText = if (isTask) {
                        item.startTime.format(timeFormatter)
                    } else {
                        "${item.startTime.format(timeFormatter)} - ${item.endTime.format(timeFormatter)}"
                    }
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            textDecoration = if (isStrikethrough) TextDecoration.LineThrough else null
                        ),
                        color = secondaryContentColor
                    )
                }
                
                if (!item.itemLocation.isNullOrEmpty()) {
                    Text(
                        text = item.itemLocation!!,
                        style = MaterialTheme.typography.bodySmall.copy(
                            textDecoration = if (isStrikethrough) TextDecoration.LineThrough else null
                        ),
                        color = secondaryContentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            if (isTask && taskEntity != null) {
                Spacer(modifier = Modifier.width(16.dp))
                Checkbox(
                    checked = isTaskDone,
                    onCheckedChange = { 
                        HapticUtil.performVirtualKeyHaptic(view)
                        onToggleTaskDone(taskEntity)
                    }
                )
            }
        }
    }
}
