package com.example.gisregmobile.domain.model

/**
 * Тип сооружения на захоронении
 */
enum class StructureType(val displayName: String) {
    MONUMENT("Памятник"),
    FENCE("Ограда"),
    STELE("Стела"),
    CROSS("Крест"),
    TOMBSTONE("Надгробие"),
    STAND("Тумба"),
    VASE("Ваза"),
    LAMP("Лампа"),
    BENCH("Скамейка"),
    OTHER("Другое");

    companion object {
        fun fromValue(value: String?): StructureType {
            return values().find { it.name.equals(value, ignoreCase = true) } ?: MONUMENT
        }
    }
}