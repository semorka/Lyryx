package com.semorka.lyryx.core.data.lrclib

import kotlinx.serialization.Serializable

@Serializable
data class LrcLibSearchResponse(
    val source: String? = null,
    val query: String? = null,
    val count: Int? = null,
    val tracks: List<LRCLibTrack> = emptyList(),
    val best: LRCLibTrack? = null,
    val stats: LrcLibSearchStats? = null,
    val error: String? = null
)

@Serializable
data class LrcLibSearchStats(
    val enhanced: Int = 0,
    val synced: Int = 0,
    val plain: Int = 0
)
