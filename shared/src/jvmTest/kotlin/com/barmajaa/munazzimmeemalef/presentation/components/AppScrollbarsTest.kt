package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.Rule

class AppScrollbarsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun verticalScrollbarHasAnEasyToGrabTrackAndScrollsWhenDragged() {
        lateinit var scrollState: ScrollState

        composeRule.setContent {
            val state = rememberScrollState()
            scrollState = state
            AppVerticalScrollArea(
                modifier = Modifier.requiredSize(320.dp, 240.dp),
                scrollState = state,
            ) {
                repeat(40) { index ->
                    Text("Scrollable item $index", modifier = Modifier.height(48.dp))
                }
            }
        }
        composeRule.waitForIdle()

        val scrollbar = composeRule.onNodeWithContentDescription("شريط التمرير العمودي")
        val scrollbarBounds = scrollbar.fetchSemanticsNode().boundsInRoot
        assertTrue(
            scrollbarBounds.width >= with(composeRule.density) { 24.dp.toPx() },
            "Scrollbar hit target should be at least 24 dp wide, but was ${scrollbarBounds.width}px",
        )

        scrollbar.performTouchInput {
            down(center)
            moveTo(center + Offset(0f, with(composeRule.density) { 64.dp.toPx() }))
            up()
        }

        assertTrue(scrollState.value > 0, "Dragging the scrollbar should scroll its content")
    }

    @Test
    fun horizontalScrollbarDragFollowsRtlContentDirection() {
        lateinit var scrollState: ScrollState

        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val state = rememberScrollState()
                    scrollState = state
                    AppHorizontalScrollArea(modifier = Modifier.requiredSize(320.dp, 120.dp), scrollState = state) {
                        Text("Scrollable content", modifier = Modifier.width(800.dp))
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription("شريط التمرير الأفقي").performTouchInput {
            down(center)
            moveTo(center - Offset(with(composeRule.density) { 48.dp.toPx() }, 0f))
            up()
        }

        assertTrue(scrollState.value > 0, "Dragging the horizontal scrollbar left in RTL should advance its content")
    }

    @Test
    fun horizontalScrollbarDragPreservesLtrContentDirection() {
        lateinit var scrollState: ScrollState

        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    val state = rememberScrollState()
                    scrollState = state
                    AppHorizontalScrollArea(modifier = Modifier.requiredSize(320.dp, 120.dp), scrollState = state) {
                        Text("Scrollable content", modifier = Modifier.width(800.dp))
                    }
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription("شريط التمرير الأفقي").performTouchInput {
            down(center)
            moveTo(center + Offset(with(composeRule.density) { 48.dp.toPx() }, 0f))
            up()
        }

        assertTrue(scrollState.value > 0, "Dragging the horizontal scrollbar right in LTR should advance its content")
    }
}