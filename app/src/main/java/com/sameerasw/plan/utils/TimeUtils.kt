package com.sameerasw.plan.utils

import android.content.Context
import android.text.format.DateFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeUtils {
    fun getTimeFormatter(context: Context): DateTimeFormatter {
        val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
        return DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
    }

    fun getDateTimeFormatter(context: Context): DateTimeFormatter {
        val timePattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
        val pattern = "EEEE, d MMMM yyyy \u00B7 $timePattern"
        return DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
    }
}
