package com.semorka.lyryx.core.audio

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class TrackSessionViewModel @Inject constructor(
    private val sessionManager: TrackSessionManager
) : ViewModel() {

    val currentSession: StateFlow<ActiveTrackSession?> = sessionManager.currentSession

    fun onFileSelected(uri: android.net.Uri) {
        sessionManager.startNewSession(uri)
    }

    fun onTrackSelected(track: com.semorka.lyryx.core.domain.model.Track) {
        sessionManager.updateTrackMetadata(track)
    }

    fun updateSegments(segments: List<com.semorka.lyryx.core.net.word_lyrics.LyricSegment>) {
        sessionManager.updateSegments(segments)
    }
}
