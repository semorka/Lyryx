package com.semorka.lyryx.core

import kotlinx.serialization.Serializable

@Serializable
data class AlignResponse(
    val duration: Double? = null,
    val segments: List<AlignedSegment> = emptyList(),
    val warnings: List<String> = emptyList(),

    val detail: String? = null,

    val error: String? = null,
)

@Serializable
data class AlignedSegment(
    val index: Int? = null,
    val start: Double? = null,
    val end: Double? = null,
    val text: String? = null,
    val language: String? = null,
    val words: List<AlignedWord> = emptyList(),
    val warnings: List<String> = emptyList(),
)

@Serializable
data class AlignedWord(
    val word: String,
    val start: Double,
    val end: Double,
)
@Serializable
data class AlignmentJobResponse(
    val job_id: String,
    val status: String,
    val stage: String,
    val progress: Int = 0,
    val message: String = "",
    val result: AlignResponse? = null,
    val error: String? = null,
)
