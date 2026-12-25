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
    val englishTitle: String,
    val icon: ImageVector,
    val description: String,
) {
    Home("home", "الرئيسية", "Home", Icons.Filled.Home, "نظرة عامة على مهامك ومساحتك الشخصية"),
    Search("search", "البحث", "Search", Icons.Filled.Search, "ابحث في مهامك وأفكارك وفرصك المهنية وشركاتك"),
    Tasks("tasks", "المهام", "Tasks", Icons.Filled.TaskAlt, "خطّط لمهامك وتابع إنجازها"),
    Ideas("ideas", "الأفكار", "Ideas", Icons.Filled.Lightbulb, "دوّن أفكارك وإلهامك"),
    Jobs("jobs", "الفرص المهنية", "Career", Icons.Filled.Work, "نظّم بحثك عن فرص العمل"),
    Calendar("calendar", "التقويم", "Calendar", Icons.Filled.CalendarMonth, "اطّلع على مواعيدك القادمة"),
    TimeManagement("time", "إدارة الوقت", "Time management", Icons.Filled.Schedule, "سجّل وقت عملك وتابع ملخصاته"),
    Notifications("notifications", "الإشعارات", "Notifications", Icons.Filled.Notifications, "التحديثات والتذكيرات"),
    Settings("settings", "الإعدادات", "Settings", Icons.Filled.Settings, "خصّص مساحة عملك");

    fun displayTitle(isEnglish: Boolean): String = if (isEnglish) englishTitle else title

    companion object {
        fun fromPath(path: String): AppRoute =
            entries.firstOrNull { it.path == path } ?: Home

        fun fromShortcutNumber(number: Int): AppRoute? = when (number) {
            1 -> Home
            2 -> Search
            3 -> Tasks
            4 -> Ideas
            5 -> Jobs
            6 -> Calendar
            7 -> TimeManagement
            8 -> Notifications
            9 -> Settings
            else -> null
        }
    }
}