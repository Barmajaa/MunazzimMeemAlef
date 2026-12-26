package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppMotion
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(AppDimensions.cardCornerRadius),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.animateContentSize(
            animationSpec = tween(AppMotion.layoutDurationMillis),
        ),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(AppDimensions.borderWidth, LocalAppColors.current.border),
        content = content,
    )
}