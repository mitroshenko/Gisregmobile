package com.example.gisregmobile.data.local.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.gisregmobile.domain.model.Burial
import com.example.gisregmobile.domain.model.BurialType
import com.example.gisregmobile.domain.model.Person

/**
 * Entity-класс захоронения для Room Database
 */
@Entity(
    tableName = "burials",
    foreignKeys = [
        ForeignKey(
            entity = SectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sectionId"])]
)
data class BurialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val sectionId: Long,
    val burialNumber: String?,
    val burialType: String = BurialType.ORDINARY.name,

    // Данные человека
    val lastName: String?,
    val firstName: String?,
    val middleName: String?,
    val birthDate: Long?,
    val deathDate: Long?,
    val burialDate: Long?,

    val notes: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Преобразование в Domain-модель
     */
    fun toDomain(): Burial {
        return Burial(
            id = id,
            sectionId = sectionId,
            burialNumber = burialNumber,
            burialType = BurialType.fromValue(burialType),
            person = Person(
                lastName = lastName,
                firstName = firstName,
                middleName = middleName,
                birthDate = birthDate,
                deathDate = deathDate,
                burialDate = burialDate
            ),
            notes = notes,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        /**
         * Преобразование из Domain-модели
         */
        fun fromDomain(burial: Burial): BurialEntity {
            return BurialEntity(
                id = burial.id,
                sectionId = burial.sectionId,
                burialNumber = burial.burialNumber,
                burialType = burial.burialType.name,
                lastName = burial.person?.lastName,
                firstName = burial.person?.firstName,
                middleName = burial.person?.middleName,
                birthDate = burial.person?.birthDate,
                deathDate = burial.person?.deathDate,
                burialDate = burial.person?.burialDate,
                notes = burial.notes,
                createdAt = burial.createdAt,
                updatedAt = burial.updatedAt
            )
        }
    }
}