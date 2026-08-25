package com.semorka.lyryx.core.audio

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.semorka.lyryx.core.data.Track
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class TrackSessionViewModel @Inject constructor(
    private val repository: AudioPlayerRepository
) : ViewModel() {

    val currentSession: StateFlow<ActiveTrackSession?> = repository.currentSession

    fun onFileSelected(uri: Uri) {
        repository.startNewSession(uri)
    }

    fun onTrackSelected(track: Track) {
        repository.updateTrackMetadata(track)
    }

    fun onSegmentsSelected(segments: List<LyricSegment>) {
        repository.updateSegments(segments)
    }
}