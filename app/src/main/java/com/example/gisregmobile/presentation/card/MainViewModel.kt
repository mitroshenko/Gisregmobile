package com.example.gisregmobile.presentation.card

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.StructureEntity
import com.example.gisregmobile.data.repository.BurialRepository
import com.example.gisregmobile.data.repository.SectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import javax.inject.Inject

/**
 * ViewModel для создания/редактирования карточки захоронения
 * Разделяется между тремя фрагментами: PhotoAdd, Basic, Additional
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val burialRepository: BurialRepository,
    private val sectionRepository: SectionRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // === Данные из Intent ===
    val sectionId: Long = savedStateHandle.get<Long>("SECTION_ID") ?: -1L
    val sectionName: String = savedStateHandle.get<String>("SECTION_NAME") ?: ""
    val isEdit: Boolean = savedStateHandle.get<Boolean>("IS_EDIT") ?: false
    private val editBurialId: Long = savedStateHandle.get<Long>("BURIAL_ID") ?: -1L

    // === Состояния карточки ===

    // Фотографии захоронения
    private val _mainPhotoPath = MutableStateFlow<String?>(null)
    val mainPhotoPath = _mainPhotoPath.asStateFlow()

    private val _rightPhotoPath = MutableStateFlow<String?>(null)
    val rightPhotoPath = _rightPhotoPath.asStateFlow()

    private val _leftPhotoPath = MutableStateFlow<String?>(null)
    val leftPhotoPath = _leftPhotoPath.asStateFlow()

    // Основные данные
    private val _burialType = MutableStateFlow("ordinary")
    val burialType = _burialType.asStateFlow()

    private val _isCared = MutableStateFlow(false)
    val isCared = _isCared.asStateFlow()

    private val _hasFence = MutableStateFlow(false)
    val hasFence = _hasFence.asStateFlow()

    private val _rowNumber = MutableStateFlow(1)
    val rowNumber = _rowNumber.asStateFlow()

    private val _placeNumber = MutableStateFlow(1)
    val placeNumber = _placeNumber.asStateFlow()

    private val _size = MutableStateFlow("")
    val size = _size.asStateFlow()

    // Список сооружений
    private val _structures = MutableStateFlow<List<StructureEntity>>(listOf(createEmptyStructure()))
    val structures = _structures.asStateFlow()

    // Результат сохранения
    private val _saveResult = MutableStateFlow<Result<Unit>?>(null)
    val saveResult = _saveResult.asStateFlow()

    // Обратный отсчёт для рядов
    private var _reverseRowCount = MutableStateFlow(false)
    val reverseRowCount = _reverseRowCount.asStateFlow()

    // === Инициализация ===

    init {
        // Если редактируем — загружаем существующие данные
        if (isEdit && editBurialId > 0) {
            loadExistingBurial()
        }
    }

    /**
     * Загрузка существующего захоронения для редактирования
     */
    private fun loadExistingBurial() {
        viewModelScope.launch {
            val burial = burialRepository.getBurialById(editBurialId)
            if (burial != null) {
                _mainPhotoPath.value = burial.mainPhotoPath
                _rightPhotoPath.value = burial.rightPhotoPath
                _leftPhotoPath.value = burial.leftPhotoPath
                _burialType.value = burial.burialType
                _isCared.value = burial.isCared
                _hasFence.value = burial.hasFence
                _rowNumber.value = burial.rowNumber
                _placeNumber.value = burial.placeNumber
                _size.value = burial.size ?: ""

                // Загружаем сооружения
                val existingStructures = burialRepository.getStructuresByBurialSync(burial.id)
                if (existingStructures.isNotEmpty()) {
                    _structures.value = existingStructures
                }
            }
        }
    }

    // === Методы для установки фото ===

    fun setMainPhoto(path: String?) { _mainPhotoPath.value = path }
    fun setRightPhoto(path: String?) { _rightPhotoPath.value = path }
    fun setLeftPhoto(path: String?) { _leftPhotoPath.value = path }

    fun setStructurePhoto(index: Int, path: String?) {
        val current = _structures.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(structurePhotoPath = path)
            _structures.value = current
        }
    }

    fun setPlatePhoto(index: Int, path: String?) {
        val current = _structures.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(platePhotoPath = path)
            _structures.value = current
        }
    }

    // === Методы для основных данных ===

    fun setBurialType(type: String) { _burialType.value = type }
    fun toggleCared() { _isCared.value = !_isCared.value }
    fun toggleFence() { _hasFence.value = !_hasFence.value }
    fun setRowNumber(row: Int) { _rowNumber.value = row }
    fun setPlaceNumber(place: Int) { _placeNumber.value = place }
    fun setSize(size: String) { _size.value = size }

    /**
     * Новый ряд (Н/Р): увеличивает номер ряда на 1, сбрасывает место на 1
     */
    fun newRow() {
        _rowNumber.value = _rowNumber.value + 1
        _placeNumber.value = 1
    }

    /**
     * Новый ряд, обратный отсчёт (Н/Р/Р): увеличивает ряд, место = максимальное
     */
    fun newRowReverse() {
        _rowNumber.value = _rowNumber.value + 1
        _reverseRowCount.value = true
        // Место будет установлено при сохранении в максимальное для данного ряда
    }

    // === Методы для сооружений ===

    /**
     * Создание пустого сооружения
     */
    private fun createEmptyStructure(): StructureEntity {
        return StructureEntity(
            id = 0,  // Будет установлен при сохранении
            burialId = 0,  // Будет установлен при сохранении
            structurePhotoPath = null,
            platePhotoPath = null,
            surname = null,
            firstName = null,
            patronymic = null,
            birthDate = null,
            deathDate = null
        )
    }

    /**
     * Добавление нового сооружения
     */
    fun addStructure() {
        val current = _structures.value.toMutableList()
        current.add(createEmptyStructure())
        _structures.value = current
    }

    /**
     * Копирование фото из предыдущего сооружения
     */
    fun copyPreviousPhoto(index: Int) {
        if (index <= 0) return
        val current = _structures.value.toMutableList()
        val prevStructure = current[index - 1]
        current[index] = current[index].copy(
            structurePhotoPath = prevStructure.structurePhotoPath,
            platePhotoPath = prevStructure.platePhotoPath
        )
        _structures.value = current
    }

    /**
     * Обновление ФИО сооружения
     */
    fun updateStructurePersonData(
        index: Int,
        surname: String,
        firstName: String,
        patronymic: String
    ) {
        val current = _structures.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(
                surname = surname.ifBlank { null },
                firstName = firstName.ifBlank { null },
                patronymic = patronymic.ifBlank { null }
            )
            _structures.value = current
        }
    }

    /**
     * Обновление дат сооружения
     */
    fun updateStructureDates(index: Int, birthDate: String, deathDate: String) {
        val current = _structures.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(
                birthDate = birthDate.ifBlank { null },
                deathDate = deathDate.ifBlank { null }
            )
            _structures.value = current
        }
    }

    // === Сохранение фото из URI ===

    /**
     * Сохранение фото из URI (камера/галерея) в локальный файл приложения
     * @return путь к сохранённому файлу
     */
    fun savePhotoFromUri(uri: Uri, photoType: String): String {
        val photosDir = File(context.filesDir, "photos").apply {
            if (!exists()) mkdirs()
        }

        val fileName = "${photoType}_${UUID.randomUUID()}.jpg"
        val outputFile = File(photosDir, fileName)

        context.contentResolver.openInputStream(uri)?.use { input ->
            outputFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        return outputFile.absolutePath
    }

    // === Сохранение карточки ===

    /**
     * Сохранение карточки захоронения
     */
    fun saveBurial() {
        viewModelScope.launch {
            try {
                // Проверка обязательных полей
                if (sectionId <= 0) {
                    _saveResult.value = Result.failure(Exception("Не указана секция"))
                    return@launch
                }

                // Определение обратного отсчёта места
                val finalPlaceNumber = if (_reverseRowCount.value) {
                    // Получаем максимальное место в текущем ряду и прибавляем 1
                    val maxPlace = burialRepository.getMaxPlaceInSectionRow(
                        sectionId,
                        _rowNumber.value
                    ) ?: 0
                    maxPlace + 1
                } else {
                    _placeNumber.value
                }

                // Создание или обновление сущности захоронения
                val burialEntity = BurialEntity(
                    id = if (isEdit) editBurialId else 0,
                    sectionId = sectionId,
                    rowNumber = _rowNumber.value,
                    placeNumber = finalPlaceNumber,
                    mainPhotoPath = _mainPhotoPath.value,
                    rightPhotoPath = _rightPhotoPath.value,
                    leftPhotoPath = _leftPhotoPath.value,
                    burialType = _burialType.value,
                    isCared = _isCared.value,
                    hasFence = _hasFence.value,
                    size = _size.value.ifBlank { null },
                    timestamp = System.currentTimeMillis()
                )

                val savedBurialId = if (isEdit) {
                    burialRepository.updateBurial(burialEntity)
                    editBurialId
                } else {
                    burialRepository.insertBurial(burialEntity)
                }

                // Сохранение сооружений
                _structures.value.forEachIndexed { index, structure ->
                    val structureEntity = structure.copy(
                        id = if (isEdit && structure.id > 0) structure.id else 0,
                        burialId = savedBurialId
                    )

                    if (isEdit && structure.id > 0) {
                        burialRepository.updateStructure(structureEntity)
                    } else {
                        burialRepository.insertStructure(structureEntity)
                    }
                }

                // Обновляем счётчик захоронений в секции
                sectionRepository.updateBurialCount(sectionId)

                _saveResult.value = Result.success(Unit)
            } catch (e: Exception) {
                _saveResult.value = Result.failure(e)
            }
        }
    }

    /**
     * Сброс результата сохранения
     */
    fun resetSaveResult() {
        _saveResult.value = null
    }
}