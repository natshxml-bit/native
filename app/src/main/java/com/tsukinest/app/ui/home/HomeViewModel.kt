package com.tsukinest.app.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsukinest.app.data.repository.HomeSections
import com.tsukinest.app.data.repository.MangaRepository
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val sections: HomeSections) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(private val repository: MangaRepository = MangaRepository()) : ViewModel() {
    var uiState by mutableStateOf<HomeUiState>(HomeUiState.Loading)
        private set

    init {
        load()
    }

    fun load() {
        uiState = HomeUiState.Loading
        viewModelScope.launch {
            uiState = try {
                HomeUiState.Success(repository.getHome())
            } catch (e: Exception) {
                HomeUiState.Error(e.message ?: "Gagal memuat data")
            }
        }
    }
}
