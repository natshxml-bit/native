package com.tsukinest.app.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsukinest.app.data.local.RecentRead
import com.tsukinest.app.data.local.RecentReadsStore
import com.tsukinest.app.data.repository.HomeSections
import com.tsukinest.app.data.repository.MangaRepository
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val sections: HomeSections, val recentReads: List<RecentRead>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

data class Greeting(val text: String, val emoji: String)

fun currentGreeting(): Greeting {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> Greeting("Selamat Pagi", "☀️")
        in 12..14 -> Greeting("Selamat Siang", "🌤️")
        in 15..17 -> Greeting("Selamat Sore", "🌇")
        else -> Greeting("Selamat Malam", "🌙")
    }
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
                HomeUiState.Success(
                    sections = repository.getHome(),
                    recentReads = RecentReadsStore.getAll()
                )
            } catch (e: Exception) {
                HomeUiState.Error(e.message ?: "Gagal memuat data")
            }
        }
    }
}
