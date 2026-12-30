// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.localnet

import com.alforjadigital.ultimatecalendar.data.auth.AccountSession
import com.alforjadigital.ultimatecalendar.data.auth.CredentialStore
import com.alforjadigital.ultimatecalendar.data.auth.FakeCipher
import com.alforjadigital.ultimatecalendar.data.auth.FakeLoginStorage
import com.alforjadigital.ultimatecalendar.data.remote.Credentials
import com.alforjadigital.ultimatecalendar.data.remote.ServerUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ServerHostViewModelTest {
    private val session = AccountSession(CredentialStore(FakeLoginStorage(), FakeCipher()))
    private val server =
        (ServerUrl.parse("https://cloud.example.com/nextcloud/") as ServerUrl.ParseResult.Valid).url

    @BeforeEach
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `the host follows the CalDAV account`() {
        val model = ServerHostViewModel(session)
        assertNull(model.host.value)

        session.signIn(server, Credentials("ana", "secret"))
        assertEquals("cloud.example.com", model.host.value)

        session.signOut()
        assertNull(model.host.value)
    }
}
