package com.example.gisregmobile.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Фотография захоронения или сооружения
 */
data class Photo(
    val id: Long = 0,
    val burialId: Long?,
    val structureId: Long?,
    val filePath: String,
    val thumbnailPath: String?,
    val description: String?,
    val takenAt: Long?,
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Проверка принадлежности захоронению
     */
    val isBurialPhoto: Boolean
        get() = burialId != null && burialId > 0

    /**
     * Проверка принадлежности сооружению
     */
    val isStructurePhoto: Boolean
        get() = structureId != null && structureId > 0

    /**
     * Проверка наличия превью
     */
    val hasThumbnail: Boolean
        get() = !thumbnailPath.isNullOrBlank()

    /**
     * Дата съёмки для отображения
     */
    val takenAtFormatted: String?
        get() = takenAt?.let {
            val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            sdf.format(Date(it))
        }
}