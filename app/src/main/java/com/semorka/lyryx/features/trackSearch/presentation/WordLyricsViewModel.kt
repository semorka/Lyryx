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
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.functions.functions
import io.ktor.client.call.body
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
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

            val request = LyricsRequest(
                track = track,
                artist = artist,
                duration = durationSec,
                deezerId = deezerId
            )

            Log.d(
                "FetchLyrics",
                "→ Request started | track=\"$track\" | artist=\"$artist\" | " +
                        "duration=$durationSec | deezerId=$deezerId"
            )

            try {
                val httpResponse = supabase.functions.invoke(
                    function = "lyrics-word-parser",
                    body = request
                )

                Log.d(
                    "FetchLyrics",
                    "← HTTP response received | status=${httpResponse.status}" +
                            (httpResponse.status.let { if (it.value in 200..299) "" else " (NOT OK)" })
                )

                val response: LyricsResponse? = httpResponse.body()

                if (response == null) {
                    Log.e(
                        "FetchLyrics",
                        "Response body is null | status=${httpResponse.status} | " +
                                "rawBody=${httpResponse.bodyAsText().take(500)}"
                    )
                    sessionManager.updateSegments(emptyList())
                    return@launch
                }

                Log.d(
                    "FetchLyrics",
                    "✓ Parsed response | kind=${response.kind} | " +
                            "lrcLength=${response.lrc?.length ?: 0} | " +
                            "lrcPreview=${response.lrc?.take(120)?.replace("\n", "\\n")}"
                )

                _lyricsKind.value = response.kind

                val rawLrc = response.lrc
                if (!rawLrc.isNullOrBlank()) {
                    val segments = try {
                        EnhancedLyricsParser.parseEnhancedLrc(rawLrc)
                    } catch (parseEx: Exception) {
                        Log.e(
                            "FetchLyrics",
                            "Parser crashed | lrcLength=${rawLrc.length} | " +
                                    "lrcPreview=${rawLrc.take(200).replace("\n", "\\n")}",
                            parseEx
                        )
                        emptyList()
                    }

                    Log.d("FetchLyrics", "✓ Parsed ${segments.size} segments")
                    sessionManager.updateSegments(segments)
                } else {
                    Log.w(
                        "FetchLyrics",
                        "LRC is empty/null | kind=${response.kind} | " +
                                "track=\"$track\" | artist=\"$artist\""
                    )
                    sessionManager.updateSegments(emptyList())
                }

            } catch (e: CancellationException) {
                Log.d("FetchLyrics", "✗ Cancelled | track=\"$track\" | artist=\"$artist\"")
                throw e
            } catch (e: HttpRequestException) {
                // Если используешь Ktor / supabase-kt, тут будет статус и тело ответа
                Log.e(
                    "FetchLyrics",
                    "✗ HTTP error | track=\"$track\" | artist=\"$artist\" | " +
                            "message=${e.message} | cause=${e.cause}",
                    e
                )
                sessionManager.updateSegments(emptyList())
            } catch (e: SerializationException) {
                Log.e(
                    "FetchLyrics",
                    "✗ Serialization error (несовпадение схемы LyricsResponse) | " +
                            "track=\"$track\" | artist=\"$artist\" | message=${e.message}",
                    e
                )
                sessionManager.updateSegments(emptyList())
            } catch (e: Exception) {
                Log.e(
                    "FetchLyrics",
                    "✗ Unexpected error | track=\"$track\" | artist=\"$artist\" | " +
                            "type=${e::class.qualifiedName} | message=${e.message} | cause=${e.cause}",
                    e
                )
                sessionManager.updateSegments(emptyList())
            } finally {
                _isLoading.value = false
                Log.d("FetchLyrics", "→ Request finished | track=\"$track\"")
            }
        }
    }
}
