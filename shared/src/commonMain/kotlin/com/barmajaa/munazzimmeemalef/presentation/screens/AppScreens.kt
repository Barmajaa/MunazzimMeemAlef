package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.barmajaa.munazzimmeemalef.domain.repository.IdeaRepository
import com.barmajaa.munazzimmeemalef.domain.repository.CompanyRepository
import com.barmajaa.munazzimmeemalef.domain.repository.JobRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TaskRepository
import com.barmajaa.munazzimmeemalef.domain.repository.TimeEntryRepository
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.components.QuickAction
import com.barmajaa.munazzimmeemalef.presentation.components.SummaryCard
import com.barmajaa.munazzimmeemalef.presentation.components.ThemeModeOption
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.AppThemeMode

@Composable
internal fun AppScreen(
    route: AppRoute,
    taskRepository: TaskRepository,
    ideaRepository: IdeaRepository,
    jobRepository: JobRepository,
    companyRepository: CompanyRepository,
    timeEntryRepository: TimeEntryRepository,
    themeMode: AppThemeMode,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxl),
    ) {
        when (route) {
            AppRoute.Home -> HomeScreen(onNavigate = onNavigate)
            AppRoute.Tasks -> TasksScreen(repository = taskRepository)
            AppRoute.Ideas -> IdeasScreen(repository = ideaRepository)
            AppRoute.Jobs -> JobsScreen(repository = jobRepository, companyRepository = companyRepository)
            AppRoute.Calendar -> HijriCalendarScreen(taskRepository = taskRepository, jobRepository = jobRepository)
            AppRoute.TimeManagement -> TimeManagementScreen(
                timeEntryRepository = timeEntryRepository,
                taskRepository = taskRepository,
                onNavigateToTasks = { onNavigate(AppRoute.Tasks) },
            )
            AppRoute.Settings -> SettingsScreen(
                themeMode = themeMode,
                onThemeModeChanged = onThemeModeChanged,
            )
            else -> DestinationScreen(route = route)
        }
    }
}

@Composable
private fun HomeScreen(onNavigate: (AppRoute) -> Unit) {
    PageHeader(
        title = "مرحبًا بك",
        description = "مساحة هادئة لتنظيم يومك ومتابعة أفكارك.",
    )

    DashboardSection(title = "ملخص المهام") {
        TaskSummaryCards(
            metrics = listOf(
                DashboardMetric(AppRoute.Tasks.icon, "إجمالي المهام", "٠", "لم تُضف أي مهام بعد"),
                DashboardMetric(Icons.Filled.Schedule, "قيد التنفيذ", "٠", "ستظهر هنا المهام التي بدأت العمل عليها"),
                DashboardMetric(Icons.Filled.CheckCircle, "مكتملة", "٠", "ستظهر هنا المهام المنجزة"),
                DashboardMetric(Icons.Filled.Warning, "متأخرة", "٠", "لا توجد مهام متأخرة"),
            ),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < AppDimensions.dashboardWideBreakpoint) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxl)) {
                UpcomingTasksSection(onNavigate = onNavigate)
                RecentActivitiesSection()
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
                Column(modifier = Modifier.weight(1f)) {
                    UpcomingTasksSection(onNavigate = onNavigate)
                }
                Column(modifier = Modifier.weight(1f)) {
                    RecentActivitiesSection()
                }
            }
        }
    }

    DashboardSection(title = "ملخص الوقت") {
        SummaryCard(
            icon = Icons.Filled.Schedule,
            title = "الوقت المسجّل",
            value = "٠ ساعة و ٠٠ دقيقة",
            detail = "سيظهر هنا ملخص الوقت الذي سجلته.",
            modifier = Modifier.fillMaxWidth(),
        )
    }

    DashboardSection(title = "إجراءات سريعة") {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth < AppDimensions.actionStackBreakpoint) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    QuickAction(
                        icon = Icons.Filled.Add,
                        label = "إضافة مهمة",
                        modifier = Modifier.fillMaxWidth(),
                    ) { onNavigate(AppRoute.Tasks) }
                    QuickAction(
                        icon = Icons.Filled.Lightbulb,
                        label = "تدوين فكرة",
                        modifier = Modifier.fillMaxWidth(),
                    ) { onNavigate(AppRoute.Ideas) }
                    QuickAction(
                        icon = AppRoute.Calendar.icon,
                        label = "فتح التقويم",
                        modifier = Modifier.fillMaxWidth(),
                    ) { onNavigate(AppRoute.Calendar) }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                    QuickAction(
                        icon = Icons.Filled.Add,
                        label = "إضافة مهمة",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate(AppRoute.Tasks) }
                    QuickAction(
                        icon = Icons.Filled.Lightbulb,
                        label = "تدوين فكرة",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate(AppRoute.Ideas) }
                    QuickAction(
                        icon = AppRoute.Calendar.icon,
                        label = "فتح التقويم",
                        modifier = Modifier.weight(1f),
                    ) { onNavigate(AppRoute.Calendar) }
                }
            }
        }
    }
}

private data class DashboardMetric(
    val icon: ImageVector,
    val title: String,
    val value: String,
    val detail: String,
)

@Composable
private fun TaskSummaryCards(metrics: List<DashboardMetric>) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < AppDimensions.dashboardWideBreakpoint) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
                metrics.forEach { metric ->
                    SummaryCard(
                        icon = metric.icon,
                        title = metric.title,
                        value = metric.value,
                        detail = metric.detail,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
                metrics.forEach { metric ->
                    SummaryCard(
                        icon = metric.icon,
                        title = metric.title,
                        value = metric.value,
                        detail = metric.detail,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingTasksSection(onNavigate: (AppRoute) -> Unit) {
    DashboardSection(title = "المهام القادمة") {
        EmptyState(
            icon = AppRoute.Tasks.icon,
            title = "لا توجد مهام قادمة",
            description = "ستظهر هنا المهام المحدد لها موعد استحقاق.",
            actionLabel = "إضافة مهمة",
            onAction = { onNavigate(AppRoute.Tasks) },
        )
    }
}

@Composable
private fun RecentActivitiesSection() {
    DashboardSection(title = "النشاطات الأخيرة") {
        EmptyState(
            icon = Icons.Filled.History,
            title = "لا توجد نشاطات حديثة",
            description = "ستظهر هنا آخر التحديثات على مهامك وأفكارك وفرصك المهنية.",
        )
    }
}

@Composable
private fun DashboardSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}

@Composable
private fun DestinationScreen(route: AppRoute) {
    PageHeader(
        title = route.title,
        description = route.description,
    )
    EmptyState(
        icon = route.icon,
        title = when (route) {
            AppRoute.Tasks -> "لا توجد مهام بعد"
            AppRoute.Ideas -> "ابدأ تدوين أفكارك هنا"
            AppRoute.Jobs -> "لم تُضف أي فرص مهنية بعد"
            AppRoute.Calendar -> "لا توجد مواعيد في التقويم"
            AppRoute.Notifications -> "لا توجد إشعارات جديدة"
            else -> "لا يوجد شيء هنا بعد"
        },
        description = when (route) {
            AppRoute.Tasks -> "أضف مهامك لتنظيمها ومتابعة إنجازها من هنا."
            AppRoute.Ideas -> "دوّن أفكارك وما يلهمك لتعود إليه لاحقًا."
            AppRoute.Jobs -> "نظّم بحثك عن عمل بإضافة الفرص المهنية إلى هذه المساحة."
            AppRoute.Calendar -> "ستظهر هنا مهامك ومواعيدك المخططة."
            AppRoute.Notifications -> "ستظهر هنا التذكيرات والتحديثات عند توفرها."
            else -> route.description
        },
    )
}

@Composable
private fun SettingsScreen(
    themeMode: AppThemeMode,
    onThemeModeChanged: (AppThemeMode) -> Unit,
) {
    PageHeader(
        title = "الإعدادات",
        description = "خصّص مساحة العمل بما يناسبك.",
    )

    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(
                text = "المظهر",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "اختر مظهر التطبيق على هذا الجهاز.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val compact = maxWidth < AppDimensions.settingsWideBreakpoint
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppThemeMode.entries.forEach { mode ->
                        ThemeModeOption(
                            mode = mode,
                            selected = themeMode == mode,
                            onClick = { onThemeModeChanged(mode) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppThemeMode.entries.forEach { mode ->
                        ThemeModeOption(
                            mode = mode,
                            selected = themeMode == mode,
                            onClick = { onThemeModeChanged(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}