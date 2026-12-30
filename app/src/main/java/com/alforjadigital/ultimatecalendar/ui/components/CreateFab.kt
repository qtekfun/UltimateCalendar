// SPDX-FileCopyrightText: 2026 UltimateCalendar contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatecalendar.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.alforjadigital.ultimatecalendar.R

/**
 * The "Create" button of a wide window: icon and label. A phone has it beside the views, in
 * [ViewBar].
 */
@Composable
fun CreateFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.shell_create)
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = description },
        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
        text = { Text(stringResource(R.string.shell_create)) }
    )
}

@ComponentPreviews
@Composable
internal fun CreateFabPreview() {
    PreviewSurface {
        Box { CreateFab(onClick = {}) }
    }
}
