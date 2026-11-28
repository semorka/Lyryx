package com.semorka.lyryx.features.lyrics.presentation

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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalView
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import com.semorka.lyryx.core.audio.TrackSessionViewModel
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import com.semorka.lyryx.player.PlayerViewModel
import kotlinx.coroutines.isActive
import java.util.Locale

@OptIn(UnstableApi::class)
@Composable
fun LyricsScreen(
    onBack: () -> Unit = {},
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
    val durationMs by playerVm.duration.collectAsState()

    var currentTime by remember { mutableLongStateOf(playerVm.currentPosition) }

    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect

        while (isActive) {
            withFrameNanos {
                currentTime = playerVm.currentPosition
            }
        }
    }

    val segments = session?.lyricsSegments
    val currentSegment: LyricSegment? by remember(segments) {
        derivedStateOf {
            if (segments.isNullOrEmpty()) return@derivedStateOf null
            val t = currentTime
            var lo = 0
            var hi = segments.size - 1
            var result: LyricSegment? = null
            while (lo <= hi) {
                val mid = (lo + hi) ushr 1
                if (segments[mid].lineTimeMillis <= t) {
                    result = segments[mid]
                    lo = mid + 1
                } else {
                    hi = mid - 1
                }
            }
            result
        }
    }

    val formattedTime by remember {
        derivedStateOf { formatMillis(currentTime) }
    }

    val effectiveDurationMs = if (durationMs > 0L) {
        durationMs
    } else {
        (session?.track?.durationSeconds ?: 0L) * 1000L
    }

    LyricsScreenContent(
        isPlaying = isPlaying,
        formattedTime = formattedTime,
        formattedDuration = formatMillis(effectiveDurationMs),
        currentTimeProvider = { currentTime },
        durationMs = effectiveDurationMs,
        onPlayPause = { playerVm.togglePlay() },
        onSeekTo = { targetMs ->
            playerVm.seekTo(targetMs)
            currentTime = targetMs
        },
        onSeekBy = { deltaMs ->
            playerVm.seekBy(deltaMs)
            currentTime = (currentTime + deltaMs).coerceAtLeast(0L)
        },
        onBack = onBack,
        trackName = session?.track?.title ?: "",
        artistName = session?.track?.artistName ?: "",
        currentSegment = currentSegment,
        cover = session?.track?.cover
    )
}

private fun formatMillis(ms: Long): String {
    val safeMs = ms.coerceAtLeast(0L)
    return String.format(Locale.ROOT, "%02d:%02d", safeMs / 60_000, (safeMs % 60_000) / 1_000)
}
