package com.datnuclear.daysleft.domain

import java.time.Instant
import java.time.ZoneId

object EventSorting {
    fun nearestFirst(
        events: List<EventSnapshot>,
        now: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<EventSnapshot> = events.sortedWith { lhs, rhs ->
        if (lhs.isPinned != rhs.isPinned) {
            return@sortedWith if (lhs.isPinned) -1 else 1
        }
        val left = DateMath.evaluate(lhs, now, zone)
        val right = DateMath.evaluate(rhs, now, zone)
        if (left.totalDays != right.totalDays) {
            return@sortedWith left.totalDays.compareTo(right.totalDays)
        }
        val titleOrder = lhs.title.compareTo(rhs.title, ignoreCase = true)
        if (titleOrder != 0) {
            return@sortedWith titleOrder
        }
        lhs.id.compareTo(rhs.id)
    }
}
