package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.barmajaa.munazzimmeemalef.application.ApplicationServices
import com.barmajaa.munazzimmeemalef.domain.model.Task
import com.barmajaa.munazzimmeemalef.domain.usecase.DashboardActivity
import com.barmajaa.munazzimmeemalef.domain.usecase.DashboardEntityType
import com.barmajaa.munazzimmeemalef.domain.usecase.DashboardData
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
import com.barmajaa.munazzimmeemalef.presentation.calendar.HijriDateText
import com.barmajaa.munazzimmeemalef.presentation.calendar.startOfLocalDay
import com.barmajaa.munazzimmeemalef.presentation.components.AppCard
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.components.QuickAction
import com.barmajaa.munazzimmeemalef.presentation.components.SummaryCard
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppMotion
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.AppThemeMode
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.rethrowIfCancellation

@Composable
internal fun AppScreen(
    route: AppRoute,
    services: ApplicationServices,
    settings: Map<String, String>,
    settingsLoaded: Boolean,
    settingsError: Boolean,
    themeMode: AppThemeMode,
    language: AppLanguage,
    isSidebarCollapsed: Boolean,
    onSettingChanged: (String, String) -> Unit,
    onSettingsRestored: suspend () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = route,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(animationSpec = tween(AppMotion.navigationDurationMillis)) +
                slideInVertically(
                    animationSpec = tween(AppMotion.navigationDurationMillis),
                    initialOffsetY = { height -> height / 48 },
                )) togetherWith
                (fadeOut(animationSpec = tween(AppMotion.navigationExitDurationMillis)) +
                    slideOutVertically(
                        animationSpec = tween(AppMotion.navigationExitDurationMillis),
                        targetOffsetY = { height -> -height / 64 },
                    ))
        },
        label = "app-screen-navigation",
    ) { screenRoute ->
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxl)) {
            when (screenRoute) {
                AppRoute.Home -> HomeScreen(
                    dashboardService = services.dashboard,
                    onNavigate = onNavigate,
                )
                AppRoute.Search -> GlobalSearchScreen(
                    searchService = services.search,
                    onNavigate = onNavigate,
                )
                AppRoute.Tasks -> TasksScreen(
                    repository = services.tasks,
                    companyRepository = services.companies,
                    ideaRepository = services.ideas,
                    taskProjectRepository = services.taskProjects,
                    isEnglish = language == AppLanguage.English,
                )
                AppRoute.Ideas -> IdeasScreen(repository = services.ideas)
                AppRoute.Jobs -> JobsScreen(repository = services.jobs, companyRepository = services.companies)
                AppRoute.Calendar -> HijriCalendarScreen(taskService = services.tasks, jobService = services.jobs)
                AppRoute.TimeManagement -> TimeManagementScreen(
                    timeTrackingService = services.timeTracking,
                    taskService = services.tasks,
                    onNavigateToTasks = { onNavigate(AppRoute.Tasks) },
                )
                AppRoute.Notifications -> NotificationsScreen(repository = services.notifications)
                AppRoute.Settings -> SettingsScreen(
                    settingsService = services.settings,
                    settings = settings,
                    settingsLoaded = settingsLoaded,
                    settingsError = settingsError,
                    themeMode = themeMode,
                    language = language,
                    isSidebarCollapsed = isSidebarCollapsed,
                    onSettingChanged = onSettingChanged,
                    onSettingsRestored = onSettingsRestored,
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    dashboardService: com.barmajaa.munazzimmeemalef.application.service.DashboardService,
    onNavigate: (AppRoute) -> Unit,
) {
    var dashboard by remember { mutableStateOf<DashboardData?>(null) }

    LaunchedEffect(dashboardService) {
        val now = currentTimeMillis()
        try {
            dashboard = dashboardService.getData(now = now, startOfToday = startOfLocalDay(now))
        } catch (exception: Exception) {
            exception.rethrowIfCancellation()
            dashboard = null
        }
    }

    PageHeader(
        title = "مرحبًا بك",
        description = "مساحة هادئة لتنظيم يومك ومتابعة أفكارك.",
    )

    DashboardSection(title = "ملخص المهام") {
        TaskSummaryCards(
            metrics = listOf(
                DashboardMetric(
                    AppRoute.Tasks.icon,
                    "إجمالي المهام",
                    dashboard?.totalTasks?.toArabicDigits() ?: "٠",
                    "الأفكار المسجلة: ${dashboard?.totalIdeas?.toArabicDigits() ?: "٠"}",
                ),
                DashboardMetric(
                    Icons.Filled.Schedule,
                    "قيد التنفيذ",
                    dashboard?.inProgressTasks?.toArabicDigits() ?: "٠",
                    "الفرص المهنية النشطة: ${dashboard?.activeJobs?.toArabicDigits() ?: "٠"}",
                ),
                DashboardMetric(
                    Icons.Filled.CheckCircle,
                    "مكتملة",
                    dashboard?.completedTasks?.toArabicDigits() ?: "٠",
                    "إجمالي الشركات: ${dashboard?.totalCompanies?.toArabicDigits() ?: "٠"}",
                ),
                DashboardMetric(
                    Icons.Filled.Warning,
                    "متأخرة",
                    dashboard?.overdueTasks?.toArabicDigits() ?: "٠",
                    "لا توجد مهام متأخرة",
                ),
            ),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth < AppDimensions.dashboardWideBreakpoint) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxl)) {
                UpcomingTasksSection(dashboard?.upcomingTasks.orEmpty(), onNavigate)
                RecentActivitiesSection(dashboard?.recentActivities.orEmpty())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg)) {
                Column(modifier = Modifier.weight(1f)) {
                    UpcomingTasksSection(dashboard?.upcomingTasks.orEmpty(), onNavigate)
                }
                Column(modifier = Modifier.weight(1f)) {
                    RecentActivitiesSection(dashboard?.recentActivities.orEmpty())
                }
            }
        }
    }

    DashboardSection(title = "ملخص الوقت") {
        SummaryCard(
            icon = Icons.Filled.Schedule,
            title = "الوقت المسجّل",
            value = dashboard?.totalTrackedMillis?.formatTrackedTime() ?: "٠ ساعة و ٠٠ دقيقة",
            detail = "إدخالات نشطة: ${dashboard?.activeTimeEntries?.toArabicDigits() ?: "٠"}",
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
private fun UpcomingTasksSection(tasks: List<Task>, onNavigate: (AppRoute) -> Unit) {
    DashboardSection(title = "المهام القادمة") {
        if (tasks.isEmpty()) {
            EmptyState(
                icon = AppRoute.Tasks.icon,
                title = "لا توجد مهام قادمة",
                description = "ستظهر هنا المهام المحدد لها موعد استحقاق.",
                actionLabel = "إضافة مهمة",
                onAction = { onNavigate(AppRoute.Tasks) },
            )
        } else {
            AppCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                ) {
                    tasks.forEach { task ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                localized = false,
                            )
                            task.dueAt?.let { dueAt ->
                                HijriDateText(
                                    timestamp = dueAt,
                                    modifier = Modifier.fillMaxWidth(),
                                    prefix = "موعد الاستحقاق:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Int.toArabicDigits(): String = toString().toArabicDigits()

private fun Long.formatTrackedTime(): String {
    val totalMinutes = this.coerceAtLeast(0L) / 60_000
    val hours = totalMinutes / 60
    val minutes = (totalMinutes % 60).toString().padStart(2, '0')
    return "${hours.toString().toArabicDigits()} ساعة و ${minutes.toArabicDigits()} دقيقة"
}

private fun String.toArabicDigits(): String = map { digit ->
    if (digit in '0'..'9') '٠' + (digit - '0') else digit
}.joinToString("")

@Composable
private fun RecentActivitiesSection(activities: List<DashboardActivity>) {
    DashboardSection(title = "النشاطات الأخيرة") {
        if (activities.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.History,
                title = "لا توجد نشاطات حديثة",
                description = "ستظهر هنا آخر التحديثات على مهامك وأفكارك وفرصك المهنية.",
            )
        } else {
            AppCard {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                ) {
                    activities.forEach { activity ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                        ) {
                            Text(
                                text = activity.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                localized = false,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = when (activity.entityType) {
                                        DashboardEntityType.Task -> "مهمة"
                                        DashboardEntityType.Idea -> "فكرة"
                                        DashboardEntityType.Job -> "فرصة مهنية"
                                        DashboardEntityType.Company -> "شركة"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                HijriDateText(
                                    timestamp = activity.updatedAt,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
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
