package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage

@Immutable
data class AppWindowChromeState(
    val isMaximized: Boolean,
    val isActive: Boolean = true,
    val supportsRoundedCorners: Boolean = true,
    val icon: Painter? = null,
    val onMinimize: () -> Unit,
    val onToggleMaximize: () -> Unit,
    val onClose: () -> Unit,
    val dragModifier: Modifier = Modifier,
    val resizeOverlay: @Composable () -> Unit = {},
)

private enum class WindowControlKind {
    Minimize,
    Maximize,
    Restore,
    Close,
}

@Composable
internal fun AppWindowFrame(
    route: AppRoute,
    chrome: AppWindowChromeState,
    content: @Composable () -> Unit,
) {
    val appColors = LocalAppColors.current
    val useRoundedFrame = chrome.supportsRoundedCorners && !chrome.isMaximized
    val windowShape = if (useRoundedFrame) {
        RoundedCornerShape(AppDimensions.windowCornerRadius)
    } else {
        RectangleShape
    }
    val borderStroke = if (chrome.isMaximized) {
        null
    } else {
        BorderStroke(
            width = AppDimensions.borderWidth,
            color = if (chrome.isActive) appColors.border else appColors.divider,
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = windowShape,
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            border = borderStroke,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                AppWindowTitleBar(route = route, chrome = chrome)
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    content()
                }
            }
        }
        if (!chrome.isMaximized) {
            chrome.resizeOverlay()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppWindowTitleBar(
    route: AppRoute,
    chrome: AppWindowChromeState,
    modifier: Modifier = Modifier,
) {
    val appColors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val isEnglish = language == AppLanguage.English
    val contentAlpha = if (chrome.isActive) 1f else 0.68f
    val titleColor = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha)
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
    val routeTitle = route.displayTitle(isEnglish)

    val minimizeLabel = if (isEnglish) "Minimize window" else "تصغير النافذة"
    val maximizeLabel = when {
        isEnglish && chrome.isMaximized -> "Restore window"
        isEnglish -> "Maximize window"
        chrome.isMaximized -> "استعادة النافذة"
        else -> "تكبير النافذة"
    }
    val closeLabel = if (isEnglish) "Close window" else "إغلاق النافذة"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(appColors.sidebar),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppDimensions.windowTitleBarHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(chrome.dragModifier)
                    .padding(horizontal = AppSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                if (chrome.icon != null) {
                    Image(
                        painter = chrome.icon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(AppDimensions.windowIconSize)
                            .clip(RoundedCornerShape(6.dp)),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(AppDimensions.windowIconSize)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = contentAlpha),
                                RoundedCornerShape(6.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "م",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Text(
                    text = language.appName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    localized = false,
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.labelLarge,
                    color = mutedColor,
                    localized = false,
                )
                Text(
                    text = routeTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = mutedColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    localized = false,
                )
            }

            Row(
                modifier = Modifier.fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WindowControlButton(
                    kind = WindowControlKind.Minimize,
                    label = minimizeLabel,
                    isActive = chrome.isActive,
                    onClick = chrome.onMinimize,
                )
                WindowControlButton(
                    kind = if (chrome.isMaximized) WindowControlKind.Restore else WindowControlKind.Maximize,
                    label = maximizeLabel,
                    isActive = chrome.isActive,
                    onClick = chrome.onToggleMaximize,
                )
                WindowControlButton(
                    kind = WindowControlKind.Close,
                    label = closeLabel,
                    isActive = chrome.isActive,
                    onClick = chrome.onClose,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppDimensions.borderWidth)
                .background(appColors.border),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WindowControlButton(
    kind: WindowControlKind,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val appColors = LocalAppColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val isClose = kind == WindowControlKind.Close

    val targetContainerColor = when {
        isClose && isPressed -> appColors.error.copy(alpha = 0.88f)
        isClose && isHovered -> appColors.error
        isPressed -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
        isHovered -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        else -> Color.Transparent
    }
    val targetIconColor = when {
        isClose && (isHovered || isPressed) -> appColors.onError
        isActive -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    }
    val containerColor by animateColorAsState(
        targetValue = targetContainerColor,
        animationSpec = tween(durationMillis = 120),
    )
    val iconColor by animateColorAsState(
        targetValue = targetIconColor,
        animationSpec = tween(durationMillis = 120),
    )

    AppTooltip(
        label = label,
        anchorPosition = TooltipAnchorPosition.Below,
    ) {
        Box(
            modifier = Modifier
                .width(AppDimensions.windowControlButtonWidth)
                .fillMaxHeight()
                .background(containerColor)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            WindowControlGlyph(kind = kind, color = iconColor)
        }
    }
}

@Composable
private fun WindowControlGlyph(
    kind: WindowControlKind,
    color: Color,
) {
    Canvas(modifier = Modifier.size(12.dp)) {
        val strokeWidth = 1.35.dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        when (kind) {
            WindowControlKind.Minimize -> {
                val y = size.height / 2f
                drawLine(
                    color = color,
                    start = Offset(1.dp.toPx(), y),
                    end = Offset(size.width - 1.dp.toPx(), y),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
            }

            WindowControlKind.Maximize -> {
                val inset = 1.25.dp.toPx()
                val side = size.minDimension - inset * 2f
                drawRoundRect(
                    color = color,
                    topLeft = Offset(inset, inset),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                    style = stroke,
                )
            }

            WindowControlKind.Restore -> {
                val frontTop = 3.2.dp.toPx()
                val frontLeft = 1.2.dp.toPx()
                val frontSide = size.minDimension - frontTop - frontLeft
                val offset = 2.dp.toPx()
                val corner = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx())

                // Back peeking frame (top and right edges only so it never bleeds through front)
                val backLeft = frontLeft + offset
                val backTop = frontTop - offset
                val backRight = backLeft + frontSide
                val backBottom = backTop + frontSide
                drawLine(
                    color = color,
                    start = Offset(backLeft + 1.dp.toPx(), backTop),
                    end = Offset(backRight - 1.dp.toPx(), backTop),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = Offset(backRight, backTop + 1.dp.toPx()),
                    end = Offset(backRight, backBottom - 1.dp.toPx()),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                // Front square
                drawRoundRect(
                    color = color,
                    topLeft = Offset(frontLeft, frontTop),
                    size = Size(frontSide, frontSide),
                    cornerRadius = corner,
                    style = stroke,
                )
            }

            WindowControlKind.Close -> {
                val inset = 1.5.dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(inset, inset),
                    end = Offset(size.width - inset, size.height - inset),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = Offset(size.width - inset, inset),
                    end = Offset(inset, size.height - inset),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
