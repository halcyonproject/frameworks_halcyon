/*
 * SPDX-FileCopyrightText: Halcyon Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.settings.ui

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.framework.compose.LocalNavController
import com.android.settingslib.spa.framework.compose.NavControllerWrapper
import com.android.settingslib.spa.framework.theme.SettingsDimension
import com.android.settingslib.spa.framework.theme.SettingsShape
import com.android.settingslib.spa.framework.theme.SettingsSize
import com.android.settingslib.spa.framework.theme.SettingsSpace
import com.android.settingslib.spa.widget.preference.ZeroStatePreference
import com.android.settingslib.spa.widget.scaffold.MoreOptionsAction
import com.android.settingslib.spa.widget.scaffold.SearchScaffold
import com.android.settingslib.spa.widget.ui.LazyCategory
import com.android.settingslib.spa.widget.ui.SettingsBody
import com.android.settingslib.spa.widget.ui.SettingsTitle
import org.hlcyn.ui.components.rememberDrawablePainter

data class HalcyonAppItem(
    val packageName: String,
    val label: String,
    val icon: Drawable? = null,
    val subtitle: String? = null,
    val isSystem: Boolean = false,
    val groupTitle: String? = null,
    val badge: String? = null,
)

@Composable
fun HalcyonAppList(
    title: String,
    apps: List<HalcyonAppItem>,
    onAppClick: (HalcyonAppItem) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    showSystemAppsOption: Boolean = true,
    showSystemLabel: String = "Show system apps",
    hideSystemLabel: String = "Hide system apps",
    emptyTitle: String = "No apps",
    extraMenuActions: List<Pair<String, () -> Unit>> = emptyList(),
) {
    var showSystem by rememberSaveable { mutableStateOf(false) }
    val navController = remember(onNavigateBack) {
        object : NavControllerWrapper {
            override fun navigate(route: String, popUpCurrent: Boolean) = Unit
            override fun navigateBack() = onNavigateBack()
        }
    }

    CompositionLocalProvider(LocalNavController provides navController) {
        SearchScaffold(
            title = title,
            actions = {
                if (showSystemAppsOption || extraMenuActions.isNotEmpty()) {
                    MoreOptionsAction {
                        if (showSystemAppsOption) {
                            MenuItem(
                                text = if (showSystem) hideSystemLabel else showSystemLabel,
                                onClick = { showSystem = !showSystem },
                            )
                        }
                        extraMenuActions.forEach { (label, onClick) ->
                            MenuItem(text = label, onClick = onClick)
                        }
                    }
                }
            },
        ) { bottomPadding, searchQuery ->
            if (isLoading) {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(bottom = bottomPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
                return@SearchScaffold
            }

            val query = searchQuery()
            val filtered = remember(apps, showSystem, query) {
                apps.filter { app ->
                    (showSystem || !app.isSystem) &&
                        (query.isBlank() ||
                            app.label.contains(query, ignoreCase = true) ||
                            app.packageName.contains(query, ignoreCase = true))
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(bottom = bottomPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    ZeroStatePreference(
                        icon = Icons.Filled.Apps,
                        text = emptyTitle,
                    )
                }
                return@SearchScaffold
            }

            LazyCategory(
                count = filtered.size,
                key = { index -> filtered[index].packageName },
                bottomPadding = bottomPadding,
                groupTitle = { index -> filtered[index].groupTitle },
            ) { index ->
                val app = filtered[index]
                HalcyonAppRow(
                    app = app,
                    onClick = { onAppClick(app) },
                )
            }
        }
    }
}

@Composable
private fun HalcyonAppRow(
    app: HalcyonAppItem,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = SettingsDimension.preferenceMinHeight)
            .background(
                color = MaterialTheme.colorScheme.surfaceBright,
                shape = SettingsShape.CornerExtraSmall2,
            )
            .clickable(onClick = onClick)
            .padding(end = SettingsDimension.itemPaddingEnd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.width(SettingsDimension.itemPaddingStart))
        app.icon?.let { drawable ->
            Box(
                modifier = Modifier.size(SettingsSize.medium3),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = rememberDrawablePainter(drawable),
                    contentDescription = null,
                    modifier = Modifier.size(SettingsDimension.appIconItemSize),
                )
            }
            Spacer(modifier = Modifier.width(SettingsSpace.extraSmall6))
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = SettingsDimension.itemPaddingVertical),
        ) {
            SettingsTitle(title = app.label)
            SettingsBody(body = app.subtitle ?: app.packageName, maxLines = 1)
        }
        if (!app.badge.isNullOrEmpty()) {
            Spacer(modifier = Modifier.width(SettingsSpace.extraSmall4))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(
                    text = app.badge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
        }
    }
}
