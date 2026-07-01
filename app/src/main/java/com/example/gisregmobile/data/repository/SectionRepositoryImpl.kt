package com.example.gisregmobile.data.repository

import com.example.gisregmobile.data.local.SectionEntity
import com.example.gisregmobile.data.local.database.dao.SectionDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реализация репозитория для работы с секциями
 */
@Singleton
class SectionRepositoryImpl @Inject constructor(
    private val sectionDao: SectionDao
) : SectionRepository {

    override suspend fun insertSection(section: SectionEntity): Long {
        return sectionDao.insert(section)
    }

    override suspend fun updateSection(section: SectionEntity) {
        sectionDao.update(section)
    }

    override suspend fun deleteSection(section: SectionEntity) {
        sectionDao.delete(section)
    }

    override suspend fun getSectionById(id: Long): SectionEntity? {
        return sectionDao.getById(id)
    }

    override fun getAllSections(): Flow<List<SectionEntity>> {
        return sectionDao.getAll()
    }

    override suspend fun getAllSectionsSync(): List<SectionEntity> {
        return sectionDao.getAllSync()
    }

    override suspend fun searchSections(query: String): List<SectionEntity> {
        return sectionDao.search(query)
    }

    override suspend fun updateBurialCount(sectionId: Long) {
        val count = sectionDao.getBurialCountBySection(sectionId)
        sectionDao.updateBurialCount(sectionId, count)
    }

    override suspend fun deleteAllSections() {
        sectionDao.deleteAll()
    }

    override suspend fun getSectionCount(): Int {
        return sectionDao.getCount()
    }
}