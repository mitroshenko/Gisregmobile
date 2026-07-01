package com.example.gisregmobile.presentation.info

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.StructureEntity
import com.example.gisregmobile.data.repository.BurialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для просмотра информации о захоронении
 */
@HiltViewModel
class InfoViewModel @Inject constructor(
    private val burialRepository: BurialRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // ID захоронения из Intent
    val burialId: Long = savedStateHandle.get<Long>("BURIAL_ID") ?: -1L

    // Данные захоронения
    private val _burial = MutableStateFlow<BurialEntity?>(null)
    val burial = _burial.asStateFlow()

    // Список сооружений
    private val _structures = MutableStateFlow<List<StructureEntity>>(emptyList())
    val structures = _structures.asStateFlow()

    // Название секции
    private val _sectionName = MutableStateFlow("")
    val sectionName = _sectionName.asStateFlow()

    init {
        loadBurialData()
    }

    /**
     * Загрузка данных захоронения
     */
    private fun loadBurialData() {
        viewModelScope.launch {
            if (burialId > 0) {
                // Загружаем захоронение
                val burialData = burialRepository.getBurialById(burialId)
                _burial.value = burialData

                // Загружаем сооружения
                val structureList = burialRepository.getStructuresByBurialSync(burialId)
                _structures.value = structureList
            }
        }
    }
}