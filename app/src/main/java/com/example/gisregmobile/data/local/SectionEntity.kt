package com.example.gisregmobile.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Сущность секции (раздела) захоронений
 * Пользователь создаёт секции для группировки захоронений
 */
@Entity(tableName = "sections")
data class SectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Название/номер секции, который вводит пользователь
    val name: String,

    // Время создания секции
    val createdAt: Long = System.currentTimeMillis()
)