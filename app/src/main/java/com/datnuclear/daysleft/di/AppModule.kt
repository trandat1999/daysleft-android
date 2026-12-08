package com.datnuclear.daysleft.di

import android.content.Context
import com.datnuclear.daysleft.data.DaysLeftDatabase
import com.datnuclear.daysleft.data.EventChangeSink
import com.datnuclear.daysleft.data.EventDao
import com.datnuclear.daysleft.data.WidgetBindingDao
import com.datnuclear.daysleft.widget.EventChangeCoordinator
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): DaysLeftDatabase = DaysLeftDatabase.get(context)

    @Provides
    fun events(database: DaysLeftDatabase): EventDao = database.events()

    @Provides
    fun widgets(database: DaysLeftDatabase): WidgetBindingDao = database.widgets()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ChangeModule {
    @Binds
    @Singleton
    abstract fun bindChanges(impl: EventChangeCoordinator): EventChangeSink
}
