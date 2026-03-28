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
import com.sameerasw.plan.utils.HapticUtil
import com.sameerasw.plan.utils.TimeUtils
import com.sameerasw.plan.utils.getAdjustedEventColor
import com.sameerasw.plan.utils.getCalendarShape

@Composable
fun EventItem(
    event: CalendarEvent,
    onClick: () -> Unit = {},
    isHighlighted: Boolean = false,
    fillEventCards: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val view = androidx.compose.ui.platform.LocalView.current
    val timeFormatter = remember(context) { TimeUtils.getTimeFormatter(context) }
    val isDarkTheme = isSystemInDarkTheme()
    val eventColor = event.color?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
    
    val adjustedColor = remember(eventColor, fillEventCards, isDarkTheme) {
        getAdjustedEventColor(eventColor, fillEventCards, isDarkTheme)
    }

    val isDeclined = event.selfAttendeeStatus == CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED
    val isStrikethrough = isDeclined
    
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
            val shape = getCalendarShape(event.id)
            val indicatorBg = if (isHighlighted) eventColor else if (fillEventCards) contentColor else eventColor
            
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(shape)
                    .background(indicatorBg)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (isStrikethrough) TextDecoration.LineThrough else null
                    ),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = "${event.start.format(timeFormatter)} - ${event.end.format(timeFormatter)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDecoration = if (isStrikethrough) TextDecoration.LineThrough else null
                    ),
                    color = secondaryContentColor
                )
                
                if (!event.location.isNullOrEmpty()) {
                    Text(
                        text = event.location,
                        style = MaterialTheme.typography.bodySmall.copy(
                            textDecoration = if (isStrikethrough) TextDecoration.LineThrough else null
                        ),
                        color = secondaryContentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
