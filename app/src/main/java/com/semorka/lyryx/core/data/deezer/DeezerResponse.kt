package com.semorka.lyryx.core.data.deezer

import kotlinx.serialization.Serializable

@Serializable
data class DeezerResponse(
    val data: List<DeezerTrack>,
    val total: Int,
    val next: String? = null
)
