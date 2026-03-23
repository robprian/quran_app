package com.quran.app.ui.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quran.app.data.repository.QuranRepository
import com.quran.app.data.repository.Result
import com.quran.app.domain.model.SurahInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuranUiState(
    val isLoading: Boolean         = true,
    val surahs: List<SurahInfo>    = emptyList(),
    val filtered: List<SurahInfo>  = emptyList(),
    val searchQuery: String        = "",
    val error: String?             = null,
)

class QuranViewModel(private val repository: QuranRepository) : ViewModel() {

    private val _uiState    = MutableStateFlow(QuranUiState())
    val uiState: StateFlow<QuranUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        loadSurahs()
        viewModelScope.launch {
            _searchQuery.collect { query ->
                val surahs   = _uiState.value.surahs
                val filtered = if (query.isBlank()) surahs
                               else surahs.filter { s ->
                                   s.englishName.contains(query, ignoreCase = true) ||
                                   s.arabicName.contains(query) ||
                                   s.number.toString() == query.trim()
                               }
                _uiState.value = _uiState.value.copy(
                    searchQuery = query,
                    filtered    = filtered
                )
            }
        }
    }

    private fun loadSurahs() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = repository.getAllSurahs()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        surahs    = result.data,
                        filtered  = result.data,
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error     = result.message,
                    )
                }
                Result.Loading -> Unit
            }
        }
    }

    fun onSearch(query: String) { _searchQuery.value = query }

    fun retry() = loadSurahs()
}
