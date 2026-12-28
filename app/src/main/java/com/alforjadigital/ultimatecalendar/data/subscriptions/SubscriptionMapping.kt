// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.data.subscriptions

import com.alforjadigital.ultimatecalendar.data.local.entity.SubscriptionEntity
import com.alforjadigital.ultimatecalendar.domain.subscriptions.RefreshInterval
import com.alforjadigital.ultimatecalendar.domain.subscriptions.Subscription
import com.alforjadigital.ultimatecalendar.domain.subscriptions.SubscriptionError
import java.time.Instant

/** A stored subscription as the domain sees it; the address stays behind. */
internal fun SubscriptionEntity.toDomain(): Subscription = Subscription(
    id = id,
    name = name,
    color = color,
    enabled = enabled,
    interval = RefreshInterval.ofHours(refreshHours) ?: RefreshInterval.DEFAULT,
    host = host,
    lastAttemptAt = lastAttemptAt?.let(Instant::ofEpochMilli),
    lastSuccessAt = lastSuccessAt?.let(Instant::ofEpochMilli),
    error = error?.let { name ->
        SubscriptionError.entries.firstOrNull { it.name == name } ?: SubscriptionError.NETWORK
    },
    errorCode = errorCode,
    eventCount = eventCount,
    skipped = skipped
)
