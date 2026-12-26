// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatecalendar.ui.settings

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.qtekfun.ultimatecalendar.R
import com.qtekfun.ultimatecalendar.data.settings.AppSettings
import com.qtekfun.ultimatecalendar.domain.firstrun.PhoneMaker
import com.qtekfun.ultimatecalendar.notify.KeepAliveIcon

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
    RobustIconSetting(settings.robustMode)
}

/** Offered while the phone still shows the icon of the fixed notification. */
@Composable
private fun RobustIconSetting(on: Boolean) {
    val context = LocalContext.current
    // It changes in the system settings: read it again when coming back.
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val hidden = remember(on, refresh) { KeepAliveIcon.isHidden(context) }
    if (!on || hidden) return
    RowGap()
    ActionRow(stringResource(R.string.robust_icon), stringResource(R.string.robust_icon_hint)) {
        KeepAliveIcon.openSettings(context)
    }
}
