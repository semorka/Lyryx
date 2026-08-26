package com.semorka.lyryx.features.lyricsSearch.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semorka.lyryx.core.net.networkClient
import com.semorka.lyryx.core.data.lrclib.LRCLibTrack
import com.semorka.lyryx.core.data.lrclib.LyricsParser
import dagger.hilt.android.lifecycle.HiltViewModel
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

@HiltViewModel
class LyricsSearchViewModel @Inject constructor():  ViewModel() {
    private val _lyricsState = MutableStateFlow<List<LRCLibTrack>>(emptyList())
    val lyricsState = _lyricsState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    var isLoading = _isLoading.asStateFlow()

    fun findLyrics(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = networkClient.get("https://lrclib.net/api/search") {
                    parameter("q", query)
                }

                if (response.status.isSuccess()) {
                    val rawTracks = response.body<List<LRCLibTrack>>()

                    val processed = rawTracks
                        .map { track -> processTrackLyrics(track) }
                        .filter { it.hasPlain }

                    _lyricsState.value = processed
                }
            } catch (e: Exception) {
                _lyricsState.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun findLyricsByName(artistName: String, trackName: String) {
        viewModelScope.launch {
            try {
                val response = networkClient.get("https://lrclib.net/api/get") {
                    parameter("artist_name", artistName)
                    parameter("track_name", trackName)
                }

                if (response.status.isSuccess()) {
                    val rawTrack = response.body<LRCLibTrack>()
                    val processedTrack = processTrackLyrics(rawTrack)

                    if (processedTrack.hasPlain) {
                        _lyricsState.value = listOf(processedTrack)
                    } else {
                        _lyricsState.value = emptyList()
                    }
                }
            } catch (e: Exception) {
                _lyricsState.value = emptyList()
            }
        }
    }

    fun findLyricsSmart(artist: String, title: String, duration: Int? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _lyricsState.value = emptyList()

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
                        _lyricsState.value = listOf(processed)
                        _isLoading.value = false
                        return@launch
                    }
                }
            } catch (e: Exception) {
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

                    _lyricsState.value = if (duration != null) {
                        processed.sortedBy { abs(it.duration.toInt() - duration) }
                    } else {
                        processed
                    }
                }
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun processTrackLyrics(track: LRCLibTrack): LRCLibTrack {
        if (!track.plainLyrics.isNullOrBlank()) return track

        if (!track.syncedLyrics.isNullOrBlank()) {
            val cleanPlain = LyricsParser.stripTimecodes(track.syncedLyrics)
            return track.copy(plainLyrics = cleanPlain)
        }
        return track
    }
}