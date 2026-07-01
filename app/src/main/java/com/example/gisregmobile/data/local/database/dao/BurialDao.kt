package com.example.gisregmobile.data.local.database.dao

import androidx.room.*
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с захоронениями
 */
@Dao
interface BurialDao {

    /**
     * Получить все захоронения
     */
    @Query("SELECT * FROM burials ORDER BY createdAt DESC")
    fun getAllBurials(): Flow<List<BurialEntity>>

    /**
     * Получить захоронения в секции
     */
    @Query("SELECT * FROM burials WHERE sectionId = :sectionId ORDER BY createdAt DESC")
    fun getBurialsBySection(sectionId: Long): Flow<List<BurialEntity>>

    /**
     * Получить захоронение по ID
     */
    @Query("SELECT * FROM burials WHERE id = :burialId")
    suspend fun getBurialById(burialId: Long): BurialEntity?

    /**
     * Поиск захоронений по фамилии
     */
    @Query("""
        SELECT * FROM burials 
        WHERE lastName LIKE '%' || :query || '%'
           OR firstName LIKE '%' || :query || '%'
           OR middleName LIKE '%' || :query || '%'
        ORDER BY lastName ASC
    """)
    fun searchBurials(query: String): Flow<List<BurialEntity>>

    /**
     * Поиск захоронений в секции
     */
    @Query("""
        SELECT * FROM burials 
        WHERE sectionId = :sectionId 
          AND (lastName LIKE '%' || :query || '%'
               OR firstName LIKE '%' || :query || '%'
               OR middleName LIKE '%' || :query || '%')
        ORDER BY lastName ASC
    """)
    fun searchBurialsInSection(sectionId: Long, query: String): Flow<List<BurialEntity>>

    /**
     * Получить захоронения по типу
     */
    @Query("SELECT * FROM burials WHERE burialType = :type ORDER BY createdAt DESC")
    fun getBurialsByType(type: String): Flow<List<BurialEntity>>

    /**
     * Вставить захоронение
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBurial(burial: BurialEntity): Long

    /**
     * Обновить захоронение
     */
    @Update
    suspend fun updateBurial(burial: BurialEntity)

    /**
     * Удалить захоронение
     */
    @Delete
    suspend fun deleteBurial(burial: BurialEntity)

    /**
     * Удалить захоронение по ID
     */
    @Query("DELETE FROM burials WHERE id = :burialId")
    suspend fun deleteBurialById(burialId: Long)

    /**
     * Удалить все захоронения в секции
     */
    @Query("DELETE FROM burials WHERE sectionId = :sectionId")
    suspend fun deleteBurialsBySection(sectionId: Long)

    /**
     * Получить количество захоронений в секции
     */
    @Query("SELECT COUNT(*) FROM burials WHERE sectionId = :sectionId")
    fun getBurialsCountInSection(sectionId: Long): Flow<Int>

    /**
     * Получить общее количество захоронений
     */
    @Query("SELECT COUNT(*) FROM burials")
    suspend fun getTotalBurialsCount(): Int
}