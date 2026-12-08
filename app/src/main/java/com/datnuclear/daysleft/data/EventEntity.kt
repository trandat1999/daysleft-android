package com.datnuclear.daysleft.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.datnuclear.daysleft.domain.CountMode
import com.datnuclear.daysleft.domain.EventCategory
import com.datnuclear.daysleft.domain.EventSnapshot
import com.datnuclear.daysleft.domain.RepeatRule
import java.time.Instant

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetDateEpochMillis: Long,
    val zoneId: String,
    val includesTime: Boolean,
    val mode: String,
    val category: String,
    val emoji: String?,
    val themeId: String,
    val backgroundImagePath: String?,
    val repeatRule: String,
    val notifyOffsets: List<Int>,
    val isPinned: Boolean,
    val sortOrder: Int,
    val createdAtEpochMillis: Long,
)

fun EventEntity.toSnapshot(): EventSnapshot = EventSnapshot(
    id = id,
    title = title,
    targetDate = Instant.ofEpochMilli(targetDateEpochMillis),
    zoneId = zoneId,
    includesTime = includesTime,
    mode = CountMode.fromKey(mode),
    category = EventCategory.fromKey(category),
    emoji = emoji,
    themeId = themeId,
    backgroundImagePath = backgroundImagePath,
    repeatRule = RepeatRule.fromKey(repeatRule),
    notifyOffsets = notifyOffsets,
    isPinned = isPinned,
    sortOrder = sortOrder,
    createdAt = Instant.ofEpochMilli(createdAtEpochMillis),
)

fun EventSnapshot.toEntity(): EventEntity = EventEntity(
    id = id,
    title = title,
    targetDateEpochMillis = targetDate.toEpochMilli(),
    zoneId = zoneId,
    includesTime = includesTime,
    mode = mode.storageKey,
    category = category.storageKey,
    emoji = emoji,
    themeId = themeId,
    backgroundImagePath = backgroundImagePath,
    repeatRule = repeatRule.storageKey,
    notifyOffsets = notifyOffsets,
    isPinned = isPinned,
    sortOrder = sortOrder,
    createdAtEpochMillis = createdAt.toEpochMilli(),
)
