package com.semorka.lyryx.core.data.lrclib

import android.util.Log
import com.semorka.lyryx.core.net.supabase.supabase
import io.github.jan.supabase.functions.functions
import io.ktor.client.call.body
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LrcLibRepository @Inject constructor() {

    suspend fun search(
        track: String? = null,
        artist: String? = null,
        album: String? = null,
        durationSec: Long? = null,
        query: String? = null,
        limit: Int = 25,
        requireWordSync: Boolean = false
    ): Result<List<LRCLibTrack>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = LrcLibSearchRequest(
                track = track?.trim()?.takeIf { it.isNotEmpty() },
                artist = artist?.trim()?.takeIf { it.isNotEmpty() },
                album = album?.trim()?.takeIf { it.isNotEmpty() },
                duration = durationSec?.takeIf { it > 0 },
                q = query?.trim()?.takeIf { it.isNotEmpty() },
                limit = limit,
                requireWordSync = requireWordSync.takeIf { it }
            )

            Log.d(TAG, "→ $FUNCTION_NAME request: $request")

            val httpResponse = supabase.functions.invoke(
                function = FUNCTION_NAME,
                body = request
            )

            if (!httpResponse.status.isSuccess()) {
                val rawBody = runCatching { httpResponse.bodyAsText() }.getOrDefault("")
                val serverError = runCatching {
                    json.decodeFromString<LrcLibSearchResponse>(rawBody).error
                }.getOrNull()

                Log.e(
                    TAG,
                    "✗ $FUNCTION_NAME HTTP ${httpResponse.status.value}, body=${rawBody.take(300)}"
                )
                error(serverError ?: "LRCLIB backend error (${httpResponse.status.value})")
            }

            val payload = httpResponse.body<LrcLibSearchResponse>()

            if (payload.error != null && payload.tracks.isEmpty()) {
                error(payload.error)
            }

            Log.d(
                TAG,
                "← $FUNCTION_NAME returned ${payload.tracks.size} tracks " +
                        "(enhanced=${payload.stats?.enhanced ?: 0}, " +
                        "synced=${payload.stats?.synced ?: 0}, " +
                        "plain=${payload.stats?.plain ?: 0})"
            )

            payload.tracks
        }.onFailure { error ->
            Log.e(TAG, "✗ $FUNCTION_NAME failed", error)
        }
    }

    private companion object {
        const val TAG = "LrcLibRepository"
        const val FUNCTION_NAME = "lyrics-lrclib-search"
        val json = Json { ignoreUnknownKeys = true }
    }
}
