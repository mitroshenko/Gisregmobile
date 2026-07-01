package com.example.gisregmobile.domain.model

/**
 * Порядок сортировки списка
 */
enum class SortOrder(val displayName: String, val value: String) {
    DATE_DESC("По дате (новые)", "date_desc"),
    DATE_ASC("По дате (старые)", "date_asc"),
    NAME_ASC("По имени (А-Я)", "name_asc"),
    NAME_DESC("По имени (Я-А)", "name_desc"),
    SECTION_ASC("По секции", "section_asc"),
    TYPE_ASC("По типу", "type_asc");

    companion object {
        fun fromValue(value: String?): SortOrder {
            return values().find { it.value == value } ?: DATE_DESC
        }
    }
}