package com.barmajaa.munazzimmeemalef.domain.model

enum class TaskManagementMethodology {
    KANBAN,
    SCRUM,
    TIMEBOXING,
    GTD,
    MOSCOW,
    EISENHOWER_MATRIX;

    companion object {
        fun fromValue(value: String?): TaskManagementMethodology =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) } ?: KANBAN
    }
}