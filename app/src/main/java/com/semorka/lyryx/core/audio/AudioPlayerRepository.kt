package com.semorka.lyryx.core.audio

import android.net.Uri
import com.semorka.lyryx.core.data.Track
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class AudioPlayerRepository @Inject constructor() {

    private val _currentSession = MutableStateFlow<ActiveTrackSession?>(null)
    val currentSession: StateFlow<ActiveTrackSession?> = _currentSession.asStateFlow()

    fun startNewSession(fileUri: Uri) {
        _currentSession.value = ActiveTrackSession(audioUri = fileUri)
    }

    fun updateTrackMetadata(track: Track) {
        _currentSession.value = _currentSession.value?.copy(track = track)
    }

    fun updateSegments(segments: List<LyricSegment>) {
        _currentSession.value = _currentSession.value?.copy(
            lyricsSegments = segments
        )
    }
}