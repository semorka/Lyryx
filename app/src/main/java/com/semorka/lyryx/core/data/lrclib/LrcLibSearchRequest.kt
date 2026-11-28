package com.semorka.lyryx.core.data.lrclib

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LrcLibSearchRequest(
    val track: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val duration: Long? = null,
    val q: String? = null,
    val limit: Int? = null,
    @SerialName("require_word_sync")
    val requireWordSync: Boolean? = null
)
