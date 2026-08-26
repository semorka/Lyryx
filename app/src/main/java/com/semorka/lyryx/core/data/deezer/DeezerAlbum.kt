package com.semorka.lyryx.core.data.deezer

import kotlinx.serialization.Serializable

@Serializable
data class DeezerAlbum(
    val id: Long,
    val title: String,
    val cover: String,
    val cover_small: String? = null,
    val cover_medium: String? = null,
    val cover_big: String? = null,
    val cover_xl: String? = null,
    val md5_image: String? = null,
    val tracklist: String? = null,
    val type: String = "album"
)
