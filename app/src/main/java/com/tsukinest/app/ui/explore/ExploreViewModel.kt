package com.tsukinest.app.ui.explore

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tsukinest.app.data.model.MangaItem
import com.tsukinest.app.data.repository.MangaRepository
import kotlinx.coroutines.launch

enum class ExploreFilter(val label: String, val apiValue: String?) {
    ALL("Semua", null),
    MANHWA("Manhwa", "manhwa"),
    MANHUA("Manhua", "manhua"),
    MANGA("Manga", "manga")
}

private val ROTATION_TYPES = listOf("manhwa", "manhua", "manga")

data class ExploreUiState(
    val comics: List<MangaItem> = emptyList(),
    val filter: ExploreFilter = ExploreFilter.ALL,
    val gridColumns: Int = 2,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasNext: Boolean = true,
    val error: String? = null
)

class ExploreViewModel(private val repository: MangaRepository = MangaRepository()) : ViewModel() {
    var uiState by mutableStateOf(ExploreUiState())
        private set

    // fetchStep drives the manhwa/manhua/manga rotation when filter == ALL,
    // same idea as `globalStep` on the web explore page.
    private var fetchStep = 0
    private var isFetching = false

    init {
        loadMore()
    }

    fun setFilter(filter: ExploreFilter) {
        if (filter == uiState.filter) return
        fetchStep = 0
        uiState = uiState.copy(filter = filter, comics = emptyList(), hasNext = true, error = null)
        loadMore()
    }

    fun toggleGrid() {
        uiState = uiState.copy(gridColumns = if (uiState.gridColumns == 2) 3 else 2)
    }

    fun loadMore() {
        if (isFetching || !uiState.hasNext) return
        isFetching = true
        uiState = uiState.copy(
            isLoading = uiState.comics.isEmpty(),
            isLoadingMore = uiState.comics.isNotEmpty()
        )

        val type: String?
        val page: Int
        if (uiState.filter == ExploreFilter.ALL) {
            type = ROTATION_TYPES[fetchStep % 3]
            page = fetchStep / 3 + 1
        } else {
            type = uiState.filter.apiValue
            page = fetchStep + 1
        }

        viewModelScope.launch {
            try {
                val result = repository.getExplore(type = type, page = page)
                fetchStep += 1
                val merged = (uiState.comics + result.comics).distinctBy { it.slug }
                uiState = uiState.copy(
                    comics = merged,
                    hasNext = result.hasNext,
                    isLoading = false,
                    isLoadingMore = false,
                    error = null
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    isLoadingMore = false,
                    error = e.message ?: "Gagal memuat explore"
                )
            } finally {
                isFetching = false
            }
        }
    }
}
