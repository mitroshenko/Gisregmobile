package com.example.gisregmobile.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.gisregmobile.data.local.database.dao.SectionDao
import com.example.gisregmobile.data.local.database.dao.BurialDao
import com.example.gisregmobile.data.local.database.dao.StructureDao
import com.example.gisregmobile.data.local.database.entity.SectionEntity
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.database.entity.StructureEntity

/**
 * Главная база данных приложения
 */
@Database(
    entities = [
        SectionEntity::class,
        BurialEntity::class,
        StructureEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BurialDatabase : RoomDatabase() {

    abstract fun sectionDao(): SectionDao
    abstract fun burialDao(): BurialDao
    abstract fun structureDao(): StructureDao
}