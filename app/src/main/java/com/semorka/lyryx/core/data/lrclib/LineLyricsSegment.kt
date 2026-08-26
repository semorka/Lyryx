package com.semorka.lyryx.core.data.lrclib

import kotlinx.serialization.Serializable

@Serializable
data class LineLyricsSegment(
    val timeMillis: Long,
    val text: String
)