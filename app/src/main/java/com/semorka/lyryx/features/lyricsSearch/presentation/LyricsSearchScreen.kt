package com.semorka.lyryx.features.lyricsSearch.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.semorka.lyryx.core.audio.TrackSessionViewModel
import com.semorka.lyryx.core.data.lrclib.LineLyricsSegment
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun LyricsSearchScreen(
    lyricsVm: LyricsSearchViewModel = hiltViewModel(),
    musicVm: TrackSessionViewModel = hiltViewModel(),
    onLyricsSelected: () -> Unit
) {
    val isLoading by lyricsVm.isLoading.collectAsStateWithLifecycle()
    val lyrics by lyricsVm.lyricsState.collectAsStateWithLifecycle()
    val error by lyricsVm.error.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Выбор текста песни (LRCLIB)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (error != null && lyrics.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = error ?: "Ошибка при получении текстов из LRCLIB",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(lyrics.sortedByDescending { it.hasSynced }) { track ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 80.dp, max = 200.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val lyricSegments = track.parsedSegments.map { line ->
                                        LyricSegment(
                                            lineTimeMillis = line.timeMillis,
                                            text = line.text
                                        )
                                    }
                                    musicVm.updateSegments(lyricSegments)
                                    onLyricsSelected()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(0.4f)) {
                                Text(
                                    text = track.artistName,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = track.trackName,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (track.hasSynced) {
                                    Text(
                                        text = "SYNCED LYRICS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (track.isActuallySynced) {
                                AutoScrollingText(
                                    segments = track.parsedSegments,
                                    modifier = Modifier
                                        .weight(0.6f)
                                        .fillMaxWidth()
                                        .height(120.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AutoScrollingText(
    segments: List<LineLyricsSegment>,
    modifier: Modifier = Modifier
) {
    val lazyListState = rememberLazyListState()
    var currentSegmentIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(segments) {
        if (segments.isEmpty()) return@LaunchedEffect
        currentSegmentIndex = 0
        while (true) {
            delay(500.milliseconds)

            if (currentSegmentIndex < segments.size - 1) {
                currentSegmentIndex++
                lazyListState.animateScrollToItem(currentSegmentIndex)
            } else {
                currentSegmentIndex = 0
                lazyListState.animateScrollToItem(0)
            }
        }
    }

    LazyColumn(
        modifier = modifier,
        state = lazyListState,
        userScrollEnabled = false,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        items(segments) { segment ->
            Text(
                text = segment.text,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 14.sp
            )
        }
    }
}
