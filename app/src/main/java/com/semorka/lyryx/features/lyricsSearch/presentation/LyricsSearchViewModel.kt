package com.semorka.lyryx.features.lyricsSearch.presentation

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semorka.lyryx.R
import com.semorka.lyryx.core.data.lrclib.LRCLibTrack
import com.semorka.lyryx.core.data.lrclib.LrcLibRepository
import com.semorka.lyryx.core.data.lrclib.LyricsParser
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class LyricsSearchViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val lrcLibRepository: LrcLibRepository
) : ViewModel() {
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
            Log.d(TAG, "findLyrics started with query: '$query'")
            try {
                val processed = searchTracks(query = query)
                if (processed.isNotEmpty()) {
                    _lyricsState.value = processed
                    _error.value = null
                } else {
                    _lyricsState.value = emptyList()
                    _error.value = context.getString(R.string.lyrics_error_not_found_lrclib)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "findLyrics exception for query '$query'", e)
                _lyricsState.value = emptyList()
                _error.value = context.getString(
                    R.string.lyrics_error_load_lrclib,
                    e.localizedMessage ?: context.getString(R.string.error_network)
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun findLyricsByName(artistName: String, trackName: String, durationSec: Long? = null) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _lyricsState.value = emptyList()
            Log.d(
                TAG,
                "findLyricsByName started: artist='$artistName', track='$trackName', duration=$durationSec"
            )
            try {
                val processed = searchTracks(
                    track = trackName,
                    artist = artistName,
                    durationSec = durationSec
                )
                if (processed.isNotEmpty()) {
                    _lyricsState.value = processed
                    _error.value = null
                } else {
                    _lyricsState.value = emptyList()
                    _error.value = context.getString(R.string.lyrics_error_search_lrclib)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "findLyricsByName exception", e)
                _lyricsState.value = emptyList()
                _error.value = context.getString(
                    R.string.lyrics_error_load_lrclib,
                    e.localizedMessage ?: context.getString(R.string.error_network)
                )
            } finally {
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
            Log.d(
                TAG,
                "findLyricsSmart started: artist='$artist', title='$title', duration=$duration"
            )
            try {
                val processed = searchTracks(
                    track = title,
                    artist = artist,
                    durationSec = duration?.toLong()
                )
                if (processed.isNotEmpty()) {
                    _lyricsState.value = processed
                    _error.value = null
                } else {
                    _lyricsState.value = emptyList()
                    _error.value = context.getString(R.string.lyrics_error_search_lrclib)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "findLyricsSmart exception", e)
                _lyricsState.value = emptyList()
                _error.value = context.getString(
                    R.string.lyrics_error_load_lrclib,
                    e.localizedMessage ?: context.getString(R.string.error_network)
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun searchTracks(
        track: String? = null,
        artist: String? = null,
        durationSec: Long? = null,
        query: String? = null
    ): List<LRCLibTrack> {
        return lrcLibRepository.search(
            track = track,
            artist = artist,
            durationSec = durationSec,
            query = query,
            limit = SEARCH_LIMIT
        ).getOrElse { throw it }
            .map { processTrackLyrics(it) }
            .filter { it.hasPlain }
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

    private companion object {
        const val TAG = "LYRYXLOGGING"
        const val SEARCH_LIMIT = 30
    }
}
