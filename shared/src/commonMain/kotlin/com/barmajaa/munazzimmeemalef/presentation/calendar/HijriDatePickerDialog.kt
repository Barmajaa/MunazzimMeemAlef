package com.barmajaa.munazzimmeemalef.presentation.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing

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
    val monthName = HIJRI_MONTH_NAMES[displayedMonth.month - 1]
    val daysInMonth = hijriDaysInMonth(displayedMonth.year, displayedMonth.month)
    val firstDayMillis = timestampForHijriDate(displayedMonth.year, displayedMonth.month, 1) ?: 0L
    val firstDayOffset = ((firstDayMillis / MILLIS_PER_DAY + 4) % 7).toInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختيار التاريخ الهجري") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        enabled = displayedMonth.year > MIN_HIJRI_YEAR || displayedMonth.month > 1,
                        onClick = {
                            displayedMonth = if (displayedMonth.month == 1) {
                                HijriYearMonth(displayedMonth.year - 1, 12)
                            } else {
                                displayedMonth.copy(month = displayedMonth.month - 1)
                            }
                        },
                    ) {
                        Text("السابق")
                    }
                    Text(
                        text = "$monthName ${displayedMonth.year.toArabicIndicDigits()} هـ",
                        style = MaterialTheme.typography.titleMedium,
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
                        Text("التالي")
                    }
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    WEEKDAY_NAMES.forEach { weekday ->
                        Text(
                            text = weekday,
                            modifier = Modifier.weight(1f).padding(vertical = AppSpacing.xs),
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                repeat(WEEKS_IN_CALENDAR) { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        repeat(DAYS_IN_WEEK) { weekday ->
                            val day = week * DAYS_IN_WEEK + weekday - firstDayOffset + 1
                            Box(
                                modifier = Modifier.weight(1f).aspectRatio(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (day in 1..daysInMonth) {
                                    val dateMillis = timestampForHijriDate(
                                        displayedMonth.year,
                                        displayedMonth.month,
                                        day,
                                    )
                                    val selected = dateMillis == selectedDateMillis
                                    Surface(
                                        modifier = Modifier.size(36.dp).clickable(
                                            role = Role.Button,
                                            onClick = { selectedDateMillis = dateMillis },
                                        ),
                                        shape = CircleShape,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = day.toArabicIndicDigits(),
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectedDateMillis != null,
                onClick = { selectedDateMillis?.let(onDateSelected) },
            ) {
                Text("تأكيد التاريخ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        },
    )
}

private val WEEKDAY_NAMES = listOf("الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
private const val DAYS_IN_WEEK = 7
private const val WEEKS_IN_CALENDAR = 6
private const val MILLIS_PER_DAY = 86_400_000L