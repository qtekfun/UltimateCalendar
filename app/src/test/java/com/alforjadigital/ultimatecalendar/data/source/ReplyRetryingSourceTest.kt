// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.data.source

import com.alforjadigital.ultimatecalendar.data.sync.AccountSyncState
import com.alforjadigital.ultimatecalendar.data.sync.DeviceSyncState
import com.alforjadigital.ultimatecalendar.data.sync.ReplyDelivery
import com.alforjadigital.ultimatecalendar.data.sync.SyncEnvironment
import com.alforjadigital.ultimatecalendar.domain.model.AttendeeStatus
import com.alforjadigital.ultimatecalendar.domain.model.CalendarAccess
import com.alforjadigital.ultimatecalendar.domain.model.CalendarAccount
import com.alforjadigital.ultimatecalendar.domain.model.CalendarId
import com.alforjadigital.ultimatecalendar.domain.model.CalendarInfo
import com.alforjadigital.ultimatecalendar.domain.model.Event
import com.alforjadigital.ultimatecalendar.domain.model.EventId
import com.alforjadigital.ultimatecalendar.domain.result.CalendarError
import com.alforjadigital.ultimatecalendar.domain.result.CalendarResult
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ReplyRetryingSourceTest {
    private var networkAvailable = false
    private var retries = 0
    private val google = CalendarAccount("me@gmail.com", "com.google")
    private val calendar = CalendarInfo(CalendarId(1), google, "c", 0, CalendarAccess.OWNER)
    private val event = mockk<Event> { every { calendarId } returns CalendarId(1) }
    private val delegate = mockk<CalendarSource>()
    private val source = ReplyRetryingSource(
        delegate,
        ReplyDelivery(
            object : SyncEnvironment {
                override fun account(account: CalendarAccount) = AccountSyncState(true, true)

                override fun device() = DeviceSyncState(false, networkAvailable)
            },
            { retries++ }
        )
    )
    private val id = EventId(5)

    init {
        coEvery { delegate.respond(id, any()) } returns CalendarResult.Success(Unit)
        coEvery { delegate.event(id) } returns CalendarResult.Success(event)
        coEvery { delegate.calendars() } returns CalendarResult.Success(listOf(calendar))
    }

    @Test
    fun `an answer stored is followed until it is uploaded, online or not`() = runTest {
        assertEquals(CalendarResult.Success(Unit), source.respond(id, AttendeeStatus.ACCEPTED))
        networkAvailable = true
        source.respond(id, AttendeeStatus.DECLINED)
        assertEquals(2, retries)
    }

    @Test
    fun `a failed answer is passed on and schedules nothing`() = runTest {
        coEvery { delegate.respond(id, any()) } returns
            CalendarResult.Failure(CalendarError.NotFound)
        assertEquals(
            CalendarResult.Failure(CalendarError.NotFound),
            source.respond(id, AttendeeStatus.DECLINED)
        )
        assertEquals(0, retries)
    }

    @Test
    fun `an event or calendar that cannot be read leaves the answer as it is`() = runTest {
        coEvery { delegate.event(id) } returns CalendarResult.Failure(CalendarError.NotFound)
        assertEquals(CalendarResult.Success(Unit), source.respond(id, AttendeeStatus.ACCEPTED))
        coEvery { delegate.event(id) } returns CalendarResult.Success(event)
        coEvery { delegate.calendars() } returns CalendarResult.Failure(CalendarError.NotFound)
        source.respond(id, AttendeeStatus.ACCEPTED)
        coEvery { delegate.calendars() } returns CalendarResult.Success(emptyList())
        source.respond(id, AttendeeStatus.ACCEPTED)
        assertEquals(0, retries)
    }

    @Test
    fun `a wrapped source that cannot tell is never denied`() {
        assertEquals(false, source.denied.value)
    }
}
