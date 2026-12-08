package com.datnuclear.daysleft.domain

import java.time.Duration
import java.time.Instant
import java.time.Period
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

data class DateMathResult(
    val direction: CountDirection,
    val referenceDate: Instant,
    val totalDays: Int,
    val years: Int,
    val months: Int,
    /** Day remainder after years and months, not the total day count. */
    val componentDays: Int,
    val weeks: Int,
    val hours: Int,
    val minutes: Int,
    val showsLiveTimer: Boolean,
)

/**
 * Day and time arithmetic shared by the app, the widget, and reminders.
 * The rules match Shared/Utilities/DateMath.swift in the iOS app.
 */
object DateMath {
    fun evaluate(
        targetDate: Instant,
        includesTime: Boolean,
        mode: CountMode,
        repeatRule: RepeatRule,
        now: Instant,
        zone: ZoneId,
    ): DateMathResult {
        val occurrence = NextOccurrence.date(targetDate, repeatRule, includesTime, now, zone)
        val anchor = measurementAnchor(targetDate, occurrence, mode, repeatRule)
        val direction = direction(anchor, now, includesTime, mode, repeatRule, zone)
        val reference = if (includesTime) anchor else startOfDay(anchor, zone)
        val current = if (includesTime) now else startOfDay(now, zone)
        val (earlier, later) = when (direction) {
            CountDirection.LEFT -> current to reference
            CountDirection.AGO, CountDirection.SINCE -> reference to current
            CountDirection.TODAY -> current to current
        }
        val parts = breakdown(earlier, later, includesTime, zone)
        val secondsUntilAnchor = Duration.between(now, anchor).seconds
        val liveTimer = includesTime &&
            direction == CountDirection.LEFT &&
            secondsUntilAnchor > 0 &&
            secondsUntilAnchor <= 86_400
        return DateMathResult(
            direction = direction,
            referenceDate = reference,
            totalDays = parts.totalDays,
            years = parts.years,
            months = parts.months,
            componentDays = parts.componentDays,
            weeks = parts.totalDays / 7,
            hours = parts.hours,
            minutes = parts.minutes,
            showsLiveTimer = liveTimer,
        )
    }

    fun evaluate(
        snapshot: EventSnapshot,
        now: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): DateMathResult = evaluate(
        targetDate = snapshot.targetDate,
        includesTime = snapshot.includesTime,
        mode = snapshot.mode,
        repeatRule = snapshot.repeatRule,
        now = now,
        zone = zone,
    )

    /** Fraction of the span from [start] to [end] that has elapsed by [now]. */
    fun progress(start: Instant, end: Instant, now: Instant): Double {
        val span = Duration.between(start, end).toMillis().toDouble()
        if (span <= 0.0) return if (!now.isBefore(end)) 1.0 else 0.0
        return (Duration.between(start, now).toMillis() / span).coerceIn(0.0, 1.0)
    }

    fun startOfDay(instant: Instant, zone: ZoneId): Instant =
        instant.atZone(zone).toLocalDate().atStartOfDay(zone).toInstant()

    private fun measurementAnchor(
        original: Instant,
        occurrence: Instant,
        mode: CountMode,
        repeatRule: RepeatRule,
    ): Instant = when (mode) {
        CountMode.COUNT_UP -> original
        CountMode.COUNTDOWN -> occurrence
        CountMode.AUTO -> if (repeatRule == RepeatRule.NONE) original else occurrence
    }

    private fun direction(
        anchor: Instant,
        now: Instant,
        includesTime: Boolean,
        mode: CountMode,
        repeatRule: RepeatRule,
        zone: ZoneId,
    ): CountDirection {
        val past = when (mode) {
            CountMode.COUNT_UP -> CountDirection.SINCE
            CountMode.COUNTDOWN -> CountDirection.AGO
            CountMode.AUTO -> if (repeatRule == RepeatRule.NONE) CountDirection.SINCE else CountDirection.AGO
        }
        val comparison = if (includesTime) anchor else startOfDay(anchor, zone)
        val current = if (includesTime) now else startOfDay(now, zone)
        return when {
            current.isBefore(comparison) -> CountDirection.LEFT
            current == comparison -> CountDirection.TODAY
            else -> past
        }
    }

    private data class Parts(
        val totalDays: Int,
        val years: Int,
        val months: Int,
        val componentDays: Int,
        val hours: Int,
        val minutes: Int,
    )

    private fun breakdown(earlier: Instant, later: Instant, includesTime: Boolean, zone: ZoneId): Parts {
        val start = earlier.atZone(zone).toLocalDate()
        val end = later.atZone(zone).toLocalDate()
        val totalDays = ChronoUnit.DAYS.between(start, end).toInt()
        if (!includesTime) {
            val period = Period.between(start, end)
            return Parts(totalDays, period.years, period.months, period.days, 0, 0)
        }
        val diff = calendarDifference(earlier.atZone(zone), later.atZone(zone))
        return Parts(totalDays, diff.years, diff.months, diff.days, diff.hours, diff.minutes)
    }

    private data class CalendarDifference(
        val years: Int,
        val months: Int,
        val days: Int,
        val hours: Int,
        val minutes: Int,
    )

    /**
     * Calendar difference, then the leftover clock time. Hours follow the real
     * elapsed duration so a US spring-forward morning is 90 minutes, not the
     * 150 minutes a wall clock would suggest.
     */
    private fun calendarDifference(start: ZonedDateTime, end: ZonedDateTime): CalendarDifference {
        if (end.toInstant().isBefore(start.toInstant())) {
            return CalendarDifference(0, 0, 0, 0, 0)
        }
        var cursor = start
        var years = 0
        while (true) {
            val next = cursor.plusYears(1)
            if (!next.toInstant().isAfter(end.toInstant())) {
                cursor = next
                years += 1
            } else {
                break
            }
        }
        var months = 0
        while (true) {
            val next = cursor.plusMonths(1)
            if (!next.toInstant().isAfter(end.toInstant())) {
                cursor = next
                months += 1
            } else {
                break
            }
        }
        var days = 0
        while (true) {
            val next = cursor.plusDays(1)
            if (!next.toInstant().isAfter(end.toInstant())) {
                cursor = next
                days += 1
            } else {
                break
            }
        }
        val minutesTotal = Duration.between(cursor.toInstant(), end.toInstant()).toMinutes()
        return CalendarDifference(
            years = years,
            months = months,
            days = days,
            hours = (minutesTotal / 60).toInt(),
            minutes = (minutesTotal % 60).toInt(),
        )
    }
}
