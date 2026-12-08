/*
 * SPDX-FileCopyrightText: Halcyon Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.hlcyn.settings.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import com.android.settingslib.spa.widget.preference.MainSwitchPreference
import com.android.settingslib.spa.widget.preference.SliderPreference
import com.android.settingslib.spa.widget.preference.SliderPreferenceModel
import com.android.settingslib.spa.widget.preference.SwitchPreferenceModel
import com.android.settingslib.spa.widget.ui.Category
import com.android.settingslib.spa.widget.ui.Footer
import kotlin.math.roundToInt

@Composable
fun HalcyonMainSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
) {
    val view = LocalView.current
    MainSwitchPreference(
        model = object : SwitchPreferenceModel {
            override val title: String = title
            override val summary: () -> String = { summary.orEmpty() }
            override val checked: () -> Boolean = { checked }
            override val changeable: () -> Boolean = { enabled }
            override val onCheckedChange: (Boolean) -> Unit = { newChecked ->
                HalcyonHaptics.performToggle(view, newChecked)
                onCheckedChange(newChecked)
            }
        },
    )
}

@Composable
fun HalcyonPreferenceGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Category(
        title = title,
        modifier = modifier,
        content = content,
    )
}

@Composable
fun HalcyonSliderPreference(
    title: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueLabel: String? = null,
    summary: String? = null,
    steps: Int = 0,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    SliderPreference(
        model = object : SliderPreferenceModel {
            override val title: String = title
            override val initValue: Int = value.roundToInt()
            override val valueRange: IntRange =
                valueRange.start.roundToInt()..valueRange.endInclusive.roundToInt()
            override val onValueChange: (Int) -> Unit = { newValue ->
                onValueChange(newValue.toFloat())
            }
            override val onValueChangeFinished: (() -> Unit)? = onValueChangeFinished
        },
    )
}

@Composable
fun HalcyonFooterInfo(
    text: String,
    modifier: Modifier = Modifier,
) {
    Footer(footerText = text)
}
