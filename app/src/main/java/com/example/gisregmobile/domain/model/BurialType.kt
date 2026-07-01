package com.example.gisregmobile.domain.model

/**
 * Тип захоронения
 */
enum class BurialType(val displayName: String, val iconRes: String) {
    ORDINARY("Обычное", "ic_ordinary"),
    MILITARY("Военное", "ic_military"),
    FAMOUS("Известное лицо", "ic_famous"),
    FAMILY("Семейное", "ic_family"),
    UNKNOWN("Неизвестно", "ic_unknown");

    companion object {
        fun fromValue(value: String?): BurialType {
            return values().find { it.name.equals(value, ignoreCase = true) } ?: ORDINARY
        }
    }
}