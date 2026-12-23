// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatecalendar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// The app's own palette, from the teal of its icon, for phones without wallpaper colors
// (Android 11 and below) or with them turned off. Surfaces are tinted, never plain gray or black.

internal val LightColors = lightColorScheme(
    primary = Color(0xFF006B5D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF9EF2DF),
    onPrimaryContainer = Color(0xFF00201B),
    inversePrimary = Color(0xFF82D8C6),
    secondary = Color(0xFF4A635D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE8E0),
    onSecondaryContainer = Color(0xFF06201B),
    tertiary = Color(0xFF3F6375),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC2E8FD),
    onTertiaryContainer = Color(0xFF001F2A),
    background = Color(0xFFF3FAF6),
    onBackground = Color(0xFF15201C),
    surface = Color(0xFFF3FAF6),
    onSurface = Color(0xFF15201C),
    surfaceVariant = Color(0xFFDBE8E2),
    onSurfaceVariant = Color(0xFF3F4D48),
    surfaceTint = Color(0xFF006B5D),
    inverseSurface = Color(0xFF2A3531),
    inverseOnSurface = Color(0xFFEBF3EF),
    outline = Color(0xFF6B7A74),
    outlineVariant = Color(0xFFBECBC5),
    surfaceBright = Color(0xFFF3FAF6),
    surfaceDim = Color(0xFFCFDAD5),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEDF5F1),
    surfaceContainer = Color(0xFFE6F0EB),
    surfaceContainerHigh = Color(0xFFDBE8E2),
    surfaceContainerHighest = Color(0xFFCFE0D9)
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF82D8C6),
    onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF0B5A4E),
    onPrimaryContainer = Color(0xFFB4F8E8),
    inversePrimary = Color(0xFF006B5D),
    secondary = Color(0xFFB1CCC4),
    onSecondary = Color(0xFF1C352F),
    secondaryContainer = Color(0xFF334B45),
    onSecondaryContainer = Color(0xFFCDE8E0),
    tertiary = Color(0xFFA7CCE1),
    onTertiary = Color(0xFF0B3445),
    tertiaryContainer = Color(0xFF264B5C),
    onTertiaryContainer = Color(0xFFC2E8FD),
    background = Color(0xFF15201C),
    onBackground = Color(0xFFE2ECE7),
    surface = Color(0xFF15201C),
    onSurface = Color(0xFFE2ECE7),
    surfaceVariant = Color(0xFF293A34),
    onSurfaceVariant = Color(0xFFB9CAC3),
    surfaceTint = Color(0xFF82D8C6),
    inverseSurface = Color(0xFFE2ECE7),
    inverseOnSurface = Color(0xFF2A3531),
    outline = Color(0xFF87978F),
    outlineVariant = Color(0xFF3B4B45),
    surfaceBright = Color(0xFF41564E),
    surfaceDim = Color(0xFF15201C),
    surfaceContainerLowest = Color(0xFF101A16),
    surfaceContainerLow = Color(0xFF1A2622),
    surfaceContainer = Color(0xFF1F2D28),
    surfaceContainerHigh = Color(0xFF293A34),
    surfaceContainerHighest = Color(0xFF354841)
)

// AMOLED: near-black steps so rows and sheets stay apart on a pure black screen.
internal val AmoledLow = Color(0xFF0A0A0A)
internal val AmoledContainer = Color(0xFF121212)
internal val AmoledHigh = Color(0xFF1A1A1A)
internal val AmoledHighest = Color(0xFF222222)

/** Pure black behind everything, for OLED screens; containers stay just visible. */
internal fun ColorScheme.toAmoled() = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = AmoledLow,
    surfaceContainer = AmoledContainer,
    surfaceContainerHigh = AmoledHigh,
    surfaceContainerHighest = AmoledHighest,
    surfaceBright = AmoledHighest
)

/**
 * The dark wallpaper colors with every surface one step lighter: the system's own background is
 * so close to black that the wallpaper's tint is lost. Pure black is the AMOLED option.
 */
internal fun ColorScheme.lifted() = copy(
    background = surfaceContainerLow,
    surface = surfaceContainerLow,
    surfaceDim = surfaceContainerLow,
    surfaceContainerLowest = surface,
    surfaceContainerLow = surfaceContainer,
    surfaceContainer = surfaceContainerHigh,
    surfaceContainerHigh = surfaceContainerHighest,
    surfaceContainerHighest = surfaceBright
)
