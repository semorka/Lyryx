package com.semorka.lyryx.core.data.deezer

import kotlinx.serialization.Serializable

@Serializable
data class DeezerTrack(
    val id: Long,
    val readable: Boolean,
    val title: String,
    val title_short: String? = null,
    val title_version: String? = null,
    val isrc: String? = null,
    val link: String? = null,
    val duration: Int,
    val rank: Int? = null,
    val explicit_lyrics: Boolean? = null,
    val explicit_content_lyrics: Int? = null,
    val explicit_content_cover: Int? = null,
    val preview: String? = null,
    val md5_image: String? = null,
    val artist: DeezerArtist,
    val album: DeezerAlbum,
    val type: String = "track"
)
