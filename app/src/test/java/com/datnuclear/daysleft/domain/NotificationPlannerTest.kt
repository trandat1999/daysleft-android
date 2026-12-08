package com.datnuclear.daysleft.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class NotificationPlannerTest {
    private val zone: ZoneId = TestCalendars.newYork

    @Test fun dateOnlyReminderFiresAtNine() {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 16, zone = zone)
        val plans = NotificationPlanner.plans(listOf(snapshot("See you", target)), now, zone)
        assertEquals(1, plans.size)
        val parts = plans[0].fireDate.atZone(zone)
        assertEquals(2026, parts.year)
        assertEquals(6, parts.monthValue)
        assertEquals(16, parts.dayOfMonth)
        assertEquals(9, parts.hour)
        assertEquals(0, parts.minute)
        assertEquals("See you", plans[0].title)
    }

    @Test fun missedMorningReminderIsSkipped() {
        val now = TestCalendars.instant(2026, 6, 15, 10, 0, zone)
        val target = TestCalendars.instant(2026, 6, 15, zone = zone)
        val plans = NotificationPlanner.plans(
            listOf(snapshot("Today", target, offsets = listOf(0, 1))),
            now,
            zone,
        )
        assertTrue(plans.isEmpty())
    }

    @Test fun timedReminderKeepsTheEventTime() {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 16, 18, 30, zone)
        val plans = NotificationPlanner.plans(
            listOf(snapshot("Flight", target, includesTime = true, offsets = listOf(0, 1))),
            now,
            zone,
        )
        assertEquals(2, plans.size)
        val earlier = plans[0].fireDate.atZone(zone)
        val later = plans[1].fireDate.atZone(zone)
        assertEquals(15, earlier.dayOfMonth)
        assertEquals(18, earlier.hour)
        assertEquals(30, earlier.minute)
        assertEquals(16, later.dayOfMonth)
        assertEquals(18, later.hour)
        assertEquals(30, later.minute)
    }

    @Test fun plannerKeepsTheNearest64() {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val start = now.atZone(zone).toLocalDate().atStartOfDay(zone)
        val events = (1..70).map { day ->
            snapshot("Day $day", start.plusDays(day.toLong()).toInstant())
        }
        val plans = NotificationPlanner.plans(events, now, zone, limit = 64)
        assertEquals(64, plans.size)
        assertTrue(plans.first().fireDate.isBefore(plans.last().fireDate))
        assertEquals(16, plans[0].fireDate.atZone(zone).dayOfMonth)
    }

    @Test fun repeatingReminderUsesTheNextOccurrence() {
        val now = TestCalendars.instant(2026, 3, 1, 12, 0, zone)
        val original = TestCalendars.instant(2024, 2, 29, zone = zone)
        val plans = NotificationPlanner.plans(
            listOf(snapshot("Birthday", original, repeatRule = RepeatRule.YEARLY)),
            now,
            zone,
        )
        assertEquals(1, plans.size)
        val parts = plans[0].fireDate.atZone(zone)
        assertEquals(2027, parts.year)
        assertEquals(2, parts.monthValue)
        assertEquals(28, parts.dayOfMonth)
        assertEquals(9, parts.hour)
    }

    @Test fun negativeOffsetsAreIgnored() {
        val now = TestCalendars.instant(2026, 6, 15, 8, 0, zone)
        val target = TestCalendars.instant(2026, 6, 16, zone = zone)
        val plans = NotificationPlanner.plans(
            listOf(snapshot("Trip", target, offsets = listOf(-3, 0))),
            now,
            zone,
        )
        assertEquals(1, plans.size)
        assertEquals(0, plans[0].offset)
    }

    @Test fun messageCopyFollowsTheCategoryAndOffset() {
        val body = NotificationPlanner.message(
            lead = "A day for the two of you",
            today = "Today",
            tomorrow = "Tomorrow",
            inWord = "In",
            dayWord = "day",
            daysWord = "days",
            offset = 7,
            title = "Anniversary",
        )
        assertEquals("In 7 days. A day for the two of you: Anniversary.", body)
    }

    private fun snapshot(
        title: String,
        target: java.time.Instant,
        includesTime: Boolean = false,
        repeatRule: RepeatRule = RepeatRule.NONE,
        offsets: List<Int> = listOf(0),
    ) = EventSnapshot(
        id = EventSnapshot.newId(),
        title = title,
        targetDate = target,
        zoneId = zone.id,
        includesTime = includesTime,
        repeatRule = repeatRule,
        notifyOffsets = offsets,
        createdAt = target,
    )
}
