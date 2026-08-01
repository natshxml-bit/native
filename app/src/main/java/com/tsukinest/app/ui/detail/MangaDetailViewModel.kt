package com.tsukinest.app.ui.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsukinest.app.data.repository.MangaDetail
import com.tsukinest.app.data.repository.MangaRepository
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val detail: MangaDetail) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class MangaDetailViewModel(
    private val slug: String,
    private val repository: MangaRepository = MangaRepository()
) : ViewModel() {
    var uiState by mutableStateOf<DetailUiState>(DetailUiState.Loading)
        private set

    init {
        load()
    }

    fun load() {
        uiState = DetailUiState.Loading
        viewModelScope.launch {
            uiState = try {
                DetailUiState.Success(repository.getDetail(slug))
            } catch (e: Exception) {
                DetailUiState.Error(e.message ?: "Gagal memuat detail manga")
            }
        }
    }
}
