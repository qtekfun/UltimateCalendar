// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.sync.engine

import com.alforjadigital.ultimatecalendar.data.local.UltimateCalendarDatabase
import com.alforjadigital.ultimatecalendar.data.remote.caldav.CalDav
import com.alforjadigital.ultimatecalendar.sync.queue.OperationQueue
import com.alforjadigital.ultimatecalendar.sync.queue.ProcessResult
import java.time.Clock
import javax.inject.Inject

/** Sends the queued local changes of an account (SPEC §5). */
class PushSync @Inject constructor(
    private val database: UltimateCalendarDatabase,
    private val queue: OperationQueue,
    private val clock: Clock
) {
    suspend fun push(dav: CalDav, accountId: Long): ProcessResult = queue.process(
        accountId,
        EventOperationExecutor(
            dav,
            database,
            EventMerger(database, queue, clock.zone),
            clock
        )
    )
}
