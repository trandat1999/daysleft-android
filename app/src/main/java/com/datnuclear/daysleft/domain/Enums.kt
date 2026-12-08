package com.datnuclear.daysleft.domain

enum class CountMode(val storageKey: String) {
    COUNTDOWN("countdown"),
    COUNT_UP("countUp"),
    AUTO("auto"),
    ;

    companion object {
        fun fromKey(key: String): CountMode = entries.firstOrNull { it.storageKey == key } ?: AUTO
    }
}

enum class EventCategory(val storageKey: String) {
    LOVE("love"),
    FAMILY("family"),
    SCHOOL("school"),
    TRAVEL("travel"),
    HOLIDAY("holiday"),
    PERSONAL("personal"),
    OTHER("other"),
    ;

    companion object {
        fun fromKey(key: String): EventCategory = entries.firstOrNull { it.storageKey == key } ?: PERSONAL
    }
}

enum class RepeatRule(val storageKey: String) {
    NONE("none"),
    YEARLY("yearly"),
    MONTHLY("monthly"),
    ;

    companion object {
        fun fromKey(key: String): RepeatRule = entries.firstOrNull { it.storageKey == key } ?: NONE
    }
}

enum class CountDirection {
    LEFT,
    AGO,
    SINCE,
    TODAY,
}

enum class NumberStyle {
    MINIMAL,
    SUNSET,
    POLAROID,
    POSTER,
    PROGRESS,
    CALENDAR,
    NEON,
}

enum class ThemeFont {
    ROUNDED,
    SERIF,
    DEFAULT,
}
