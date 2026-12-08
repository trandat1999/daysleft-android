package com.datnuclear.daysleft.domain

enum class CountMagnitude {
    TODAY,
    DAYS,
    HOURS,
    MINUTES,
}

object CountCopy {
    fun magnitude(result: DateMathResult): CountMagnitude = when {
        result.direction == CountDirection.TODAY -> CountMagnitude.TODAY
        result.totalDays >= 1 -> CountMagnitude.DAYS
        result.hours >= 1 -> CountMagnitude.HOURS
        else -> CountMagnitude.MINUTES
    }

    fun heroNumber(result: DateMathResult): String = when (magnitude(result)) {
        CountMagnitude.TODAY -> "0"
        CountMagnitude.DAYS -> result.totalDays.toString()
        CountMagnitude.HOURS -> result.hours.toString()
        CountMagnitude.MINUTES -> result.minutes.toString()
    }

    fun unitText(result: DateMathResult, category: EventCategory): String = when (magnitude(result)) {
        CountMagnitude.TODAY -> "today"
        CountMagnitude.DAYS -> dayUnit(result.totalDays, result.direction, category)
        CountMagnitude.HOURS -> hourUnit(result.hours, result.direction, category)
        CountMagnitude.MINUTES -> minuteUnit(result.minutes, result.direction, category)
    }

    fun shortUnit(result: DateMathResult): String = when (magnitude(result)) {
        CountMagnitude.TODAY -> "today"
        CountMagnitude.DAYS -> if (result.totalDays == 1) "day" else "days"
        CountMagnitude.HOURS -> if (result.hours == 1) "hour" else "hours"
        CountMagnitude.MINUTES -> if (result.minutes == 1) "minute" else "minutes"
    }

    fun breakdown(result: DateMathResult): String {
        val parts = mutableListOf<String>()
        if (result.years > 0) parts += quantity(result.years, "year", "years")
        if (result.months > 0) parts += quantity(result.months, "month", "months")
        if (result.componentDays > 0) parts += quantity(result.componentDays, "day", "days")
        if (parts.isEmpty() && result.weeks > 0) parts += quantity(result.weeks, "week", "weeks")
        return parts.joinToString(" · ")
    }

    fun accessibility(snapshot: EventSnapshot, result: DateMathResult): String {
        val name = snapshot.title.ifBlank { "Event" }
        if (result.showsLiveTimer) return "$name, counting down"
        return "$name, ${heroNumber(result)} ${unitText(result, snapshot.category)}"
    }

    private fun quantity(count: Int, one: String, other: String): String =
        "$count ${if (count == 1) one else other}"

    private fun dayUnit(count: Int, direction: CountDirection, category: EventCategory): String {
        val singular = count == 1
        return when (direction) {
            CountDirection.LEFT, CountDirection.TODAY -> if (singular) "day left" else "days left"
            CountDirection.AGO -> if (singular) "day ago" else "days ago"
            CountDirection.SINCE -> if (category == EventCategory.LOVE) {
                if (singular) "day together" else "days together"
            } else {
                if (singular) "day since" else "days since"
            }
        }
    }

    private fun hourUnit(count: Int, direction: CountDirection, category: EventCategory): String {
        val singular = count == 1
        return when (direction) {
            CountDirection.LEFT, CountDirection.TODAY -> if (singular) "hour left" else "hours left"
            CountDirection.AGO -> if (singular) "hour ago" else "hours ago"
            CountDirection.SINCE -> if (category == EventCategory.LOVE) {
                if (singular) "hour together" else "hours together"
            } else {
                if (singular) "hour since" else "hours since"
            }
        }
    }

    private fun minuteUnit(count: Int, direction: CountDirection, category: EventCategory): String {
        val singular = count == 1
        return when (direction) {
            CountDirection.LEFT, CountDirection.TODAY -> if (singular) "minute left" else "minutes left"
            CountDirection.AGO -> if (singular) "minute ago" else "minutes ago"
            CountDirection.SINCE -> if (category == EventCategory.LOVE) {
                if (singular) "minute together" else "minutes together"
            } else {
                if (singular) "minute since" else "minutes since"
            }
        }
    }
}
