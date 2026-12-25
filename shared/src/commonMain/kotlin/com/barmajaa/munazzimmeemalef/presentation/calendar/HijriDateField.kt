package com.barmajaa.munazzimmeemalef.presentation.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text

@Composable
internal fun HijriDateField(
    timestamp: Long?,
    label: String,
    placeholder: String,
    supportingText: String? = null,
    errorMessage: String? = null,
    enabled: Boolean = true,
    onDateChange: (Long?) -> Unit,
) {
    var datePickerVisible by remember(label) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            OutlinedButton(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (errorMessage != null) {
                            Modifier.semantics { error(errorMessage) }
                        } else {
                            Modifier
                        },
                    ),
                onClick = { datePickerVisible = true },
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                if (timestamp != null) {
                    HijriDateText(
                        timestamp = timestamp,
                        modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    Text(
                        text = placeholder,
                        modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                    )
                }
            }
            if (timestamp != null) {
                TextButton(
                    onClick = { onDateChange(null) },
                    enabled = enabled,
                    contentPadding = PaddingValues(horizontal = AppSpacing.xs, vertical = AppSpacing.xxs),
                ) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(text = "مسح", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        (errorMessage ?: supportingText)?.let { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (datePickerVisible) {
        HijriDatePickerDialog(
            initialSelectedDateMillis = timestamp,
            onDismiss = { datePickerVisible = false },
            onDateSelected = { selectedDate ->
                onDateChange(selectedDate)
                datePickerVisible = false
            },
        )
    }
}