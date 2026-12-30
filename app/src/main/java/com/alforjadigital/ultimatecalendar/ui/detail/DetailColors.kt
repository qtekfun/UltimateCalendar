// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.detail

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.toArgb
import com.alforjadigital.ultimatecalendar.domain.detail.EventDetail
import com.alforjadigital.ultimatecalendar.ui.theme.EventChipColors
import com.alforjadigital.ultimatecalendar.ui.theme.EventDisplay
import com.alforjadigital.ultimatecalendar.ui.theme.rememberEventChipColors

/** The soft tone of the event's color that heads its detail, and the text on it. */
@Composable
internal fun heroColors(detail: EventDetail): EventChipColors = rememberEventChipColors(
    detail.color ?: MaterialTheme.colorScheme.primary.toArgb(),
    EventDisplay.CONFIRMED
)

/** The bar continues the colored head of the event; before it is read, the plain surface. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun detailTopBarColors(detail: EventDetail?): TopAppBarColors {
    val plain = MaterialTheme.colorScheme
    if (detail == null) return TopAppBarDefaults.topAppBarColors(plain.surface)
    val hero = heroColors(detail)
    return TopAppBarDefaults.topAppBarColors(
        containerColor = hero.container,
        scrolledContainerColor = hero.container,
        navigationIconContentColor = hero.content,
        actionIconContentColor = hero.content
    )
}
