@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage

@Composable
internal actual fun AppVerticalScrollbar(scrollState: ScrollState, modifier: Modifier) {
    AppScrollbar(scrollState = scrollState, modifier = modifier, isVertical = true)
}

@Composable
internal actual fun AppHorizontalScrollbar(scrollState: ScrollState, modifier: Modifier) {
    AppScrollbar(scrollState = scrollState, modifier = modifier, isVertical = false)
}

@Composable
private fun AppScrollbar(scrollState: ScrollState, modifier: Modifier, isVertical: Boolean) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    var isDragging by remember(scrollState) { mutableStateOf(false) }
    val isActive = isHovered || isDragging
    val colorScheme = MaterialTheme.colorScheme
    val thumbColor by animateColorAsState(
        targetValue = if (isActive) colorScheme.primary else colorScheme.primary.copy(alpha = 0.62f),
        animationSpec = tween(durationMillis = 160),
        label = "scrollbar-thumb-color",
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (isActive) 12.dp else 8.dp,
        animationSpec = tween(durationMillis = 160),
        label = "scrollbar-thumb-width",
    )
    val density = LocalDensity.current
    val reverseHorizontalDirection = !isVertical && LocalLayoutDirection.current == LayoutDirection.Rtl
    val language = LocalAppLanguage.current
    val scrollbarLabel = when {
        isVertical && language == AppLanguage.English -> "Vertical scrollbar"
        isVertical -> "شريط التمرير العمودي"
        language == AppLanguage.English -> "Horizontal scrollbar"
        else -> "شريط التمرير الأفقي"
    }

    Box(
        modifier = modifier
            .hoverable(interactionSource)
            .pointerInput(scrollState, isVertical, reverseHorizontalDirection) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                ) { change, dragAmount ->
                    change.consume()
                    val trackLength = if (isVertical) size.height.toFloat() else size.width.toFloat()
                    val thumbLength = scrollbarThumbLength(
                        trackLength = trackLength,
                        viewportSize = scrollState.viewportSize,
                        maxValue = scrollState.maxValue,
                        minimumThumbLength = with(density) { 32.dp.toPx() },
                    )
                    val scrollableTrackLength = trackLength - thumbLength
                    if (scrollableTrackLength > 0f) {
                        val scrollRange = scrollState.maxValue.toFloat()
                        val pointerDelta = if (isVertical) dragAmount.y else dragAmount.x
                        val scrollDelta = if (reverseHorizontalDirection) -pointerDelta else pointerDelta
                        scrollState.dispatchRawDelta(scrollDelta * scrollRange / scrollableTrackLength)
                    }
                }
            }
            .semantics { contentDescription = scrollbarLabel },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawScrollbar(
                scrollState = scrollState,
                isVertical = isVertical,
                reverseHorizontalDirection = reverseHorizontalDirection,
                thumbWidth = with(density) { thumbWidth.toPx() },
                thumbColor = thumbColor,
                trackColor = colorScheme.outlineVariant.copy(alpha = 0.72f),
                railThickness = with(density) { 2.dp.toPx() },
                minimumThumbLength = with(density) { 32.dp.toPx() },
            )
        }
    }
}

private fun DrawScope.drawScrollbar(
    scrollState: ScrollState,
    isVertical: Boolean,
    reverseHorizontalDirection: Boolean,
    thumbWidth: Float,
    thumbColor: Color,
    trackColor: Color,
    railThickness: Float,
    minimumThumbLength: Float,
) {
    val trackLength = if (isVertical) size.height else size.width
    val thumbLength = scrollbarThumbLength(
        trackLength = trackLength,
        viewportSize = scrollState.viewportSize,
        maxValue = scrollState.maxValue,
        minimumThumbLength = minimumThumbLength,
    )
    val logicalThumbStart = (trackLength - thumbLength) *
        (scrollState.value.toFloat() / scrollState.maxValue.coerceAtLeast(1))
    val thumbStart = if (reverseHorizontalDirection) {
        trackLength - thumbLength - logicalThumbStart
    } else {
        logicalThumbStart
    }
    val actualThumbWidth = minOf(thumbWidth, if (isVertical) size.width else size.height)
    val trackTopLeft: Offset
    val trackSize: Size
    val thumbTopLeft: Offset
    val thumbSize: Size

    if (isVertical) {
        trackTopLeft = Offset((size.width - railThickness) / 2f, 0f)
        trackSize = Size(railThickness, size.height)
        thumbTopLeft = Offset((size.width - actualThumbWidth) / 2f, thumbStart)
        thumbSize = Size(actualThumbWidth, thumbLength)
    } else {
        trackTopLeft = Offset(0f, (size.height - railThickness) / 2f)
        trackSize = Size(size.width, railThickness)
        thumbTopLeft = Offset(thumbStart, (size.height - actualThumbWidth) / 2f)
        thumbSize = Size(thumbLength, actualThumbWidth)
    }

    drawRoundRect(
        color = trackColor,
        topLeft = trackTopLeft,
        size = trackSize,
        cornerRadius = CornerRadius(railThickness),
    )
    drawRoundRect(
        color = thumbColor,
        topLeft = thumbTopLeft,
        size = thumbSize,
        cornerRadius = CornerRadius(actualThumbWidth / 2f),
    )
}

private fun scrollbarThumbLength(
    trackLength: Float,
    viewportSize: Int,
    maxValue: Int,
    minimumThumbLength: Float,
): Float {
    if (trackLength <= 0f) return 0f
    val viewportLength = viewportSize.toFloat().coerceAtLeast(1f)
    val totalContentLength = viewportLength + maxValue.coerceAtLeast(0)
    val proportionalLength = trackLength * viewportLength / totalContentLength
    return proportionalLength.coerceAtLeast(minimumThumbLength.coerceAtMost(trackLength))
}