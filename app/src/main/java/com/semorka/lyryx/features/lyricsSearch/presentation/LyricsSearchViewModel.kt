package com.semorka.lyryx.features.lyricsSearch.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semorka.lyryx.core.net.networkClient
import com.semorka.lyryx.core.data.lrclib.LRCLibTrack
import com.semorka.lyryx.core.data.lrclib.LyricsParser
import dagger.hilt.android.lifecycle.HiltViewModel
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

@HiltViewModel
class LyricsSearchViewModel @Inject constructor(): ViewModel() {
    private val _lyricsState = MutableStateFlow<List<LRCLibTrack>>(emptyList())
    val lyricsState = _lyricsState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    var isLoading = _isLoading.asStateFlow()

    fun findLyrics(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d("LYRYXLOGGING", "[LRCLIB] findLyrics started with query: '$query'")
            try {
                val response = networkClient.get("https://lrclib.net/api/search") {
                    parameter("q", query)
                }

                Log.d("LYRYXLOGGING", "[LRCLIB] findLyrics HTTP response status: ${response.status}")

                if (response.status.isSuccess()) {
                    val rawTracks = response.body<List<LRCLibTrack>>()
                    Log.d("LYRYXLOGGING", "[LRCLIB] findLyrics received ${rawTracks.size} raw tracks")

                    rawTracks.forEachIndexed { index, track ->
                        Log.d(
                            "LYRYXLOGGING",
                            "[LRCLIB] Track #$index: artist='${track.artistName}', track='${track.trackName}', " +
                                    "hasPlain=${track.hasPlain}, hasSynced=${track.hasSynced}"
                        )
                    }

                    val processed = rawTracks
                        .map { track -> processTrackLyrics(track) }
                        .filter { it.hasPlain }

                    Log.d("LYRYXLOGGING", "[LRCLIB] findLyrics filtered down to ${processed.size} tracks with valid lyrics")
                    _lyricsState.value = processed
                } else {
                    val errorBody = runCatching { response.bodyAsText() }.getOrDefault("")
                    Log.e("LYRYXLOGGING", "[LRCLIB] findLyrics search failed. Status: ${response.status}, body: $errorBody")
                    _lyricsState.value = emptyList()
                }
            } catch (e: Exception) {
                Log.e("LYRYXLOGGING", "[LRCLIB] findLyrics exception for query '$query'", e)
                _lyricsState.value = emptyList()
            } finally {
                _isLoading.value = false
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyrics finished. Current lyrics state size: ${_lyricsState.value.size}")
            }
        }
    }

    fun findLyricsByName(artistName: String, trackName: String) {
        viewModelScope.launch {
            Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsByName started: artist='$artistName', track='$trackName'")
            try {
                val response = networkClient.get("https://lrclib.net/api/get") {
                    parameter("artist_name", artistName)
                    parameter("track_name", trackName)
                }

                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsByName HTTP response status: ${response.status}")

                if (response.status.isSuccess()) {
                    val rawTrack = response.body<LRCLibTrack>()
                    Log.d(
                        "LYRYXLOGGING",
                        "[LRCLIB] findLyricsByName received track: artist='${rawTrack.artistName}', track='${rawTrack.trackName}', " +
                                "hasPlain=${rawTrack.hasPlain}, hasSynced=${rawTrack.hasSynced}"
                    )

                    val processedTrack = processTrackLyrics(rawTrack)

                    if (processedTrack.hasPlain) {
                        Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsByName SUCCESS: lyrics found and processed")
                        _lyricsState.value = listOf(processedTrack)
                    } else {
                        Log.w("LYRYXLOGGING", "[LRCLIB] findLyricsByName: track found, but plain/synced lyrics are empty")
                        _lyricsState.value = emptyList()
                    }
                } else {
                    val errorBody = runCatching { response.bodyAsText() }.getOrDefault("")
                    Log.e("LYRYXLOGGING", "[LRCLIB] findLyricsByName failed. Status: ${response.status}, body: $errorBody")
                    _lyricsState.value = emptyList()
                }
            } catch (e: Exception) {
                Log.e("LYRYXLOGGING", "[LRCLIB] findLyricsByName exception for artist='$artistName', track='$trackName'", e)
                _lyricsState.value = emptyList()
            } finally {
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsByName finished. Current lyrics state size: ${_lyricsState.value.size}")
            }
        }
    }

    fun findLyricsSmart(artist: String, title: String, duration: Int? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _lyricsState.value = emptyList()
            Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart started: artist='$artist', title='$title', duration=$duration")

            try {
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 1: Trying GET api/get")
                val response = networkClient.get("https://lrclib.net/api/get") {
                    parameter("artist_name", artist)
                    parameter("track_name", title)
                    if (duration != null) {
                        parameter("duration", duration)
                    }
                }
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 1 HTTP response status: ${response.status}")

                if (response.status.isSuccess()) {
                    val track = response.body<LRCLibTrack>()
                    Log.d(
                        "LYRYXLOGGING",
                        "[LRCLIB] findLyricsSmart Step 1 track received: artist='${track.artistName}', track='${track.trackName}', " +
                                "hasPlain=${track.hasPlain}, hasSynced=${track.hasSynced}"
                    )
                    val processed = processTrackLyrics(track)
                    if (processed.hasPlain) {
                        Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 1 SUCCESS: Found exact lyrics")
                        _lyricsState.value = listOf(processed)
                        _isLoading.value = false
                        return@launch
                    } else {
                        Log.w("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 1: Track found but lyrics are empty")
                    }
                } else {
                    val errorBody = runCatching { response.bodyAsText() }.getOrDefault("")
                    Log.w("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 1 GET status: ${response.status}, body: $errorBody")
                }
            } catch (e: Exception) {
                Log.w("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 1 exception: ${e.message}", e)
            }

            try {
                val cleanTitle = title.replace(Regex("\\(.*?\\)|\\[.*?]"), "").trim()
                val query = "$artist $cleanTitle"
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 2: Fallback search query='$query'")

                val response = networkClient.get("https://lrclib.net/api/search") {
                    parameter("q", query)
                }
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 2 HTTP response status: ${response.status}")

                if (response.status.isSuccess()) {
                    val rawTracks = response.body<List<LRCLibTrack>>()
                    Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 2 received ${rawTracks.size} raw tracks")

                    val processed = rawTracks
                        .map { track -> processTrackLyrics(track) }
                        .filter { it.hasPlain }

                    Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 2 filtered to ${processed.size} tracks with lyrics")

                    _lyricsState.value = if (duration != null) {
                        processed.sortedBy { abs(it.duration.toInt() - duration) }
                    } else {
                        processed
                    }
                } else {
                    val errorBody = runCatching { response.bodyAsText() }.getOrDefault("")
                    Log.e("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 2 search failed. Status: ${response.status}, body: $errorBody")
                }
            } catch (e: Exception) {
                Log.e("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 2 exception for query '$artist $title'", e)
            } finally {
                _isLoading.value = false
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart completed. Total lyrics items in state: ${_lyricsState.value.size}")
            }
        }
    }

    private fun processTrackLyrics(track: LRCLibTrack): LRCLibTrack {
        if (!track.plainLyrics.isNullOrBlank()) {
            Log.d("LYRYXLOGGING", "[LRCLIB] processTrackLyrics: Using plainLyrics for '${track.trackName}'")
            return track
        }

        if (!track.syncedLyrics.isNullOrBlank()) {
            val cleanPlain = LyricsParser.stripTimecodes(track.syncedLyrics)
            Log.d("LYRYXLOGGING", "[LRCLIB] processTrackLyrics: Extracted plain lyrics from syncedLyrics for '${track.trackName}'")
            return track.copy(plainLyrics = cleanPlain)
        }

        Log.w("LYRYXLOGGING", "[LRCLIB] processTrackLyrics: Both plainLyrics and syncedLyrics are null or blank for '${track.trackName}'")
        return track
    }
}