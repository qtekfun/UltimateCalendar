// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatecalendar.ui.settings

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.qtekfun.ultimatecalendar.R
import com.qtekfun.ultimatecalendar.data.settings.AppSettings
import com.qtekfun.ultimatecalendar.domain.firstrun.PhoneMaker

/**
 * Alarm mode and robust mode (RF-08), for the settings and the wizard. Robust mode is recommended
 * on the makers that stop apps in the background.
 */
@Composable
internal fun KeepRunningRows(
    settings: AppSettings,
    update: ((AppSettings) -> AppSettings) -> Unit
) {
    SwitchRow(
        stringResource(R.string.settings_alarm_mode),
        stringResource(R.string.settings_alarm_mode_hint),
        settings.alarmClock
    ) { on -> update { it.copy(alarmClock = on) } }
    RowGap()
    val hint = stringResource(R.string.settings_robust_mode_hint)
    val recommended = PhoneMaker.of(Build.MANUFACTURER) != PhoneMaker.OTHER
    SwitchRow(
        stringResource(R.string.settings_robust_mode),
        if (recommended) {
            hint + "\n" + stringResource(R.string.settings_robust_mode_recommended)
        } else {
            hint
        },
        settings.robustMode
    ) { on -> update { it.copy(robustMode = on) } }
}
