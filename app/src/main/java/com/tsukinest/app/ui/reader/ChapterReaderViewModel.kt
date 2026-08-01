package com.tsukinest.app.ui.reader

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsukinest.app.data.repository.ChapterContent
import com.tsukinest.app.data.repository.MangaRepository
import kotlinx.coroutines.launch

sealed interface ReaderUiState {
    data object Loading : ReaderUiState
    data class Success(val content: ChapterContent) : ReaderUiState
    data class Error(val message: String) : ReaderUiState
}

class ChapterReaderViewModel(
    chapterId: String,
    private val repository: MangaRepository = MangaRepository()
) : ViewModel() {
    var uiState by mutableStateOf<ReaderUiState>(ReaderUiState.Loading)
        private set
    private var currentId: String = chapterId

    init {
        load(currentId)
    }

    fun load(chapterId: String) {
        currentId = chapterId
        uiState = ReaderUiState.Loading
        viewModelScope.launch {
            uiState = try {
                ReaderUiState.Success(repository.getChapter(chapterId))
            } catch (e: Exception) {
                ReaderUiState.Error(e.message ?: "Gagal memuat chapter")
            }
        }
    }
}
