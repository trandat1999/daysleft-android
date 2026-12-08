package com.datnuclear.daysleft.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [EventEntity::class, WidgetBindingEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class DaysLeftDatabase : RoomDatabase() {
    abstract fun events(): EventDao
    abstract fun widgets(): WidgetBindingDao

    companion object {
        @Volatile private var instance: DaysLeftDatabase? = null

        fun get(context: Context): DaysLeftDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                DaysLeftDatabase::class.java,
                "daysleft.db",
            ).build().also { instance = it }
        }
    }
}
