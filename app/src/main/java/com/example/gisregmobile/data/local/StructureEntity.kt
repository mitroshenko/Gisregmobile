package com.example.gisregmobile.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.gisregmobile.data.local.database.entity.BurialEntity

/**
 * Сущность сооружения на захоронении
 * Каждое захоронение может иметь несколько сооружений (до 1000)
 * Связь: Захоронение -> Сооружения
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
    indices = [Index("burialId")]
)
data class StructureEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // ID захоронения, к которому принадлежит сооружение
    val burialId: Long,

    // Порядковый номер сооружения в захоронении
    val orderNumber: Int,

    // Фотографии сооружения
    val structurePhotoPath: String? = null,  // Фото сооружения
    val platePhotoPath: String? = null,      // Фото таблички сооружения

    // Данные о человеке (заполняются во вкладке "Могилы")
    val surname: String = "",        // Фамилия
    val firstName: String = "",      // Имя
    val patronymic: String = "",     // Отчество
    val birthDate: String = "",      // Дата рождения (формат: "дд.мм.гггг")
    val deathDate: String = ""       // Дата смерти (формат: "дд.мм.гггг")
)