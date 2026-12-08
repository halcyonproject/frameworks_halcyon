/*
 * SPDX-FileCopyrightText: Halcyon Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import com.android.settingslib.spa.widget.preference.Preference
import com.android.settingslib.spa.widget.preference.PreferenceModel
import com.android.settingslib.spa.widget.preference.SwitchPreference
import com.android.settingslib.spa.widget.preference.SwitchPreferenceModel

@Composable
fun HalcyonPreference(
    title: String,
    summary: String? = null,
    modifier: Modifier = Modifier,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    checked: Boolean? = null,
    onClick: (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
) {
    if (checked != null && onCheckedChange != null) {
        val view = LocalView.current
        SwitchPreference(
            model = object : SwitchPreferenceModel {
                override val title: String = title
                override val summary: () -> CharSequence = { summary.orEmpty() }
                override val icon: (@Composable () -> Unit)? = icon
                override val checked: () -> Boolean? = { checked }
                override val onCheckedChange: ((Boolean) -> Unit) = { newChecked ->
                    HalcyonHaptics.performToggle(view, newChecked)
                    onCheckedChange(newChecked)
                }
            },
        )
    } else {
        Preference(
            model = object : PreferenceModel {
                override val title: String = title
                override val summary: () -> CharSequence = { summary.orEmpty() }
                override val icon: (@Composable () -> Unit)? = icon
                override val onClick: (() -> Unit)? = onClick
            },
        )
    }
}
