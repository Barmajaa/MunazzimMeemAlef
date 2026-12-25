package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.model.TimeEntry
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import com.barmajaa.munazzimmeemalef.domain.usecase.DeleteTimeEntryUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.GetTasksUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.GetTimeEntriesUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.SaveTimeEntryUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.StartTimeTrackingUseCase
import com.barmajaa.munazzimmeemalef.domain.usecase.StopTimeTrackingUseCase
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
import com.barmajaa.munazzimmeemalef.presentation.calendar.GregorianDate
import com.barmajaa.munazzimmeemalef.presentation.calendar.formatGregorianDateTimeInput
import com.barmajaa.munazzimmeemalef.presentation.calendar.gregorianDateTimeForTimestamp
import com.barmajaa.munazzimmeemalef.presentation.calendar.gregorianDayOfWeek
import com.barmajaa.munazzimmeemalef.presentation.calendar.gregorianMonthDaySlots
import com.barmajaa.munazzimmeemalef.presentation.calendar.shiftedMonth
import com.barmajaa.munazzimmeemalef.presentation.calendar.shiftGregorianDate
import com.barmajaa.munazzimmeemalef.presentation.calendar.startOfLocalDay
import com.barmajaa.munazzimmeemalef.presentation.calendar.timeEntryDurationInRange
import com.barmajaa.munazzimmeemalef.presentation.calendar.timestampForGregorianDate
import com.barmajaa.munazzimmeemalef.presentation.calendar.timestampForGregorianDateTime
import com.barmajaa.munazzimmeemalef.presentation.calendar.toDisplayDigits
import com.barmajaa.munazzimmeemalef.presentation.components.AppButton
import com.barmajaa.munazzimmeemalef.presentation.components.AppButtonVariant
import com.barmajaa.munazzimmeemalef.presentation.components.AppCard
import com.barmajaa.munazzimmeemalef.presentation.components.AppConfirmationDialog
import com.barmajaa.munazzimmeemalef.presentation.components.AppDropdownMenu
import com.barmajaa.munazzimmeemalef.presentation.components.AppFeedbackMessage
import com.barmajaa.munazzimmeemalef.presentation.components.AppIconButton
import com.barmajaa.munazzimmeemalef.presentation.components.AppTabs
import com.barmajaa.munazzimmeemalef.presentation.components.AppTextField
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.components.onCreateShortcut
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class CalendarView(val label: String) {
    Day("يومي"),
    Week("أسبوعي"),
    Month("شهري"),
}

private data class CalendarRange(
    val start: Long,
    val end: Long,
)

private val monthNames = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر",
)

private val weekdayNames = listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
private val englishMonthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)
private val englishWeekdayNames = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

@Composable
internal fun TimeManagementScreen(
    timeEntryRepository: TimeEntryRepository,
    taskRepository: TaskRepository,
    onNavigateToTasks: () -> Unit,
) {
    var tasks by remember { mutableStateOf(emptyList<Task>()) }
    var entries by remember { mutableStateOf(emptyList<TimeEntry>()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var operationSuccess by remember { mutableStateOf<String?>(null) }
    var selectedTaskId by remember { mutableStateOf<String?>(null) }
    var selectedView by remember { mutableStateOf(CalendarView.Day) }
    var now by remember { mutableStateOf(currentTimeMillis()) }
    var selectedDate by remember { mutableStateOf(startOfLocalDay(now)) }
    var loadVersion by remember { mutableIntStateOf(0) }
    var editorVisible by remember { mutableStateOf(false) }
    var entryBeingEdited by remember { mutableStateOf<TimeEntry?>(null) }
    var entryToDelete by remember { mutableStateOf<TimeEntry?>(null) }
    val shortcutFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val getTasks = remember(taskRepository) { GetTasksUseCase(taskRepository) }
    val getTimeEntries = remember(timeEntryRepository) { GetTimeEntriesUseCase(timeEntryRepository) }
    val startTimeTracking = remember(taskRepository, timeEntryRepository) {
        StartTimeTrackingUseCase(taskRepository, timeEntryRepository)
    }
    val saveTimeEntry = remember(taskRepository, timeEntryRepository) {
        SaveTimeEntryUseCase(taskRepository, timeEntryRepository)
    }
    val stopTimeTracking = remember(timeEntryRepository) { StopTimeTrackingUseCase(timeEntryRepository) }
    val deleteTimeEntry = remember(timeEntryRepository) { DeleteTimeEntryUseCase(timeEntryRepository) }

    LaunchedEffect(shortcutFocusRequester) {
        shortcutFocusRequester.requestFocus()
    }

    LaunchedEffect(taskRepository, timeEntryRepository, loadVersion) {
        isLoading = true
        loadError = null
        try {
            tasks = getTasks()
            entries = getTimeEntries()
            if (selectedTaskId == null || tasks.none { it.id == selectedTaskId }) {
                selectedTaskId = tasks.firstOrNull()?.id
            }
        } catch (_: Exception) {
            loadError = "تعذّر تحميل بيانات الوقت. يُرجى المحاولة مجددًا."
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            now = currentTimeMillis()
        }
    }

    fun runEntryOperation(successMessage: String, onSuccess: () -> Unit = {}, operation: suspend () -> Unit) {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                operation()
                entries = getTimeEntries()
                operationSuccess = successMessage
                onSuccess()
            } catch (_: Exception) {
                operationError = "تعذّر حفظ التغيير. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
            }
        }
    }

    fun startTracking() {
        val taskId = selectedTaskId ?: return
        val startedAt = currentTimeMillis()
        runEntryOperation(successMessage = "بدأ تتبع الوقت.") {
            startTimeTracking(
                TimeEntry(
                    id = "time-${Random.nextLong()}-${startedAt}",
                    taskId = taskId,
                    startedAt = startedAt,
                    createdAt = startedAt,
                ),
            )
        }
    }

    fun saveEntry(taskId: String, startedAt: Long, endedAt: Long?, note: String) {
        val timestamp = entryBeingEdited?.createdAt ?: currentTimeMillis()
        val entry = TimeEntry(
            id = entryBeingEdited?.id ?: "time-${Random.nextLong()}-$timestamp",
            taskId = taskId,
            startedAt = startedAt,
            endedAt = endedAt,
            note = note.trim().ifEmpty { null },
            createdAt = timestamp,
        )
        runEntryOperation(
            successMessage = "تم حفظ إدخال الوقت.",
            operation = { saveTimeEntry(entry) },
            onSuccess = {
                editorVisible = false
                entryBeingEdited = null
            },
        )
    }

    val selectedDateValue = gregorianDateTimeForTimestamp(selectedDate).date
    val range = calendarRange(selectedView, selectedDate)
    val rangeEntries = entries.filter { entry -> isEntryInRange(entry, range, now) }
    val totalDuration = timeEntryDurationInRange(rangeEntries, range.start, range.end, now)
    val activeEntries = entries.filter { it.endedAt == null }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(shortcutFocusRequester)
            .onCreateShortcut {
                if (tasks.isNotEmpty()) {
                    entryBeingEdited = null
                    editorVisible = true
                }
            }
            .focusable(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xl),
    ) {
        PageHeader(
            title = "إدارة الوقت",
            description = "سجّل وقت عملك على المهام، وتابع يومك وأسبوعك وشهرك.",
        )

        if (loadError != null) {
            AppCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                ) {
                    Text(text = loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                    AppButton(text = "إعادة المحاولة", onClick = { loadVersion++ })
                }
            }
        } else if (isLoading) {
            Text(text = "جارٍ تحميل إدخالات الوقت…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            operationError?.let { AppFeedbackMessage(message = it, isError = true) }
            operationSuccess?.let { AppFeedbackMessage(message = it, isError = false) }

            TimeTrackingControls(
                tasks = tasks,
                selectedTask = tasks.firstOrNull { it.id == selectedTaskId },
                activeEntries = activeEntries,
                entries = entries,
                now = now,
                isSaving = isSaving,
                onTaskSelected = { selectedTaskId = it.id },
                onStartTracking = ::startTracking,
                onStopTracking = { id ->
                    runEntryOperation(successMessage = "تم إيقاف تتبع الوقت.") {
                        stopTimeTracking(id, currentTimeMillis())
                    }
                },
                onAddManualEntry = {
                    entryBeingEdited = null
                    editorVisible = true
                },
                onNavigateToTasks = onNavigateToTasks,
            )

            CalendarControls(
                selectedView = selectedView,
                selectedDate = selectedDate,
                entries = entries,
                now = now,
                onViewSelected = { selectedView = it },
                onDateChanged = { selectedDate = it },
            )

            TimeSummary(
                rangeEntries = rangeEntries,
                tasks = tasks,
                range = range,
                now = now,
                totalDuration = totalDuration,
            )

            CalendarEntries(
                view = selectedView,
                selectedDate = selectedDate,
                entries = entries,
                tasks = tasks,
                now = now,
                range = range,
                onSelectDate = { selectedDate = it },
                onEdit = {
                    entryBeingEdited = it
                    editorVisible = true
                },
                onDelete = { entryToDelete = it },
                onFinish = { id ->
                    runEntryOperation(successMessage = "تم إيقاف تتبع الوقت.") {
                        stopTimeTracking(id, currentTimeMillis())
                    }
                },
            )
        }
    }

    if (editorVisible) {
        TimeEntryDialog(
            entry = entryBeingEdited,
            tasks = tasks,
            selectedDate = selectedDate,
            saving = isSaving,
            operationError = operationError,
            onDismiss = { if (!isSaving) editorVisible = false },
            onSave = ::saveEntry,
        )
    }

    AppConfirmationDialog(
        visible = entryToDelete != null,
        title = "حذف إدخال الوقت؟",
        message = entryToDelete?.let { "سيُحذف إدخال الوقت المرتبط بمهمة «${tasks.firstOrNull { task -> task.id == it.taskId }?.title.orEmpty()}»." }.orEmpty(),
        confirmText = "حذف الإدخال",
        dismissText = "إلغاء",
        destructive = true,
        errorMessage = operationError,
        onConfirm = {
            entryToDelete?.let { entry ->
                runEntryOperation(
                    successMessage = "تم حذف إدخال الوقت.",
                    operation = { deleteTimeEntry(entry.id) },
                    onSuccess = { entryToDelete = null },
                )
            }
        },
        onDismissRequest = { entryToDelete = null },
    )
}

@Composable
private fun TimeTrackingControls(
    tasks: List<Task>,
    selectedTask: Task?,
    activeEntries: List<TimeEntry>,
    entries: List<TimeEntry>,
    now: Long,
    isSaving: Boolean,
    onTaskSelected: (Task) -> Unit,
    onStartTracking: () -> Unit,
    onStopTracking: (String) -> Unit,
    onAddManualEntry: () -> Unit,
    onNavigateToTasks: () -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    AppCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Text(text = "تتبّع الوقت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (tasks.isEmpty()) {
                Text(
                    text = "أضف مهمة أولًا لتتمكن من ربط إدخالات الوقت بها.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AppButton(text = "الانتقال إلى المهام", onClick = onNavigateToTasks, variant = AppButtonVariant.Outlined)
            } else {
                AppDropdownMenu(
                    items = tasks,
                    selectedItem = selectedTask,
                    itemLabel = { it.title },
                    onItemSelected = onTaskSelected,
                    placeholder = "اختر المهمة",
                    localizeItemLabel = { false },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppButton(
                        text = "بدء التتبع",
                        onClick = onStartTracking,
                        enabled = selectedTask != null && !isSaving,
                        leadingIcon = Icons.Filled.PlayArrow,
                    )
                    AppButton(
                        text = "إضافة إدخال يدوي",
                        onClick = onAddManualEntry,
                        enabled = !isSaving,
                        leadingIcon = Icons.Filled.Add,
                        variant = AppButtonVariant.Outlined,
                    )
                }
            }
            if (activeEntries.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    Text(text = "تتبّع جارٍ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    activeEntries.forEach { entry ->
                        val taskTitle = tasks.firstOrNull { it.id == entry.taskId }?.title ?: "مهمة"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                        ) {
                            Text(
                                text = "$taskTitle · ${formatDuration((now - entry.startedAt).coerceAtLeast(0L), isEnglish)}",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                localized = false,
                            )
                            AppButton(
                                text = "إنهاء",
                                onClick = { onStopTracking(entry.id) },
                                enabled = !isSaving,
                                leadingIcon = Icons.Filled.Stop,
                                variant = AppButtonVariant.Outlined,
                            )
                        }
                    }
                }
            } else if (entries.isEmpty()) {
                Text(
                    text = "لم تسجّل وقتًا بعد. ابدأ مؤقتًا أو أضف إدخالًا يدويًا.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun CalendarControls(
    selectedView: CalendarView,
    selectedDate: Long,
    entries: List<TimeEntry>,
    now: Long,
    onViewSelected: (CalendarView) -> Unit,
    onDateChanged: (Long) -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    val selectedDateValue = gregorianDateTimeForTimestamp(selectedDate).date
    val range = calendarRange(selectedView, selectedDate)
    AppCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(onClick = { navigatePeriod(selectedView, selectedDate, -1)?.let(onDateChanged) }) {
                    Text("السابق")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = periodTitle(selectedView, selectedDate, range, isEnglish),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    TextButton(onClick = { onDateChanged(startOfLocalDay(currentTimeMillis())) }) {
                        Text("اليوم")
                    }
                }
                TextButton(onClick = { navigatePeriod(selectedView, selectedDate, 1)?.let(onDateChanged) }) {
                    Text("التالي")
                }
            }
            AppTabs(
                tabs = CalendarView.entries.map { it.label },
                selectedIndex = CalendarView.entries.indexOf(selectedView),
                onTabSelected = { index -> CalendarView.entries.getOrNull(index)?.let(onViewSelected) },
            )
            when (selectedView) {
                CalendarView.Day -> Text(
                    text = formatCalendarDate(selectedDate, isEnglish),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CalendarView.Week -> WeekDatePicker(
                    range = range,
                    selectedDate = selectedDate,
                    onDateSelected = onDateChanged,
                )
                CalendarView.Month -> MonthDatePicker(
                    date = selectedDateValue,
                    selectedDate = selectedDate,
                    entries = entries,
                    now = now,
                    onDateSelected = onDateChanged,
                )
            }
        }
    }
}

@Composable
private fun MonthDatePicker(
    date: GregorianDate,
    selectedDate: Long,
    entries: List<TimeEntry>,
    now: Long,
    onDateSelected: (Long) -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    val slots = gregorianMonthDaySlots(date.year, date.month)
    val selectedDay = startOfLocalDay(selectedDate)
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            (if (isEnglish) englishWeekdayNames else weekdayNames).forEach { weekday ->
                Text(
                    text = weekday.take(1),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        slots.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    val dayTimestamp = day?.let { timestampForGregorianDate(date.year, date.month, it) }
                    val isSelected = dayTimestamp == selectedDay
                    val eventCount = dayTimestamp?.let { timestamp ->
                        val dayRange = calendarRange(CalendarView.Day, timestamp)
                        entries.count { isEntryInRange(it, dayRange, now) }
                    } ?: 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(2.dp)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                            )
                            .clickable(enabled = dayTimestamp != null) {
                                dayTimestamp?.let(onDateSelected)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (day != null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = day.toDisplayDigits(isEnglish),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                )
                                if (eventCount > 0) {
                                    Text(
                                        text = eventCount.toDisplayDigits(isEnglish),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                } else {
                                    Spacer(modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekDatePicker(
    range: CalendarRange,
    selectedDate: Long,
    onDateSelected: (Long) -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    val selectedDay = startOfLocalDay(selectedDate)
    val startDate = gregorianDateTimeForTimestamp(range.start).date
    val dates = (0..6).mapNotNull { offset ->
        shiftGregorianDate(startDate, offset)?.let { timestampForGregorianDate(it.year, it.month, it.day) }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        dates.forEach { timestamp ->
            val date = gregorianDateTimeForTimestamp(timestamp).date
            val isSelected = timestamp == selectedDay
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                    )
                    .clickable { onDateSelected(timestamp) }
                    .padding(vertical = AppSpacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                Text(
                    text = (if (isEnglish) englishWeekdayNames else weekdayNames)
                        .getOrElse(gregorianDayOfWeek(date.year, date.month, date.day)) { "" }.take(1),
                    style = MaterialTheme.typography.labelSmall,
                )
                Text(text = date.day.toDisplayDigits(isEnglish), style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun TimeSummary(
    rangeEntries: List<TimeEntry>,
    tasks: List<Task>,
    range: CalendarRange,
    now: Long,
    totalDuration: Long,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    val taskNames = tasks.associate { it.id to it.title }
    val durationByTask = rangeEntries.groupBy { it.taskId }.mapValues { (_, entries) ->
        timeEntryDurationInRange(entries, range.start, range.end, now)
    }.filterValues { it > 0L }.toList().sortedByDescending { it.second }
    AppCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Text(text = "ملخص الفترة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xl)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "إجمالي الوقت", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = formatDuration(totalDuration, isEnglish), style = MaterialTheme.typography.headlineSmall)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "الإدخالات", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = rangeEntries.size.toDisplayDigits(isEnglish), style = MaterialTheme.typography.headlineSmall)
                }
            }
            if (durationByTask.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Text(text = "الوقت حسب المهمة", style = MaterialTheme.typography.titleSmall)
                    durationByTask.forEach { (taskId, duration) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(text = taskNames[taskId] ?: "مهمة", localized = false)
                            Text(text = formatDuration(duration, isEnglish), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarEntries(
    view: CalendarView,
    selectedDate: Long,
    entries: List<TimeEntry>,
    tasks: List<Task>,
    now: Long,
    range: CalendarRange,
    onSelectDate: (Long) -> Unit,
    onEdit: (TimeEntry) -> Unit,
    onDelete: (TimeEntry) -> Unit,
    onFinish: (String) -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        if (view == CalendarView.Month) {
            val dayRange = calendarRange(CalendarView.Day, selectedDate)
            AppCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                ) {
                    Text(
                        text = "${if (isEnglish) "Entries" else "إدخالات"} ${formatCalendarDate(selectedDate, isEnglish)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    TimeEntryList(
                        entries = entries.filter { isEntryInRange(it, dayRange, now) }.sortedBy { it.startedAt },
                        tasks = tasks,
                        now = now,
                        onEdit = onEdit,
                        onDelete = onDelete,
                        onFinish = onFinish,
                    )
                }
            }
        } else if (view == CalendarView.Week) {
            val startDate = gregorianDateTimeForTimestamp(range.start).date
            (0..6).forEach { offset ->
                val day = shiftGregorianDate(startDate, offset) ?: return@forEach
                val dayTimestamp = timestampForGregorianDate(day.year, day.month, day.day) ?: return@forEach
                val dayRange = calendarRange(CalendarView.Day, dayTimestamp)
                val dayEntries = entries.filter { isEntryInRange(it, dayRange, now) }
                    .sortedBy { it.startedAt }
                AppCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    ) {
                        TextButton(onClick = { onSelectDate(dayTimestamp) }) {
                            Text(
                                text = formatCalendarDate(dayTimestamp, isEnglish),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        TimeEntryList(
                            entries = dayEntries,
                            tasks = tasks,
                            now = now,
                            onEdit = onEdit,
                            onDelete = onDelete,
                            onFinish = onFinish,
                        )
                    }
                }
            }
        } else {
            val dayRange = calendarRange(CalendarView.Day, selectedDate)
            AppCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                ) {
                    Text(
                        text = formatCalendarDate(selectedDate, isEnglish),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    TimeEntryList(
                        entries = entries.filter { isEntryInRange(it, dayRange, now) }
                            .sortedBy { it.startedAt },
                        tasks = tasks,
                        now = now,
                        onEdit = onEdit,
                        onDelete = onDelete,
                        onFinish = onFinish,
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeEntryList(
    entries: List<TimeEntry>,
    tasks: List<Task>,
    now: Long,
    onEdit: (TimeEntry) -> Unit,
    onDelete: (TimeEntry) -> Unit,
    onFinish: (String) -> Unit,
) {
    if (entries.isEmpty()) {
        Text(text = "لا توجد إدخالات في هذا اليوم.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            entries.forEach { entry ->
                TimeEntryRow(
                    entry = entry,
                    taskTitle = tasks.firstOrNull { it.id == entry.taskId }?.title ?: "مهمة",
                    now = now,
                    onEdit = { onEdit(entry) },
                    onDelete = { onDelete(entry) },
                    onFinish = { onFinish(entry.id) },
                )
            }
        }
    }
}

@Composable
private fun TimeEntryRow(
    entry: TimeEntry,
    taskTitle: String,
    now: Long,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onFinish: () -> Unit,
) {
    val isEnglish = LocalAppLanguage.current == AppLanguage.English
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            Text(text = taskTitle, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, localized = false)
            Text(
                text = "${formatTime(entry.startedAt, isEnglish)} – ${entry.endedAt?.let { formatTime(it, isEnglish) } ?: if (isEnglish) "Tracking" else "جارٍ التتبع"} · ${formatDuration(((entry.endedAt ?: now) - entry.startedAt).coerceAtLeast(0L), isEnglish)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                localized = false,
            )
            entry.note?.takeIf { it.isNotBlank() }?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (entry.endedAt == null) {
            AppIconButton(
                icon = Icons.Filled.Stop,
                contentDescription = "إنهاء التتبع",
                onClick = onFinish,
            )
        }
        AppIconButton(icon = Icons.Filled.Edit, contentDescription = "تعديل الإدخال", onClick = onEdit)
        AppIconButton(icon = Icons.Filled.Delete, contentDescription = "حذف الإدخال", onClick = onDelete)
    }
}

@Composable
private fun TimeEntryDialog(
    entry: TimeEntry?,
    tasks: List<Task>,
    selectedDate: Long,
    saving: Boolean,
    operationError: String?,
    onDismiss: () -> Unit,
    onSave: (String, Long, Long?, String) -> Unit,
) {
    val entryKey = entry?.id ?: "new"
    val date = gregorianDateTimeForTimestamp(selectedDate).date
    val datePrefix = "${date.year.toString().padStart(4, '0')}-${date.month.toString().padStart(2, '0')}-${date.day.toString().padStart(2, '0')}"
    val now = currentTimeMillis()
    val defaultStart: Long
    val defaultEnd: Long
    if (startOfLocalDay(now) == startOfLocalDay(selectedDate)) {
        defaultEnd = now / 60_000L * 60_000L
        defaultStart = (defaultEnd - 3_600_000L).coerceAtLeast(startOfLocalDay(now))
    } else {
        defaultStart = timestampForGregorianDateTime("$datePrefix 09:00") ?: selectedDate
        defaultEnd = timestampForGregorianDateTime("$datePrefix 10:00") ?: defaultStart + 3_600_000L
    }
    var taskId by remember(entryKey) { mutableStateOf(entry?.taskId ?: tasks.firstOrNull()?.id) }
    var startInput by remember(entryKey) {
        mutableStateOf(entry?.let { formatGregorianDateTimeInput(it.startedAt) } ?: formatGregorianDateTimeInput(defaultStart))
    }
    var endInput by remember(entryKey) {
        mutableStateOf(entry?.endedAt?.let(::formatGregorianDateTimeInput) ?: if (entry == null) formatGregorianDateTimeInput(defaultEnd) else "")
    }
    var note by remember(entryKey) { mutableStateOf(entry?.note.orEmpty()) }
    var validationError by remember(entryKey) { mutableStateOf<String?>(null) }
    val startedAt = timestampForGregorianDateTime(startInput)
    val endedAt = if (endInput.isBlank()) null else timestampForGregorianDateTime(endInput)
    val taskMissing = taskId == null || tasks.none { it.id == taskId }
    val startError = if (validationError != null && (startedAt == null || startedAt < 0L)) {
        "أدخل وقت بداية صحيحًا بالتنسيق سنة-شهر-يوم ساعة:دقيقة."
    } else null
    val endError = if (validationError != null && endInput.isNotBlank() && endedAt == null) {
        "أدخل وقت نهاية صحيحًا أو اتركه فارغًا."
    } else if (validationError != null && endedAt != null && startedAt != null && endedAt < startedAt) {
        "يجب أن يكون وقت النهاية بعد وقت البداية."
    } else null
    val noteError = if (validationError != null && note.length > 2000) {
        "يجب ألا تتجاوز الملاحظة ٢٠٠٠ حرف."
    } else null

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (entry == null) "إضافة إدخال وقت" else "تعديل إدخال الوقت") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                operationError?.let { AppFeedbackMessage(message = it, isError = true) }
                Text(text = "المهمة", style = MaterialTheme.typography.labelLarge)
                AppDropdownMenu(
                    items = tasks,
                    selectedItem = tasks.firstOrNull { it.id == taskId },
                    itemLabel = { it.title },
                    onItemSelected = { taskId = it.id; validationError = null },
                    placeholder = "اختر المهمة",
                    enabled = !saving,
                    localizeItemLabel = { false },
                )
                AppTextField(
                    value = startInput,
                    onValueChange = { startInput = it; validationError = null },
                    label = "وقت البداية",
                    placeholder = "2026-12-25 09:00",
                    errorMessage = startError,
                    enabled = !saving,
                )
                AppTextField(
                    value = endInput,
                    onValueChange = { endInput = it; validationError = null },
                    label = "وقت النهاية",
                    placeholder = "اتركه فارغًا إذا كان التتبع جاريًا",
                    errorMessage = endError,
                    enabled = !saving,
                )
                AppTextField(
                    value = note,
                    onValueChange = { note = it; validationError = null },
                    label = "ملاحظة",
                    placeholder = "تفاصيل اختيارية عن العمل",
                    errorMessage = noteError,
                    enabled = !saving,
                    singleLine = false,
                )
                validationError?.takeIf { taskMissing }?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving && tasks.isNotEmpty(),
                onClick = {
                    validationError = when {
                        taskMissing -> "يرجى اختيار مهمة لربط الإدخال بها."
                        startedAt == null || startedAt < 0L -> "أدخل وقت بداية صحيحًا بالتنسيق سنة-شهر-يوم ساعة:دقيقة."
                        endInput.isNotBlank() && endedAt == null -> "أدخل وقت نهاية صحيحًا أو اتركه فارغًا."
                        endedAt != null && endedAt < startedAt -> "يجب أن يكون وقت النهاية بعد وقت البداية."
                        note.length > 2000 -> "يجب ألا تتجاوز الملاحظة ٢٠٠٠ حرف."
                        else -> null
                    }
                    if (validationError == null && startedAt != null && taskId != null) {
                        onSave(taskId!!, startedAt, endedAt, note)
                    }
                },
            ) {
                Text(if (saving) "جارٍ الحفظ…" else "حفظ الإدخال")
            }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDismiss) { Text("إلغاء") }
        },
    )
}

private fun calendarRange(view: CalendarView, selectedDate: Long): CalendarRange {
    val selected = gregorianDateTimeForTimestamp(selectedDate).date
    val startDate = when (view) {
        CalendarView.Day -> selected
        CalendarView.Week -> shiftGregorianDate(selected, -gregorianDayOfWeek(selected.year, selected.month, selected.day)) ?: selected
        CalendarView.Month -> selected.copy(day = 1)
    }
    val endDate = when (view) {
        CalendarView.Day -> shiftGregorianDate(startDate, 1)
        CalendarView.Week -> shiftGregorianDate(startDate, 7)
        CalendarView.Month -> shiftedMonth(startDate, 1)
    } ?: startDate
    return CalendarRange(
        start = timestampForGregorianDate(startDate.year, startDate.month, startDate.day) ?: selectedDate,
        end = timestampForGregorianDate(endDate.year, endDate.month, endDate.day) ?: selectedDate,
    )
}

private fun isEntryInRange(entry: TimeEntry, range: CalendarRange, now: Long): Boolean =
    entry.startedAt < range.end && (entry.endedAt ?: now) > range.start

private fun navigatePeriod(view: CalendarView, selectedDate: Long, direction: Int): Long? {
    val date = gregorianDateTimeForTimestamp(selectedDate).date
    val nextDate = when (view) {
        CalendarView.Day -> shiftGregorianDate(date, direction)
        CalendarView.Week -> shiftGregorianDate(date, direction * 7)
        CalendarView.Month -> shiftedMonth(date, direction)
    } ?: return null
    return timestampForGregorianDate(nextDate.year, nextDate.month, nextDate.day)
}

private fun periodTitle(view: CalendarView, selectedDate: Long, range: CalendarRange, isEnglish: Boolean): String {
    val date = gregorianDateTimeForTimestamp(selectedDate).date
    return when (view) {
        CalendarView.Day -> formatCalendarDate(selectedDate, isEnglish)
        CalendarView.Week -> "${formatShortDate(range.start, isEnglish)} – ${formatShortDate(range.end - 1, isEnglish)}"
        CalendarView.Month -> "${(if (isEnglish) englishMonthNames else monthNames).getOrElse(date.month - 1) { "" }} ${date.year.toDisplayDigits(isEnglish)}"
    }
}

private fun formatCalendarDate(timestamp: Long, isEnglish: Boolean): String {
    val date = gregorianDateTimeForTimestamp(timestamp).date
    val weekdays = if (isEnglish) englishWeekdayNames else weekdayNames
    val months = if (isEnglish) englishMonthNames else monthNames
    val weekday = weekdays.getOrElse(gregorianDayOfWeek(date.year, date.month, date.day)) { "" }
    return if (isEnglish) {
        "$weekday, ${date.day.toDisplayDigits(true)} ${months.getOrElse(date.month - 1) { "" }} ${date.year}"
    } else {
        "$weekday، ${date.day.toDisplayDigits(false)} ${months.getOrElse(date.month - 1) { "" }} ${date.year.toDisplayDigits(false)}"
    }
}

private fun formatShortDate(timestamp: Long, isEnglish: Boolean): String {
    val date = gregorianDateTimeForTimestamp(timestamp).date
    val months = if (isEnglish) englishMonthNames else monthNames
    return "${date.day.toDisplayDigits(isEnglish)} ${months.getOrElse(date.month - 1) { "" }}"
}

private fun formatTime(timestamp: Long, isEnglish: Boolean): String {
    val dateTime = gregorianDateTimeForTimestamp(timestamp)
    val padding = if (isEnglish) '0' else '٠'
    return "${dateTime.hour.toDisplayDigits(isEnglish).padStart(2, padding)}:${dateTime.minute.toDisplayDigits(isEnglish).padStart(2, padding)}"
}

private fun formatDuration(durationMillis: Long, isEnglish: Boolean): String {
    val totalMinutes = durationMillis.coerceAtLeast(0L) / 60_000L
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    if (isEnglish) {
        return if (hours > 0) {
            "${hours}h ${minutes.toString().padStart(2, '0')}m"
        } else {
            "${minutes} min"
        }
    }
    return if (hours > 0) {
        "${hours.toDisplayDigits(false)} س ${minutes.toDisplayDigits(false).padStart(2, '٠')} د"
    } else {
        "${minutes.toDisplayDigits(false)} دقيقة"
    }
}