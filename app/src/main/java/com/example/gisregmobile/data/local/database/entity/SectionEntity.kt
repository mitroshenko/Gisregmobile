package com.example.gisregmobile.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.gisregmobile.domain.model.Section

/**
 * Entity-класс секции кладбища для Room Database
 */
@Entity(tableName = "sections")
data class SectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val number: String,           // ← Эта колонка ОБЯЗАТЕЛЬНО должна быть!
    val name: String?,
    val description: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Преобразование в Domain-модель
     */
    fun toDomain(): Section {
        return Section(
            id = id,
            number = number,
            name = name,
            description = description,
            burialsCount = 0,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        /**
         * Преобразование из Domain-модели
         */
        fun fromDomain(section: Section): SectionEntity {
            return SectionEntity(
                id = section.id,
                number = section.number,
                name = section.name,
                description = section.description,
                createdAt = section.createdAt,
                updatedAt = section.updatedAt
            )
        }
    }
}