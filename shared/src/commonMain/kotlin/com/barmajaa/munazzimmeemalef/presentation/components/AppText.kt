package com.barmajaa.munazzimmeemalef.presentation.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.barmajaa.munazzimmeemalef.presentation.theme.AppLanguage
import com.barmajaa.munazzimmeemalef.presentation.theme.LocalAppLanguage

@Composable
internal fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current,
    localized: Boolean = true,
) {
    val renderedText = if (localized) {
        localizedAppText(text, LocalAppLanguage.current)
    } else {
        normalizeDigits(text, LocalAppLanguage.current)
    }
    MaterialText(
        text = renderedText,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}

internal fun localizedAppText(text: String, language: AppLanguage): String {
    val easternSource = text.toEasternDigits()
    val localized = if (language == AppLanguage.Arabic) {
        easternSource
    } else {
        (englishTranslations[easternSource] ?: translateDynamicText(easternSource) ?: easternSource).toWesternDigits()
    }
    return localized
}

private fun normalizeDigits(text: String, language: AppLanguage): String =
    if (language == AppLanguage.Arabic) text.toEasternDigits() else text.toWesternDigits()

private fun translateDynamicText(text: String): String? {
    val deletedItem = Regex("^سيُحذف «(.+)» نهائيًا\\.$").matchEntire(text)
    if (deletedItem != null) return "“${deletedItem.groupValues[1]}” will be permanently deleted."

    val completedTask = Regex("^(إلغاء إنجاز المهمة|إنجاز المهمة): (.+)$").matchEntire(text)
    if (completedTask != null) {
        val action = if (completedTask.groupValues[1] == "إنجاز المهمة") "Complete task" else "Undo task completion"
        return "$action: ${completedTask.groupValues[2]}"
    }

    val itemOptions = Regex("^خيارات (المهمة|الفكرة|الفرصة المهنية): (.+)$").matchEntire(text)
    if (itemOptions != null) {
        val label = when (itemOptions.groupValues[1]) {
            "المهمة" -> "Task options"
            "الفكرة" -> "Idea options"
            else -> "Career opportunity options"
        }
        return "$label: ${itemOptions.groupValues[2]}"
    }

    val unreadCount = Regex("^([0-9٠-٩]+) إشعار غير مقروء$").matchEntire(text)
    if (unreadCount != null) {
        val count = unreadCount.groupValues[1].toWesternDigits()
        return "$count unread notification${if (count == "1") "" else "s"}"
    }

    val ideaCount = Regex("^([0-9٠-٩]+) فكرة$").matchEntire(text)
    if (ideaCount != null) {
        val count = ideaCount.groupValues[1].toWesternDigits()
        return "$count idea${if (count == "1") "" else "s"}"
    }

    val resultCount = Regex("^([0-9٠-٩]+) نتيجة$").matchEntire(text)
    if (resultCount != null) {
        val count = resultCount.groupValues[1].toWesternDigits()
        return "$count result${if (count == "1") "" else "s"}"
    }

    val taskCount = Regex("^([0-9٠-٩]+) من ([0-9٠-٩]+) مهام$").matchEntire(text)
    if (taskCount != null) {
        return "${taskCount.groupValues[1].toWesternDigits()} of ${taskCount.groupValues[2].toWesternDigits()} tasks"
    }

    val jobCount = Regex("^([0-9٠-٩]+) من ([0-9٠-٩]+) فرص مهنية$").matchEntire(text)
    if (jobCount != null) {
        return "${jobCount.groupValues[1].toWesternDigits()} of ${jobCount.groupValues[2].toWesternDigits()} career opportunities"
    }

    val pluralTaskCount = Regex("^([0-9٠-٩]+) مهام$").matchEntire(text)
    if (pluralTaskCount != null) return "${pluralTaskCount.groupValues[1].toWesternDigits()} tasks"

    val singleTask = Regex("^مهمة واحدة$").matchEntire(text)
    if (singleTask != null) return "1 task"

    if (text == "مهمتان") return "2 tasks"

    val singleTaskCount = Regex("^([0-9٠-٩]+) مهمة$").matchEntire(text)
    if (singleTaskCount != null) return "${singleTaskCount.groupValues[1].toWesternDigits()} tasks"

    return null
}

private val englishTranslations = mapOf(
    "مرحبًا بك" to "Welcome",
    "مساحة هادئة لتنظيم يومك ومتابعة أفكارك." to "A calm space to organize your day and keep track of your ideas.",
    "ملخص المهام" to "Task overview",
    "إجمالي المهام" to "Total tasks",
    "لم تُضف أي مهام بعد" to "No tasks have been added yet",
    "قيد التنفيذ" to "In progress",
    "ستظهر هنا المهام التي بدأت العمل عليها" to "Tasks you have started will appear here",
    "مكتملة" to "Completed",
    "ستظهر هنا المهام المنجزة" to "Completed tasks will appear here",
    "متأخرة" to "Overdue",
    "لا توجد مهام متأخرة" to "No overdue tasks",
    "المهام القادمة" to "Upcoming tasks",
    "لا توجد مهام قادمة" to "No upcoming tasks",
    "ستظهر هنا المهام المحدد لها موعد استحقاق." to "Tasks with a due date will appear here.",
    "إضافة مهمة" to "Add task",
    "النشاطات الأخيرة" to "Recent activity",
    "لا توجد نشاطات حديثة" to "No recent activity",
    "ستظهر هنا آخر التحديثات على مهامك وأفكارك وفرصك المهنية." to "Recent updates to your tasks, ideas, and career opportunities will appear here.",
    "مهمة" to "Task",
    "فكرة" to "Idea",
    "فرصة مهنية" to "Career opportunity",
    "شركة" to "Company",
    "ملخص الوقت" to "Time summary",
    "الوقت المسجّل" to "Tracked time",
    "٠ ساعة و ٠٠ دقيقة" to "0 hours and 00 minutes",
    "سيظهر هنا ملخص الوقت الذي سجلته." to "A summary of your tracked time will appear here.",
    "إجراءات سريعة" to "Quick actions",
    "تدوين فكرة" to "Capture an idea",
    "فتح التقويم" to "Open calendar",
    "لا توجد مهام مطابقة" to "No matching tasks",
    "ابحث في المهام أو أوصافها أو تصنيفاتها" to "Search tasks, descriptions, or categories",
    "أضف مهمة لتنظيم عملك ومتابعة ما يهمك." to "Add a task to organize your work and keep track of what matters.",
    "غيّر كلمات البحث أو عوامل التصفية للعثور على مهمة." to "Change your search terms or filters to find a task.",
    "تعذّر تحميل المهام. يُرجى المحاولة مجددًا." to "Couldn't load tasks. Please try again.",
    "تم تحديث المهمة." to "Task updated.",
    "تمت إضافة المهمة." to "Task added.",
    "تعذّر حفظ المهمة. يُرجى المحاولة مجددًا." to "Couldn't save the task. Please try again.",
    "تم حذف المهمة." to "Task deleted.",
    "تعذّر حذف المهمة. يُرجى المحاولة مجددًا." to "Couldn't delete the task. Please try again.",
    "جارٍ تحميل المهام…" to "Loading tasks…",
    "تعذّر عرض المهام" to "Couldn't display tasks",
    "إعادة المحاولة" to "Try again",
    "لا توجد مهام بعد" to "No tasks yet",
    "لا توجد مهام" to "No tasks",
    "مهمة واحدة" to "1 task",
    "مهمتان" to "2 tasks",
    "مهامك" to "Your tasks",
    "خطّط لمهامك ورتّب أولوياتك وتابع سير عملك." to "Plan tasks, set priorities, and track your progress.",
    "منهجية العمل" to "Task methodology",
    "مشروع المهام" to "Task project",
    "المهام غير المرتبطة بمشروع" to "Tasks not linked to a project",
    "مشروع مهام جديد" to "New task project",
    "اسم مشروع المهام" to "Task project name",
    "ربط المشروع بشركة" to "Link project to a company",
    "بلا ارتباط بشركة" to "Not linked to a company",
    "شركة موجودة" to "Existing company",
    "شركة جديدة" to "New company",
    "الشركة الحالية" to "Existing company",
    "اسم الشركة الجديدة" to "New company name",
    "مثال: إطلاق المنتج" to "Example: Product launch",
    "أدخل اسم الشركة" to "Enter the company name",
    "منهجية إدارة المهام" to "Task management methodology",
    "إنشاء مشروع المهام" to "Create task project",
    "جارٍ الإنشاء…" to "Creating…",
    "يرجى إدخال اسم مشروع المهام." to "Enter a task project name.",
    "يجب ألا يتجاوز اسم المشروع ٢٠٠ حرف." to "The project name must be 200 characters or fewer.",
    "يجب ألا يتجاوز اسم الشركة ٢٠٠ حرف." to "The company name must be 200 characters or fewer.",
    "يرجى اختيار شركة موجودة." to "Select an existing company.",
    "يرجى إدخال اسم الشركة الجديدة." to "Enter the new company name.",
    "تم إنشاء مشروع المهام." to "Task project created.",
    "تعذّر إنشاء مشروع المهام. يُرجى المحاولة مجددًا." to "Couldn't create the task project. Please try again.",
    "لوحة المهام" to "Task board",
    "قائمة المهام" to "Task list",
    "اسحب المهمة لنقلها إلى حالة أخرى" to "Drag the task to move it to another status",
    "أفلت المهمة هنا" to "Drop the task here",
    "لا توجد مهام في هذه الحالة" to "No tasks in this status",
    "لا توجد مهام في هذا العمود" to "No tasks in this column",
    "ترتيب المهام" to "Sort tasks",
    "هل تريد حذف المهمة؟" to "Delete this task?",
    "حذف" to "Delete",
    "الاحتفاظ بالمهمة" to "Keep task",
    "العودة إلى المهام" to "Back to tasks",
    "تفاصيل المهمة ومستوى إنجازها" to "Task details and progress",
    "إلغاء إنجاز المهمة" to "Undo task completion",
    "إنجاز المهمة" to "Complete task",
    "موعد الاستحقاق:" to "Due date:",
    "خيارات المهمة" to "Task options",
    "تعديل المهمة" to "Edit task",
    "حذف المهمة" to "Delete task",
    "من دون موعد استحقاق" to "No due date",
    "تاريخ الإنشاء" to "Created",
    "الحالة" to "Status",
    "الأولوية" to "Priority",
    "التصنيف" to "Category",
    "جميع الحالات" to "All statuses",
    "جميع الأولويات" to "All priorities",
    "جميع مستويات الأولوية" to "All priority levels",
    "جميع التصنيفات" to "All categories",
    "جميع الشركات" to "All companies",
    "موعد الاستحقاق" to "Due date",
    "العنوان" to "Title",
    "الأحدث تعديلًا" to "Recently updated",
    "لم تبدأ" to "Not started",
    "قيد الانتظار" to "To do",
    "ملغاة" to "Cancelled",
    "منخفضة" to "Low",
    "متوسطة" to "Medium",
    "عالية" to "High",
    "عاجلة" to "Urgent",
    "محفوظة" to "Saved",
    "الأحدث" to "Most recent",
    "موعد المتابعة" to "Follow-up date",
    "المسمى الوظيفي" to "Job title",
    "يرجى إدخال عنوان للمهمة." to "Enter a task title.",
    "يجب ألا يتجاوز عنوان المهمة ٢٠٠ حرف." to "The task title must be 200 characters or fewer.",
    "يجب ألا يتجاوز الوصف ٥٠٠٠ حرف." to "The description must be 5,000 characters or fewer.",
    "يجب ألا يتجاوز التصنيف ١٢٠ حرفًا." to "The category must be 120 characters or fewer.",
    "ما المهمة التي تريد إنجازها؟" to "What do you need to get done?",
    "أضف تفاصيل مفيدة" to "Add useful details",
    "اختر تصنيفًا موجودًا" to "Choose an existing category",
    "اختر تصنيفًا" to "Choose a category",
    "أنشئ تصنيفًا أو عدّله" to "Create or edit a category",
    "اختر التاريخ الهجري" to "Choose a Hijri date",
    "إضافة فكرة" to "Add idea",
    "تعذّر تحميل الأفكار. يُرجى المحاولة مجددًا." to "Couldn't load ideas. Please try again.",
    "تم تحديث الفكرة." to "Idea updated.",
    "تمت إضافة الفكرة." to "Idea added.",
    "تعذّر حفظ الفكرة. يُرجى المحاولة مجددًا." to "Couldn't save the idea. Please try again.",
    "تم حذف الفكرة." to "Idea deleted.",
    "تعذّر حذف الفكرة. يُرجى المحاولة مجددًا." to "Couldn't delete the idea. Please try again.",
    "جارٍ تحميل الأفكار…" to "Loading ideas…",
    "تعذّر عرض الأفكار" to "Couldn't display ideas",
    "لا توجد أفكار بعد" to "No ideas yet",
    "لا توجد أفكار مطابقة" to "No matching ideas",
    "ابحث في الأفكار أو أوصافها أو تصنيفاتها" to "Search ideas, descriptions, or categories",
    "دوّن فكرة جديدة لتحتفظ بها وتعود إليها لاحقًا." to "Capture an idea to save it and revisit it later.",
    "غيّر كلمات البحث أو عوامل التصفية للعثور على فكرة." to "Change your search terms or filters to find an idea.",
    "أفكارك" to "Your ideas",
    "اجمع أفكارك وألهم نفسك وتابع ما ترغب في تنفيذه." to "Gather inspiration and keep track of the ideas you want to pursue.",
    "ترتيب الأفكار" to "Sort ideas",
    "آخر تحديث:" to "Updated:",
    "خيارات الفكرة" to "Idea options",
    "تعديل الفكرة" to "Edit idea",
    "حذف الفكرة" to "Delete idea",
    "العودة إلى الأفكار" to "Back to ideas",
    "تفاصيل الفكرة وحالتها وتصنيفها" to "Idea details, status, and category",
    "مسجلة" to "Captured",
    "مدوّنة" to "Captured",
    "قيد الاستكشاف" to "Exploring",
    "قابلة للتنفيذ" to "Actionable",
    "مؤرشفة" to "Archived",
    "الأحدث إضافةً" to "Recently created",
    "يرجى إدخال عنوان للفكرة." to "Enter an idea title.",
    "يجب ألا يتجاوز عنوان الفكرة ٢٠٠ حرف." to "The idea title must be 200 characters or fewer.",
    "يجب ألا يتجاوز وصف الفكرة ١٠٠٠٠ حرف." to "The idea description must be 10,000 characters or fewer.",
    "ما الفكرة التي تريد تدوينها؟" to "What idea would you like to capture?",
    "أضف تفاصيل تساعدك على تذكرها" to "Add details to help you remember it",
    "فرصك المهنية" to "Your career opportunities",
    "نظّم بحثك عن عمل وتابع طلبات التقديم خطوة بخطوة." to "Organize your job search and track each application.",
    "إضافة فرصة" to "Add opportunity",
    "إضافة فرصة مهنية" to "Add career opportunity",
    "تعديل الفرصة المهنية" to "Edit career opportunity",
    "تعذّر تحميل الفرص المهنية. يُرجى المحاولة مجددًا." to "Couldn't load career opportunities. Please try again.",
    "تم تحديث الفرصة المهنية." to "Career opportunity updated.",
    "تمت إضافة الفرصة المهنية." to "Career opportunity added.",
    "تعذّر حفظ الفرصة المهنية. يُرجى المحاولة مجددًا." to "Couldn't save the career opportunity. Please try again.",
    "تم حذف الفرصة المهنية." to "Career opportunity deleted.",
    "تعذّر حذف الفرصة المهنية. يُرجى المحاولة مجددًا." to "Couldn't delete the career opportunity. Please try again.",
    "تم تحديث حالة الفرصة المهنية." to "Career opportunity status updated.",
    "تعذّر تحديث حالة الطلب. يُرجى المحاولة مجددًا." to "Couldn't update the application status. Please try again.",
    "جارٍ تحميل الفرص المهنية…" to "Loading career opportunities…",
    "تعذّر عرض الفرص المهنية" to "Couldn't display career opportunities",
    "ابحث عن وظيفة أو شركة أو موقع" to "Search jobs, companies, or locations",
    "لا توجد فرص مهنية بعد" to "No career opportunities yet",
    "لا توجد فرص مطابقة" to "No matching opportunities",
    "أضف فرصة مهنية لتتابع تفاصيلها وحالة طلبك ومواعيد المتابعة." to "Add a career opportunity to track its details, application status, and follow-ups.",
    "غيّر كلمات البحث أو عوامل التصفية للعثور على فرصة مناسبة." to "Change your search terms or filters to find an opportunity.",
    "شركة غير محددة" to "Company not specified",
    "المتابعة:" to "Follow-up:",
    "خيارات الفرصة المهنية" to "Career opportunity options",
    "تعديل الفرصة" to "Edit opportunity",
    "حذف الفرصة" to "Delete opportunity",
    "العودة إلى الفرص المهنية" to "Back to career opportunities",
    "تفاصيل الفرصة المهنية ومتابعة طلب التقديم" to "Career opportunity details and application tracking",
    "الشركة" to "Company",
    "غير محددة" to "Not specified",
    "الموقع" to "Location",
    "العربية" to "Arabic",
    "رابط الإعلان" to "Job posting URL",
    "تاريخ التقديم" to "Application date",
    "لم يُسجّل بعد" to "Not recorded yet",
    "لم يُحدّد موعد متابعة" to "No follow-up date set",
    "تاريخ الإضافة" to "Added",
    "آخر تحديث" to "Last updated",
    "يرجى إدخال المسمى الوظيفي." to "Enter a job title.",
    "يجب ألا يتجاوز المسمى الوظيفي ٢٠٠ حرف." to "The job title must be 200 characters or fewer.",
    "يجب ألا يتجاوز اسم الشركة ٢٠٠ حرف." to "The company name must be 200 characters or fewer.",
    "يجب ألا يتجاوز الموقع ٢٠٠ حرف." to "The location must be 200 characters or fewer.",
    "رابط الإعلان طويل جدًا." to "The job posting URL is too long.",
    "يجب أن يكون موعد المتابعة في تاريخ التقديم أو بعده." to "The follow-up date must be on or after the application date.",
    "مثال: مصمم منتجات" to "Example: Product designer",
    "أدخل اسم الشركة" to "Enter a company name",
    "ستُضاف الشركة تلقائيًا إذا لم تكن مسجلة من قبل." to "The company will be added automatically if it isn't already listed.",
    "تفاصيل الدور ومتطلباته" to "Role details and requirements",
    "حالة الطلب" to "Application status",
    "مدينة أو عمل عن بُعد" to "City or remote",
    "اختر التاريخ الهجري أو اتركه فارغًا إن لم تتقدم بعد." to "Choose a Hijri date, or leave this blank if you haven't applied yet.",
    "موعد اختياري هجري للتواصل أو متابعة الطلب." to "Optional Hijri date for a follow-up or application check-in.",
    "الإشعارات" to "Notifications",
    "تابع التذكيرات والتحديثات، وحدّد ما قرأته." to "Keep up with reminders and updates, and mark what you've read.",
    "تعذّر تحميل الإشعارات. يُرجى المحاولة مجددًا." to "Couldn't load notifications. Please try again.",
    "تم تحديد الإشعار كمقروء." to "Notification marked as read.",
    "تعذّر تحديث حالة الإشعار. يُرجى المحاولة مجددًا." to "Couldn't update the notification. Please try again.",
    "تم تحديد الإشعارات كمقروءة." to "Notifications marked as read.",
    "تعذّر تحديث حالة الإشعارات. يُرجى المحاولة مجددًا." to "Couldn't update notifications. Please try again.",
    "لا توجد إشعارات غير مقروءة" to "No unread notifications",
    "قراءة الكل" to "Mark all as read",
    "جارٍ تحميل الإشعارات…" to "Loading notifications…",
    "تعذّر عرض الإشعارات" to "Couldn't display notifications",
    "لا توجد إشعارات بعد" to "No notifications yet",
    "ستظهر هنا التذكيرات والتحديثات عند توفرها." to "Reminders and updates will appear here when available.",
    "مقروء" to "Read",
    "جديد" to "New",
    "تاريخ الإشعار:" to "Notification date:",
    "تحديد كمقروء" to "Mark as read",
    "تاريخ القراءة:" to "Read date:",
    "البحث العام" to "Search",
    "ابحث في المهام والأفكار والفرص المهنية والشركات من مكان واحد." to "Search tasks, ideas, career opportunities, and companies in one place.",
    "ابحث بالعنوان أو الوصف أو التصنيف أو الحالة" to "Search by title, description, category, or status",
    "جارٍ تحميل المحتوى للبحث…" to "Loading searchable content…",
    "تعذّر تحميل نتائج البحث" to "Couldn't load search results",
    "لا توجد بيانات للبحث عنها" to "Nothing to search yet",
    "لا توجد نتائج مطابقة" to "No matching results",
    "ستظهر هنا مهامك وأفكارك وفرصك المهنية وشركاتك." to "Your tasks, ideas, career opportunities, and companies will appear here.",
    "جرّب كلمات أخرى أو اختر نوعًا مختلفًا من النتائج." to "Try different keywords or choose another result type.",
    "فتح في" to "Open in",
    "الكل" to "All",
    "المهام" to "Tasks",
    "الأفكار" to "Ideas",
    "الفرص المهنية" to "Career",
    "الشركات" to "Companies",
    "قيد الانتظار" to "To do",
    "تم التقديم" to "Applied",
    "مقابلة" to "Interviewing",
    "عرض وظيفي" to "Offer",
    "مرفوضة" to "Rejected",
    "منسحبة" to "Withdrawn",
    "التقويم الهجري" to "Hijri calendar",
    "تابع مواعيد المهام والتقديمات المهنية وفق التقويم الهجري." to "Track task deadlines and career applications using the Hijri calendar.",
    "السابق" to "Previous",
    "التالي" to "Next",
    "العودة إلى اليوم" to "Back to today",
    "مواعيد" to "Events",
    "جارٍ تحميل المواعيد…" to "Loading events…",
    "تعذّر تحميل مواعيد التقويم" to "Couldn't load calendar events",
    "تحقق من البيانات ثم أعد المحاولة." to "Check your data and try again.",
    "لا توجد مواعيد في هذا اليوم" to "No events on this day",
    "ستظهر هنا استحقاقات المهام ومواعيد الوظائف المحفوظة لهذا التاريخ الهجري." to "Task deadlines and saved job dates for this Hijri day will appear here.",
    "موعد مهمة" to "Task due date",
    "تاريخ تقديم" to "Application date",
    "موعد متابعة" to "Follow-up date",
    "اختيار التاريخ الهجري" to "Select a Hijri date",
    "تأكيد التاريخ" to "Confirm date",
    "مسح" to "Clear",
    "مسح البحث" to "Clear search",
    "يومي" to "Day",
    "أسبوعي" to "Week",
    "شهري" to "Month",
    "إدارة الوقت" to "Time management",
    "سجّل وقت عملك على المهام، وتابع يومك وأسبوعك وشهرك." to "Track time spent on tasks and review your day, week, and month.",
    "تعذّر تحميل بيانات الوقت. يُرجى المحاولة مجددًا." to "Couldn't load time data. Please try again.",
    "تعذّر حفظ التغيير. يُرجى المحاولة مجددًا." to "Couldn't save the change. Please try again.",
    "بدأ تتبع الوقت." to "Time tracking started.",
    "تم حفظ إدخال الوقت." to "Time entry saved.",
    "تم إيقاف تتبع الوقت." to "Time tracking stopped.",
    "تم حذف إدخال الوقت." to "Time entry deleted.",
    "حذف إدخال الوقت؟" to "Delete this time entry?",
    "حذف الإدخال" to "Delete entry",
    "تتبّع الوقت" to "Time tracking",
    "أضف مهمة أولًا لتتمكن من ربط إدخالات الوقت بها." to "Add a task first to associate time entries with it.",
    "الانتقال إلى المهام" to "Go to tasks",
    "اختر المهمة" to "Choose a task",
    "بدء التتبع" to "Start tracking",
    "إضافة إدخال يدوي" to "Add manual entry",
    "تتبّع جارٍ" to "Currently tracking",
    "مهمة" to "Task",
    "إنهاء" to "Stop",
    "لم تسجّل وقتًا بعد. ابدأ مؤقتًا أو أضف إدخالًا يدويًا." to "No time tracked yet. Start a timer or add a manual entry.",
    "اليوم" to "Today",
    "ملخص الفترة" to "Period summary",
    "إجمالي الوقت" to "Total time",
    "الإدخالات" to "Entries",
    "الوقت حسب المهمة" to "Time by task",
    "إدخالات" to "Entries",
    "لا توجد إدخالات في هذا اليوم." to "No entries for this day.",
    "جارٍ التتبع" to "Tracking",
    "إنهاء التتبع" to "Stop tracking",
    "تعديل الإدخال" to "Edit entry",
    "إضافة إدخال وقت" to "Add time entry",
    "تعديل إدخال الوقت" to "Edit time entry",
    "وقت البداية" to "Start time",
    "وقت النهاية" to "End time",
    "اتركه فارغًا إذا كان التتبع جاريًا" to "Leave blank while tracking is in progress",
    "ملاحظة" to "Note",
    "تفاصيل اختيارية عن العمل" to "Optional work details",
    "يرجى اختيار مهمة لربط الإدخال بها." to "Choose a task for this time entry.",
    "أدخل وقت بداية صحيحًا بالتنسيق سنة-شهر-يوم ساعة:دقيقة." to "Enter a valid start time in YYYY-MM-DD HH:MM format.",
    "أدخل وقت نهاية صحيحًا أو اتركه فارغًا." to "Enter a valid end time or leave it blank.",
    "يجب أن يكون وقت النهاية بعد وقت البداية." to "The end time must be after the start time.",
    "يجب ألا تتجاوز الملاحظة ٢٠٠٠ حرف." to "The note must be 2,000 characters or fewer.",
    "حفظ الإدخال" to "Save entry",
    "إلغاء" to "Cancel",
    "بحث" to "Search",
    "اختر خيارًا" to "Choose an option",
    "مفتوح" to "Expanded",
    "مغلق" to "Collapsed",
    "منظّم" to "Munazzim",
    "مساحة عمل شخصية" to "Personal workspace",
    "توسيع قائمة التنقل" to "Expand navigation",
    "طيّ قائمة التنقل" to "Collapse navigation",
    "مساحة العمل" to "Workspace",
    "التفضيلات" to "Preferences",
    "مساحة عملك" to "Your workspace",
    "جاهزة عندما تكون مستعدًا" to "Ready when you are",
    "م" to "M",
)