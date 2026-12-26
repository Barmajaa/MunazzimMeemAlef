package com.barmajaa.munazzimmeemalef.presentation.screens

import com.barmajaa.munazzimmeemalef.domain.model.TaskManagementMethodology

internal fun TaskManagementMethodology.displayName(isEnglish: Boolean): String = when (this) {
    TaskManagementMethodology.KANBAN -> if (isEnglish) "Kanban" else "كانبان"
    TaskManagementMethodology.SCRUM -> if (isEnglish) "Scrum" else "سكرم"
    TaskManagementMethodology.TIMEBOXING -> if (isEnglish) "Timeboxing" else "التحديد الزمني"
    TaskManagementMethodology.GTD -> if (isEnglish) "GTD" else "إنجاز الأمور (GTD)"
    TaskManagementMethodology.MOSCOW -> if (isEnglish) "MoSCoW" else "منهجية MoSCoW"
    TaskManagementMethodology.EISENHOWER_MATRIX -> if (isEnglish) "Eisenhower Matrix" else "مصفوفة أيزنهاور"
}

internal fun TaskManagementMethodology.description(isEnglish: Boolean): String = when (this) {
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