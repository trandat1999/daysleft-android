package com.datnuclear.daysleft.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.abs

class DateMathTest {
    private val zone = TestCalendars.newYork

    @Test fun dateOnlySameDayIsToday() {
        val now = TestCalendars.instant(2026, 6, 15, 15, 0, zone)
        val target = TestCalendars.instant(2026, 6, 15, zone = zone)
        val result = evaluate(target, now)
        assertEquals(CountDirection.TODAY, result.direction)
        assertEquals(0, result.totalDays)
        assertFalse(result.showsLiveTimer)
    }

    @Test fun dateOnlyTenDaysLeft() {
        val now = TestCalendars.instant(2026, 6, 1, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 11, zone = zone)
        val result = evaluate(target, now)
        assertEquals(CountDirection.LEFT, result.direction)
        assertEquals(10, result.totalDays)
    }

    @Test fun dateOnlyTenDaysAgo() {
        val now = TestCalendars.instant(2026, 6, 11, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 1, zone = zone)
        val result = evaluate(target, now)
        assertEquals(CountDirection.AGO, result.direction)
        assertEquals(10, result.totalDays)
    }

    @Test fun midnightBoundaryIsStillOneCalendarDay() {
        val now = TestCalendars.instant(2026, 6, 14, 23, 30, zone)
        val target = TestCalendars.instant(2026, 6, 15, zone = zone)
        val result = evaluate(target, now)
        assertEquals(CountDirection.LEFT, result.direction)
        assertEquals(1, result.totalDays)
        assertEquals(0, result.hours)
    }

    @Test fun justAfterMidnightOnTheEventDayIsToday() {
        val now = TestCalendars.instant(2026, 6, 15, 0, 10, zone)
        val target = TestCalendars.instant(2026, 6, 15, zone = zone)
        val result = evaluate(target, now)
        assertEquals(CountDirection.TODAY, result.direction)
        assertEquals(0, result.totalDays)
    }

    @Test fun springForwardDoesNotSkipACalendarDay() {
        val march7 = TestCalendars.instant(2026, 3, 7, 12, 0, zone)
        val march8 = TestCalendars.instant(2026, 3, 8, zone = zone)
        val march8Noon = TestCalendars.instant(2026, 3, 8, 12, 0, zone)
        val march9 = TestCalendars.instant(2026, 3, 9, zone = zone)
        assertEquals(1, evaluate(march8, march7).totalDays)
        assertEquals(1, evaluate(march9, march8Noon).totalDays)
        assertEquals(2, evaluate(march9, march7).totalDays)
    }

    @Test fun fallBackDoesNotDoubleACalendarDay() {
        val october31 = TestCalendars.instant(2026, 10, 31, 12, 0, zone)
        val november1 = TestCalendars.instant(2026, 11, 1, 12, 0, zone)
        val november2 = TestCalendars.instant(2026, 11, 2, zone = zone)
        assertEquals(1, evaluate(november2, november1).totalDays)
        assertEquals(2, evaluate(november2, october31).totalDays)
    }

    @Test fun timedHoursStayConsistentAcrossSpringForward() {
        val now = TestCalendars.instant(2026, 3, 8, 1, 30, zone)
        val target = TestCalendars.instant(2026, 3, 8, 4, 0, zone)
        val result = evaluate(target, now, includesTime = true)
        assertTrue(abs(Duration.between(now, target).seconds - 5_400) < 1)
        assertEquals(0, result.totalDays)
        assertEquals(1, result.hours)
        assertEquals(30, result.minutes)
        assertTrue(result.showsLiveTimer)
        assertEquals(CountDirection.LEFT, result.direction)
    }

    @Test fun leapDayNextYearClampsToFebruary28() {
        val original = TestCalendars.instant(2024, 2, 29, zone = zone)
        val now = TestCalendars.instant(2024, 3, 1, 9, 0, zone)
        val result = evaluate(original, now, repeatRule = RepeatRule.YEARLY)
        val parts = result.referenceDate.atZone(zone)
        assertEquals(2025, parts.year)
        assertEquals(2, parts.monthValue)
        assertEquals(28, parts.dayOfMonth)
        assertEquals(CountDirection.LEFT, result.direction)
    }

    @Test fun leapDayReturnsItselfOnThatDay() {
        val original = TestCalendars.instant(2024, 2, 29, zone = zone)
        val now = TestCalendars.instant(2024, 2, 29, 10, 0, zone)
        val result = evaluate(original, now, repeatRule = RepeatRule.YEARLY)
        val parts = result.referenceDate.atZone(zone)
        assertEquals(2024, parts.year)
        assertEquals(2, parts.monthValue)
        assertEquals(29, parts.dayOfMonth)
        assertEquals(CountDirection.TODAY, result.direction)
    }

    @Test fun leapDayReturnsFebruary29InTheNextLeapYear() {
        val original = TestCalendars.instant(2024, 2, 29, zone = zone)
        val now = TestCalendars.instant(2028, 1, 1, 8, 0, zone)
        val result = evaluate(original, now, repeatRule = RepeatRule.YEARLY)
        val parts = result.referenceDate.atZone(zone)
        assertEquals(2028, parts.year)
        assertEquals(2, parts.monthValue)
        assertEquals(29, parts.dayOfMonth)
    }

    @Test fun futureOriginalYearlyDoesNotJumpBackward() {
        val original = TestCalendars.instant(2027, 12, 31, zone = zone)
        val now = TestCalendars.instant(2026, 6, 1, 12, 0, zone)
        val result = evaluate(original, now, repeatRule = RepeatRule.YEARLY)
        val parts = result.referenceDate.atZone(zone)
        assertEquals(2027, parts.year)
        assertEquals(12, parts.monthValue)
        assertEquals(31, parts.dayOfMonth)
        assertEquals(CountDirection.LEFT, result.direction)
    }

    @Test fun yearlyLaterThisYear() {
        val original = TestCalendars.instant(2020, 12, 31, zone = zone)
        val now = TestCalendars.instant(2026, 6, 1, 12, 0, zone)
        val result = evaluate(original, now, repeatRule = RepeatRule.YEARLY)
        val parts = result.referenceDate.atZone(zone)
        assertEquals(2026, parts.year)
        assertEquals(12, parts.monthValue)
        assertEquals(31, parts.dayOfMonth)
    }

    @Test fun yearlyAlreadyPassedMovesToNextYear() {
        val original = TestCalendars.instant(2020, 12, 31, zone = zone)
        val now = TestCalendars.instant(2027, 1, 2, 12, 0, zone)
        val result = evaluate(original, now, repeatRule = RepeatRule.YEARLY)
        val parts = result.referenceDate.atZone(zone)
        assertEquals(2027, parts.year)
        assertEquals(12, parts.monthValue)
        assertEquals(31, parts.dayOfMonth)
    }

    @Test fun monthlyClampsJanuary31ToFebruary28() {
        val original = TestCalendars.instant(2026, 1, 31, zone = zone)
        val now = TestCalendars.instant(2026, 2, 1, 9, 0, zone)
        val result = evaluate(original, now, repeatRule = RepeatRule.MONTHLY)
        val parts = result.referenceDate.atZone(zone)
        assertEquals(2026, parts.year)
        assertEquals(2, parts.monthValue)
        assertEquals(28, parts.dayOfMonth)
    }

    @Test fun monthlyAfterClampMovesToMarch31() {
        val original = TestCalendars.instant(2026, 1, 31, zone = zone)
        val now = TestCalendars.instant(2026, 3, 1, 9, 0, zone)
        val result = evaluate(original, now, repeatRule = RepeatRule.MONTHLY)
        val parts = result.referenceDate.atZone(zone)
        assertEquals(2026, parts.year)
        assertEquals(3, parts.monthValue)
        assertEquals(31, parts.dayOfMonth)
    }

    @Test fun repeatNoneStaysOnTheOriginalDateWhenPast() {
        val original = TestCalendars.instant(2020, 1, 1, zone = zone)
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val result = evaluate(original, now)
        val expected = ChronoUnit.DAYS.between(
            original.atZone(zone).toLocalDate(),
            now.atZone(zone).toLocalDate(),
        ).toInt()
        assertEquals(CountDirection.AGO, result.direction)
        assertEquals(DateMath.startOfDay(original, zone), result.referenceDate)
        assertEquals(expected, result.totalDays)
        assertTrue(result.totalDays > 2000)
    }

    @Test fun countdownFuture() {
        val now = TestCalendars.instant(2026, 6, 1, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 11, zone = zone)
        val result = evaluate(target, now)
        assertEquals(CountDirection.LEFT, result.direction)
        assertEquals(10, result.totalDays)
        assertEquals(target, result.referenceDate)
    }

    @Test fun countdownPast() {
        val now = TestCalendars.instant(2026, 6, 11, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 1, zone = zone)
        val result = evaluate(target, now)
        assertEquals(CountDirection.AGO, result.direction)
        assertEquals(10, result.totalDays)
    }

    @Test fun countUpPast() {
        val now = TestCalendars.instant(2026, 6, 11, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 1, zone = zone)
        val result = evaluate(target, now, mode = CountMode.COUNT_UP)
        assertEquals(CountDirection.SINCE, result.direction)
        assertEquals(10, result.totalDays)
    }

    @Test fun countUpFutureBehavesAsLeft() {
        val now = TestCalendars.instant(2026, 6, 1, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 11, zone = zone)
        val result = evaluate(target, now, mode = CountMode.COUNT_UP)
        assertEquals(CountDirection.LEFT, result.direction)
        assertEquals(10, result.totalDays)
    }

    @Test fun autoFutureCountsDown() {
        val now = TestCalendars.instant(2026, 6, 1, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 11, zone = zone)
        val result = evaluate(target, now, mode = CountMode.AUTO)
        assertEquals(CountDirection.LEFT, result.direction)
        assertEquals(10, result.totalDays)
    }

    @Test fun autoPastCountsUpFromTheOriginalDate() {
        val now = TestCalendars.instant(2026, 6, 11, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 1, zone = zone)
        val result = evaluate(target, now, mode = CountMode.AUTO)
        assertEquals(CountDirection.SINCE, result.direction)
        assertEquals(10, result.totalDays)
        assertEquals(target, result.referenceDate)
    }

    @Test fun autoRepeatingCountsDownToTheNextOccurrence() {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val original = now.atZone(zone).toLocalDate().atStartOfDay(zone).minusDays(10).toInstant()
        val result = evaluate(original, now, mode = CountMode.AUTO, repeatRule = RepeatRule.YEARLY)
        val parts = result.referenceDate.atZone(zone)
        assertEquals(CountDirection.LEFT, result.direction)
        assertEquals(2027, parts.year)
        assertEquals(6, parts.monthValue)
        assertEquals(5, parts.dayOfMonth)
    }

    @Test fun countUpIgnoresRepeatForTheTotal() {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val original = now.atZone(zone).toLocalDate().atStartOfDay(zone).minusDays(400).toInstant()
        val result = evaluate(original, now, mode = CountMode.COUNT_UP, repeatRule = RepeatRule.YEARLY)
        assertEquals(CountDirection.SINCE, result.direction)
        assertEquals(400, result.totalDays)
    }

    @Test fun includesTimeUnder24HoursRequestsATimer() {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 15, 15, 0, zone)
        val result = evaluate(target, now, includesTime = true)
        assertEquals(CountDirection.LEFT, result.direction)
        assertEquals(0, result.totalDays)
        assertEquals(3, result.hours)
        assertEquals(0, result.minutes)
        assertTrue(result.showsLiveTimer)
    }

    @Test fun includesTimeOver24HoursDoesNotRequestATimer() {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val target = TestCalendars.instant(2026, 6, 16, 18, 0, zone)
        val result = evaluate(target, now, includesTime = true)
        assertFalse(result.showsLiveTimer)
        assertEquals(1, result.totalDays)
        assertEquals(CountDirection.LEFT, result.direction)
    }

    @Test fun breakdownYearsMonthsAndDays() {
        val now = TestCalendars.instant(2026, 1, 10, zone = zone)
        val target = TestCalendars.instant(2027, 3, 15, zone = zone)
        val result = evaluate(target, now)
        val total = ChronoUnit.DAYS.between(now.atZone(zone).toLocalDate(), target.atZone(zone).toLocalDate()).toInt()
        assertEquals(1, result.years)
        assertEquals(2, result.months)
        assertEquals(5, result.componentDays)
        assertEquals(total, result.totalDays)
        assertEquals(total / 7, result.weeks)
    }

    @Test fun weeksComeFromTheTotalDayCount() {
        val now = TestCalendars.instant(2026, 1, 1, zone = zone)
        val target = TestCalendars.instant(2026, 1, 21, zone = zone)
        val result = evaluate(target, now)
        assertEquals(20, result.totalDays)
        assertEquals(2, result.weeks)
        assertEquals(0, result.years)
        assertEquals(0, result.months)
        assertEquals(20, result.componentDays)
    }

    @Test fun farFutureDoesNotCrash() {
        val now = TestCalendars.instant(2026, 6, 15, 12, 0, zone)
        val target = TestCalendars.instant(2100, 1, 1, zone = zone)
        val result = evaluate(target, now)
        assertEquals(CountDirection.LEFT, result.direction)
        assertTrue(result.totalDays > 1000)
    }

    @Test fun farPastDoesNotCrash() {
        val now = TestCalendars.instant(2026, 1, 1, 12, 0, zone)
        val target = TestCalendars.instant(1970, 1, 1, zone = zone)
        val result = evaluate(target, now)
        assertEquals(CountDirection.AGO, result.direction)
        assertTrue(result.totalDays > 9000)
    }

    @Test fun timeZoneChangesTheCalendarDay() {
        val target = TestCalendars.instant(2026, 6, 15, zone = TestCalendars.newYork)
        val now = TestCalendars.instant(2026, 6, 15, 2, 0, TestCalendars.utc)
        val utcResult = DateMath.evaluate(target, false, CountMode.COUNTDOWN, RepeatRule.NONE, now, TestCalendars.utc)
        val nyResult = DateMath.evaluate(target, false, CountMode.COUNTDOWN, RepeatRule.NONE, now, TestCalendars.newYork)
        assertEquals(CountDirection.TODAY, utcResult.direction)
        assertEquals(CountDirection.LEFT, nyResult.direction)
        assertEquals(1, nyResult.totalDays)
    }

    @Test fun todayTimedStillUpcomingIsLeft() {
        val now = TestCalendars.instant(2026, 6, 15, 8, 0, zone)
        val target = TestCalendars.instant(2026, 6, 15, 18, 0, zone)
        val result = evaluate(target, now, includesTime = true)
        assertEquals(CountDirection.LEFT, result.direction)
        assertEquals(10, result.hours)
        assertEquals(0, result.minutes)
        assertEquals(0, result.totalDays)
        assertTrue(result.showsLiveTimer)
    }

    @Test fun todayTimedAlreadyPassedIsAgo() {
        val now = TestCalendars.instant(2026, 6, 15, 20, 0, zone)
        val target = TestCalendars.instant(2026, 6, 15, 18, 0, zone)
        val result = evaluate(target, now, includesTime = true)
        assertEquals(CountDirection.AGO, result.direction)
        assertEquals(2, result.hours)
        assertEquals(0, result.totalDays)
        assertFalse(result.showsLiveTimer)
    }

    @Test fun dateOnlyIgnoresClockTime() {
        val now = TestCalendars.instant(2026, 6, 15, 9, 0, zone)
        val target = TestCalendars.instant(2026, 6, 15, 18, 0, zone)
        val result = evaluate(target, now, includesTime = false)
        assertEquals(CountDirection.TODAY, result.direction)
        assertEquals(0, result.totalDays)
        assertEquals(0, result.hours)
    }

    @Test fun leapDayKeepsTheClockTimeWhenClamped() {
        val original = TestCalendars.instant(2024, 2, 29, 10, 30, zone)
        val now = TestCalendars.instant(2024, 3, 1, zone = zone)
        val next = NextOccurrence.date(original, RepeatRule.YEARLY, true, now, zone)
        val parts = next.atZone(zone)
        assertEquals(2025, parts.year)
        assertEquals(2, parts.monthValue)
        assertEquals(28, parts.dayOfMonth)
        assertEquals(10, parts.hour)
        assertEquals(30, parts.minute)
    }

    @Test fun monthlyPreservesClockTime() {
        val original = TestCalendars.instant(2026, 1, 31, 18, 30, zone)
        val now = TestCalendars.instant(2026, 2, 1, 8, 0, zone)
        val next = NextOccurrence.date(original, RepeatRule.MONTHLY, true, now, zone)
        val parts = next.atZone(zone)
        assertEquals(2026, parts.year)
        assertEquals(2, parts.monthValue)
        assertEquals(28, parts.dayOfMonth)
        assertEquals(18, parts.hour)
        assertEquals(30, parts.minute)
    }

    private fun evaluate(
        target: Instant,
        now: Instant,
        includesTime: Boolean = false,
        mode: CountMode = CountMode.COUNTDOWN,
        repeatRule: RepeatRule = RepeatRule.NONE,
    ): DateMathResult = DateMath.evaluate(target, includesTime, mode, repeatRule, now, zone)
}

object TestCalendars {
    val newYork: ZoneId = ZoneId.of("America/New_York")
    val utc: ZoneId = ZoneId.of("UTC")

    fun instant(
        year: Int,
        month: Int,
        day: Int,
        hour: Int = 0,
        minute: Int = 0,
        zone: ZoneId,
    ): Instant = ZonedDateTime.of(year, month, day, hour, minute, 0, 0, zone).toInstant()
}
