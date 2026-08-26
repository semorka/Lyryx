package com.semorka.lyryx.features.trackSearch.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semorka.lyryx.core.audio.TrackSessionManager
import com.semorka.lyryx.core.net.word_lyrics.EnhancedLyricsParser
import com.semorka.lyryx.core.net.word_lyrics.LyricsRequest
import com.semorka.lyryx.core.net.word_lyrics.LyricsResponse
import com.semorka.lyryx.core.net.supabase.supabase
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.functions.functions
import io.ktor.client.call.body
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class WordLyricsViewModel @Inject constructor(
    private val sessionManager: TrackSessionManager
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _lyricsKind = MutableStateFlow<String?>(null)

    val isWordSynced: StateFlow<Boolean> = _lyricsKind
        .map { kind -> kind == "word" }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun fetchLyrics(
        track: String,
        artist: String,
        durationSec: Long? = null,
        deezerId: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            try {
                val httpResponse = supabase.functions.invoke(
                    function = "lyrics-word-parser",
                    body = LyricsRequest(
                        track = track,
                        artist = artist,
                        duration = durationSec,
                        deezerId = deezerId
                    )
                )

                val response: LyricsResponse = httpResponse.body()
                _lyricsKind.value = response.kind

                val rawLrc = response.lrc
                if (!rawLrc.isNullOrBlank()) {
                    val segments = EnhancedLyricsParser.parseEnhancedLrc(rawLrc)
                    sessionManager.updateSegments(segments)
                } else {
                    sessionManager.updateSegments(emptyList())
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("FetchLyrics", "Error fetching lyrics", e)
                sessionManager.updateSegments(emptyList())
            } finally {
                _isLoading.value = false
            }
        }
    }
}
