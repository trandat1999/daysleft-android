package com.datnuclear.daysleft

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.datnuclear.daysleft.billing.BillingRepository
import com.datnuclear.daysleft.notifications.NotificationPresenter
import com.datnuclear.daysleft.widget.WidgetSchedule
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class DaysLeftApp : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var billing: BillingRepository
    @Inject lateinit var schedule: WidgetSchedule

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        NotificationPresenter.ensureChannel(this)
        billing.start()
        schedule.ensureClock()
    }
}
