package com.datnuclear.daysleft.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkerParameters
import androidx.work.WorkManager
import com.datnuclear.daysleft.MainActivity
import com.datnuclear.daysleft.R
import com.datnuclear.daysleft.data.EventDao
import com.datnuclear.daysleft.data.toSnapshot
import com.datnuclear.daysleft.domain.EventCategory
import com.datnuclear.daysleft.domain.NotificationPlan
import com.datnuclear.daysleft.domain.NotificationPlanner
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.TimeUnit

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val events: EventDao,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        NotificationPresenter.ensureChannel(applicationContext)
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val plans = NotificationPlanner.plans(
            events = events.getAll().map { it.toSnapshot() },
            now = now.minus(Duration.ofHours(18)),
            zone = zone,
        )
        if (NotificationPresenter.canPost(applicationContext)) {
            val store = PostedReminders(applicationContext)
            plans.filter { !it.fireDate.isAfter(now) }.forEach { plan ->
                if (store.markIfNew(plan.identifier)) {
                    NotificationPresenter.show(applicationContext, plan)
                }
            }
        }
        scheduleNext(plans.filter { it.fireDate.isAfter(Instant.now()) }.minByOrNull { it.fireDate })
        return Result.success()
    }

    private fun scheduleNext(next: NotificationPlan?) {
        val workManager = WorkManager.getInstance(applicationContext)
        if (next == null) {
            workManager.cancelUniqueWork(NEXT)
            return
        }
        val delay = Duration.between(Instant.now(), next.fireDate).toMillis().coerceAtLeast(60_000)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        val policy = if (tags.contains(NEXT)) ExistingWorkPolicy.APPEND else ExistingWorkPolicy.REPLACE
        workManager.enqueueUniqueWork(NEXT, policy, request)
    }

    companion object {
        const val NEXT = "daysleft-reminder-next"
    }
}

object NotificationPresenter {
    private const val CHANNEL_ID = "reminders"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        manager.createNotificationChannel(channel)
    }

    fun canPost(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 33) return true
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    fun show(context: Context, plan: NotificationPlan) {
        val allowed = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!allowed) return
        val open = Intent(context, MainActivity::class.java).apply {
            data = android.net.Uri.parse("daysleft://event/${plan.identifier.substringBefore('#')}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context,
            plan.identifier.hashCode(),
            open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_daysleft)
            .setContentTitle(plan.title)
            .setContentText(body(context, plan))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(plan.identifier.hashCode(), notification)
    }

    private fun body(context: Context, plan: NotificationPlan): String {
        val lead = context.getString(
            when (plan.category) {
                EventCategory.LOVE -> R.string.notify_lead_love
                EventCategory.FAMILY -> R.string.notify_lead_family
                EventCategory.SCHOOL -> R.string.notify_lead_school
                EventCategory.TRAVEL -> R.string.notify_lead_travel
                EventCategory.HOLIDAY -> R.string.notify_lead_holiday
                EventCategory.PERSONAL -> R.string.notify_lead_personal
                EventCategory.OTHER -> R.string.notify_lead_other
            },
        )
        return NotificationPlanner.message(
            lead = lead,
            today = context.getString(R.string.notify_today),
            tomorrow = context.getString(R.string.notify_tomorrow),
            inWord = context.getString(R.string.notify_in),
            dayWord = context.getString(R.string.unit_day),
            daysWord = context.getString(R.string.unit_days),
            offset = plan.offset,
            title = plan.eventTitle,
        )
    }
}

class PostedReminders(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("posted_reminders", Context.MODE_PRIVATE)

    fun markIfNew(id: String): Boolean {
        val current = prefs.getStringSet(KEY, emptySet()).orEmpty().toMutableSet()
        if (!current.add(id)) return false
        val trimmed = if (current.size > 300) current.toList().takeLast(300).toSet() else current
        prefs.edit().putStringSet(KEY, trimmed).apply()
        return true
    }

    companion object {
        private const val KEY = "ids"
    }
}
