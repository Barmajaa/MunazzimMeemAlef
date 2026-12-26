package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.barmajaa.munazzimmeemalef.application.service.SettingsService
import com.barmajaa.munazzimmeemalef.domain.model.AppSettingKey
import com.barmajaa.munazzimmeemalef.domain.model.ApplicationDataSummary
import com.barmajaa.munazzimmeemalef.domain.model.TaskManagementMethodology
import com.barmajaa.munazzimmeemalef.platform.exportDatabaseBackup
import com.barmajaa.munazzimmeemalef.platform.restoreDatabaseBackup
import com.barmajaa.munazzimmeemalef.presentation.components.AppButton
import com.barmajaa.munazzimmeemalef.presentation.components.AppButtonVariant
import com.barmajaa.munazzimmeemalef.presentation.components.AppCard
import com.barmajaa.munazzimmeemalef.presentation.components.AppConfirmationDialog
import com.barmajaa.munazzimmeemalef.presentation.components.AppDropdownMenu
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.components.ThemeModeOption
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppDimensions
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.theme.AppThemeMode
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun SettingsScreen(
    settingsService: SettingsService,
    settings: Map<String, String>,
    settingsLoaded: Boolean,
    settingsError: Boolean,
    themeMode: AppThemeMode,
    language: AppLanguage,
    isSidebarCollapsed: Boolean,
    onSettingChanged: (String, String) -> Unit,
    onSettingsRestored: suspend () -> Unit,
) {
    var dataSummary by remember { mutableStateOf<ApplicationDataSummary?>(null) }
    var dataSummaryError by remember { mutableStateOf(false) }
    var dataOperationMessage by remember { mutableStateOf<String?>(null) }
    var isManagingData by remember { mutableStateOf(false) }
    var showClearConfirmation by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val isEnglish = language == AppLanguage.English
    val selectedDefaultRoute = AppRoute.fromPath(settings[AppSettingKey.DefaultRoute].orEmpty())
    val selectedTaskManagementMethodology = TaskManagementMethodology.fromValue(
        settings[AppSettingKey.TaskManagementMethodology],
    )
    val defaultRoutes = AppRoute.entries.filter { it != AppRoute.Settings }

    suspend fun refreshDataSummary() {
        try {
            dataSummary = settingsService.getDataSummary()
            dataSummaryError = false
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            dataSummaryError = true
        }
    }

    LaunchedEffect(settingsService) {
        refreshDataSummary()
    }

    fun performDataOperation(restore: Boolean) {
        scope.launch {
            isManagingData = true
            dataOperationMessage = null
            try {
                val completed = if (restore) restoreDatabaseBackup() else exportDatabaseBackup()
                if (completed) {
                    if (restore) onSettingsRestored()
                    refreshDataSummary()
                    dataOperationMessage = if (isEnglish) {
                        if (restore) "Backup restored successfully." else "Backup created successfully."
                    } else {
                        if (restore) "تمت استعادة النسخة الاحتياطية." else "تم إنشاء النسخة الاحتياطية."
                    }
                } else {
                    dataOperationMessage = if (isEnglish) "Operation cancelled." else "أُلغيت العملية."
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                dataOperationMessage = if (isEnglish) {
                    "The operation failed. Check the selected file and try again."
                } else {
                    "تعذّرت العملية. تحقق من الملف المحدد ثم حاول مجددًا."
                }
            } finally {
                isManagingData = false
            }
        }
    }

    PageHeader(
        title = if (isEnglish) "Settings" else "الإعدادات",
        description = if (isEnglish) "Personalize your workspace and manage your data." else "خصّص مساحة العمل وأدر بياناتك.",
    )

    if (!settingsLoaded || settingsError) {
        Text(
            text = when {
                !settingsLoaded && isEnglish -> "Loading settings…"
                !settingsLoaded -> "جارٍ تحميل الإعدادات…"
                isEnglish -> "Some settings could not be loaded or saved."
                else -> "تعذّر تحميل بعض الإعدادات أو حفظها."
            },
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
        )
    }

    SettingsSection(
        title = if (isEnglish) "General" else "عام",
        description = if (isEnglish) "Choose the app language and the page shown at startup." else "اختر لغة التطبيق والصفحة التي تظهر عند بدء التشغيل.",
    ) {
        SettingsPreference(
            title = if (isEnglish) "Language" else "اللغة",
            description = if (isEnglish) "Select the interface language." else "اختر لغة الواجهة.",
        ) {
            AppDropdownMenu(
                items = AppLanguage.entries,
                selectedItem = language,
                itemLabel = { selected -> if (selected == AppLanguage.Arabic) "العربية" else "English" },
                onItemSelected = { onSettingChanged(AppSettingKey.Language, it.localeTag) },
            )
        }
        SettingsPreference(
            title = if (isEnglish) "Default page" else "الصفحة الافتراضية",
            description = if (isEnglish) "This page opens the next time the app starts." else "تُفتح هذه الصفحة في المرة القادمة التي يبدأ فيها التطبيق.",
        ) {
            AppDropdownMenu(
                items = defaultRoutes,
                selectedItem = selectedDefaultRoute,
                itemLabel = { it.displayTitle(isEnglish) },
                onItemSelected = { onSettingChanged(AppSettingKey.DefaultRoute, it.path) },
            )
        }
    }

    SettingsSection(
        title = if (isEnglish) "Task management" else "إدارة المهام",
        description = if (isEnglish) {
            "Choose the approach used to organize and prioritize your tasks."
        } else {
            "اختر المنهجية التي تساعدك على تنظيم المهام وترتيب أولوياتها."
        },
    ) {
        SettingsPreference(
            title = if (isEnglish) "Methodology" else "المنهجية",
            description = if (isEnglish) {
                "Your choice is saved on this device and can be changed at any time."
            } else {
                "يُحفظ اختيارك على هذا الجهاز ويمكن تغييره في أي وقت."
            },
        ) {
            AppDropdownMenu(
                items = TaskManagementMethodology.entries,
                selectedItem = selectedTaskManagementMethodology,
                itemLabel = { it.displayName(isEnglish) },
                onItemSelected = { onSettingChanged(AppSettingKey.TaskManagementMethodology, it.name) },
                localizeItemLabel = { false },
            )
            Text(
                text = selectedTaskManagementMethodology.description(isEnglish),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    SettingsSection(
        title = if (isEnglish) "Appearance" else "المظهر",
        description = if (isEnglish) "Choose how the app looks on this device." else "اختر مظهر التطبيق على هذا الجهاز.",
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth < AppDimensions.settingsWideBreakpoint) {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                    AppThemeMode.entries.forEach { mode ->
                        ThemeModeOption(
                            mode = mode,
                            selected = themeMode == mode,
                            onClick = { onSettingChanged(AppSettingKey.ThemeMode, mode.name) },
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
                            onClick = { onSettingChanged(AppSettingKey.ThemeMode, mode.name) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }

    SettingsSection(
        title = if (isEnglish) "Data management" else "إدارة البيانات",
        description = if (isEnglish) "Create a portable backup, restore one, or clear app content." else "أنشئ نسخة احتياطية أو استعدها أو امسح محتوى التطبيق.",
    ) {
        val summary = dataSummary
        Text(
            text = when {
                dataSummaryError && isEnglish -> "Could not load data summary."
                dataSummaryError -> "تعذّر تحميل ملخص البيانات."
                summary == null && isEnglish -> "Loading data summary…"
                summary == null -> "جارٍ تحميل ملخص البيانات…"
                isEnglish -> "${summary.total} records across tasks, ideas, jobs, companies, time entries, and notifications."
                else -> "إجمالي السجلات: ${summary.total} (المهام والأفكار والفرص والشركات وسجلات الوقت والإشعارات)."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            AppButton(
                text = if (isEnglish) "Create backup" else "إنشاء نسخة احتياطية",
                onClick = { performDataOperation(restore = false) },
                enabled = !isManagingData,
                loading = isManagingData,
                leadingIcon = Icons.Filled.Save,
                variant = AppButtonVariant.Secondary,
            )
            AppButton(
                text = if (isEnglish) "Restore backup" else "استعادة نسخة",
                onClick = { performDataOperation(restore = true) },
                enabled = !isManagingData,
                leadingIcon = Icons.Filled.History,
                variant = AppButtonVariant.Outlined,
            )
        }
        AppButton(
            text = if (isEnglish) "Clear app content" else "مسح محتوى التطبيق",
            onClick = { showClearConfirmation = true },
            enabled = !isManagingData,
            leadingIcon = Icons.Filled.Delete,
            variant = AppButtonVariant.Outlined,
        )
        dataOperationMessage?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (message.contains("تعذّر") || message.contains("failed")) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }

    SettingsSection(
        title = if (isEnglish) "Application preferences" else "تفضيلات التطبيق",
        description = if (isEnglish) "Adjust your workspace behavior." else "اضبط طريقة عرض مساحة العمل.",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Text(
                    text = if (isEnglish) "Start with a collapsed sidebar" else "بدء التشغيل مع قائمة جانبية مطوية",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = if (isEnglish) "Apply the compact navigation layout when the app opens." else "استخدم قائمة تنقل مختصرة عند فتح التطبيق.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Checkbox(
                checked = isSidebarCollapsed,
                onCheckedChange = { onSettingChanged(AppSettingKey.SidebarCollapsed, it.toString()) },
            )
        }
    }

    AppConfirmationDialog(
        visible = showClearConfirmation,
        title = if (isEnglish) "Clear app content?" else "مسح محتوى التطبيق؟",
        message = if (isEnglish) {
            "This permanently removes tasks, ideas, jobs, companies, time entries, and notifications. Your app settings remain unchanged."
        } else {
            "سيؤدي هذا إلى حذف المهام والأفكار والفرص والشركات وسجلات الوقت والإشعارات نهائيًا. ستبقى إعدادات التطبيق كما هي."
        },
        confirmText = if (isEnglish) "Clear data" else "مسح البيانات",
        dismissText = if (isEnglish) "Cancel" else "إلغاء",
        onConfirm = {
            showClearConfirmation = false
            scope.launch {
                isManagingData = true
                dataOperationMessage = null
                try {
                    settingsService.clearUserData()
                    refreshDataSummary()
                    dataOperationMessage = if (isEnglish) "App content cleared." else "تم مسح محتوى التطبيق."
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (exception: Exception) {
                    dataOperationMessage = if (isEnglish) "Could not clear app content." else "تعذّر مسح محتوى التطبيق."
                } finally {
                    isManagingData = false
                }
            }
        },
        onDismissRequest = { showClearConfirmation = false },
        destructive = true,
    )
}

@Composable
private fun SettingsSection(
    title: String,
    description: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.lg),
                content = { content() },
            )
        }
    }
}

@Composable
private fun SettingsPreference(
    title: String,
    description: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

private fun TaskManagementMethodology.displayName(isEnglish: Boolean): String = when (this) {
    TaskManagementMethodology.KANBAN -> if (isEnglish) "Kanban" else "كانبان"
    TaskManagementMethodology.SCRUM -> if (isEnglish) "Scrum" else "سكرم"
    TaskManagementMethodology.TIMEBOXING -> if (isEnglish) "Timeboxing" else "التحديد الزمني"
    TaskManagementMethodology.GTD -> if (isEnglish) "GTD" else "إنجاز الأمور (GTD)"
    TaskManagementMethodology.MOSCOW -> if (isEnglish) "MoSCoW" else "منهجية MoSCoW"
    TaskManagementMethodology.EISENHOWER_MATRIX -> if (isEnglish) "Eisenhower Matrix" else "مصفوفة أيزنهاور"
}

private fun TaskManagementMethodology.description(isEnglish: Boolean): String = when (this) {
    TaskManagementMethodology.KANBAN -> if (isEnglish) {
        "Visualize tasks by workflow stage and keep work in progress manageable."
    } else {
        "اعرض المهام حسب مراحل سير العمل وحافظ على عدد المهام قيد التنفيذ."
    }

    TaskManagementMethodology.SCRUM -> if (isEnglish) {
        "Organize work into focused sprints with clear goals and regular reviews."
    } else {
        "نظّم العمل في دورات قصيرة بأهداف واضحة ومراجعات دورية."
    }

    TaskManagementMethodology.TIMEBOXING -> if (isEnglish) {
        "Reserve fixed time blocks for tasks to create a focused daily schedule."
    } else {
        "خصّص فترات زمنية محددة للمهام لبناء جدول يومي مركّز."
    }

    TaskManagementMethodology.GTD -> if (isEnglish) {
        "Capture commitments, clarify the next action, and review them regularly."
    } else {
        "اجمع الالتزامات وحدد الخطوة التالية وراجعها بانتظام."
    }

    TaskManagementMethodology.MOSCOW -> if (isEnglish) {
        "Prioritize work as Must have, Should have, Could have, or Won’t have."
    } else {
        "رتّب العمل إلى ضروري، ومهم، واختياري، وغير مطلوب حاليًا."
    }

    TaskManagementMethodology.EISENHOWER_MATRIX -> if (isEnglish) {
        "Prioritize tasks by urgency and importance to decide what to do, schedule, delegate, or drop."
    } else {
        "رتّب المهام حسب الأهمية والاستعجال لتحديد ما تنفذه أو تجدوله أو تفوضه أو تستبعده."
    }
}