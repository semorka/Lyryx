package com.semorka.lyryx.features.waiting

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.semorka.lyryx.core.AlignViewModel
import com.semorka.lyryx.core.audio.TrackSessionViewModel
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import com.semorka.lyryx.core.net.word_lyrics.WordSegment
import com.semorka.lyryx.features.lyricsSearch.presentation.LyricsSearchViewModel

@Composable
fun WaitingContent(
    onWaitingComplete: () -> Unit,
    musicVm: TrackSessionViewModel = hiltViewModel(),
    alignVm: AlignViewModel = hiltViewModel(),
    lyricsVm: LyricsSearchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val session by musicVm.currentSession.collectAsStateWithLifecycle()

    LaunchedEffect(session?.audioUri) {
        val currentSession = session ?: return@LaunchedEffect
        val uri = currentSession.audioUri

        alignVm.alignTrack(
            uri = uri,
            context = context,
            segments = currentSession.lyricsSegments,
            onSuccess = { response ->
                val newSegments = response.segments.map { segment ->
                    val lineMs = ((segment.start ?: 0.0) * 1000).toLong()
                    val wordSegments = segment.words.map { word ->
                        WordSegment(
                            timeMillis = (word.start * 1000).toLong(),
                            word = word.word
                        )
                    }
                    LyricSegment(
                        lineTimeMillis = lineMs,
                        text = segment.text ?: "",
                        words = wordSegments
                    )
                }
                musicVm.updateSegments(newSegments)
                onWaitingComplete()
            }
        )
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
