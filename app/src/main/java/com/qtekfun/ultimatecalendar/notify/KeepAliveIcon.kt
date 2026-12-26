// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatecalendar.notify

import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings

/**
 * The status bar icon of robust mode. Android raises the notification of a foreground service to
 * low importance, which shows an icon, whatever the app asks for; only a choice of the user in
 * the channel's settings (minimise it, or switch it off) is respected. The service runs anyway.
 */
object KeepAliveIcon {
    /** The channel of the fixed notification of [KeepAliveService]. */
    const val CHANNEL = "keep_alive"

    fun isHidden(context: Context): Boolean {
        val channel = context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel(CHANNEL)
        return channel != null && channel.importance <= NotificationManager.IMPORTANCE_MIN
    }

    /** The channel's own screen, or the app's notification settings when the phone has none. */
    fun openSettings(context: Context) {
        val channel = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, CHANNEL)
        val app = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        if (!tryOpen(context, channel)) tryOpen(context, app)
    }

    private fun tryOpen(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
