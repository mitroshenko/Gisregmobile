package com.example.gisregmobile.domain.model

/**
 * Данные для резервного копирования
 */
data class BackupData(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val cemetery: Cemetery?,
    val sections: List<Section>,
    val burials: List<Burial>,
    val structures: List<Structure>,
    val photos: List<Photo>
) {
    /**
     * Общее количество записей
     */
    val totalRecords: Int
        get() = sections.size + burials.size + structures.size + photos.size

    /**
     * Статистика для отображения
     */
    val statistics: String
        get() = """
            Секций: ${sections.size}
            Захоронений: ${burials.size}
            Сооружений: ${structures.size}
            Фотографий: ${photos.size}
        """.trimIndent()
}