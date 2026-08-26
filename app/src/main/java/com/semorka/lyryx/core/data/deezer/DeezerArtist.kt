package com.semorka.lyryx.core.data.deezer

import kotlinx.serialization.Serializable

@Serializable
data class DeezerArtist(
    val id: Long,
    val name: String,
    val link: String,
    val picture: String,
    val picture_small: String? = null,
    val picture_medium: String? = null,
    val picture_big: String? = null,
    val picture_xl: String? = null,
    val tracklist: String? = null,
    val type: String = "artist"
)
