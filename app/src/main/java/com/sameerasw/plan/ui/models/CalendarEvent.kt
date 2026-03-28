package com.sameerasw.plan.ui.models

import androidx.compose.runtime.Immutable
import com.sameerasw.plan.data.local.TaskEntity
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

@Immutable
sealed interface ScheduleItem {
    val itemId: String
    val itemTitle: String
    val startTime: LocalDateTime
    val endTime: LocalDateTime
    val isAllDayItem: Boolean
    val itemColor: Int?
    val itemLocation: String?
}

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
) : ScheduleItem {
    override val itemId: String get() = "cal_$id"
    override val itemTitle: String get() = title
    override val startTime: LocalDateTime get() = start
    override val endTime: LocalDateTime get() = end
    override val isAllDayItem: Boolean get() = isAllDay
    override val itemColor: Int? get() = color
    override val itemLocation: String? get() = location
}

@Immutable
data class TaskItemModel(
    val task: TaskEntity
) : ScheduleItem {
    override val itemId: String get() = "task_${task.id}"
    override val itemTitle: String get() = task.title
    override val startTime: LocalDateTime get() = task.dateTime?.let {
        LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.systemDefault())
    } ?: LocalDateTime.of(1970, 1, 1, 0, 0)
    
    override val endTime: LocalDateTime get() = startTime
    override val isAllDayItem: Boolean get() = task.dateTime == null
    override val itemColor: Int? get() = null
    override val itemLocation: String? get() = null
}
