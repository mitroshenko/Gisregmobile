package com.example.gisregmobile.presentation.export

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.database.entity.SectionEntity
import com.example.gisregmobile.data.local.StructureEntity
import com.example.gisregmobile.data.repository.BurialRepository
import com.example.gisregmobile.data.repository.SectionRepository
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel для экспорта и импорта данных
 */
@HiltViewModel
class ExportImportViewModel @Inject constructor(
    private val sectionRepository: SectionRepository,
    private val burialRepository: BurialRepository,
    private val gson: Gson
) : ViewModel() {

    // Состояние процесса
    private val _isExporting = MutableStateFlow(false)
    val isExporting = _isExporting.asStateFlow()

    private val _isImporting = MutableStateFlow(false)
    val isImporting = _isImporting.asStateFlow()

    private val _progress = MutableStateFlow(0)
    val progress = _progress.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    /**
     * Экспорт данных в JSON файл
     */
    suspend fun exportToJson(context: Context, uri: Uri): Boolean {
        _isExporting.value = true

        return try {
            withContext(Dispatchers.IO) {
                // Получаем все данные
                val sections = sectionRepository.getAllSectionsSync()
                val burials = burialRepository.getAllBurials()
                val structures = mutableListOf<StructureEntity>()

                _progress.value = 20

                // Получаем все сооружения
                burials.forEach { burial ->
                    val burialStructures = burialRepository.getStructuresByBurialSync(burial.id)
                    structures.addAll(burialStructures)
                }

                _progress.value = 50

                // Создаём объект для экспорта
                val exportData = ExportData(
                    exportDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                    sections = sections,
                    burials = burials,
                    structures = structures
                )

                // Сериализуем в JSON
                val json = gson.toJson(exportData)

                _progress.value = 80

                // Записываем в файл
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(json.toByteArray())
                }

                _progress.value = 100

                Timber.d("Экспорт завершён: ${sections.size} секций, ${burials.size} захоронений")
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Ошибка экспорта")
            _message.value = "Ошибка экспорта: ${e.message}"
            false
        } finally {
            _isExporting.value = false
            _progress.value = 0
        }
    }

    /**
     * Импорт данных из JSON файла
     */
    suspend fun importFromJson(context: Context, uri: Uri): Boolean {
        _isImporting.value = true

        return try {
            withContext(Dispatchers.IO) {
                // Читаем файл
                val json = context.contentResolver.openInputStream(uri)?.use { input ->
                    BufferedReader(InputStreamReader(input)).use { reader ->
                        reader.readText()
                    }
                } ?: throw IllegalArgumentException("Не удалось прочитать файл")

                _progress.value = 20

                // Десериализуем
                val type = object : com.google.gson.reflect.TypeToken<ExportData>() {}.type
                val importData = gson.fromJson<ExportData>(json, type)

                _progress.value = 40

                // Очищаем текущие данные
                burialRepository.deleteAllBurials()
                sectionRepository.deleteAllSections()

                _progress.value = 60

                // Импортируем секции
                importData.sections.forEach { section ->
                    sectionRepository.insertSection(section)
                }

                // Импортируем захоронения
                importData.burials.forEach { burial ->
                    burialRepository.insertBurial(burial)
                }

                // Импортируем сооружения
                importData.structures.forEach { structure ->
                    burialRepository.insertStructure(structure)
                }

                _progress.value = 100

                Timber.d("Импорт завершён: ${importData.sections.size} секций, ${importData.burials.size} захоронений")
                true
            }
        } catch (e: Exception) {
            Timber.e(e, "Ошибка импорта")
            _message.value = "Ошибка импорта: ${e.message}"
            false
        } finally {
            _isImporting.value = false
            _progress.value = 0
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

/**
 * Класс для экспорта данных
 */
data class ExportData(
    val exportDate: String,
    val sections: List<SectionEntity>,
    val burials: List<BurialEntity>,
    val structures: List<StructureEntity>
)