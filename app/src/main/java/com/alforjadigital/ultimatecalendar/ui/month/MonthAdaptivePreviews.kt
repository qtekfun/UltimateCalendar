// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.month

import androidx.compose.runtime.Composable
import com.alforjadigital.ultimatecalendar.ui.adaptive.AdaptivePreviews

/** Month on a phone, a 7" and a 10" tablet and a phone in landscape: taller cells, more chips. */
@AdaptivePreviews
@Composable
internal fun MonthAdaptivePreview() = MonthPreview()
