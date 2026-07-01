package com.example.gisregmobile.data.repository

import com.example.gisregmobile.data.local.SectionEntity
import com.example.gisregmobile.data.local.database.dao.SectionDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Репозиторий для работы с секциями
 * Связывает ViewModel с Data слоем
 */
class SectionRepository @Inject constructor(
    private val sectionDao: SectionDao
) {
    /**
     * Получить все секции
     */
    fun getAllSections(): Flow<List<SectionEntity>> =
        sectionDao.getAllSections()

    /**
     * Поиск секций
     */
    fun searchSections(query: String): Flow<List<SectionEntity>> =
        sectionDao.searchSections(query)

    /**
     * Проверка существования секции
     */
    suspend fun isSectionExists(name: String): Boolean =
        sectionDao.isSectionExists(name)

    /**
     * Добавить новую секцию
     */
    suspend fun addSection(name: String): Result<Long> {
        // Проверяем, существует ли секция с таким названием
        if (sectionDao.isSectionExists(name)) {
            return Result.failure(Exception("Такой сектор уже существует"))
        }

        val section = SectionEntity(name = name)
        val id = sectionDao.insertSection(section)
        return Result.success(id)
    }

    /**
     * Удалить секцию
     */
    suspend fun deleteSection(section: SectionEntity) =
        sectionDao.deleteSection(section)
}