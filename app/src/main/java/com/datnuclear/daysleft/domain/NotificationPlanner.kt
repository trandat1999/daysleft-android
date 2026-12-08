package com.datnuclear.daysleft.domain

import java.time.Instant
import java.time.ZoneId

data class NotificationPlan(
    val identifier: String,
    val fireDate: Instant,
    val title: String,
    val category: EventCategory,
    val offset: Int,
    val eventTitle: String,
)

object NotificationPlanner {
    /**
     * Nearest future reminders. Repeating events are scheduled for the next
     * occurrence only. The cap mirrors the practical batch we are willing to
     * track; Android does not have iOS's hard 64-pending limit, but keeping
     * the nearest set avoids a huge queue.
     */
    fun plans(
        events: List<EventSnapshot>,
        now: Instant,
        zone: ZoneId,
        limit: Int = 64,
    ): List<NotificationPlan> {
        val plans = mutableListOf<NotificationPlan>()
        for (event in events) {
            val occurrence = NextOccurrence.date(
                original = event.targetDate,
                rule = event.repeatRule,
                includesTime = event.includesTime,
                now = now,
                zone = zone,
            )
            val offsets = event.notifyOffsets.filter { it >= 0 }.toSet()
            for (offset in offsets) {
                val fireDate = fireDate(occurrence, offset, event.includesTime, zone) ?: continue
                if (!fireDate.isAfter(now)) continue
                val title = event.emoji?.takeIf { it.isNotBlank() }?.let { "$it ${event.title}" } ?: event.title
                plans += NotificationPlan(
                    identifier = "${event.id}#$offset#${occurrence.epochSecond}",
                    fireDate = fireDate,
                    title = title,
                    category = event.category,
                    offset = offset,
                    eventTitle = event.title,
                )
            }
        }
        return plans.sortedBy { it.fireDate }.take(limit.coerceAtLeast(0))
    }

    fun fireDate(occurrence: Instant, offset: Int, includesTime: Boolean, zone: ZoneId): Instant? {
        val shifted = occurrence.atZone(zone).minusDays(offset.toLong())
        if (includesTime) return shifted.toInstant()
        return shifted.toLocalDate().atTime(9, 0).atZone(zone).toInstant()
    }

    fun message(
        lead: String,
        today: String,
        tomorrow: String,
        inWord: String,
        dayWord: String,
        daysWord: String,
        offset: Int,
        title: String,
    ): String = when (offset) {
        0 -> "$today. $lead: $title."
        1 -> "$tomorrow. $lead: $title."
        else -> {
            val unit = if (offset == 1) dayWord else daysWord
            "$inWord $offset $unit. $lead: $title."
        }
    }
}
