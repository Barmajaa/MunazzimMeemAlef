package com.barmajaa.munazzimmeemalef.presentation.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.presentation.components.AppTooltip
import com.barmajaa.munazzimmeemalef.presentation.components.AppVerticalScrollArea
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppMotion
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text

@Composable
internal fun NavigationSidebar(
    selectedRoute: AppRoute,
    isCollapsed: Boolean,
    showCollapseToggle: Boolean,
    onToggleCollapse: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
) {
    val appColors = LocalAppColors.current
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    val animatedSidebarWidth = animateDpAsState(
        targetValue = if (isCollapsed) AppDimensions.collapsedSidebarWidth else AppDimensions.sidebarWidth,
        animationSpec = tween(AppMotion.layoutDurationMillis),
        label = "navigation-sidebar-width",
    ).value
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .width(animatedSidebarWidth)
            .background(appColors.sidebar),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (isCollapsed) AppSpacing.xs else AppSpacing.md,
                        vertical = AppSpacing.lg,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandMark(size = if (isCollapsed) AppDimensions.collapsedBrandMarkSize else AppDimensions.brandMarkSize)
                if (!isCollapsed) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = AppSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        Text(
                            text = if (isEnglish) "Munazzim" else "منظّم",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (isEnglish) "Personal workspace" else "مساحة عمل شخصية",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (showCollapseToggle) {
                    val tooltip = when {
                        isEnglish && isCollapsed -> "Expand navigation"
                        isEnglish -> "Collapse navigation"
                        isCollapsed -> "توسيع قائمة التنقل"
                        else -> "طيّ قائمة التنقل"
                    }
                    AppTooltip(label = tooltip) {
                        IconButton(
                            onClick = onToggleCollapse,
                            modifier = Modifier
                                .size(
                                    if (isCollapsed) AppDimensions.collapsedControlSize else AppDimensions.controlSize,
                                )
                                .semantics { contentDescription = tooltip },
                        ) {
                            val chevronIcon = when {
                                isEnglish && isCollapsed -> Icons.Filled.ChevronRight
                                isEnglish -> Icons.Filled.ChevronLeft
                                isCollapsed -> Icons.Filled.ChevronLeft
                                else -> Icons.Filled.ChevronRight
                            }
                            Icon(
                                imageVector = chevronIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            AppVerticalScrollArea(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                fillViewport = true,
            ) {
                if (!isCollapsed) {
                    NavigationGroupLabel(label = if (isEnglish) "Workspace" else "مساحة العمل")
                }
                AppRoute.entries.filter { it != AppRoute.Settings }.forEach { route ->
                    NavigationItem(
                        route = route,
                        selected = selectedRoute == route,
                        isCollapsed = isCollapsed,
                        isEnglish = isEnglish,
                        onClick = { onNavigate(route) },
                    )
                }

                if (!isCollapsed) {
                    Spacer(modifier = Modifier.height(AppSpacing.lg))
                    NavigationGroupLabel(label = if (isEnglish) "Preferences" else "التفضيلات")
                }
                NavigationItem(
                    route = AppRoute.Settings,
                    selected = selectedRoute == AppRoute.Settings,
                    isCollapsed = isCollapsed,
                    isEnglish = isEnglish,
                    onClick = { onNavigate(AppRoute.Settings) },
                )
            }

            if (!isCollapsed) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.lg)
                        .background(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            RoundedCornerShape(AppDimensions.controlCornerRadius),
                        )
                        .padding(AppSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandMark(size = AppDimensions.largeIconSize)
                    Column(
                        modifier = Modifier.padding(start = AppSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
                    ) {
                        Text(
                            if (isEnglish) "Your workspace" else "مساحة عملك",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            if (isEnglish) "Ready when you are" else "جاهزة عندما تكون مستعدًا",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(AppDimensions.borderWidth)
                .background(appColors.border),
        )
    }
}

@Composable
private fun BrandMark(size: androidx.compose.ui.unit.Dp = AppDimensions.brandMarkSize) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(size)
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(AppDimensions.controlCornerRadius)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "م",
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun NavigationGroupLabel(label: String) {
    Text(
        text = label,
        modifier = Modifier.padding(
            start = AppSpacing.xl,
            end = AppSpacing.md,
            bottom = AppSpacing.sm,
            top = AppSpacing.xs,
        ),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun NavigationItem(
    route: AppRoute,
    selected: Boolean,
    isCollapsed: Boolean,
    isEnglish: Boolean,
    onClick: () -> Unit,
) {
    val title = route.displayTitle(isEnglish)
    val selectedColor = MaterialTheme.colorScheme.primaryContainer
    val itemColor = if (selected) selectedColor else androidx.compose.ui.graphics.Color.Transparent
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val animatedItemColor = animateColorAsState(
        targetValue = itemColor,
        animationSpec = tween(AppMotion.selectionDurationMillis),
        label = "navigation-item-background",
    ).value
    val animatedContentColor = animateColorAsState(
        targetValue = contentColor,
        animationSpec = tween(AppMotion.selectionDurationMillis),
        label = "navigation-item-content",
    ).value
    val navigationItem: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xxs)
                .height(AppDimensions.buttonHeight)
                .background(animatedItemColor, RoundedCornerShape(AppDimensions.controlCornerRadius))
                .selectable(selected = selected, role = Role.Tab, onClick = onClick)
                .semantics { contentDescription = title }
                .padding(horizontal = if (isCollapsed) 0.dp else AppSpacing.md),
            horizontalArrangement = if (isCollapsed) Arrangement.Center else Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = route.icon,
                contentDescription = null,
                modifier = Modifier.size(AppDimensions.iconSize),
                tint = animatedContentColor,
            )
            if (!isCollapsed) {
                Text(
                    text = title,
                    modifier = Modifier.padding(start = AppSpacing.sm),
                    color = animatedContentColor,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }

    if (isCollapsed) {
        AppTooltip(label = title, content = navigationItem)
    } else {
        navigationItem()
    }
}