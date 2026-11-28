package com.semorka.lyryx.core.domain.model

import com.semorka.lyryx.core.data.lrclib.LineLyricsSegment

data class Track(
    val artistName: String,
    val title: String,
    val plainLyrics: String,
    val cover: String,
    val syncedSegments: List<LineLyricsSegment> = emptyList(),
    val durationSeconds: Long? = null,
)
