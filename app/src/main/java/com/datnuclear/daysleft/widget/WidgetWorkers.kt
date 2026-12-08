package com.datnuclear.daysleft.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@HiltWorker
class MidnightUpdateWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val refresher: WidgetRefresher,
    private val schedule: WidgetSchedule,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        refresher.refresh()
        schedule.chainNextMidnight()
        schedule.syncFastUpdates()
        schedule.kickReminders()
        return Result.success()
    }
}

@HiltWorker
class FastWidgetWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val refresher: WidgetRefresher,
    private val schedule: WidgetSchedule,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        refresher.refresh()
        schedule.syncFastUpdates()
        return Result.success()
    }
}

@AndroidEntryPoint
class TimeChangeReceiver : BroadcastReceiver() {
    @Inject lateinit var schedule: WidgetSchedule

    override fun onReceive(context: Context, intent: Intent) {
        schedule.onTimeChanged()
    }
}
