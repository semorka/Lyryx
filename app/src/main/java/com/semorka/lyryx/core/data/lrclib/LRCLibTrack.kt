package com.semorka.lyryx.core.data.lrclib

import kotlinx.serialization.Serializable

@Serializable
data class LRCLibTrack(
    val id: Long? = null,
    val trackName: String = "",
    val artistName: String = "",
    val albumName: String? = null,
    val duration: Double = 0.0,
    val instrumental: Boolean? = null,
    val hasWordSync: Boolean = false,
    val plainLyrics: String? = null,
    val syncedLyrics: String? = null,
) {
    val hasSynced: Boolean get() = !syncedLyrics.isNullOrBlank()
    val hasPlain: Boolean get() = !plainLyrics.isNullOrBlank()

    val isWordSynced: Boolean
        get() = hasSynced && (hasWordSync || WORD_TAG_REGEX.containsMatchIn(syncedLyrics!!))

    val parsedSegments: List<LineLyricsSegment>
        get() = LyricsParser.parseAndSplitLyrics(syncedLyrics ?: plainLyrics ?: "")

    val isActuallySynced: Boolean
        get() = parsedSegments.any { it.timeMillis > 0L }

    companion object {
        private val WORD_TAG_REGEX = Regex("<\\d{2}:\\d{2}\\.\\d{2,3}>")
    }
}