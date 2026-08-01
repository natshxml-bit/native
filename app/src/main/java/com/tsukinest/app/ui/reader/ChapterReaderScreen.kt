package com.tsukinest.app.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage

@Composable
fun ChapterReaderScreen(
    chapterId: String,
    onBack: () -> Unit,
    onNavigateChapter: (String) -> Unit
) {
    val viewModel: ChapterReaderViewModel = viewModel(
        key = chapterId,
        factory = viewModelFactory {
            initializer { ChapterReaderViewModel(chapterId = chapterId) }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val title = (viewModel.uiState as? ReaderUiState.Success)?.content?.title ?: "Chapter"
                    Text(title, maxLines = 1)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = viewModel.uiState) {
            is ReaderUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is ReaderUiState.Error -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message)
                    Button(onClick = { viewModel.load(chapterId) }) { Text("Coba lagi") }
                }
            }

            is ReaderUiState.Success -> {
                val content = state.content
                LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                    items(content.images) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Button(
                                enabled = content.prevChapterId != null,
                                onClick = { content.prevChapterId?.let(onNavigateChapter) }
                            ) { Text("⬅ Sebelumnya") }

                            Button(
                                enabled = content.nextChapterId != null,
                                onClick = { content.nextChapterId?.let(onNavigateChapter) }
                            ) { Text("Selanjutnya ➡") }
                        }
                    }
                }
            }
        }
    }
}
