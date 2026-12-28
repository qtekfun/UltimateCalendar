// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.alforjadigital.ultimatecalendar.R

private const val ROUNDED = 100f
private const val PLAIN = 0f

@OptIn(ExperimentalTextApi::class)
private fun calendarSans(weight: FontWeight, roundness: Float) = Font(
    R.font.calendar_sans,
    weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.Setting("ROND", roundness)
    )
)

private fun family(roundness: Float) = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
        .map { calendarSans(it, roundness) }
)

/** The app's typeface; characters it lacks (CJK, Arabic, emoji) come from the system's. */
internal val TextFamily = family(PLAIN)

/** The same with round ends, for big titles. */
internal val DisplayFamily = family(ROUNDED)

private fun TextStyle.display() =
    copy(fontFamily = DisplayFamily, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)

private fun TextStyle.text(weight: FontWeight? = fontWeight) =
    copy(fontFamily = TextFamily, fontWeight = weight, letterSpacing = 0.sp)

internal val UltimateCalendarTypography = Typography().run {
    copy(
        displayLarge = displayLarge.display(),
        displayMedium = displayMedium.display(),
        displaySmall = displaySmall.display(),
        headlineLarge = headlineLarge.display(),
        headlineMedium = headlineMedium.display(),
        headlineSmall = headlineSmall.display(),
        titleLarge = titleLarge.display(),
        titleMedium = titleMedium.text(FontWeight.SemiBold),
        titleSmall = titleSmall.text(FontWeight.SemiBold),
        bodyLarge = bodyLarge.text(),
        bodyMedium = bodyMedium.text(),
        bodySmall = bodySmall.text(),
        labelLarge = labelLarge.text(FontWeight.SemiBold),
        labelMedium = labelMedium.text(),
        labelSmall = labelSmall.text()
    )
}

/**
 * Text styles specific to a calendar, on top of Material's scale. All sizes are in sp, so they
 * follow the system font size; layouts must wrap content instead of fixing heights.
 */
@Immutable
data class CalendarTypography(
    /** "October 2026" in the top bar. */
    val monthTitle: TextStyle = TextStyle(
        fontFamily = DisplayFamily,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.SemiBold
    ),
    /** The number in a day badge. */
    val dayNumber: TextStyle = TextStyle(
        fontFamily = TextFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    /** "MON" above the day number. */
    val weekday: TextStyle = TextStyle(
        fontFamily = TextFamily,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    /** "10 AM" in the hour gutter. */
    val hourLabel: TextStyle = TextStyle(
        fontFamily = TextFamily,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    /** The title inside an event chip. */
    val eventTitle: TextStyle = TextStyle(
        fontFamily = TextFamily,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold
    ),
    /** Time and place under the title of an event chip. */
    val eventDetail: TextStyle = TextStyle(
        fontFamily = TextFamily,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Normal
    ),
    /** Small caption such as the week number. */
    val caption: TextStyle = TextStyle(
        fontFamily = TextFamily,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal
    )
)

internal val LocalCalendarTypography = staticCompositionLocalOf { CalendarTypography() }

/** The calendar text styles of the current theme. */
val MaterialTheme.calendarType: CalendarTypography
    @Composable
    @ReadOnlyComposable
    get() = LocalCalendarTypography.current
