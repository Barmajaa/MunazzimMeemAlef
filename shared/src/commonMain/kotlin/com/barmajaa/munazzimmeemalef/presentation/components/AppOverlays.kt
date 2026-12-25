package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppColors
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage

@Composable
fun AppAlertDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String? = null,
    destructive: Boolean = false,
    errorMessage: String? = null,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                Text(text = message, style = MaterialTheme.typography.bodyMedium)
                errorMessage?.let { AppFeedbackMessage(message = it, isError = true) }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (destructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = LocalAppColors.current.error,
                        contentColor = LocalAppColors.current.onError,
                    )
                } else {
                    ButtonDefaults.buttonColors(
                        containerColor = LocalAppColors.current.primaryAction,
                        contentColor = LocalAppColors.current.onPrimaryAction,
                    )
                },
            ) {
                Text(text = confirmText)
            }
        },
        dismissButton = {
            if (dismissText != null) {
                TextButton(onClick = onDismissRequest) {
                    Text(text = dismissText)
                }
            }
        },
    )
}

@Composable
fun AppConfirmationDialog(
    visible: Boolean,
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    dismissText: String = "إلغاء",
    destructive: Boolean = false,
    errorMessage: String? = null,
) {
    if (!visible) return

    AppAlertDialog(
        title = title,
        message = message,
        confirmText = confirmText,
        onConfirm = onConfirm,
        onDismissRequest = onDismissRequest,
        dismissText = dismissText,
        destructive = destructive,
        errorMessage = errorMessage,
    )
}

data class AppContextMenuAction(
    val label: String,
    val onClick: () -> Unit,
)

@Composable
fun AppContextMenu(
    contentDescription: String,
    actions: List<AppContextMenuAction>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        AppIconButton(
            icon = Icons.Filled.MoreVert,
            contentDescription = contentDescription,
            onClick = { expanded = true },
            enabled = enabled,
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            actions.forEach { action ->
                DropdownMenuItem(
                    text = { Text(action.label) },
                    enabled = enabled,
                    onClick = {
                        expanded = false
                        action.onClick()
                    },
                    modifier = Modifier.heightIn(min = AppDimensions.menuItemHeight),
                )
            }
        }
    }
}

@Composable
fun <T> AppDropdownMenu(
    items: List<T>,
    selectedItem: T?,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "اختر خيارًا",
    enabled: Boolean = true,
    localizeItemLabel: (T) -> Boolean = { it == null || it !is String },
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(AppDimensions.controlCornerRadius)
    val appColors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val selectedLabel = selectedItem?.let(itemLabel)
    val displayedLabel = when {
        selectedLabel != null && localizeItemLabel(selectedItem!!) -> localizedAppText(selectedLabel, language)
        selectedLabel != null -> selectedLabel
        else -> localizedAppText(placeholder, language)
    }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppDimensions.inputHeight)
                .background(
                    if (enabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                    shape,
                )
                .border(AppDimensions.borderWidth, appColors.border, shape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = { expanded = !expanded },
                )
                .semantics {
                    contentDescription = displayedLabel
                    stateDescription = localizedAppText(if (expanded) "مفتوح" else "مغلق", language)
                }
                .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text(
                text = displayedLabel,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                localized = false,
                color = if (!enabled) {
                    appColors.disabled
                } else if (selectedItem == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else appColors.disabled,
                modifier = Modifier.size(AppDimensions.smallIconSize),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            items.forEach { item ->
                val isSelected = item == selectedItem
                DropdownMenuItem(
                    text = { Text(text = itemLabel(item), localized = localizeItemLabel(item)) },
                    onClick = {
                        expanded = false
                        onItemSelected(item)
                    },
                    modifier = Modifier.heightIn(min = AppDimensions.menuItemHeight),
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}