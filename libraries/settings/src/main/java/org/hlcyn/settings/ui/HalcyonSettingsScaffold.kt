/*
 * SPDX-FileCopyrightText: Halcyon Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.settings.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.framework.compose.LocalNavController
import com.android.settingslib.spa.framework.compose.NavControllerWrapper
import com.android.settingslib.spa.widget.scaffold.RegularScaffold
import com.android.settingslib.spa.widget.scaffold.SettingsScaffold

@Composable
fun HalcyonSettingsScaffold(
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    scrollable: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val navController = remember(onNavigateBack) {
        object : NavControllerWrapper {
            override fun navigate(route: String, popUpCurrent: Boolean) = Unit
            override fun navigateBack() = onNavigateBack()
        }
    }

    CompositionLocalProvider(LocalNavController provides navController) {
        if (scrollable) {
            RegularScaffold(
                title = title,
                actions = actions,
            ) {
                Column(
                    modifier = modifier.padding(contentPadding),
                    content = content,
                )
            }
        } else {
            SettingsScaffold(
                title = title,
                actions = actions,
            ) { paddingValues ->
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(contentPadding),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        content = content,
                    )
                }
            }
        }
    }
}
