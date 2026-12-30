// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.domain.widget

/** The system's tonal colors (Android 12+), as the widget needs them; ARGB. */
data class DynamicTones(
    val neutralVariant50: Int,
    val neutral100: Int,
    val neutralVariant800: Int,
    val neutral900: Int,
    val neutralVariant200: Int,
    val neutralVariant700: Int,
    val accent0: Int,
    val accent100: Int,
    val accent200: Int,
    val accent600: Int,
    val accent700: Int,
    val accent800: Int,
    val accent900: Int
)

/** The colors of a widget (ARGB), light, dark or AMOLED, from the wallpaper when it can. */
data class WidgetPalette(
    val background: Int,
    val text: Int,
    val secondaryText: Int,
    val accent: Int,
    val onAccent: Int,
    /** The fill of the "+" button and what is drawn on it. */
    val accentContainer: Int,
    val onAccentContainer: Int,
    val dark: Boolean
) {
    companion object {
        private const val BLACK = 0xFF000000.toInt()
        private val FALLBACK_LIGHT = WidgetPalette(
            background = 0xFFF3FAF6.toInt(),
            text = 0xFF15201C.toInt(),
            secondaryText = 0xFF3F4D48.toInt(),
            accent = 0xFF006B5D.toInt(),
            onAccent = 0xFFFFFFFF.toInt(),
            accentContainer = 0xFF9EF2DF.toInt(),
            onAccentContainer = 0xFF00201B.toInt(),
            dark = false
        )
        private val FALLBACK_DARK = WidgetPalette(
            background = 0xFF15201C.toInt(),
            text = 0xFFE2ECE7.toInt(),
            secondaryText = 0xFFB9CAC3.toInt(),
            accent = 0xFF82D8C6.toInt(),
            onAccent = 0xFF00382F.toInt(),
            accentContainer = 0xFF005046.toInt(),
            onAccentContainer = 0xFF9EF2DF.toInt(),
            dark = true
        )

        /**
         * The palette for the user's theme. [dark] is whether the theme is dark (the user's
         * choice, else the system's); [amoled] only matters then. [tones] are the system's
         * dynamic colors, null where there are none or the user switched them off.
         */
        fun of(dark: Boolean, amoled: Boolean, tones: DynamicTones?): WidgetPalette {
            val base = when {
                tones == null -> if (dark) FALLBACK_DARK else FALLBACK_LIGHT

                dark -> WidgetPalette(
                    // Not the darkest one: the wallpaper's tint would be lost (AMOLED is for black).
                    tones.neutralVariant800,
                    tones.neutral100,
                    tones.neutralVariant200,
                    tones.accent200,
                    tones.accent800,
                    tones.accent700,
                    tones.accent100,
                    dark = true
                )

                else -> WidgetPalette(
                    tones.neutralVariant50,
                    tones.neutral900,
                    tones.neutralVariant700,
                    tones.accent600,
                    tones.accent0,
                    tones.accent100,
                    tones.accent900,
                    dark = false
                )
            }
            return if (dark && amoled) base.copy(background = BLACK) else base
        }
    }
}
