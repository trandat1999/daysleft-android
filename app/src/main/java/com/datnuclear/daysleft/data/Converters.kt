package com.datnuclear.daysleft.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromOffsets(value: List<Int>): String = value.joinToString(",")

    @TypeConverter
    fun toOffsets(value: String): List<Int> =
        value.split(",").mapNotNull { it.trim().toIntOrNull() }
}
