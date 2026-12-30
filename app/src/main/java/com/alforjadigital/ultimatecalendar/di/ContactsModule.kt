// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.di

import com.alforjadigital.ultimatecalendar.data.contacts.ContactsGateway
import com.alforjadigital.ultimatecalendar.data.contacts.ContentResolverContactsGateway
import com.alforjadigital.ultimatecalendar.data.contacts.DeviceContactSuggestions
import com.alforjadigital.ultimatecalendar.domain.editor.ContactSuggestions
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The optional contact suggestions of the guests field (RF-05). */
@Module
@InstallIn(SingletonComponent::class)
interface ContactsModule {
    @Binds
    fun suggestions(suggestions: DeviceContactSuggestions): ContactSuggestions

    @Binds
    fun gateway(gateway: ContentResolverContactsGateway): ContactsGateway
}
