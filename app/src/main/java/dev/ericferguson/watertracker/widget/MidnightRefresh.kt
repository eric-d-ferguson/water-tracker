package dev.ericferguson.watertracker.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.ZonedDateTime

/**
 * Refreshes both widgets just after each local midnight so they reset to the new day.
 *
 * The widgets' updatePeriodMillis can't be relied on for this: its alarm doesn't wake the
 * phone, launchers and standby buckets throttle it, and Glance then defers the update through
 * WorkManager, so the widget could keep showing yesterday's total well into the morning.
 */
object MidnightRefresh {
    const val ACTION_REFRESH = "dev.ericferguson.watertracker.action.MIDNIGHT_REFRESH"

    // A small window needs no exact-alarm permission and still lands within a few minutes of midnight.
    private val WINDOW = Duration.ofMinutes(5)

    fun schedule(context: Context) {
        val triggerMillis = nextMidnight(ZonedDateTime.now()).toInstant().toEpochMilli()
        context.getSystemService(AlarmManager::class.java)
            .setWindow(AlarmManager.RTC_WAKEUP, triggerMillis, WINDOW.toMillis(), refreshIntent(context))
    }

    suspend fun refreshWidgets(context: Context) {
        WaterWidget().updateAll(context)
        GlassWidget().updateAll(context)
    }

    /** The start of the day after [now], in [now]'s zone (DST-aware, as in DayRange). */
    internal fun nextMidnight(now: ZonedDateTime): ZonedDateTime =
        now.toLocalDate().plusDays(1).atStartOfDay(now.zone)

    private fun refreshIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, MidnightRefreshReceiver::class.java).setAction(ACTION_REFRESH),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}

/**
 * Receives the midnight alarm, plus reboots, app updates and clock changes, which clear or
 * invalidate the alarm (and, for clock changes, may have moved us to a different day).
 */
class MidnightRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                MidnightRefresh.schedule(context)
                MidnightRefresh.refreshWidgets(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
