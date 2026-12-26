package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppColors
import com.barmajaa.munazzimmeemalef.presentation.theme.AppMotion
import com.barmajaa.munazzimmeemalef.presentation.theme.AppThemeMode
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage

@Composable
internal fun AppTopBar(
    route: AppRoute,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    showBreadcrumb: Boolean = true,
) {
    val appColors = LocalAppColors.current
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    val routeTitle = route.displayTitle(isEnglish)
    val shortcutHint = if (isEnglish) {
        "Ctrl+K Search · Ctrl+1–9 Navigate · Ctrl+N New item"
    } else {
        "Ctrl+K للبحث · Ctrl+1–9 للتنقل · Ctrl+N لإضافة عنصر"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .heightIn(min = AppDimensions.topBarHeight)
            .padding(horizontal = AppSpacing.xxl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = routeTitle,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (!showBreadcrumb) {
                    shortcutHint
                } else if (isEnglish) {
                    "Munazzim Meem Alef  /  $routeTitle  ·  $shortcutHint"
                } else {
                    "منظّم ميم ألف  /  $routeTitle  ·  $shortcutHint"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AppTooltip(
            label = when {
                isEnglish && isDarkTheme -> "Switch to light theme"
                isEnglish -> "Switch to dark theme"
                isDarkTheme -> "التبديل إلى المظهر الفاتح"
                else -> "التبديل إلى المظهر الداكن"
            },
        ) {
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.semantics {
                    contentDescription = when {
                        isEnglish && isDarkTheme -> "Switch to light theme"
                        isEnglish -> "Switch to dark theme"
                        isDarkTheme -> "التبديل إلى المظهر الفاتح"
                        else -> "التبديل إلى المظهر الداكن"
                    }
                },
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = null,
                    tint = appColors.accent,
                    modifier = Modifier.size(AppDimensions.smallIconSize),
                )
            }
        }
        Box(
            modifier = Modifier
                .padding(start = AppSpacing.md)
                .size(AppDimensions.buttonHeight - AppSpacing.xs)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "م",
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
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

@Composable
internal fun PageHeader(
    title: String,
    description: String,
    localizedTitle: Boolean = true,
    localizedDescription: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
            localized = localizedTitle,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            localized = localizedDescription,
        )
    }
}

@Composable
internal fun SummaryCard(
    icon: ImageVector,
    title: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(AppDimensions.largeIconSize)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(AppDimensions.controlCornerRadius),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AppDimensions.smallIconSize),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.xl, vertical = AppSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(AppDimensions.largeIconSize + AppSpacing.lg)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(AppDimensions.iconSize),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                AppButton(
                    text = actionLabel,
                    onClick = onAction,
                    variant = AppButtonVariant.Secondary,
                )
            }
        }
    }
}

@Composable
internal fun QuickAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    AppButton(
        text = label,
        onClick = onClick,
        modifier = modifier,
        leadingIcon = icon,
        variant = AppButtonVariant.Secondary,
    )
}

@Composable
internal fun ThemeModeOption(
    mode: AppThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appColors: AppColors = LocalAppColors.current
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    val selectedBackground = animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = tween(AppMotion.selectionDurationMillis),
        label = "theme-option-background",
    ).value
    val selectedBorder = animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else appColors.border,
        animationSpec = tween(AppMotion.selectionDurationMillis),
        label = "theme-option-border",
    ).value
    val modeLabel = when (mode) {
        AppThemeMode.System -> if (isEnglish) "System" else mode.label
        AppThemeMode.Light -> if (isEnglish) "Light" else mode.label
        AppThemeMode.Dark -> if (isEnglish) "Dark" else mode.label
    }
    Column(
        modifier = modifier
            .background(
                selectedBackground,
                RoundedCornerShape(AppDimensions.controlCornerRadius),
            )
            .border(
                width = AppDimensions.borderWidth,
                color = selectedBorder,
                shape = RoundedCornerShape(AppDimensions.controlCornerRadius),
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(AppSpacing.lg)
            .semantics {
                contentDescription = if (isEnglish) "Theme $modeLabel" else "المظهر $modeLabel"
            },
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Icon(
            imageVector = when (mode) {
                AppThemeMode.System -> Icons.Filled.BrightnessAuto
                AppThemeMode.Light -> Icons.Filled.LightMode
                AppThemeMode.Dark -> Icons.Filled.DarkMode
            },
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(AppDimensions.smallIconSize),
        )
        Text(
            text = modeLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = when {
                isEnglish && selected -> "Selected"
                isEnglish -> "Choose theme"
                selected -> "محدد"
                else -> "اختر المظهر"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTooltip(
    label: String,
    anchorPosition: TooltipAnchorPosition = TooltipAnchorPosition.Above,
    content: @Composable () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(anchorPosition),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
        content = content,
    )
}