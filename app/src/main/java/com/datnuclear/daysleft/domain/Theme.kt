package com.datnuclear.daysleft.domain

/**
 * Themes share ids and names with the iOS app so store creative stays aligned.
 * Material You is not a ninth theme: the eight designs below are the product.
 */
data class Theme(
    val id: String,
    val name: String,
    val isPremium: Boolean,
    val backgroundHexes: List<String>,
    val primaryHex: String,
    val secondaryHex: String,
    val accentHex: String,
    val numberStyle: NumberStyle,
    val font: ThemeFont,
    val prefersLightText: Boolean,
) {
    companion object {
        const val DEFAULT_ID = "sunset"

        val minimalLight = Theme(
            id = "minimal-light",
            name = "Minimal Light",
            isPremium = false,
            backgroundHexes = listOf("F7F4EF", "EFE8DE"),
            primaryHex = "1C1917",
            secondaryHex = "78716C",
            accentHex = "1C1917",
            numberStyle = NumberStyle.MINIMAL,
            font = ThemeFont.ROUNDED,
            prefersLightText = false,
        )

        val minimalDark = Theme(
            id = "minimal-dark",
            name = "Minimal Dark",
            isPremium = false,
            backgroundHexes = listOf("161616", "0E0E0E"),
            primaryHex = "F5F5F4",
            secondaryHex = "A8A29E",
            accentHex = "F5F5F4",
            numberStyle = NumberStyle.MINIMAL,
            font = ThemeFont.ROUNDED,
            prefersLightText = true,
        )

        val sunset = Theme(
            id = "sunset",
            name = "Sunset",
            isPremium = false,
            backgroundHexes = listOf("FF8A5B", "E85D75", "7C3AED"),
            primaryHex = "FFFFFF",
            secondaryHex = "FFE8DC",
            accentHex = "FFFFFF",
            numberStyle = NumberStyle.SUNSET,
            font = ThemeFont.ROUNDED,
            prefersLightText = true,
        )

        val polaroid = Theme(
            id = "polaroid",
            name = "Polaroid",
            isPremium = true,
            backgroundHexes = listOf("F3EEE6", "E7DFD2"),
            primaryHex = "1C1917",
            secondaryHex = "78716C",
            accentHex = "1C1917",
            numberStyle = NumberStyle.POLAROID,
            font = ThemeFont.SERIF,
            prefersLightText = false,
        )

        val poster = Theme(
            id = "poster",
            name = "Poster",
            isPremium = true,
            backgroundHexes = listOf("111111", "1A1A1A"),
            primaryHex = "F6F1E4",
            secondaryHex = "E7D7B8",
            accentHex = "FF3B30",
            numberStyle = NumberStyle.POSTER,
            font = ThemeFont.DEFAULT,
            prefersLightText = true,
        )

        val progress = Theme(
            id = "progress",
            name = "Progress",
            isPremium = true,
            backgroundHexes = listOf("0E2433", "102A43"),
            primaryHex = "E7F6F2",
            secondaryHex = "9FB8C4",
            accentHex = "3DDCB7",
            numberStyle = NumberStyle.PROGRESS,
            font = ThemeFont.ROUNDED,
            prefersLightText = true,
        )

        val calendarPaper = Theme(
            id = "calendar",
            name = "Calendar",
            isPremium = true,
            backgroundHexes = listOf("FBF7F0", "F4EFE6"),
            primaryHex = "1F2933",
            secondaryHex = "7B8794",
            accentHex = "D64545",
            numberStyle = NumberStyle.CALENDAR,
            font = ThemeFont.SERIF,
            prefersLightText = false,
        )

        val neon = Theme(
            id = "neon",
            name = "Neon",
            isPremium = true,
            backgroundHexes = listOf("07070D", "120816"),
            primaryHex = "E8FBFF",
            secondaryHex = "C084FC",
            accentHex = "7AF0FF",
            numberStyle = NumberStyle.NEON,
            font = ThemeFont.ROUNDED,
            prefersLightText = true,
        )

        val all: List<Theme> = listOf(
            minimalLight,
            minimalDark,
            sunset,
            polaroid,
            poster,
            progress,
            calendarPaper,
            neon,
        )

        fun byId(id: String): Theme = all.firstOrNull { it.id == id } ?: sunset
    }
}

fun parseHexColor(hex: String): Int {
    val sanitized = hex.trim().removePrefix("#")
    val rgb = sanitized.toLong(16).toInt()
    return (0xFF shl 24) or rgb
}
