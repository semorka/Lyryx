package com.semorka.lyryx.core.audio

import android.net.Uri
import com.semorka.lyryx.core.domain.model.Track
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment

data class ActiveTrackSession(
    val audioUri: Uri,
    val track: Track? = null,
    val lyricsSegments: List<LyricSegment> = emptyList()
)