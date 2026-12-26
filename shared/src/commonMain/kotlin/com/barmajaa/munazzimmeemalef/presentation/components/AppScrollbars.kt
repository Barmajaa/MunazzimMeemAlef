package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions

@Composable
internal expect fun AppVerticalScrollbar(scrollState: ScrollState, modifier: Modifier = Modifier)

@Composable
internal expect fun AppHorizontalScrollbar(scrollState: ScrollState, modifier: Modifier = Modifier)

@Composable
internal fun AppVerticalScrollArea(
    modifier: Modifier,
    scrollState: ScrollState = rememberScrollState(),
    fillViewport: Boolean = false,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillViewport) Modifier.fillMaxHeight() else Modifier)
                .padding(end = AppDimensions.scrollbarHitTargetSize)
                .verticalScroll(scrollState),
            verticalArrangement = verticalArrangement,
            content = content,
        )
        if (scrollState.maxValue > 0) {
            AppVerticalScrollbar(
                scrollState = scrollState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(AppDimensions.scrollbarHitTargetSize)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
internal fun AppHorizontalScrollArea(
    modifier: Modifier,
    scrollState: ScrollState = rememberScrollState(),
    enabled: Boolean = true,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable RowScope.() -> Unit,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState, enabled),
            horizontalArrangement = horizontalArrangement,
            content = content,
        )
        if (scrollState.maxValue > 0) {
            AppHorizontalScrollbar(
                scrollState = scrollState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppDimensions.scrollbarHitTargetSize),
            )
        }
    }
}