package com.example.gisregmobile.domain.model

/**
 * Конфигурация экспорта
 */
data class ExportConfig(
    val format: ExportFormat = ExportFormat.PDF,
    val includePhotos: Boolean = true,
    val includeStructures: Boolean = true,
    val includeNotes: Boolean = true,
    val sectionId: Long? = null,  // null = все секции
    val sortBy: SortOrder = SortOrder.DATE_DESC,
    val title: String? = null
)