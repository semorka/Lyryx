package com.semorka.lyryx.features.lyricsLoading.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.semorka.lyryx.features.trackSearch.presentation.WordLyricsViewModel

@Composable
fun LyricsLoadingScreen(
    onSuccess: () -> Unit,
    onFallback: () -> Unit,
    viewModel: WordLyricsViewModel = hiltViewModel(),
) {
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isWordSynced by viewModel.isWordSynced.collectAsStateWithLifecycle()
    val searchStage by viewModel.searchStage.collectAsStateWithLifecycle()

    LaunchedEffect(isLoading, isWordSynced) {
        if (!isLoading) {
            if (isWordSynced) {
                onSuccess()
            } else {
                onFallback()
            }
        }
    }

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = searchStage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}