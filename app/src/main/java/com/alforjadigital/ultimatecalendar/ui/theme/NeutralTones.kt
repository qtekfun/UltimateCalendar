// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.theme

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/** The wallpaper's dark tinted greys (tones 10, 20 and 30), the same on every Android version. */
internal data class NeutralTones(val tone10: Color, val tone20: Color, val tone30: Color)

/** The system's tinted greys; they exist from Android 12. */
@RequiresApi(Build.VERSION_CODES.S)
internal fun neutralTonesOf(context: Context) = NeutralTones(
    tone10 = Color(context.getColor(android.R.color.system_neutral2_900)),
    tone20 = Color(context.getColor(android.R.color.system_neutral2_800)),
    tone30 = Color(context.getColor(android.R.color.system_neutral2_700))
)

/**
 * The dark wallpaper colors on surfaces made from [tones]. The system's own dark surfaces are
 * close to black, and closer still from Android 17, so the wallpaper's tint is lost and cards are
 * hard to tell from what is behind them. Pure black is the AMOLED option.
 */
internal fun ColorScheme.withSurfaces(tones: NeutralTones): ColorScheme {
    val base = mix(tones.tone10, tones.tone20, BASE)
    return copy(
        background = base,
        surface = base,
        surfaceDim = base,
        surfaceContainerLowest = tones.tone10,
        surfaceContainerLow = mix(tones.tone10, tones.tone20, LOW),
        surfaceContainer = mix(tones.tone10, tones.tone20, MIDDLE),
        surfaceContainerHigh = mix(tones.tone20, tones.tone30, HIGH),
        surfaceContainerHighest = mix(tones.tone20, tones.tone30, HIGHEST),
        surfaceBright = tones.tone30
    )
}

private fun mix(from: Color, to: Color, fraction: Float) =
    Color(ColorMath.blend(from.toArgb(), to.toArgb(), fraction))

private const val BASE = 0.15f
private const val LOW = 0.5f
private const val MIDDLE = 0.8f
private const val HIGH = 0.25f
private const val HIGHEST = 0.75f
