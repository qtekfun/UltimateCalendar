// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import com.alforjadigital.ultimatecalendar.data.settings.ThemeMode

/**
 * The color scheme for [options]. [dynamicLight] and [dynamicDark] are the wallpaper
 * colors (Android 12+), the dark ones on [withSurfaces], or null where they do not exist.
 */
fun colorSchemeFor(
    options: ThemeOptions,
    systemDark: Boolean,
    dynamicLight: ColorScheme?,
    dynamicDark: ColorScheme?
): ColorScheme {
    val dark = when (options.mode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val dynamic = if (dark) dynamicDark else dynamicLight
    val scheme =
        (if (options.dynamicColor) dynamic else null) ?: if (dark) DarkColors else LightColors
    return if (dark && options.amoled) scheme.toAmoled() else scheme
}

@Composable
fun UltimateCalendarTheme(options: ThemeOptions = ThemeOptions(), content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = colorSchemeFor(
        options = options,
        systemDark = isSystemInDarkTheme(),
        dynamicLight = if (dynamic) dynamicLightColorScheme(context) else null,
        dynamicDark = if (dynamic) {
            dynamicDarkColorScheme(context).withSurfaces(neutralTonesOf(context))
        } else {
            null
        }
    )
    CompositionLocalProvider(LocalCalendarTypography provides CalendarTypography()) {
        MaterialTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = UltimateCalendarShapes,
            typography = UltimateCalendarTypography,
            content = content
        )
    }
}
