package com.semorka.lyryx.core.ui.features.lyrics.presentation

import android.app.Activity
import android.view.WindowManager
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import com.semorka.lyryx.core.player.PlayerViewModel
import com.semorka.lyryx.core.audio.TrackSessionViewModel
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import com.semorka.lyryx.core.ui.features.trackSearch.WordLyricsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

@OptIn(UnstableApi::class)
@Composable
fun LyricsScreen(
    musicVm: TrackSessionViewModel = hiltViewModel(),
    playerVm: PlayerViewModel = hiltViewModel()
) {

    val session by musicVm.currentSession.collectAsStateWithLifecycle()

    val view = LocalView.current

    DisposableEffect(Unit) {
        val window = (view.context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val isReady by playerVm.isReady.collectAsState()

    LaunchedEffect(session?.audioUri, isReady) {
        if (isReady && session?.audioUri != null) {
            playerVm.setMedia(session!!.audioUri)
            playerVm.updateCurrentMediaMetadata(
                coverUri = session!!.track?.cover?.toUri(),
                artist = session!!.track?.artistName,
                title = session!!.track?.title
            )
        }
    }

    val isPlaying by playerVm.isPlaying.collectAsState()

    var smoothTime by remember { mutableLongStateOf(playerVm.currentPosition) }

    LaunchedEffect(isPlaying) {
        while (isActive) {
            smoothTime = playerVm.currentPosition
            if (isPlaying) {
                delay(16.milliseconds)
            } else {
                delay(100.milliseconds)
            }
        }
    }

    val currentSegment: LyricSegment? by remember(smoothTime, session?.lyricsSegments) {
        derivedStateOf {
            session?.lyricsSegments
                ?.takeWhile { it.lineTimeMillis <= smoothTime }
                ?.lastOrNull()
        }
    }

    LyricsScreenContent(
        isPlaying = isPlaying,
        formattedTime = String.format(Locale.ROOT, "%02d:%02d", smoothTime / 60_000, (smoothTime % 60_000) / 1_000),
        onPlayPause = {
            playerVm.togglePlay()
        },
        trackName = session!!.track!!.title,
        artistName = session!!.track!!.artistName,
        currentSegment = currentSegment,
        currentTime = smoothTime,
        cover = session!!.track!!.cover
    )
}