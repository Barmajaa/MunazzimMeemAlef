package com.barmajaa.munazzimmeemalef.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.barmajaa.munazzimmeemalef.application.service.NotificationService
import com.barmajaa.munazzimmeemalef.domain.model.Notification
import com.barmajaa.munazzimmeemalef.platform.currentTimeMillis
import com.barmajaa.munazzimmeemalef.presentation.calendar.HijriDateText
import com.barmajaa.munazzimmeemalef.presentation.components.AppButton
import com.barmajaa.munazzimmeemalef.presentation.components.AppButtonVariant
import com.barmajaa.munazzimmeemalef.presentation.components.AppCard
import com.barmajaa.munazzimmeemalef.presentation.components.AppErrorState
import com.barmajaa.munazzimmeemalef.presentation.components.AppFeedbackMessage
import com.barmajaa.munazzimmeemalef.presentation.components.AppLoadingState
import com.barmajaa.munazzimmeemalef.presentation.components.EmptyState
import com.barmajaa.munazzimmeemalef.presentation.components.PageHeader
import com.barmajaa.munazzimmeemalef.presentation.navigation.AppRoute
import com.barmajaa.munazzimmeemalef.presentation.theme.AppSpacing
import com.barmajaa.munazzimmeemalef.presentation.components.AppText as Text
import com.barmajaa.munazzimmeemalef.presentation.rethrowIfCancellation
import kotlinx.coroutines.launch

@Composable
internal fun NotificationsScreen(repository: NotificationService) {
    var notifications by remember { mutableStateOf(emptyList<Notification>()) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var operationSuccess by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val unreadCount = notifications.count { it.readAt == null }

    fun refreshNotifications() {
        scope.launch {
            isLoading = true
            loadError = null
            try {
                notifications = repository.getAll()
            } catch (exception: Exception) {
                exception.rethrowIfCancellation()
                loadError = "تعذّر تحميل الإشعارات. يُرجى المحاولة مجددًا."
            } finally {
                isLoading = false
            }
        }
    }

    fun markAsRead(notification: Notification) {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                repository.markAsRead(notification.id, maxOf(currentTimeMillis(), notification.createdAt))
                notifications = repository.getAll()
                operationSuccess = "تم تحديد الإشعار كمقروء."
            } catch (exception: Exception) {
                exception.rethrowIfCancellation()
                operationError = "تعذّر تحديث حالة الإشعار. يُرجى المحاولة مجددًا."
            } finally {
                isSaving = false
            }
        }
    }

    fun markAllAsRead() {
        scope.launch {
            isSaving = true
            operationError = null
            operationSuccess = null
            try {
                repository.markAllAsRead(currentTimeMillis())
                notifications = repository.getAll()
                operationSuccess = "تم تحديد الإشعارات كمقروءة."
            } catch (exception: Exception) {
                exception.rethrowIfCancellation()
                operationError = "تعذّر تحديث حالة الإشعارات. يُرجى المحاولة مجددًا."
                refreshNotifications()
            } finally {
                isSaving = false
            }
        }
    }

    LaunchedEffect(repository) {
        refreshNotifications()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xl),
    ) {
        PageHeader(
            title = "الإشعارات",
            description = "تابع التذكيرات والتحديثات، وحدّد ما قرأته.",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Text(
                text = if (unreadCount == 0) "لا توجد إشعارات غير مقروءة" else "$unreadCount إشعار غير مقروء",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AppButton(
                text = "قراءة الكل",
                onClick = ::markAllAsRead,
                enabled = unreadCount > 0 && !isSaving,
                variant = AppButtonVariant.Outlined,
            )
        }

        operationError?.let { AppFeedbackMessage(message = it, isError = true) }
        operationSuccess?.let { AppFeedbackMessage(message = it, isError = false) }

        if (isLoading) {
            AppLoadingState(message = "جارٍ تحميل الإشعارات…")
        } else if (loadError != null && notifications.isEmpty()) {
            AppErrorState(
                title = "تعذّر عرض الإشعارات",
                description = loadError.orEmpty(),
                actionLabel = "إعادة المحاولة",
                onAction = ::refreshNotifications,
            )
        } else if (notifications.isEmpty()) {
            EmptyState(
                icon = AppRoute.Notifications.icon,
                title = "لا توجد إشعارات بعد",
                description = "ستظهر هنا التذكيرات والتحديثات عند توفرها.",
            )
        } else {
            loadError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                notifications.forEach { notification ->
                    NotificationCard(
                        notification = notification,
                        enabled = !isSaving,
                        onMarkAsRead = { markAsRead(notification) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: Notification,
    enabled: Boolean,
    onMarkAsRead: () -> Unit,
) {
    val isRead = notification.readAt != null
    AppCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = notification.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    localized = false,
                )
                Text(
                    text = if (isRead) "مقروء" else "جديد",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isRead) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                )
            }
            Text(text = notification.message, style = MaterialTheme.typography.bodyMedium, localized = false)
            HijriDateText(
                timestamp = notification.createdAt,
                prefix = "تاريخ الإشعار:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!isRead) {
                AppButton(
                    text = "تحديد كمقروء",
                    onClick = onMarkAsRead,
                    enabled = enabled,
                    variant = AppButtonVariant.Text,
                )
            } else {
                HijriDateText(
                    timestamp = notification.readAt,
                    prefix = "تاريخ القراءة:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}