package com.example.gisregmobile.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.gisregmobile.domain.model.Structure
import com.example.gisregmobile.domain.model.StructureType

/**
 * Entity-класс сооружения для Room Database
 */
@Entity(
    tableName = "structures",
    foreignKeys = [
        ForeignKey(
            entity = BurialEntity::class,
            parentColumns = ["id"],
            childColumns = ["burialId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["burialId"])]
)
data class StructureEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val burialId: Long,
    val structureType: String = StructureType.MONUMENT.name,
    val description: String?,
    val photoPath: String?,
    val material: String?,
    val dimensions: String?,
    val condition: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Преобразование в Domain-модель
     */
    fun toDomain(): Structure {
        return Structure(
            id = id,
            burialId = burialId,
            structureType = StructureType.fromValue(structureType),
            description = description,
            photoPath = photoPath,
            material = material,
            dimensions = dimensions,
            condition = condition,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        /**
         * Преобразование из Domain-модели
         */
        fun fromDomain(structure: Structure): StructureEntity {
            return StructureEntity(
                id = structure.id,
                burialId = structure.burialId,
                structureType = structure.structureType.name,
                description = structure.description,
                photoPath = structure.photoPath,
                material = structure.material,
                dimensions = structure.dimensions,
                condition = structure.condition,
                createdAt = structure.createdAt,
                updatedAt = structure.updatedAt
            )
        }
    }
}