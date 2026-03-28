package com.sameerasw.plan.data

import android.content.Context
import android.content.SharedPreferences

class CalendarSettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("calendar_settings", Context.MODE_PRIVATE)

    fun isCalendarEnabled(calendarId: Long): Boolean {
        return prefs.getBoolean("calendar_$calendarId", true)
    }

    fun setCalendarEnabled(calendarId: Long, enabled: Boolean) {
        prefs.edit().putBoolean("calendar_$calendarId", enabled).apply()
    }

    fun getEnabledCalendarIds(): Set<Long> {
        return prefs.getStringSet("enabled_ids", null)?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()
    }
    
    fun updateEnabledCalendarIds(ids: Set<Long>) {
        prefs.edit().putStringSet("enabled_ids", ids.map { it.toString() }.toSet()).apply()
    }
    
    fun initializeIfFirstTime(availableIds: List<Long>) {
        if (!prefs.contains("enabled_ids")) {
            updateEnabledCalendarIds(availableIds.toSet())
        }
    }

    fun getFillEventCards(): Boolean {
        return prefs.getBoolean("fill_event_cards", false)
    }

    fun setFillEventCards(fill: Boolean) {
        prefs.edit().putBoolean("fill_event_cards", fill).apply()
    }
}
