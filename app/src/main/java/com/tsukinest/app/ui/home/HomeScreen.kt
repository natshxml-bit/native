package com.tsukinest.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tsukinest.app.data.model.MangaItem
import com.tsukinest.app.ui.components.MangaCard

@Composable
fun HomeScreen(
    onMangaClick: (String) -> Unit,
    onExploreClick: () -> Unit,
    onSearchClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TsukiNest", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = "Cari")
                    }
                    IconButton(onClick = onExploreClick) {
                        Icon(Icons.Default.Explore, contentDescription = "Jelajahi")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = viewModel.uiState) {
            is HomeUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is HomeUiState.Error -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message)
                    Button(onClick = { viewModel.load() }) { Text("Coba lagi") }
                }
            }

            is HomeUiState.Success -> {
                val s = state.sections
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HomeSection("Update Project", s.projectUpdate, onMangaClick)
                    HomeSection("Update Mirror", s.mirrorUpdate, onMangaClick)
                    HomeSection("Top Harian", s.topDaily, onMangaClick)
                    HomeSection("Top Mingguan", s.topWeekly, onMangaClick)
                    HomeSection("Top Sepanjang Masa", s.topAllTime, onMangaClick)
                    HomeSection("Rekomendasi Manhwa", s.recommendedManhwa, onMangaClick)
                    HomeSection("Rekomendasi Manga", s.recommendedManga, onMangaClick)
                    HomeSection("Rekomendasi Manhua", s.recommendedManhua, onMangaClick)
                }
            }
        }
    }
}

@Composable
private fun HomeSection(title: String, items: List<MangaItem>, onMangaClick: (String) -> Unit) {
    if (items.isEmpty()) return
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { item ->
                MangaCard(item = item, onClick = { onMangaClick(item.slug) })
            }
        }
    }
}
