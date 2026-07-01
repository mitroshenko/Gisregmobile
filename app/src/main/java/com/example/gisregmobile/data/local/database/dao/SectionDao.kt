package com.example.gisregmobile.data.local.database.dao

import androidx.room.*
import com.example.gisregmobile.data.local.database.entity.SectionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с секциями кладбища
 */
@Dao
interface SectionDao {

    /**
     * Получить все секции (сортировка по номеру)
     */
    @Query("SELECT * FROM sections ORDER BY number ASC")
    fun getAllSections(): Flow<List<SectionEntity>>

    /**
     * Получить секцию по ID
     */
    @Query("SELECT * FROM sections WHERE id = :sectionId")
    suspend fun getSectionById(sectionId: Long): SectionEntity?

    /**
     * Получить секцию по номеру
     */
    @Query("SELECT * FROM sections WHERE number = :number LIMIT 1")
    suspend fun getSectionByNumber(number: String): SectionEntity?

    /**
     * Поиск секций по названию или описанию
     */
    @Query("""
        SELECT * FROM sections 
        WHERE name LIKE '%' || :query || '%' 
           OR description LIKE '%' || :query || '%'
           OR number LIKE '%' || :query || '%'
        ORDER BY number ASC
    """)
    fun searchSections(query: String): Flow<List<SectionEntity>>

    /**
     * Вставить секцию
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSection(section: SectionEntity): Long

    /**
     * Обновить секцию
     */
    @Update
    suspend fun updateSection(section: SectionEntity)

    /**
     * Удалить секцию
     */
    @Delete
    suspend fun deleteSection(section: SectionEntity)

    /**
     * Удалить секцию по ID
     */
    @Query("DELETE FROM sections WHERE id = :sectionId")
    suspend fun deleteSectionById(sectionId: Long)

    /**
     * Удалить все секции
     */
    @Query("DELETE FROM sections")
    suspend fun deleteAllSections()

    /**
     * Получить общее количество секций
     */
    @Query("SELECT COUNT(*) FROM sections")
    suspend fun getTotalSectionsCount(): Int
}