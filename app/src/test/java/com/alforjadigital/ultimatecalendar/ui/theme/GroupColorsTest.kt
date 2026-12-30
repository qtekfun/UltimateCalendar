// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GroupColorsTest {
    @Test
    fun `cards are lighter than what is behind them in every theme`() {
        val themes = mapOf(
            "light" to groupColorsOf(LightColors, dark = false),
            "dark" to groupColorsOf(DarkColors, dark = true),
            "amoled" to groupColorsOf(DarkColors.toAmoled(), dark = true),
            "wallpaper" to groupColorsOf(DarkColors.withSurfaces(PixelTones), dark = true)
        )
        themes.forEach { (name, colors) ->
            assertTrue(light(colors.card) > light(colors.background), name)
        }
    }

    @Test
    fun `a settled card stands out less than the others`() {
        val dark = groupColorsOf(DarkColors, dark = true)
        assertTrue(light(dark.settled) < light(dark.card))
        assertTrue(light(dark.settled) > light(dark.background))
        val light = groupColorsOf(LightColors, dark = false)
        assertTrue(light(light.settled) < light(light.card))
    }

    private fun light(color: Color) = ColorMath.luminance(color.toArgb())
}
