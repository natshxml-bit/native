package com.tsukinest.app.ui.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsukinest.app.data.model.MangaItem
import com.tsukinest.app.data.repository.MangaRepository
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val results: List<MangaItem> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val error: String? = null
)

class SearchViewModel(private val repository: MangaRepository = MangaRepository()) : ViewModel() {
    var uiState by mutableStateOf(SearchUiState())
        private set

    fun onQueryChange(newQuery: String) {
        uiState = uiState.copy(query = newQuery)
    }

    /** Called when the user hits Enter / submits the search field. */
    fun submit() {
        val q = uiState.query.trim()
        if (q.isEmpty()) {
            uiState = uiState.copy(results = emptyList(), hasSearched = false, error = null)
            return
        }
        uiState = uiState.copy(isLoading = true, hasSearched = true, error = null)
        viewModelScope.launch {
            uiState = try {
                uiState.copy(results = repository.searchManga(q), isLoading = false)
            } catch (e: Exception) {
                uiState.copy(isLoading = false, error = e.message ?: "Gagal mencari")
            }
        }
    }

    fun clear() {
        uiState = SearchUiState()
    }
}
