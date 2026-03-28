package com.sameerasw.plan.data

import android.content.ContentUris
import android.content.Context
import android.provider.CalendarContract
import com.sameerasw.plan.ui.models.CalendarEvent
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class CalendarManager(private val context: Context) {

    fun getEventsForNextSevenDays(enabledCalendarIds: Set<Long>? = null): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()
        
        val nowMillis = System.currentTimeMillis()
        val startMillis = nowMillis - (7 * 24 * 60 * 60 * 1000) // Past 7 days
        val endMillis = nowMillis + (14 * 24 * 60 * 60 * 1000) // Future 14 days
        
        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, startMillis)
        ContentUris.appendId(builder, endMillis)
        
        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.DESCRIPTION,
            CalendarContract.Instances.EVENT_LOCATION,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.DISPLAY_COLOR,
            CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
            "account_name",
            "organizer",
            CalendarContract.Instances.SELF_ATTENDEE_STATUS
        )
        
        val cursor = context.contentResolver.query(
            builder.build(),
            projection,
            enabledCalendarIds?.let { "${CalendarContract.Instances.CALENDAR_ID} IN (${it.joinToString(",")})" },
            null,
            CalendarContract.Instances.BEGIN + " ASC"
        )
        
        cursor?.use {
            val idIndex = it.getColumnIndex(CalendarContract.Instances.EVENT_ID)
            val titleIndex = it.getColumnIndex(CalendarContract.Instances.TITLE)
            val descIndex = it.getColumnIndex(CalendarContract.Instances.DESCRIPTION)
            val locIndex = it.getColumnIndex(CalendarContract.Instances.EVENT_LOCATION)
            val beginIndex = it.getColumnIndex(CalendarContract.Instances.BEGIN)
            val endIndex = it.getColumnIndex(CalendarContract.Instances.END)
            val allDayIndex = it.getColumnIndex(CalendarContract.Instances.ALL_DAY)
            val colorIndex = it.getColumnIndex(CalendarContract.Instances.DISPLAY_COLOR)
            val calNameIndex = it.getColumnIndex(CalendarContract.Instances.CALENDAR_DISPLAY_NAME)
            val accountIndex = it.getColumnIndex("account_name")
            val organizerIndex = it.getColumnIndex("organizer")
            val selfAttendeeStatusIndex = it.getColumnIndex(CalendarContract.Instances.SELF_ATTENDEE_STATUS)
            
            while (it.moveToNext()) {
                val begin = it.getLong(beginIndex)
                val end = it.getLong(endIndex)
                
                val isAllDay = it.getInt(allDayIndex) != 0
                val zoneId = if (isAllDay) java.time.ZoneId.of("UTC") else java.time.ZoneId.systemDefault()
                
                events.add(
                    CalendarEvent(
                        id = it.getLong(idIndex),
                        title = it.getString(titleIndex) ?: "No Title",
                        description = it.getString(descIndex),
                        location = it.getString(locIndex),
                        start = LocalDateTime.ofInstant(Instant.ofEpochMilli(begin), zoneId),
                        end = LocalDateTime.ofInstant(Instant.ofEpochMilli(end), zoneId),
                        isAllDay = isAllDay,
                        color = it.getInt(colorIndex),
                        calendarName = it.getString(calNameIndex),
                        accountName = it.getString(accountIndex),
                        organizer = it.getString(organizerIndex),
                        selfAttendeeStatus = it.getInt(selfAttendeeStatusIndex)
                    )
                )
            }
        }
        
        return events
    }

    fun getAvailableCalendars(): Map<String, List<CalendarInfo>> {
        val calendars = mutableMapOf<String, MutableList<CalendarInfo>>()
        
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME,
            CalendarContract.Calendars.CALENDAR_COLOR
        )
        
        val cursor = context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI,
            projection,
            null,
            null,
            null
        )
        
        cursor?.use {
            val idIndex = it.getColumnIndex(CalendarContract.Calendars._ID)
            val nameIndex = it.getColumnIndex(CalendarContract.Calendars.CALENDAR_DISPLAY_NAME)
            val accountIndex = it.getColumnIndex(CalendarContract.Calendars.ACCOUNT_NAME)
            val colorIndex = it.getColumnIndex(CalendarContract.Calendars.CALENDAR_COLOR)
            
            while (it.moveToNext()) {
                val account = it.getString(accountIndex) ?: "Local"
                val info = CalendarInfo(
                    id = it.getLong(idIndex),
                    displayName = it.getString(nameIndex) ?: "Unnamed Calendar",
                    accountName = account,
                    color = it.getInt(colorIndex)
                )
                calendars.getOrPut(account) { mutableListOf() }.add(info)
            }
        }
        
        return calendars
    }

    data class CalendarInfo(
        val id: Long,
        val displayName: String,
        val accountName: String,
        val color: Int
    )
}
