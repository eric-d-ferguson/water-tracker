package dev.ericferguson.watertracker.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import dev.ericferguson.watertracker.data.TimeFormat
import java.time.format.DateTimeFormatter

/** Whether [format] means a 24-hour clock right now, reading the phone's setting for System default. */
@Composable
fun is24Hour(format: TimeFormat): Boolean = format.is24Hour(DateFormat.is24HourFormat(LocalContext.current))

/**
 * A short time formatter (like 7:30 PM or 19:30) for [format], laid out the way the phone's
 * language writes times.
 */
@Composable
fun rememberTimeFormatter(format: TimeFormat): DateTimeFormatter {
    val use24Hour = is24Hour(format)
    val locale = LocalConfiguration.current.locales[0]
    return remember(use24Hour, locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, if (use24Hour) "Hm" else "hm"), locale)
    }
}
