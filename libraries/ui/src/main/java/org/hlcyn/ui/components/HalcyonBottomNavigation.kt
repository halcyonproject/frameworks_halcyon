/*
 * Copyright (C) 2026 Halcyon Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */
package org.hlcyn.ui.components

import android.view.View
import android.view.ViewGroup
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.viewinterop.AndroidView
import eightbitlab.com.blurview.BlurTarget
import eightbitlab.com.blurview.BlurView
import org.hlcyn.ui.R
import kotlin.math.roundToInt

private class HalcyonBottomBarState {
    var indicatorTargetX by mutableFloatStateOf(0f)
    var indicatorTargetWidth by mutableFloatStateOf(0f)
    var isInitialized by mutableStateOf(false)

    fun updateSelectedBounds(x: Float, width: Float) {
        indicatorTargetX = x
        indicatorTargetWidth = width
        isInitialized = true
    }
}

private class BlurSetupHolder {
    var scheduledTarget: BlurTarget? = null
    var configuredTarget: BlurTarget? = null
    var overlayColor: Int? = null
}

private val LocalHalcyonBottomBarState = compositionLocalOf<HalcyonBottomBarState?> { null }
val LocalBlurTarget = compositionLocalOf<BlurTarget?> { null }

private const val BLUR_RADIUS_DP = 12f
private const val BLUR_SCALE_FACTOR = 1f
private const val OVERLAY_ALPHA = 0.30f

@Composable
fun HalcyonFloatingBottomBar(
    modifier: Modifier = Modifier,
    blurTarget: BlurTarget? = null,
    content: @Composable RowScope.() -> Unit
) {
    val barState = remember { HalcyonBottomBarState() }
    val blurHolder = remember { BlurSetupHolder() }
    val currentBlurTarget = LocalBlurTarget.current
    val composeView = LocalView.current
    // surfaceContainerHigh at ~30% alpha for a readable frosted-glass overlay
    val overlayColor = MaterialTheme.colorScheme.surfaceContainerHigh
        .copy(alpha = OVERLAY_ALPHA)
        .toArgb()

    CompositionLocalProvider(LocalHalcyonBottomBarState provides barState) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(bottom = dimensionResource(R.dimen.nest_bottom_bar_margin_bottom)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(dimensionResource(R.dimen.nest_bottom_bar_height))
                    .clip(CircleShape)
            ) {
                // Blurred background layer
                AndroidView(
                    factory = { context ->
                        BlurView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        }
                    },
                    update = { blurView ->
                        val target = blurTarget ?: currentBlurTarget
                            ?: findBlurTarget(composeView.rootView, blurView)
                        if (target != null) {
                            blurHolder.overlayColor = overlayColor
                            if (blurHolder.configuredTarget === target) {
                                blurView.setOverlayColor(overlayColor)
                            } else if (blurHolder.scheduledTarget !== target) {
                                blurHolder.scheduledTarget = target
                                // Defer setupWith() via post so it runs after Compose's current
                                // layout pass. Calling it synchronously here causes BlurView's
                                // PreDrawBlurController.init() to invoke DecorView.draw() while
                                // Compose's measureAndLayout is still on the stack, crashing with
                                // "performMeasureAndLayout called during measure layout".
                                blurView.post {
                                    if (!blurView.isAttachedToWindow ||
                                        blurHolder.scheduledTarget !== target
                                    ) {
                                        return@post
                                    }
                                    blurHolder.configuredTarget = target
                                    blurView.background = null
                                    val blurRadiusPx = BLUR_RADIUS_DP * blurView.resources.displayMetrics.density
                                    blurView.setupWith(target, BLUR_SCALE_FACTOR, false)
                                        .setFrameClearDrawable(blurView.rootView.background)
                                        .setBlurRadius(blurRadiusPx)
                                        .setOverlayColor(blurHolder.overlayColor ?: overlayColor)
                                    blurView.invalidate()
                                }
                            }
                        } else {
                            blurHolder.scheduledTarget = null
                            blurHolder.configuredTarget = null
                            blurHolder.overlayColor = overlayColor
                            blurView.setBackgroundColor(overlayColor)
                        }
                    },
                    onRelease = { blurView ->
                        blurHolder.scheduledTarget = null
                        blurHolder.configuredTarget = null
                        blurHolder.overlayColor = null
                        blurView.setBlurAutoUpdate(false)
                    },
                    modifier = Modifier.matchParentSize()
                )

                // Sliding active indicator chip + icon row, drawn above blur
                Box(
                    modifier = Modifier
                        .padding(
                            horizontal = dimensionResource(R.dimen.nest_bottom_bar_padding_horizontal),
                            vertical = dimensionResource(R.dimen.nest_bottom_bar_padding_vertical)
                        )
                        .fillMaxSize()
                ) {
                    if (barState.isInitialized && barState.indicatorTargetWidth > 0f) {
                        val animatedX by animateFloatAsState(
                            targetValue = barState.indicatorTargetX,
                            animationSpec = spring(
                                dampingRatio = 0.8f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "indicatorX"
                        )
                        val animatedWidth by animateFloatAsState(
                            targetValue = barState.indicatorTargetWidth,
                            animationSpec = spring(
                                dampingRatio = 0.8f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "indicatorWidth"
                        )

                        Surface(
                            modifier = Modifier
                                .offset { IntOffset(animatedX.roundToInt(), 0) }
                                .width(with(LocalDensity.current) { animatedWidth.toDp() })
                                .fillMaxHeight(),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            tonalElevation = dimensionResource(R.dimen.nest_bottom_bar_indicator_tonal_elevation),
                            shadowElevation = dimensionResource(R.dimen.nest_bottom_bar_indicator_shadow_elevation)
                        ) {}
                    }

                    // Row containing the item icons and click listeners
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.nest_bottom_bar_item_spacing)
                        ),
                        content = content
                    )
                }
            }
        }
    }
}

@Composable
fun RowScope.HalcyonFloatingBottomBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val barState = LocalHalcyonBottomBarState.current

    // Smoothly fade icon color between active and inactive states
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 250),
        label = "iconColor"
    )

    Box(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .onGloballyPositioned { coordinates ->
                if (selected) {
                    val x = coordinates.positionInParent().x
                    val width = coordinates.size.width.toFloat()
                    barState?.updateSelectedBounds(x, width)
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(dimensionResource(R.dimen.nest_bottom_bar_icon_size))
        )
    }
}

@Composable
fun HalcyonBlurTargetBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
    overlay: @Composable BoxScope.() -> Unit
) {
    val compositionContext = rememberCompositionContext()
    var blurTarget by remember { mutableStateOf<BlurTarget?>(null) }
    val currentContent by rememberUpdatedState(content)

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.matchParentSize(),
            factory = { context ->
                BlurTarget(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    val composeView = ComposeView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setParentCompositionContext(compositionContext)
                        setContent {
                            Box(modifier = Modifier.fillMaxSize()) {
                                currentContent()
                            }
                        }
                    }
                    addView(composeView)
                    blurTarget = this
                }
            }
        )

        CompositionLocalProvider(LocalBlurTarget provides blurTarget) {
            overlay()
        }
    }
}

private fun findBlurTarget(root: View, excludeDescendant: View): BlurTarget? {
    if (root is BlurTarget && !isAncestor(root, excludeDescendant)) {
        return root
    }
    if (root is ViewGroup) {
        for (i in 0 until root.childCount) {
            val found = findBlurTarget(root.getChildAt(i), excludeDescendant)
            if (found != null) return found
        }
    }
    return null
}

private fun isAncestor(potentialAncestor: View, view: View): Boolean {
    var parent = view.parent
    while (parent != null) {
        if (parent === potentialAncestor) return true
        parent = parent.parent
    }
    return false
}

