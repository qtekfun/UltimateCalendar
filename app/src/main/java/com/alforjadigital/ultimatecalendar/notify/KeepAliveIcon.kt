// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.notify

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

    /** What the phone does with the fixed notification. */
    enum class State { SHOWN, MINIMIZED, CHANNEL_OFF, APP_OFF }

    /**
     * The row under the robust mode switch. It is there whenever the mode is on, hidden icon or
     * not: the system screen it opens is the only place to change that choice. [importance] is
     * the channel's, or null while the channel does not exist yet.
     */
    fun rowFor(on: Boolean, appNotifications: Boolean, importance: Int?): State? = when {
        !on -> null
        !appNotifications -> State.APP_OFF
        importance == null -> State.SHOWN
        importance == NotificationManager.IMPORTANCE_NONE -> State.CHANNEL_OFF
        importance <= NotificationManager.IMPORTANCE_MIN -> State.MINIMIZED
        else -> State.SHOWN
    }

    fun row(context: Context, on: Boolean): State? {
        val manager = context.getSystemService(NotificationManager::class.java)
        return rowFor(
            on,
            manager.areNotificationsEnabled(),
            manager.getNotificationChannel(CHANNEL)?.importance
        )
    }

    /**
     * The channel's own screen, or the app's notification settings when all of them are off, the
     * channel does not exist yet or the phone has no screen for it.
     */
    fun openSettings(context: Context) {
        val channel = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, CHANNEL)
        val app = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        val manager = context.getSystemService(NotificationManager::class.java)
        val hasChannel = manager.areNotificationsEnabled() &&
            manager.getNotificationChannel(CHANNEL) != null
        if (!hasChannel || !tryOpen(context, channel)) tryOpen(context, app)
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
