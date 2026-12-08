package com.datnuclear.daysleft.domain

import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Next time an event occurs. A non-repeating event keeps its original date,
 * even after that date has passed.
 *
 * Yearly February 29 moves to February 28 in a non-leap year. Monthly dates
 * that do not exist (31 January to February) clamp to the last valid day.
 * Mirrors the iOS NextOccurrence implementation.
 */
object NextOccurrence {
    fun date(
        original: Instant,
        rule: RepeatRule,
        includesTime: Boolean,
        now: Instant,
        zone: ZoneId,
    ): Instant = when (rule) {
        RepeatRule.NONE -> normalized(original, includesTime, zone)
        RepeatRule.YEARLY -> nextYearly(original, includesTime, now, zone)
        RepeatRule.MONTHLY -> nextMonthly(original, includesTime, now, zone)
    }

    private fun nextYearly(
        original: Instant,
        includesTime: Boolean,
        now: Instant,
        zone: ZoneId,
    ): Instant {
        val parts = original.atZone(zone)
        val startYear = parts.year
        val endYear = maxOf(startYear, now.atZone(zone).year) + 1
        val boundary = normalized(original, includesTime, zone)
        val threshold = if (includesTime) now else DateMath.startOfDay(now, zone)
        val hour = if (includesTime) parts.hour else 0
        val minute = if (includesTime) parts.minute else 0

        for (year in startYear..endYear) {
            val candidate = build(year, parts.monthValue, parts.dayOfMonth, hour, minute, includesTime, zone)
            if (!candidate.isBefore(boundary) && !candidate.isBefore(threshold)) {
                return candidate
            }
        }
        return build(endYear + 1, parts.monthValue, parts.dayOfMonth, hour, minute, includesTime, zone)
    }

    private fun nextMonthly(
        original: Instant,
        includesTime: Boolean,
        now: Instant,
        zone: ZoneId,
    ): Instant {
        val parts = original.atZone(zone)
        var year = parts.year
        var month = parts.monthValue
        val boundary = normalized(original, includesTime, zone)
        val threshold = if (includesTime) now else DateMath.startOfDay(now, zone)
        val hour = if (includesTime) parts.hour else 0
        val minute = if (includesTime) parts.minute else 0
        val day = parts.dayOfMonth

        repeat(600) {
            val candidate = build(year, month, day, hour, minute, includesTime, zone)
            if (!candidate.isBefore(boundary) && !candidate.isBefore(threshold)) {
                return candidate
            }
            month += 1
            if (month > 12) {
                month = 1
                year += 1
            }
        }
        return boundary
    }

    private fun normalized(instant: Instant, includesTime: Boolean, zone: ZoneId): Instant =
        if (includesTime) instant else DateMath.startOfDay(instant, zone)

    /**
     * Builds a date, clamping the day downward until the calendar accepts it.
     * February 29 on a common year therefore becomes February 28, not March 1.
     */
    private fun build(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        includesTime: Boolean,
        zone: ZoneId,
    ): Instant {
        var currentDay = day
        while (currentDay >= 1) {
            val date = try {
                LocalDate.of(year, month, currentDay)
            } catch (_: DateTimeException) {
                currentDay -= 1
                continue
            }
            val local = LocalDateTime.of(date, LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59)))
            val zoned = ZonedDateTime.ofLocal(local, zone, null)
            if (zoned.year == year && zoned.monthValue == month && zoned.dayOfMonth == currentDay) {
                val chosen = if (includesTime) zoned else date.atStartOfDay(zone)
                return chosen.toInstant()
            }
            currentDay -= 1
        }
        return LocalDate.of(year, month.coerceIn(1, 12), 1).atStartOfDay(zone).toInstant()
    }
}
