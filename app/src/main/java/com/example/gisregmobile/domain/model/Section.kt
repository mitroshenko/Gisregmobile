package com.example.gisregmobile.domain.model

/**
 * Секция кладбища
 */
data class Section(
    val id: Long = 0,
    val number: String,
    val name: String?,
    val description: String?,
    val burialsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Отображаемое название секции
     */
    val displayName: String
        get() = name?.takeIf { it.isNotBlank() } ?: "Секция $number"

    /**
     * Форматирование количества захоронений
     */
    fun getBurialsCountText(): String = when (burialsCount) {
        0 -> "Нет захоронений"
        1 -> "1 захоронение"
        in 2..4 -> "$burialsCount захоронения"
        else -> "$burialsCount захоронений"
    }

    /**
     * Проверка наличия описания
     */
    val hasDescription: Boolean
        get() = !description.isNullOrBlank()
}