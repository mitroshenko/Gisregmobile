package com.example.gisregmobile.presentation.burials

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.local.StructureEntity
import com.example.gisregmobile.data.repository.BurialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана поиска захоронений
 * Управляет списком захоронений в секции и выбранным захоронением
 */
@HiltViewModel
class SearchBurialViewModel @Inject constructor(
    private val burialRepository: BurialRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // ID текущей секции (передаётся из SearchSectionActivity)
    val sectionId: Long = savedStateHandle.get<Long>("SECTION_ID") ?: -1L
    val sectionName: String = savedStateHandle.get<String>("SECTION_NAME") ?: ""

    // Поисковый запрос
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // Выбранное захоронение (для отображения фото в PhotoFragment)
    private val _selectedBurial = MutableStateFlow<BurialEntity?>(null)
    val selectedBurial = _selectedBurial.asStateFlow()

    // Сооружения выбранного захоронения
    private val _selectedStructures = MutableStateFlow<List<StructureEntity>>(emptyList())
    val selectedStructures = _selectedStructures.asStateFlow()

    /**
     * Список захоронений с учётом поиска
     */
    val burials = combine(
        burialRepository.getBurialsBySection(sectionId),
        searchQuery
    ) { allBurials, query ->
        if (query.isBlank()) {
            allBurials
        } else {
            allBurials.filter { burial ->
                // Поиск по ряду, месту, фамилии
                val rowStr = burial.rowNumber.toString()
                val placeStr = burial.placeNumber.toString()
                rowStr.contains(query, ignoreCase = true) ||
                        placeStr.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /**
     * Установка поискового запроса
     */
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Выбор захоронения для просмотра фото
     */
    fun selectBurial(burial: BurialEntity) {
        _selectedBurial.value = burial

        // Загружаем сооружения выбранного захоронения
        viewModelScope.launch {
            val structures = burialRepository.getStructuresByBurialSync(burial.id)
            _selectedStructures.value = structures
        }
    }

    /**
     * Удаление захоронения
     */
    fun deleteBurial(burial: BurialEntity) {
        viewModelScope.launch {
            burialRepository.deleteBurial(burial)
        }
    }
}