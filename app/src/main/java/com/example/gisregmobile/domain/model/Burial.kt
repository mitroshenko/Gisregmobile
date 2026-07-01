package com.example.gisregmobile.domain.model

import android.app.Person

/**
 * Захоронение
 */
data class Burial(
    val id: Long = 0,
    val sectionId: Long,
    val burialNumber: String?,
    val burialType: BurialType = BurialType.ORDINARY,
    val person: Person?,
    val notes: String?,
    val photoIds: List<Long> = emptyList(),
    val structureIds: List<Long> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Полное имя человека
     */
    val fullName: String
        get() = person?.fullName?: "Неизвестно"

    /**
     * Краткое имя (Фамилия И.О.)
     */
    val shortName: String?
        get() = person?.shortName

    /**
     * Годы жизни для отображения
     */
    val lifeDates: String?
        get() = person?.lifeDates

    /**
     * Проверка наличия данных о человеке
     */
    val hasPersonInfo: Boolean
        get() = person != null

    /**
     * Проверка наличия фотографий
     */
    val hasPhotos: Boolean
        get() = photoIds.isNotEmpty()

    /**
     * Проверка наличия сооружений
     */
    val hasStructures: Boolean
        get() = structureIds.isNotEmpty()

    /**
     * Проверка наличия примечаний
     */
    val hasNotes: Boolean
        get() = !notes.isNullOrBlank()
}