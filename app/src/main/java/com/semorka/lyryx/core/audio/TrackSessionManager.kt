package com.semorka.lyryx.core.audio

import android.net.Uri
import com.semorka.lyryx.core.domain.model.Track
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrackSessionManager @Inject constructor() {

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

    fun clearSession() {
        _currentSession.value = null
    }
}
