// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * The colors of a screen made of cards (settings, first steps). A card is always lighter than
 * the [background]: white on a tint in the light theme, a raised grey in the dark one. A
 * [settled] card, one that asks for nothing more, steps back towards the background.
 */
internal data class GroupColors(val background: Color, val card: Color, val settled: Color)

internal fun groupColorsOf(scheme: ColorScheme, dark: Boolean): GroupColors = if (dark) {
    GroupColors(scheme.surface, scheme.surfaceContainerHigh, scheme.surfaceContainerLow)
} else {
    GroupColors(scheme.surfaceContainerLow, scheme.surface, scheme.surfaceContainerHigh)
}

/** [groupColorsOf] the current theme. */
@Composable
internal fun groupColors(): GroupColors = groupColorsOf(MaterialTheme.colorScheme, isDarkTheme())
