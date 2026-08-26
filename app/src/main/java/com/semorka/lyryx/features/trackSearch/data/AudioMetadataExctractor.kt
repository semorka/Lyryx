package com.semorka.lyryx.features.trackSearch.data

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri

data class ParsedTrackInfo(val artist: String, val title: String)

object AudioMetadataExtractor {

    fun extractInfo(context: Context, uri: Uri): ParsedTrackInfo {
        val meta = runCatching {
            MediaMetadataRetriever().use { retriever ->
                retriever.setDataSource(context, uri)
                val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST).orEmpty()
                val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE).orEmpty()
                ParsedTrackInfo(artist.trim(), title.trim())
            }
        }.getOrNull()

        return if (!meta?.title.isNullOrEmpty() && meta.artist.isNotEmpty()) meta else parseFilename(uri)
    }

    private fun parseFilename(uri: Uri): ParsedTrackInfo {
        val fileName = uri.lastPathSegment?.substringBeforeLast(".") ?: "Unknown"
        val parts = fileName.split(" - ", limit = 2)

        return if (parts.size == 2) {
            ParsedTrackInfo(parts[0].trim(), parts[1].trim())
        } else {
            ParsedTrackInfo("", fileName.trim())
        }
    }
}