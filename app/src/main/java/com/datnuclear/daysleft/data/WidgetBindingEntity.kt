package com.datnuclear.daysleft.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "widget_bindings")
data class WidgetBindingEntity(
    @PrimaryKey val appWidgetId: Int,
    val eventId: String,
)
