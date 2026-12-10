package com.example.yearmonthwheel.ui.wheel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.launch
import kotlin.math.abs

private const val CYCLIC_MULTIPLIER = 1_000

/**
 * 基于 LazyColumn + SnapFlingBehavior 实现的高性能声明式滚轮组件。
 *
 * 特性：
 * - 在绘制阶段通过 graphicsLayer 实时计算近大远小缩放、透明度梯度与轻度 3D 滚筒倾角，避免滚动时整列重组；
 * - 支持非循环与循环两种滚动模式；
 * - 支持点击任意可见条目平滑吸附居中；
 * - 支持刻度变化触觉反馈与 TalkBack 无障碍语义。
 */
@Composable
fun <T> WheelPicker(
    items: List<T>,
    selectedIndex: Int,
    itemLabel: (T) -> String,
    onItemSelected: (index: Int, item: T) -> Unit,
    modifier: Modifier = Modifier,
    config: WheelPickerConfig = WheelPickerConfig(),
    contentPaddingHorizontal: Dp = 16.dp,
    selectedTextColor: Color = MaterialTheme.colorScheme.onSurface,
    unselectedTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    wheelContentDescription: String? = null,
) {
    if (items.isEmpty()) return

    val safeInitialIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val totalCount = if (config.isCyclic && items.size > 1) {
        items.size * CYCLIC_MULTIPLIER
    } else {
        items.size
    }
    val initialLazyIndex = remember(items.size, config.isCyclic, safeInitialIndex) {
        if (config.isCyclic && items.size > 1) {
            val middleBase = (CYCLIC_MULTIPLIER / 2) * items.size
            middleBase + safeInitialIndex
        } else {
            safeInitialIndex
        }
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialLazyIndex)
    val snapFlingBehavior = rememberSnapFlingBehavior(
        lazyListState = listState,
        snapPosition = SnapPosition.Center,
    )
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val itemHeightPx = with(density) { config.itemHeight.toPx() }.coerceAtLeast(1f)
    val latestOnItemSelected by rememberUpdatedState(onItemSelected)

    val centeredActualIndex by remember(listState, items.size, config.isCyclic) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                safeInitialIndex
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                val closest = visibleItems.minByOrNull { info ->
                    val itemCenter = info.offset + info.size / 2f
                    abs(itemCenter - viewportCenter)
                }
                val rawIndex = closest?.index ?: initialLazyIndex
                if (config.isCyclic && items.size > 1) {
                    Math.floorMod(rawIndex, items.size)
                } else {
                    rawIndex.coerceIn(0, items.lastIndex)
                }
            }
        }
    }

    var hasInitialized by remember(items.size, config.isCyclic) { mutableStateOf(false) }

    LaunchedEffect(centeredActualIndex) {
        if (hasInitialized) {
            if (config.enableHapticFeedback) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            latestOnItemSelected(centeredActualIndex, items[centeredActualIndex])
        } else {
            hasInitialized = true
        }
    }

    val verticalEdgePadding = config.itemHeight * config.halfVisibleCount
    val pivotX = when (config.horizontalAlignment) {
        Alignment.CenterStart -> 0f
        Alignment.CenterEnd -> 1f
        else -> 0.5f
    }

    LazyColumn(
        state = listState,
        flingBehavior = snapFlingBehavior,
        contentPadding = PaddingValues(vertical = verticalEdgePadding),
        modifier = modifier
            .height(config.viewportHeight)
            .then(
                if (wheelContentDescription != null) {
                    Modifier.semantics { contentDescription = wheelContentDescription }
                } else {
                    Modifier
                }
            ),
    ) {
        items(
            count = totalCount,
            key = { lazyIndex -> lazyIndex },
        ) { lazyIndex ->
            val actualIndex = if (config.isCyclic && items.size > 1) {
                Math.floorMod(lazyIndex, items.size)
            } else {
                lazyIndex
            }
            val label = itemLabel(items[actualIndex])
            val isCentered = actualIndex == centeredActualIndex
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                contentAlignment = config.horizontalAlignment,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(config.itemHeight)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                    ) {
                        coroutineScope.launch {
                            listState.animateScrollToItem(lazyIndex)
                        }
                    }
                    .semantics {
                        selected = isCentered
                    }
                    .padding(horizontal = contentPaddingHorizontal)
                    .graphicsLayer {
                        val layoutInfo = listState.layoutInfo
                        val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == lazyIndex }
                        if (itemInfo != null) {
                            val viewportCenter =
                                (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                            val itemCenter = itemInfo.offset + itemInfo.size / 2f
                            val signedDistance = (itemCenter - viewportCenter) / itemHeightPx
                            val normalized = (abs(signedDistance) / config.halfVisibleCount.toFloat())
                                .coerceIn(0f, 1f)

                            val scale = lerp(1f, config.minScale, normalized)
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(1f, config.minAlpha, normalized)
                            rotationX = (-signedDistance * (config.maxRotationX / config.halfVisibleCount))
                                .coerceIn(-config.maxRotationX, config.maxRotationX)
                            cameraDistance = 12f * density.density
                            transformOrigin = TransformOrigin(pivotX, 0.5f)
                        }
                    },
            ) {
                Text(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = config.selectedTextSize,
                    fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCentered) selectedTextColor else unselectedTextColor,
                )
            }
        }
    }
}
