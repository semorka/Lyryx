package com.semorka.lyryx.core.ui.features.lyricsSearch.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.semorka.lyryx.R
import com.semorka.lyryx.core.audio.TrackSessionViewModel
import com.semorka.lyryx.core.ui.features.lyricsSearch.LyricsSearchViewModel
import com.semorka.lyryx.core.ui.features.trackSearch.WordLyricsViewModel

@Composable
fun LyricsSearchScreen(
    lyricsVm: LyricsSearchViewModel,
    musicVm: TrackSessionViewModel = hiltViewModel(),
    wordLyricsViewModel: WordLyricsViewModel,
    onLyricsSelected: () -> Unit
){
    val tracks by lyricsVm.lyricsState.collectAsStateWithLifecycle()
    val isLoading by lyricsVm.isLoading.collectAsStateWithLifecycle()
    val session by musicVm.currentSession.collectAsStateWithLifecycle()
    val isLoading2 by wordLyricsViewModel.isLoading.collectAsStateWithLifecycle()

    val isWordSynced by wordLyricsViewModel.isWordSynced.collectAsStateWithLifecycle()

    if(isLoading2) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
    else if(isWordSynced) {
        onLyricsSelected()

        // TODO add lrclib lyrics search
//        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)){
//            items(tracks.sortedByDescending { it.hasSynced }) { track ->
//                Card(Modifier.fillMaxWidth().heightIn(min = 80.dp, max = 200.dp)) {
//                    Row(Modifier.clickable(onClick = {
//                        if (track.isActuallySynced) {
//                            musicVm.track?.let { currentTrack ->
//                                musicVm.track = currentTrack.copy(syncedSegments = track.parsedSegments)
//                                navController.navigate(Destination.Lyrics)
//                            }
//                        }
//                    })){
//                        Column(Modifier.weight(0.3f)) {
//                            Text(track.artistName)
//                            Text(track.trackName)
//                            if (track.hasSynced) {
//                                Text("SYNCED LYRICS")
//                            }
//                        }
//                        if (track.isActuallySynced) {
//                            AutoScrollingText(
//                                segments = track.parsedSegments,
//                                modifier = Modifier.weight(0.6f).fillMaxWidth().height(120.dp),
//                            )
//                        }
//                    }
//                }
//            }
//        }
    } else {
        Column {
            Text(stringResource(R.string.lyrics_plain_warning))
        }
    }

}

//@Composable
//fun AutoScrollingText(
//    segments: List<LyricSegment>,
//    modifier: Modifier = Modifier
//) {
//    val lazyListState = rememberLazyListState()
//    var currentSegmentIndex by remember { mutableIntStateOf(0) }
//
//    LaunchedEffect(segments) {
//        while (true) {
//            delay(500)
//
//            if (currentSegmentIndex < segments.size - 1) {
//                currentSegmentIndex++
//                lazyListState.animateScrollToItem(currentSegmentIndex)
//            } else {
//                currentSegmentIndex = 0
//                lazyListState.animateScrollToItem(0)
//            }
//        }
//    }
//
//    LazyColumn(
//        modifier = modifier,
//        state = lazyListState,
//        verticalArrangement = Arrangement.spacedBy(1.dp)
//    ) {
//        items(segments) { segment ->
//            Text(
//                text = segment.text,
//                modifier = Modifier.fillMaxWidth(),
//                fontSize = 14.sp
//            )
//        }
//    }
//}