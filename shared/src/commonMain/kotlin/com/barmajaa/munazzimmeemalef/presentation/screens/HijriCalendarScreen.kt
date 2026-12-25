package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.barmajaa.munazzimmeemalef.application.service.JobService
import com.barmajaa.munazzimmeemalef.application.service.TaskService
import com.barmajaa.munazzimmeemalef.domain.model.Job
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
import com.barmajaa.munazzimmeemalef.presentation.calendar.HIJRI_MONTH_NAMES
import com.barmajaa.munazzimmeemalef.presentation.calendar.HIJRI_MONTH_NAMES_ENGLISH
import com.barmajaa.munazzimmeemalef.presentation.calendar.HijriCalendarEntry
import com.barmajaa.munazzimmeemalef.presentation.calendar.HijriDateText
import com.barmajaa.munazzimmeemalef.presentation.calendar.HijriMonthGrid
import com.barmajaa.munazzimmeemalef.presentation.calendar.MAX_HIJRI_YEAR
import com.barmajaa.munazzimmeemalef.presentation.calendar.MIN_HIJRI_YEAR
import com.barmajaa.munazzimmeemalef.presentation.calendar.MIN_HIJRI_MONTH
import com.barmajaa.munazzimmeemalef.presentation.calendar.buildHijriCalendarEntries
import com.barmajaa.munazzimmeemalef.presentation.calendar.hijriCalendarEntriesOnDay
import com.barmajaa.munazzimmeemalef.presentation.calendar.hijriDateForTimestamp
import com.barmajaa.munazzimmeemalef.presentation.calendar.hijriDaysInMonth
import com.barmajaa.munazzimmeemalef.presentation.calendar.startOfHijriDay
import com.barmajaa.munazzimmeemalef.presentation.calendar.timestampForHijriDate
import com.barmajaa.munazzimmeemalef.presentation.calendar.toDisplayDigits
import com.barmajaa.munazzimmeemalef.presentation.components.AppCard
import com.barmajaa.munazzimmeemalef.presentation.components.AppErrorState
import com.barmajaa.munazzimmeemalef.presentation.components.AppLoadingState
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.rethrowIfCancellation

private data class HijriYearMonth(
    val year: Int,
    val month: Int,
)

@Composable
internal fun HijriCalendarScreen(
    taskService: TaskService,
    jobService: JobService,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    var tasks by remember { mutableStateOf(emptyList<Task>()) }
    var jobs by remember { mutableStateOf(emptyList<Job>()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    var refreshRequest by remember { mutableStateOf(0) }
    val todayMillis = remember { startOfHijriDay(currentTimeMillis()) }
    val today = remember(todayMillis) { hijriDateForTimestamp(todayMillis) }
    var displayedMonth by remember(today) { mutableStateOf(HijriYearMonth(today.year, today.month)) }
    var selectedDateMillis by remember(todayMillis) { mutableStateOf(todayMillis) }

    LaunchedEffect(taskService, jobService, refreshRequest) {
        isLoading = true
        loadError = false
        try {
            tasks = taskService.getAll()
            jobs = jobService.getAll()
        } catch (exception: Exception) {
            exception.rethrowIfCancellation()
            loadError = true
        } finally {
            isLoading = false
        }
    }

    val entries = remember(tasks, jobs) { buildHijriCalendarEntries(tasks, jobs) }
    val markedDates = remember(entries, displayedMonth) {
        entries.mapNotNull { entry ->
            val date = hijriDateForTimestamp(entry.timestamp)
            if (date.year == displayedMonth.year && date.month == displayedMonth.month) {
                timestampForHijriDate(date.year, date.month, date.day)
            } else {
                null
            }
        }.toSet()
    }
    val selectedDayEntries = remember(entries, selectedDateMillis) {
        hijriCalendarEntriesOnDay(entries, selectedDateMillis)
    }

    fun changeMonth(amount: Int) {
        val nextMonth = when {
            amount < 0 && displayedMonth.month == 1 -> HijriYearMonth(displayedMonth.year - 1, 12)
            amount < 0 -> displayedMonth.copy(month = displayedMonth.month - 1)
            amount > 0 && displayedMonth.month == 12 -> HijriYearMonth(displayedMonth.year + 1, 1)
            else -> displayedMonth.copy(month = displayedMonth.month + 1)
        }
        val selectedDay = hijriDateForTimestamp(selectedDateMillis).day
            .coerceAtMost(hijriDaysInMonth(nextMonth.year, nextMonth.month))
        val nextSelectedDate = timestampForHijriDate(nextMonth.year, nextMonth.month, selectedDay) ?: return
        displayedMonth = nextMonth
        selectedDateMillis = nextSelectedDate
    }

    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        PageHeader(
            title = "التقويم الهجري",
            description = "تابع مواعيد المهام والتقديمات المهنية وفق التقويم الهجري.",
        )

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        enabled = displayedMonth.year > MIN_HIJRI_YEAR ||
                            (displayedMonth.year == MIN_HIJRI_YEAR && displayedMonth.month > MIN_HIJRI_MONTH),
                        onClick = { changeMonth(-1) },
                    ) {
                        Text("السابق")
                    }
                    Text(
                        text = "${(if (isEnglish) HIJRI_MONTH_NAMES_ENGLISH else HIJRI_MONTH_NAMES)[displayedMonth.month - 1]} ${displayedMonth.year.toDisplayDigits(isEnglish)}${if (isEnglish) " AH" else " هـ"}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    TextButton(
                        enabled = displayedMonth.year < MAX_HIJRI_YEAR || displayedMonth.month < 12,
                        onClick = { changeMonth(1) },
                    ) {
                        Text("التالي")
                    }
                }

                HijriMonthGrid(
                    year = displayedMonth.year,
                    month = displayedMonth.month,
                    selectedDateMillis = selectedDateMillis,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    markedDateMillis = markedDates,
                    onDateSelected = { selectedDateMillis = it },
                )

                TextButton(
                    modifier = Modifier.align(Alignment.End),
                    onClick = {
                        displayedMonth = HijriYearMonth(today.year, today.month)
                        selectedDateMillis = todayMillis
                    },
                ) {
                    Text("العودة إلى اليوم")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Text(
                text = "مواعيد",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            HijriDateText(
                timestamp = selectedDateMillis,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
        }

        when {
            isLoading -> AppLoadingState(message = "جارٍ تحميل المواعيد…")
            loadError -> AppErrorState(
                title = "تعذّر تحميل مواعيد التقويم",
                description = "تحقق من البيانات ثم أعد المحاولة.",
                actionLabel = "إعادة المحاولة",
                onAction = { refreshRequest += 1 },
            )
            selectedDayEntries.isEmpty() -> EmptyState(
                icon = Icons.Filled.CalendarMonth,
                title = "لا توجد مواعيد في هذا اليوم",
                description = "ستظهر هنا استحقاقات المهام ومواعيد الوظائف المحفوظة لهذا التاريخ الهجري.",
            )
            else -> Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                selectedDayEntries.forEach { entry ->
                    CalendarEntryCard(entry, isEnglish)
                }
            }
        }
    }
}

@Composable
private fun CalendarEntryCard(entry: HijriCalendarEntry, isEnglish: Boolean) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Text(text = entry.kind.displayLabel(isEnglish), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(text = entry.title, style = MaterialTheme.typography.titleMedium)
            HijriDateText(
                timestamp = entry.timestamp,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
