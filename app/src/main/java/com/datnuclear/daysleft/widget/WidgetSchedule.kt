package com.datnuclear.daysleft.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.datnuclear.daysleft.data.DaysLeftDatabase
import com.datnuclear.daysleft.data.EventChangeSink
import com.datnuclear.daysleft.data.toSnapshot
import com.datnuclear.daysleft.domain.DateMath
import com.datnuclear.daysleft.notifications.ReminderWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetRefresher @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun refresh() {
        withContext(Dispatchers.IO) {
            listOf(SmallGlanceWidget(), MediumGlanceWidget(), LargeGlanceWidget()).forEach { widget ->
                widget.updateAll(context)
            }
        }
    }
}

@Singleton
class EventChangeCoordinator @Inject constructor(
    private val refresher: WidgetRefresher,
    private val schedule: WidgetSchedule,
) : EventChangeSink {
    override suspend fun onEventsChanged() {
        refresher.refresh()
        schedule.onDataChanged()
    }
}

@Singleton
class WidgetSchedule @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: DaysLeftDatabase,
) {
    private val workManager: WorkManager get() = WorkManager.getInstance(context)

    fun ensureClock() {
        val delay = millisUntilJustAfterMidnight(ZoneId.systemDefault(), Instant.now())
        val request = OneTimeWorkRequestBuilder<MidnightUpdateWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(MIDNIGHT, ExistingWorkPolicy.KEEP, request)
        val periodic = PeriodicWorkRequestBuilder<ReminderWorker>(12, TimeUnit.HOURS).build()
        workManager.enqueueUniquePeriodicWork(REMINDER_PERIODIC, ExistingPeriodicWorkPolicy.KEEP, periodic)
    }

    fun onTimeChanged() {
        val delay = millisUntilJustAfterMidnight(ZoneId.systemDefault(), Instant.now())
        val request = OneTimeWorkRequestBuilder<MidnightUpdateWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(MIDNIGHT, ExistingWorkPolicy.REPLACE, request)
        kickReminders()
    }

    suspend fun onDataChanged() {
        kickReminders()
        syncFastUpdates()
    }

    fun kickReminders() {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>().build()
        workManager.enqueueUniqueWork(REMINDER_SOON, ExistingWorkPolicy.REPLACE, request)
    }

    suspend fun syncFastUpdates() {
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val needed = database.events().getAll().map { it.toSnapshot() }.any { event ->
            DateMath.evaluate(event, now, zone).showsLiveTimer
        }
        if (needed) {
            val request = PeriodicWorkRequestBuilder<FastWidgetWorker>(30, TimeUnit.MINUTES).build()
            workManager.enqueueUniquePeriodicWork(FAST, ExistingPeriodicWorkPolicy.KEEP, request)
        } else {
            workManager.cancelUniqueWork(FAST)
        }
    }

    fun chainNextMidnight() {
        val delay = millisUntilJustAfterMidnight(ZoneId.systemDefault(), Instant.now())
        val request = OneTimeWorkRequestBuilder<MidnightUpdateWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(MIDNIGHT, ExistingWorkPolicy.APPEND, request)
    }

    suspend fun boundEventId(glanceId: androidx.glance.GlanceId): String? {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(glanceId)
        return database.widgets().eventId(appWidgetId)
    }

    companion object {
        const val MIDNIGHT = "daysleft-midnight"
        const val FAST = "daysleft-fast-widget"
        const val REMINDER_SOON = "daysleft-reminder-soon"
        const val REMINDER_PERIODIC = "daysleft-reminder-periodic"

        fun millisUntilJustAfterMidnight(zone: ZoneId, now: Instant): Long {
            val next = now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).plusMinutes(1)
            return Duration.between(now, next.toInstant()).toMillis().coerceAtLeast(60_000)
        }
    }
}
