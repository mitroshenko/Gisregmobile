package com.example.gisregmobile.domain.model

/**
 * Сооружение на захоронении (памятник, ограда, стела и т.д.)
 */
data class Structure(
    val id: Long = 0,
    val burialId: Long,
    val structureType: StructureType = StructureType.MONUMENT,
    val description: String?,
    val photoPath: String?,
    val material: String?,
    val dimensions: String?,
    val condition: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Название типа сооружения
     */
    val typeName: String
        get() = structureType.displayName

    /**
     * Краткое описание для списка
     */
    val shortDescription: String
        get() = description?.take(50)?.let { "$it..." } ?: "Без описания"

    /**
     * Проверка наличия фото
     */
    val hasPhoto: Boolean
        get() = !photoPath.isNullOrBlank()

    /**
     * Полное описание с материалом и размерами
     */
    val fullDescription: String
        get() = buildString {
            append(typeName)
            if (!description.isNullOrBlank()) {
                append(". $description")
            }
            if (!material.isNullOrBlank()) {
                append(". Материал: $material")
            }
            if (!dimensions.isNullOrBlank()) {
                append(". Размеры: $dimensions")
            }
            if (!condition.isNullOrBlank()) {
                append(". Состояние: $condition")
            }
        }
}