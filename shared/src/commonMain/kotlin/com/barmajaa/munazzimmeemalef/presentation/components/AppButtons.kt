package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppMotion
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage

enum class AppButtonVariant {
    Primary,
    Secondary,
    Outlined,
    Text,
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    variant: AppButtonVariant = AppButtonVariant.Primary,
) {
    val appColors = LocalAppColors.current
    val buttonModifier = modifier.heightIn(min = AppDimensions.buttonHeight)
    val content: @Composable () -> Unit = {
        AppButtonContent(
            text = text,
            leadingIcon = leadingIcon,
            loading = loading,
        )
    }

    when (variant) {
        AppButtonVariant.Primary -> Button(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled && !loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = appColors.primaryAction,
                contentColor = appColors.onPrimaryAction,
            ),
            content = { content() },
        )

        AppButtonVariant.Secondary -> Button(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled && !loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            content = { content() },
        )

        AppButtonVariant.Outlined -> OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled && !loading,
            content = { content() },
        )

        AppButtonVariant.Text -> TextButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled && !loading,
            content = { content() },
        )
    }
}

@Composable
private fun AppButtonContent(
    text: String,
    leadingIcon: ImageVector?,
    loading: Boolean,
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedContent(
            targetState = loading,
            transitionSpec = {
                fadeIn(animationSpec = tween(AppMotion.selectionDurationMillis)) togetherWith
                    fadeOut(animationSpec = tween(AppMotion.selectionDurationMillis))
            },
            label = "button-loading-state",
        ) { isLoading ->
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(AppDimensions.smallIconSize),
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp,
                )
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(AppDimensions.smallIconSize),
                )
            }
        }
        if (loading || leadingIcon != null) {
            Spacer(modifier = Modifier.size(AppSpacing.sm))
        }
        Text(text = text)
    }
}

@Composable
fun AppIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val renderedDescription = localizedAppText(contentDescription, LocalAppLanguage.current)
    IconButton(
        onClick = onClick,
        modifier = modifier.size(AppDimensions.controlSize),
        enabled = enabled,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = renderedDescription,
            modifier = Modifier.size(AppDimensions.smallIconSize),
        )
    }
}

@Composable
fun AppFloatingActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val renderedDescription = localizedAppText(contentDescription, LocalAppLanguage.current)
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = LocalAppColors.current.primaryAction,
        contentColor = LocalAppColors.current.onPrimaryAction,
    ) {
        Icon(imageVector = icon, contentDescription = renderedDescription)
    }
}