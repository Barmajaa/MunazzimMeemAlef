package com.barmajaa.munazzimmeemalef

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import com.barmajaa.munazzimmeemalef.presentation.components.AppWindowChromeState
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import java.awt.Color as AwtColor
import java.awt.Cursor
import java.awt.Dimension
import java.awt.GraphicsDevice
import java.awt.GraphicsEnvironment
import java.awt.MouseInfo
import java.awt.Point
import java.awt.Rectangle
import java.awt.Toolkit
import java.awt.Window as AwtWindow
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.event.WindowEvent
import java.awt.event.WindowFocusListener
import javax.swing.JFrame
import kotlin.math.abs

private val RESIZE_EDGE_THICKNESS = 5.dp
private val RESIZE_CORNER_SIZE = 12.dp
private const val DRAG_SLOP_PX = 5
private const val DOUBLE_CLICK_MS = 350L

private enum class ResizeEdge(
    val north: Boolean = false,
    val south: Boolean = false,
    val west: Boolean = false,
    val east: Boolean = false,
    val cursorType: Int,
) {
    North(north = true, cursorType = Cursor.N_RESIZE_CURSOR),
    South(south = true, cursorType = Cursor.S_RESIZE_CURSOR),
    West(west = true, cursorType = Cursor.W_RESIZE_CURSOR),
    East(east = true, cursorType = Cursor.E_RESIZE_CURSOR),
    NorthWest(north = true, west = true, cursorType = Cursor.NW_RESIZE_CURSOR),
    NorthEast(north = true, east = true, cursorType = Cursor.NE_RESIZE_CURSOR),
    SouthWest(south = true, west = true, cursorType = Cursor.SW_RESIZE_CURSOR),
    SouthEast(south = true, east = true, cursorType = Cursor.SE_RESIZE_CURSOR),
}

internal fun supportsWindowTransparency(): Boolean = runCatching {
    GraphicsEnvironment.getLocalGraphicsEnvironment()
        .defaultScreenDevice
        .isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)
}.getOrDefault(false)

@Composable
internal fun FrameWindowScope.rememberAppWindowChromeState(
    windowState: WindowState,
    appIcon: Painter,
    supportsTransparency: Boolean,
    onCloseRequest: () -> Unit,
): AppWindowChromeState {
    val isMaximized = windowState.placement == WindowPlacement.Maximized
    val isFullscreen = windowState.placement == WindowPlacement.Fullscreen
    val currentIsMaximized by rememberUpdatedState(isMaximized)
    val currentOnClose by rememberUpdatedState(onCloseRequest)
    var isWindowActive by remember(window) { mutableStateOf(window.isFocused) }
    val lastFloatingBounds = remember(window) {
        mutableStateOf(
            Rectangle(
                window.x,
                window.y,
                AppDimensions.windowDefaultWidth.value.toInt(),
                AppDimensions.windowDefaultHeight.value.toInt(),
            ),
        )
    }
    val lastClickTime = remember { mutableLongStateOf(0L) }
    val lastClickPoint = remember { mutableStateOf<Point?>(null) }

    LaunchedEffect(window, supportsTransparency) {
        window.minimumSize = Dimension(
            AppDimensions.windowMinimumWidth.value.toInt(),
            AppDimensions.windowMinimumHeight.value.toInt(),
        )
        if (supportsTransparency) {
            window.background = AwtColor(0, 0, 0, 0)
        }
        updateMaximizedBounds(window)
    }

    DisposableEffect(window) {
        val focusListener = object : WindowFocusListener {
            override fun windowGainedFocus(event: WindowEvent) {
                isWindowActive = true
            }

            override fun windowLostFocus(event: WindowEvent) {
                isWindowActive = false
            }
        }
        val componentListener = object : ComponentAdapter() {
            override fun componentMoved(event: ComponentEvent) {
                if (windowState.placement == WindowPlacement.Floating) {
                    lastFloatingBounds.value = window.bounds
                    updateMaximizedBounds(window)
                }
            }

            override fun componentResized(event: ComponentEvent) {
                if (windowState.placement == WindowPlacement.Floating) {
                    lastFloatingBounds.value = window.bounds
                    updateMaximizedBounds(window)
                }
            }
        }
        window.addWindowFocusListener(focusListener)
        window.addComponentListener(componentListener)
        onDispose {
            window.removeWindowFocusListener(focusListener)
            window.removeComponentListener(componentListener)
        }
    }

    val toggleMaximize = remember(window, windowState) {
        {
            if (windowState.placement == WindowPlacement.Maximized) {
                windowState.placement = WindowPlacement.Floating
            } else {
                lastFloatingBounds.value = window.bounds
                updateMaximizedBounds(window)
                windowState.placement = WindowPlacement.Maximized
            }
        }
    }

    val dragModifier = remember(window, windowState) {
        Modifier.pointerInput(window, windowState) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val pressTime = System.currentTimeMillis()
                val startMouse = MouseInfo.getPointerInfo()?.location ?: return@awaitEachGesture
                var activeStartMouse = startMouse
                var activeStartLocation = window.location
                val startBounds = window.bounds
                val startedMaximized = currentIsMaximized
                var isDragging = false

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    val currentMouse = MouseInfo.getPointerInfo()?.location ?: continue
                    val dx = currentMouse.x - startMouse.x
                    val dy = currentMouse.y - startMouse.y

                    if (!isDragging && (abs(dx) > DRAG_SLOP_PX || abs(dy) > DRAG_SLOP_PX)) {
                        isDragging = true
                        lastClickTime.longValue = 0L
                        lastClickPoint.value = null
                        if (startedMaximized) {
                            val ratioX = ((startMouse.x - startBounds.x).toDouble() /
                                startBounds.width.coerceAtLeast(1)).coerceIn(0.15, 0.85)
                            val pointerOffsetY = (startMouse.y - startBounds.y)
                                .coerceIn(10, AppDimensions.windowTitleBarHeight.value.toInt() - 8)
                            val restoredWidth = lastFloatingBounds.value.width
                                .coerceAtLeast(AppDimensions.windowMinimumWidth.value.toInt())
                            val restoredHeight = lastFloatingBounds.value.height
                                .coerceAtLeast(AppDimensions.windowMinimumHeight.value.toInt())
                            val targetX = currentMouse.x - (restoredWidth * ratioX).toInt()
                            val targetY = currentMouse.y - pointerOffsetY
                            windowState.position = WindowPosition(targetX.dp, targetY.dp)
                            windowState.size = DpSize(restoredWidth.dp, restoredHeight.dp)
                            windowState.placement = WindowPlacement.Floating
                            window.setBounds(targetX, targetY, restoredWidth, restoredHeight)
                            activeStartMouse = currentMouse
                            activeStartLocation = Point(targetX, targetY)
                        }
                    }

                    if (isDragging) {
                        change.consume()
                        window.setLocation(
                            activeStartLocation.x + (currentMouse.x - activeStartMouse.x),
                            activeStartLocation.y + (currentMouse.y - activeStartMouse.y),
                        )
                    }
                }

                if (!isDragging) {
                    val previousPoint = lastClickPoint.value
                    val isNearPreviousClick = previousPoint != null &&
                        abs(startMouse.x - previousPoint.x) <= DRAG_SLOP_PX &&
                        abs(startMouse.y - previousPoint.y) <= DRAG_SLOP_PX
                    if (isNearPreviousClick && (pressTime - lastClickTime.longValue) in 1..DOUBLE_CLICK_MS) {
                        lastClickTime.longValue = 0L
                        lastClickPoint.value = null
                        toggleMaximize()
                    } else {
                        lastClickTime.longValue = pressTime
                        lastClickPoint.value = startMouse
                    }
                }
            }
        }
    }

    return AppWindowChromeState(
        isMaximized = isMaximized || isFullscreen,
        isActive = isWindowActive,
        supportsRoundedCorners = supportsTransparency,
        icon = appIcon,
        onMinimize = { windowState.isMinimized = true },
        onToggleMaximize = toggleMaximize,
        onClose = { currentOnClose() },
        dragModifier = dragModifier,
        resizeOverlay = {
            if (!isMaximized && !isFullscreen) {
                WindowResizeOverlay(window = window)
            }
        },
    )
}

@Composable
private fun WindowResizeOverlay(window: AwtWindow) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Edges (inset from corners so corner handles take priority)
            WindowResizeHandle(
                window = window,
                edge = ResizeEdge.North,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = RESIZE_CORNER_SIZE)
                    .height(RESIZE_EDGE_THICKNESS),
            )
            WindowResizeHandle(
                window = window,
                edge = ResizeEdge.South,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = RESIZE_CORNER_SIZE)
                    .height(RESIZE_EDGE_THICKNESS),
            )
            WindowResizeHandle(
                window = window,
                edge = ResizeEdge.West,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .padding(vertical = RESIZE_CORNER_SIZE)
                    .width(RESIZE_EDGE_THICKNESS),
            )
            WindowResizeHandle(
                window = window,
                edge = ResizeEdge.East,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = RESIZE_CORNER_SIZE)
                    .width(RESIZE_EDGE_THICKNESS),
            )

            // Corners
            WindowResizeHandle(
                window = window,
                edge = ResizeEdge.NorthWest,
                modifier = Modifier.align(Alignment.TopStart).size(RESIZE_CORNER_SIZE),
            )
            WindowResizeHandle(
                window = window,
                edge = ResizeEdge.NorthEast,
                modifier = Modifier.align(Alignment.TopEnd).size(RESIZE_CORNER_SIZE),
            )
            WindowResizeHandle(
                window = window,
                edge = ResizeEdge.SouthWest,
                modifier = Modifier.align(Alignment.BottomStart).size(RESIZE_CORNER_SIZE),
            )
            WindowResizeHandle(
                window = window,
                edge = ResizeEdge.SouthEast,
                modifier = Modifier.align(Alignment.BottomEnd).size(RESIZE_CORNER_SIZE),
            )
        }
    }
}

@Composable
private fun WindowResizeHandle(
    window: AwtWindow,
    edge: ResizeEdge,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(edge.cursorType)))
            .pointerInput(window, edge) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startMouse = MouseInfo.getPointerInfo()?.location ?: return@awaitEachGesture
                    val startBounds = window.bounds
                    val minWidth = window.minimumSize.width.coerceAtLeast(1)
                    val minHeight = window.minimumSize.height.coerceAtLeast(1)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        change.consume()
                        val currentMouse = MouseInfo.getPointerInfo()?.location ?: continue
                        val dx = currentMouse.x - startMouse.x
                        val dy = currentMouse.y - startMouse.y

                        var newX = startBounds.x
                        var newY = startBounds.y
                        var newWidth = startBounds.width
                        var newHeight = startBounds.height

                        if (edge.east) {
                            newWidth = (startBounds.width + dx).coerceAtLeast(minWidth)
                        }
                        if (edge.west) {
                            newWidth = (startBounds.width - dx).coerceAtLeast(minWidth)
                            newX = startBounds.x + (startBounds.width - newWidth)
                        }
                        if (edge.south) {
                            newHeight = (startBounds.height + dy).coerceAtLeast(minHeight)
                        }
                        if (edge.north) {
                            newHeight = (startBounds.height - dy).coerceAtLeast(minHeight)
                            newY = startBounds.y + (startBounds.height - newHeight)
                        }

                        if (newX != window.x || newY != window.y ||
                            newWidth != window.width || newHeight != window.height
                        ) {
                            window.setBounds(newX, newY, newWidth, newHeight)
                        }
                    }
                }
            },
    )
}

private fun updateMaximizedBounds(window: AwtWindow) {
    val frame = window as? JFrame ?: return
    val gc = frame.graphicsConfiguration ?: return
    val bounds = gc.bounds
    val insets = Toolkit.getDefaultToolkit().getScreenInsets(gc)
    frame.maximizedBounds = Rectangle(
        bounds.x + insets.left,
        bounds.y + insets.top,
        (bounds.width - insets.left - insets.right).coerceAtLeast(1),
        (bounds.height - insets.top - insets.bottom).coerceAtLeast(1),
    )
}
