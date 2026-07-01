package com.example.gisregmobile.data.local.database.dao

import androidx.room.*
import com.example.gisregmobile.data.local.database.entity.StructureEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с сооружениями на захоронениях
 */
@Dao
interface StructureDao {

    /**
     * Получить все сооружения
     */
    @Query("SELECT * FROM structures ORDER BY createdAt DESC")
    fun getAllStructures(): Flow<List<StructureEntity>>

    /**
     * Получить сооружения для захоронения
     */
    @Query("SELECT * FROM structures WHERE burialId = :burialId ORDER BY createdAt DESC")
    fun getStructuresByBurial(burialId: Long): Flow<List<StructureEntity>>

    /**
     * Получить сооружение по ID
     */
    @Query("SELECT * FROM structures WHERE id = :structureId")
    suspend fun getStructureById(structureId: Long): StructureEntity?

    /**
     * Получить сооружения по типу
     */
    @Query("SELECT * FROM structures WHERE structureType = :type ORDER BY createdAt DESC")
    fun getStructuresByType(type: String): Flow<List<StructureEntity>>

    /**
     * Вставить сооружение
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStructure(structure: StructureEntity): Long

    /**
     * Обновить сооружение
     */
    @Update
    suspend fun updateStructure(structure: StructureEntity)

    /**
     * Удалить сооружение
     */
    @Delete
    suspend fun deleteStructure(structure: StructureEntity)

    /**
     * Удалить сооружение по ID
     */
    @Query("DELETE FROM structures WHERE id = :structureId")
    suspend fun deleteStructureById(structureId: Long)

    /**
     * Удалить все сооружения захоронения
     */
    @Query("DELETE FROM structures WHERE burialId = :burialId")
    suspend fun deleteStructuresByBurial(burialId: Long)

    /**
     * Получить количество сооружений для захоронения
     */
    @Query("SELECT COUNT(*) FROM structures WHERE burialId = :burialId")
    suspend fun getStructuresCountForBurial(burialId: Long): Int
}