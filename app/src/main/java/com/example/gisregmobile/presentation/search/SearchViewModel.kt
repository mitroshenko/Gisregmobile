package com.example.gisregmobile.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gisregmobile.data.local.database.entity.BurialEntity
import com.example.gisregmobile.data.repository.BurialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel для поиска захоронений
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val burialRepository: BurialRepository
) : ViewModel() {

    private val _searchResults = MutableStateFlow<List<BurialEntity>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private var currentQuery: String = ""

    /**
     * Поиск захоронений по запросу
     */
    fun search(query: String) {
        currentQuery = query

        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            val results = burialRepository.searchBurials(query)
            _searchResults.value = results
        }
    }
}