package com.sameerasw.plan.ui.models

import androidx.compose.runtime.Immutable
import java.time.LocalDateTime

@Immutable
data class CalendarEvent(
    val id: Long,
    val title: String,
    val description: String?,
    val location: String?,
    val start: LocalDateTime,
    val end: LocalDateTime,
    val isAllDay: Boolean,
    val color: Int?,
    val calendarName: String?,
    val accountName: String?,
    val organizer: String?,
    val selfAttendeeStatus: Int
)
