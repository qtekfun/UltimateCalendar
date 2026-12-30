// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.di

import com.alforjadigital.ultimatecalendar.data.invitations.InvitationInbox
import com.alforjadigital.ultimatecalendar.data.settings.PreferencesGridZoomStore
import com.alforjadigital.ultimatecalendar.data.settings.RepositoryNavigationSettings
import com.alforjadigital.ultimatecalendar.domain.navigation.FirstDayOfWeekSource
import com.alforjadigital.ultimatecalendar.domain.navigation.NavigationSettings
import com.alforjadigital.ultimatecalendar.domain.navigation.PendingInvitations
import com.alforjadigital.ultimatecalendar.domain.timegrid.GridZoomStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/** What the app shell reads: the settings that steer it and the invitation count. */
@Module
@InstallIn(SingletonComponent::class)
object NavigationModule {
    /** The first day of the week and the opening view of Settings (RF-10), for the shell. */
    @Provides
    fun navigationSettings(settings: RepositoryNavigationSettings): NavigationSettings = settings

    /** The first day of the week of Settings, for the widgets. */
    @Provides
    fun firstDayOfWeek(settings: RepositoryNavigationSettings): FirstDayOfWeekSource = settings

    /** The zoom of the hour grid, kept between launches. */
    @Provides
    fun gridZoom(store: PreferencesGridZoomStore): GridZoomStore = store

    /** The badge of the tray counts what the invitation tray lists (RF-06). */
    @Provides
    fun pendingInvitations(inbox: InvitationInbox): PendingInvitations = PendingInvitations {
        inbox.pending().map { it.size }.onStart { emit(0) }.distinctUntilChanged()
    }
}
