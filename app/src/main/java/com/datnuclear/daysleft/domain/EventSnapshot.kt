package com.datnuclear.daysleft.domain

import java.time.Instant
import java.util.UUID

/** Value type shared by the app, widgets, and notifications. */
data class EventSnapshot(
    val id: String,
    val title: String,
    val targetDate: Instant,
    val zoneId: String,
    val includesTime: Boolean = false,
    val mode: CountMode = CountMode.AUTO,
    val category: EventCategory = EventCategory.PERSONAL,
    val emoji: String? = null,
    val themeId: String = Theme.DEFAULT_ID,
    val backgroundImagePath: String? = null,
    val repeatRule: RepeatRule = RepeatRule.NONE,
    val notifyOffsets: List<Int> = listOf(1, 0),
    val isPinned: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Instant = Instant.now(),
) {
    companion object {
        fun newId(): String = UUID.randomUUID().toString()
    }
}
