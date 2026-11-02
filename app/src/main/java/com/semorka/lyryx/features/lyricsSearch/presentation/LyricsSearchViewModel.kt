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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

@HiltViewModel
class LyricsSearchViewModel @Inject constructor(): ViewModel() {
    private var searchJob: Job? = null

    private val _lyricsState = MutableStateFlow<List<LRCLibTrack>>(emptyList())
    val lyricsState = _lyricsState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun findLyrics(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            Log.d("LYRYXLOGGING", "[LRCLIB] findLyrics started with query: '$query'")
            try {
                val response = networkClient.get("https://lrclib.net/api/search") {
                    parameter("q", query)
                }

                Log.d("LYRYXLOGGING", "[LRCLIB] findLyrics HTTP response status: ${response.status}")

                if (response.status.isSuccess()) {
                    val rawTracks = response.body<List<LRCLibTrack>>()
                    Log.d("LYRYXLOGGING", "[LRCLIB] findLyrics received ${rawTracks.size} raw tracks")

                    val processed = rawTracks
                        .map { track -> processTrackLyrics(track) }
                        .filter { it.hasPlain }

                    if (processed.isNotEmpty()) {
                        _lyricsState.value = processed
                        _error.value = null
                    } else {
                        _lyricsState.value = emptyList()
                        _error.value = "Тексты не найдены в LRCLIB"
                    }
                } else {
                    val errorBody = runCatching { response.bodyAsText() }.getOrDefault("")
                    Log.e("LYRYXLOGGING", "[LRCLIB] findLyrics failed: ${response.status}, body: $errorBody")
                    _lyricsState.value = emptyList()
                    _error.value = "Ошибка сервера LRCLIB (${response.status.value})"
                }
            } catch (e: Exception) {
                Log.e("LYRYXLOGGING", "[LRCLIB] findLyrics exception for query '$query'", e)
                _lyricsState.value = emptyList()
                _error.value = "Не удалось подключиться к LRCLIB: ${e.localizedMessage ?: "Ошибка сети"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun findLyricsByName(artistName: String, trackName: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _lyricsState.value = emptyList()
            Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsByName started: artist='$artistName', track='$trackName'")

            val tracksResult = mutableListOf<LRCLibTrack>()

            // 1. Try exact GET
            try {
                val getResponse = networkClient.get("https://lrclib.net/api/get") {
                    parameter("artist_name", artistName)
                    parameter("track_name", trackName)
                }
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsByName GET status: ${getResponse.status}")

                if (getResponse.status.isSuccess()) {
                    val rawTrack = getResponse.body<LRCLibTrack>()
                    val processed = processTrackLyrics(rawTrack)
                    if (processed.hasPlain) {
                        tracksResult.add(processed)
                    }
                }
            } catch (e: Exception) {
                Log.w("LYRYXLOGGING", "[LRCLIB] findLyricsByName GET failed: ${e.message}")
            }

            // 2. Search for all available matching tracks
            try {
                val cleanTrackName = trackName.replace(Regex("\\(.*?\\)|\\[.*?]"), "").trim()
                val query = "$artistName $cleanTrackName"
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsByName SEARCH query: '$query'")

                val searchResponse = networkClient.get("https://lrclib.net/api/search") {
                    parameter("q", query)
                }
                Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsByName SEARCH status: ${searchResponse.status}")

                if (searchResponse.status.isSuccess()) {
                    val searchTracks = searchResponse.body<List<LRCLibTrack>>()
                    val processedSearch = searchTracks
                        .map { processTrackLyrics(it) }
                        .filter { it.hasPlain }

                    processedSearch.forEach { item ->
                        val isDuplicate = tracksResult.any { existing ->
                            (existing.id != null && item.id != null && existing.id == item.id) ||
                                    (existing.plainLyrics != null && item.plainLyrics != null && existing.plainLyrics == item.plainLyrics)
                        }
                        if (!isDuplicate) {
                            tracksResult.add(item)
                        }
                    }
                } else {
                    val errorBody = runCatching { searchResponse.bodyAsText() }.getOrDefault("")
                    Log.e("LYRYXLOGGING", "[LRCLIB] findLyricsByName SEARCH failed: ${searchResponse.status}, body: $errorBody")
                    _error.value = "Ошибка сервера LRCLIB (${searchResponse.status.value})"
                }
            } catch (e: Exception) {
                Log.e("LYRYXLOGGING", "[LRCLIB] findLyricsByName SEARCH exception: ${e.message}", e)
                _error.value = "Не удалось подключиться к LRCLIB: ${e.localizedMessage ?: "Ошибка сети"}"
            } finally {
                if (tracksResult.isNotEmpty()) {
                    _lyricsState.value = tracksResult
                    _error.value = null
                } else {
                    _lyricsState.value = emptyList()
                    if (_error.value == null) {
                        _error.value = "Не удалось найти тексты в LRCLIB"
                    }
                }
                _isLoading.value = false
            }
        }
    }

    fun findLyricsSmart(artist: String, title: String, duration: Int? = null) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _lyricsState.value = emptyList()
            Log.d("LYRYXLOGGING", "[LRCLIB] findLyricsSmart started: artist='$artist', title='$title', duration=$duration")

            val tracksResult = mutableListOf<LRCLibTrack>()

            try {
                val response = networkClient.get("https://lrclib.net/api/get") {
                    parameter("artist_name", artist)
                    parameter("track_name", title)
                    if (duration != null) {
                        parameter("duration", duration)
                    }
                }
                if (response.status.isSuccess()) {
                    val track = response.body<LRCLibTrack>()
                    val processed = processTrackLyrics(track)
                    if (processed.hasPlain) {
                        tracksResult.add(processed)
                    }
                }
            } catch (e: Exception) {
                Log.w("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 1 exception: ${e.message}")
            }

            try {
                val cleanTitle = title.replace(Regex("\\(.*?\\)|\\[.*?]"), "").trim()
                val query = "$artist $cleanTitle"

                val response = networkClient.get("https://lrclib.net/api/search") {
                    parameter("q", query)
                }

                if (response.status.isSuccess()) {
                    val rawTracks = response.body<List<LRCLibTrack>>()
                    val processed = rawTracks
                        .map { track -> processTrackLyrics(track) }
                        .filter { it.hasPlain }

                    val sorted = if (duration != null) {
                        processed.sortedBy { abs((it.duration).toInt() - duration) }
                    } else {
                        processed
                    }

                    sorted.forEach { item ->
                        val isDuplicate = tracksResult.any { existing ->
                            (existing.id != null && item.id != null && existing.id == item.id) ||
                                    (existing.plainLyrics != null && item.plainLyrics != null && existing.plainLyrics == item.plainLyrics)
                        }
                        if (!isDuplicate) {
                            tracksResult.add(item)
                        }
                    }
                } else {
                    val errorBody = runCatching { response.bodyAsText() }.getOrDefault("")
                    Log.e("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 2 failed: ${response.status}, body: $errorBody")
                    _error.value = "Ошибка сервера LRCLIB (${response.status.value})"
                }
            } catch (e: Exception) {
                Log.e("LYRYXLOGGING", "[LRCLIB] findLyricsSmart Step 2 exception: ${e.message}", e)
                _error.value = "Не удалось подключиться к LRCLIB: ${e.localizedMessage ?: "Ошибка сети"}"
            } finally {
                if (tracksResult.isNotEmpty()) {
                    _lyricsState.value = tracksResult
                    _error.value = null
                } else {
                    _lyricsState.value = emptyList()
                    if (_error.value == null) {
                        _error.value = "Не удалось найти тексты в LRCLIB"
                    }
                }
                _isLoading.value = false
            }
        }
    }

    private fun processTrackLyrics(track: LRCLibTrack): LRCLibTrack {
        if (!track.plainLyrics.isNullOrBlank()) {
            return track
        }

        if (!track.syncedLyrics.isNullOrBlank()) {
            val cleanPlain = LyricsParser.stripTimecodes(track.syncedLyrics)
            return track.copy(plainLyrics = cleanPlain)
        }

        return track
    }
}