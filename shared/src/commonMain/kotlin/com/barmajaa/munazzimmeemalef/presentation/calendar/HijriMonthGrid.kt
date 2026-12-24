package com.barmajaa.munazzimmeemalef.presentation.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing

@Composable
internal fun HijriMonthGrid(
    year: Int,
    month: Int,
    selectedDateMillis: Long?,
    modifier: Modifier = Modifier,
    markedDateMillis: Set<Long> = emptySet(),
    onDateSelected: (Long) -> Unit,
) {
    Column(
        modifier = modifier.widthIn(max = MAX_CALENDAR_WIDTH).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            WEEKDAY_NAMES.forEach { weekday ->
                Text(
                    text = weekday,
                    modifier = Modifier.weight(1f).padding(vertical = AppSpacing.xxs),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }

        hijriMonthDaySlots(year, month).chunked(DAYS_IN_WEEK).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(
                        modifier = Modifier.weight(1f).height(DAY_CELL_HEIGHT),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day != null) {
                            val dateMillis = timestampForHijriDate(year, month, day)
                            val selected = dateMillis == selectedDateMillis
                            val selectable = dateMillis != null && dateMillis >= 0L
                            val marked = dateMillis != null && dateMillis in markedDateMillis
                            Surface(
                                modifier = Modifier.size(DAY_BUTTON_SIZE).clickable(
                                    enabled = selectable,
                                    role = Role.Button,
                                    onClick = { dateMillis?.takeIf { it >= 0L }?.let(onDateSelected) },
                                ),
                                shape = CircleShape,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = day.toArabicIndicDigits(),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else if (selectable) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                    if (marked) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                                .size(4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val WEEKDAY_NAMES = listOf("الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
private const val DAYS_IN_WEEK = 7
private val MAX_CALENDAR_WIDTH = 420.dp
private val DAY_CELL_HEIGHT = 42.dp
private val DAY_BUTTON_SIZE = 38.dp