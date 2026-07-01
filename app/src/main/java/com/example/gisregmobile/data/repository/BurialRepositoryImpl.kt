package com.example.gisregmobile.data.repository

import com.example.gisregmobile.data.local.StructureEntity
import com.example.gisregmobile.data.local.database.dao.BurialDao
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.database.dao.StructureDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реализация репозитория для работы с захоронениями
 */
@Singleton
class BurialRepositoryImpl @Inject constructor(
    private val burialDao: BurialDao,
    private val structureDao: StructureDao
) : BurialRepository {

    // === Захоронения ===

    override suspend fun insertBurial(burial: BurialEntity): Long {
        return burialDao.insert(burial)
    }

    override suspend fun updateBurial(burial: BurialEntity) {
        burialDao.update(burial)
    }

    override suspend fun deleteBurial(burial: BurialEntity) {
        // Сначала удаляем все сооружения
        val structures = structureDao.getStructuresByBurialSync(burial.id)
        structures.forEach { structureDao.delete(it) }

        // Затем удаляем захоронение
        burialDao.delete(burial)
    }

    override suspend fun getBurialById(id: Long): BurialEntity? {
        return burialDao.getById(id)
    }

    override fun getBurialsBySection(sectionId: Long): Flow<List<BurialEntity>> {
        return burialDao.getBySection(sectionId)
    }

    override suspend fun getBurialsBySectionSync(sectionId: Long): List<BurialEntity> {
        return burialDao.getBySectionSync(sectionId)
    }

    override suspend fun getAllBurials(): List<BurialEntity> {
        return burialDao.getAll()
    }

    override suspend fun searchBurials(query: String): List<BurialEntity> {
        return burialDao.search(query)
    }

    override suspend fun getMaxPlaceInSectionRow(sectionId: Long, rowNumber: Int): Int? {
        return burialDao.getMaxPlaceInSectionRow(sectionId, rowNumber)
    }

    override suspend fun getBurialCountBySection(sectionId: Long): Int {
        return burialDao.getCountBySection(sectionId)
    }

    // === Сооружения ===

    override suspend fun insertStructure(structure: StructureEntity): Long {
        return structureDao.insert(structure)
    }

    override suspend fun updateStructure(structure: StructureEntity) {
        structureDao.update(structure)
    }

    override suspend fun deleteStructure(structure: StructureEntity) {
        structureDao.delete(structure)
    }

    override suspend fun getStructuresByBurial(burialId: Long): List<StructureEntity> {
        return structureDao.getStructuresByBurialSync(burialId)
    }

    override suspend fun getStructuresByBurialSync(burialId: Long): List<StructureEntity> {
        return structureDao.getStructuresByBurialSync(burialId)
    }

    override suspend fun deleteAllBurials() {
        // Удаляем все сооружения
        structureDao.deleteAll()
        // Удаляем все захоронения
        burialDao.deleteAll()
    }
}