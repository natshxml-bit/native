package com.tsukinest.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.tsukinest.app.data.local.RecentRead
import com.tsukinest.app.data.model.MangaItem
import com.tsukinest.app.ui.components.MangaCard
import com.tsukinest.app.ui.components.Top10Card
import kotlin.random.Random

@Composable
fun HomeScreen(
    onMangaClick: (String) -> Unit,
    onExploreClick: () -> Unit,
    onSearchClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val greeting = currentGreeting()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF737373), modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            Text(
                                "${greeting.emoji} ${greeting.text}".uppercase(),
                                fontSize = MaterialTheme.typography.labelSmall.fontSize,
                                color = Color(0xFF737373),
                                fontWeight = FontWeight.Medium
                            )
                            Text("Guest", fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                actions = {
                    CircleIconButton(icon = Icons.Default.Search, contentDescription = "Cari", onClick = onSearchClick)
                    CircleIconButton(icon = Icons.Default.Explore, contentDescription = "Jelajahi", onClick = onExploreClick)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(4.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        when (val state = viewModel.uiState) {
            is HomeUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }

            is HomeUiState.Error -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = Color(0xFF737373))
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
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (state.recentReads.isNotEmpty()) {
                        RecentReadsSection(state.recentReads, onMangaClick)
                    }
                    HomeSection("Update Project", s.projectUpdate, onMangaClick)
                    HomeSection("Update Mirror", s.mirrorUpdate, onMangaClick)
                    Top10Section("Top Harian", s.topDaily, onMangaClick)
                    Top10Section("Top Mingguan", s.topWeekly, onMangaClick)
                    Top10Section("Top Sepanjang Masa", s.topAllTime, onMangaClick)
                    HomeSection("Rekomendasi Manhwa", s.recommendedManhwa, onMangaClick)
                    HomeSection("Rekomendasi Manga", s.recommendedManga, onMangaClick)
                    HomeSection("Rekomendasi Manhua", s.recommendedManhua, onMangaClick)
                }
            }
        }
    }
}

@Composable
private fun CircleIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Color(0xFFD4D4D4), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Lihat Semua", fontSize = MaterialTheme.typography.labelSmall.fontSize, color = Color(0xFF737373))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF737373), modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun HomeSection(title: String, items: List<MangaItem>, onMangaClick: (String) -> Unit) {
    if (items.isEmpty()) return
    Column {
        SectionTitle(title)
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

@Composable
private fun Top10Section(title: String, items: List<MangaItem>, onMangaClick: (String) -> Unit) {
    if (items.isEmpty()) return
    Column {
        SectionTitle(title)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(items.take(10)) { index, item ->
                Top10Card(item = item, rank = index + 1, onClick = { onMangaClick(item.slug) })
            }
        }
    }
}

@Composable
private fun RecentReadsSection(reads: List<RecentRead>, onMangaClick: (String) -> Unit) {
    Column {
        SectionTitle("Lanjutkan Membaca")
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reads, key = { "${it.slug}-${it.timestamp}" }) { read ->
                val progress = remember(read.slug) { Random.nextInt(20, 90) }
                Column(
                    modifier = Modifier
                        .width(120.dp)
                        .clickable { onMangaClick(read.slug) }
                ) {
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        AsyncImage(
                            model = read.thumb,
                            contentDescription = read.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.1f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress / 100f)
                                            .height(2.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                                Text(
                                    read.chapter,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = read.title,
                        maxLines = 2,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD4D4D4),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}
