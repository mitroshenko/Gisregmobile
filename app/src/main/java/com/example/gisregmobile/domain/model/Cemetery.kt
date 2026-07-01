package com.example.gisregmobile.domain.model

/**
 * Кладбище
 */
data class Cemetery(
    val id: Long = 0,
    val name: String,
    val address: String?,
    val coordinates: Coordinates?,
    val areaHectares: Double?,
    val foundingYear: Int?,
    val status: CemeteryStatus = CemeteryStatus.ACTIVE,
    val sectionsCount: Int = 0,
    val totalBurials: Int = 0,
    val notes: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Информация о площади
     */
    val areaInfo: String?
        get() = areaHectares?.let { "${"%.2f".format(it)} га" }

    /**
     * Год основания
     */
    val foundingYearInfo: String?
        get() = foundingYear?.let { "Основано в $it г." }

    /**
     * Краткая статистика
     */
    val statistics: String
        get() = "$sectionsCount секций, $totalBurials захоронений"
}

/**
 * Координаты местоположения
 */
data class Coordinates(
    val latitude: Double,
    val longitude: Double
)

/**
 * Статус кладбища
 */
enum class CemeteryStatus(val displayName: String) {
    ACTIVE("Действующее"),
    CLOSED("Закрытое"),
    MONUMENT("Памятник истории"),
    ABANDONED("Заброшенное")
}