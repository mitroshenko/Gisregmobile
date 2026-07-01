package com.example.gisregmobile.presentation.sections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gisregmobile.data.local.SectionEntity
import com.example.gisregmobile.data.repository.SectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для экрана поиска секций
 * Управляет данными и бизнес-логикой экрана
 */
@HiltViewModel
class SearchSectionViewModel @Inject constructor(
    private val sectionRepository: SectionRepository
) : ViewModel() {

    // Параметр поиска
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // Результат добавления секции
    private val _addResult = MutableStateFlow<Result<Long>?>(null)
    val addResult = _addResult.asStateFlow()

    /**
     * Список секций с учётом поиска
     * combine объединяет поток всех секций с поисковым запросом
     */
    val sections = combine(
        sectionRepository.getAllSections(),
        searchQuery
    ) { allSections, query ->
        if (query.isBlank()) {
            allSections
        } else {
            allSections.filter { it.name.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /**
     * Установка поискового запроса
     */
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Добавление новой секции
     */
    fun addSection(name: String) {
        viewModelScope.launch {
            val result = sectionRepository.addSection(name.trim())
            _addResult.value = result
        }
    }

    /**
     * Удаление секции
     */
    fun deleteSection(section: SectionEntity) {
        viewModelScope.launch {
            sectionRepository.deleteSection(section)
        }
    }

    /**
     * Сброс результата добавления
     */
    fun resetAddResult() {
        _addResult.value = null
    }
}