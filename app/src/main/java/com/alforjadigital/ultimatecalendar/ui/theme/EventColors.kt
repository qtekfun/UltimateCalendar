// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.alforjadigital.ultimatecalendar.domain.model.AttendeeStatus

/** How an event is drawn, from the user's own answer to it. */
enum class EventDisplay {
    /** The user's own event, or an accepted invitation: solid. */
    CONFIRMED,

    /** Answered "maybe": a light tint with a border. */
    TENTATIVE,

    /** An invitation not answered yet: outlined, not filled. */
    PENDING,

    /** Declined: no fill, struck through. */
    DECLINED;

    companion object {
        fun of(status: AttendeeStatus?): EventDisplay = when (status) {
            null, AttendeeStatus.ACCEPTED -> CONFIRMED
            AttendeeStatus.TENTATIVE -> TENTATIVE
            AttendeeStatus.NEEDS_ACTION -> PENDING
            AttendeeStatus.DECLINED -> DECLINED
        }
    }
}

/** The colors of one event chip. [border] is null when the chip has none. */
@Immutable
data class EventChipColors(
    val container: Color,
    val content: Color,
    val border: Color?,
    val strikeThrough: Boolean
)

/** How far a fill moves from the calendar's color to the surface: more is paler. */
private const val SOLID_TINT_LIGHT = 0.8f
private const val TENTATIVE_TINT_LIGHT = 0.9f
private const val SOLID_TINT_DARK = 0.45f
private const val TENTATIVE_TINT_DARK = 0.7f

/** How far the text moves from the calendar's color to black (light theme) or white (dark). */
private const val INK_LIGHT = 0.55f
private const val INK_DARK = 0.82f
private const val FILL_STEPS = 20
private const val DARK_SURFACE_LUMINANCE = 0.5
private const val BLACK = 0xFF000000.toInt()
private const val WHITE = 0xFFFFFFFF.toInt()

/** A fill and the text on it, both of the same hue. */
private data class Tone(val fill: Int, val ink: Int)

/** A pastel of [color] with dark text of its hue. */
private fun lightTone(color: Int, surface: Int, tint: Float): Tone {
    val fill = ColorMath.blend(color, surface, tint)
    return Tone(fill, ColorMath.ensureContrast(ColorMath.blend(color, BLACK, INK_LIGHT), fill))
}

/** A deep tone of [color] with pale text of its hue: bright colors sink until the text reads. */
private fun darkTone(color: Int, surface: Int, tint: Float): Tone {
    val ink = ColorMath.blend(color, WHITE, INK_DARK)
    val fill = (0..FILL_STEPS)
        .asSequence()
        .map { step -> ColorMath.blend(color, surface, tint + (1 - tint) * step / FILL_STEPS) }
        .firstOrNull { ColorMath.contrast(ink, it) >= ColorMath.TEXT_CONTRAST }
    return Tone(fill ?: surface, ink)
}

/**
 * The chip colors for an event of [color] (ARGB, the event's or its calendar's) on a screen of
 * [surface] with [onSurface] text. Fills are soft tones of the color and text is a strong tone of
 * the same hue. Pure, so contrast is unit tested: text always reaches AA and borders reach 3:1
 * against the surface.
 */
@Suppress("LongParameterList")
fun eventChipColors(
    color: Int,
    display: EventDisplay,
    dark: Boolean,
    surface: Int,
    onSurface: Int,
    onSurfaceVariant: Int
): EventChipColors {
    val border = ColorMath.ensureContrast(color, surface, ColorMath.GRAPHIC_CONTRAST)
    return when (display) {
        EventDisplay.CONFIRMED -> {
            val tone = if (dark) {
                darkTone(color, surface, SOLID_TINT_DARK)
            } else {
                lightTone(color, surface, SOLID_TINT_LIGHT)
            }
            EventChipColors(Color(tone.fill), Color(tone.ink), null, false)
        }

        EventDisplay.TENTATIVE -> {
            val tone = if (dark) {
                darkTone(color, surface, TENTATIVE_TINT_DARK)
            } else {
                lightTone(color, surface, TENTATIVE_TINT_LIGHT)
            }
            EventChipColors(Color(tone.fill), Color(tone.ink), Color(border), false)
        }

        EventDisplay.PENDING ->
            EventChipColors(Color(surface), Color(onSurface), Color(border), false)

        EventDisplay.DECLINED ->
            EventChipColors(Color.Transparent, Color(onSurfaceVariant), null, true)
    }
}

/** Whether the colors in effect form a dark theme (the app may force it over the system). */
@Composable
fun isDarkTheme(): Boolean =
    ColorMath.luminance(MaterialTheme.colorScheme.surface.toArgb()) < DARK_SURFACE_LUMINANCE

/** [eventChipColors] for the current theme. */
@Composable
fun rememberEventChipColors(color: Int, display: EventDisplay): EventChipColors {
    val scheme = MaterialTheme.colorScheme
    val dark = isDarkTheme()
    val surface = scheme.surface.toArgb()
    val onSurface = scheme.onSurface.toArgb()
    val onSurfaceVariant = scheme.onSurfaceVariant.toArgb()
    return remember(color, display, dark, surface, onSurface, onSurfaceVariant) {
        eventChipColors(color, display, dark, surface, onSurface, onSurfaceVariant)
    }
}
