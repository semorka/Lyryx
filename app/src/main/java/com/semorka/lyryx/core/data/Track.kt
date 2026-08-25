package com.semorka.lyryx.core.data

import com.semorka.lyryx.core.ui.features.lyricsSearch.LyricSegment

data class Track(
    val artistName: String,
    val title: String,
    val plainLyrics: String,
    val cover: String,
    val syncedSegments: List<LyricSegment> = emptyList(),
)