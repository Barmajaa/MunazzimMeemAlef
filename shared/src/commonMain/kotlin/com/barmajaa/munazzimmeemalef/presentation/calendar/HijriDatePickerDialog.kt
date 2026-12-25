package com.barmajaa.munazzimmeemalef.presentation.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage

private data class HijriYearMonth(
    val year: Int,
    val month: Int,
)

@Composable
internal fun HijriDatePickerDialog(
    initialSelectedDateMillis: Long?,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit,
) {
    val initialDate = remember(initialSelectedDateMillis) {
        initialSelectedDateMillis?.let(::hijriDateForTimestamp)
            ?: hijriDateForTimestamp(currentTimeMillis())
    }
    var displayedMonth by remember(initialSelectedDateMillis) {
        mutableStateOf(HijriYearMonth(initialDate.year, initialDate.month))
    }
    var selectedDateMillis by remember(initialSelectedDateMillis) { mutableStateOf(initialSelectedDateMillis) }
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    val monthNames = if (isEnglish) HIJRI_MONTH_NAMES_ENGLISH else HIJRI_MONTH_NAMES
    val monthName = monthNames[displayedMonth.month - 1]

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختيار التاريخ الهجري", style = MaterialTheme.typography.titleSmall) },
        text = {
            Column(
                modifier = Modifier.widthIn(max = DATE_PICKER_MAX_WIDTH).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        enabled = displayedMonth.year > MIN_HIJRI_YEAR ||
                            (displayedMonth.year == MIN_HIJRI_YEAR && displayedMonth.month > MIN_HIJRI_MONTH),
                        onClick = {
                            displayedMonth = if (displayedMonth.month == 1) {
                                HijriYearMonth(displayedMonth.year - 1, 12)
                            } else {
                                displayedMonth.copy(month = displayedMonth.month - 1)
                            }
                        },
                    ) {
                        Text("السابق", style = MaterialTheme.typography.labelMedium)
                    }
                    Text(
                        text = "$monthName ${displayedMonth.year.toDisplayDigits(isEnglish)}${if (isEnglish) " AH" else " هـ"}",
                        style = MaterialTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                    )
                    TextButton(
                        enabled = displayedMonth.year < MAX_HIJRI_YEAR || displayedMonth.month < 12,
                        onClick = {
                            displayedMonth = if (displayedMonth.month == 12) {
                                HijriYearMonth(displayedMonth.year + 1, 1)
                            } else {
                                displayedMonth.copy(month = displayedMonth.month + 1)
                            }
                        },
                    ) {
                        Text("التالي", style = MaterialTheme.typography.labelMedium)
                    }
                }

                HijriMonthGrid(
                    year = displayedMonth.year,
                    month = displayedMonth.month,
                    selectedDateMillis = selectedDateMillis,
                    onDateSelected = { selectedDateMillis = it },
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedDateMillis != null,
                onClick = { selectedDateMillis?.let(onDateSelected) },
            ) {
                Text("تأكيد التاريخ", style = MaterialTheme.typography.labelMedium)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", style = MaterialTheme.typography.labelMedium)
            }
        },
    )
}

private val DATE_PICKER_MAX_WIDTH = 360.dp
