package com.barmajaa.munazzimmeemalef.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppRoute(
    val path: String,
    val title: String,
    val icon: ImageVector,
    val description: String,
) {
    Home("home", "الرئيسية", Icons.Filled.Home, "نظرة عامة على مهامك ومساحتك الشخصية"),
    Search("search", "البحث", Icons.Filled.Search, "ابحث في مهامك وأفكارك وفرصك المهنية وشركاتك"),
    Tasks("tasks", "المهام", Icons.Filled.TaskAlt, "خطّط لمهامك وتابع إنجازها"),
    Ideas("ideas", "الأفكار", Icons.Filled.Lightbulb, "دوّن أفكارك وإلهامك"),
    Jobs("jobs", "الفرص المهنية", Icons.Filled.Work, "نظّم بحثك عن فرص العمل"),
    Calendar("calendar", "التقويم", Icons.Filled.CalendarMonth, "اطّلع على مواعيدك القادمة"),
    TimeManagement("time", "إدارة الوقت", Icons.Filled.Schedule, "سجّل وقت عملك وتابع ملخصاته"),
    Notifications("notifications", "الإشعارات", Icons.Filled.Notifications, "التحديثات والتذكيرات"),
    Settings("settings", "الإعدادات", Icons.Filled.Settings, "خصّص مساحة عملك");

    companion object {
        fun fromPath(path: String): AppRoute =
            entries.firstOrNull { it.path == path } ?: Home
    }
}