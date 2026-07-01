package com.example.gisregmobile.data.repository

import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.database.dao.BurialDao
import com.example.gisregmobile.data.local.database.dao.StructureDao
import com.example.gisregmobile.data.local.StructureEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Репозиторий для работы с захоронениями и сооружениями
 */
class BurialRepository @Inject constructor(
    private val burialDao: BurialDao,
    private val structureDao: StructureDao
) {
    /**
     * Получить захоронения секции
     */
    fun getBurialsBySection(sectionId: Long): Flow<List<BurialEntity>> =
        burialDao.getBurialsBySection(sectionId)

    /**
     * Поиск захоронений
     */
    fun searchBurials(sectionId: Long, query: String): Flow<List<BurialEntity>> =
        burialDao.searchBurials(sectionId, query)

    /**
     * Получить захоронение по ID
     */
    suspend fun getBurialById(id: Long): BurialEntity? =
        burialDao.getBurialById(id)

    /**
     * Получить последнее захоронение в секции
     */
    suspend fun getLastBurialInSection(sectionId: Long): BurialEntity? =
        burialDao.getLastBurialInSection(sectionId)

    /**
     * Сохранить захоронение с сооружениями
     */
    suspend fun saveBurialWithStructures(
        burial: BurialEntity,
        structures: List<StructureEntity>
    ): Long {
        // Сохраняем захоронение
        val burialId = burialDao.insertBurial(burial)

        // Сохраняем сооружения с привязкой к захоронению
        val structuresToSave = structures.map { it.copy(burialId = burialId) }
        structureDao.insertStructures(structuresToSave)

        return burialId
    }

    /**
     * Обновить захоронение с сооружениями
     */
    suspend fun updateBurialWithStructures(
        burial: BurialEntity,
        structures: List<StructureEntity>
    ) {
        // Обновляем захоронение
        burialDao.updateBurial(burial)

        // Удаляем старые сооружения
        structureDao.deleteStructuresByBurial(burial.id)

        // Сохраняем новые сооружения
        val structuresToSave = structures.map { it.copy(burialId = burial.id) }
        structureDao.insertStructures(structuresToSave)
    }

    /**
     * Удалить захоронение
     */
    suspend fun deleteBurial(burial: BurialEntity) =
        burialDao.deleteBurial(burial)

    /**
     * Получить сооружения захоронения
     */
    fun getStructuresByBurial(burialId: Long): Flow<List<StructureEntity>> =
        structureDao.getStructuresByBurial(burialId)
}