package com.semorka.lyryx.core

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semorka.lyryx.core.net.supabase.supabase
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.storage.storage
import io.ktor.client.call.body
import io.ktor.http.ContentType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

enum class ALignStatus {
    Uploading,
    Queued,
    SeparatingVocals,
    Aligning,
    Completed,
}

class AlignViewModel : ViewModel() {

    private val _alignStatus = MutableStateFlow(ALignStatus.Uploading)
    val alignStatus = _alignStatus.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _alignment = MutableStateFlow<AlignResponse?>(null)
    val alignment = _alignment.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun alignTrack(
        uri: Uri,
        context: Context,
        segments: List<LyricSegment>,
        onSuccess: (AlignResponse) -> Unit,
        separateVocals: Boolean = true,
        includeParenthesized: Boolean = true
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _alignStatus.value = ALignStatus.Uploading
            _error.value = null
            var uploadedPath: String? = null

            try {
                if (supabase.auth.currentSessionOrNull() == null) {
                    supabase.auth.signInAnonymously()
                }
                val userId = supabase.auth.currentUserOrNull()?.id ?: error("Supabase user session is missing")
                val path = uploadAudio(context, uri, userId)
                Log.d("LYRYXLOGGING", "userId=$userId, path=$path")
                uploadedPath = path
                _alignStatus.value = ALignStatus.Queued

                val createResponse = supabase.functions.invoke(
                    function = "forced-alignment",
                    body = buildJsonObject {
                        put("action", "create")
                        put("path", path)
                        put("language", "en")
                        put("separate_vocals", separateVocals)
                        put("include_parenthesized", includeParenthesized)
                        putJsonArray("segments") {
                            segments.filter { it.text.isNotBlank() }.forEach { line ->
                                addJsonObject {
                                    put("start", line.lineTimeMillis / 1000.0)
                                    put("text", line.text.trim())
                                    put("language", "en")
                                }
                            }
                        }
                    }
                )

                var job = createResponse.body<AlignmentJobResponse>()
                while (job.status == "queued" || job.status == "running") {
                    _alignStatus.value = when {
                        job.stage == "separating_vocals" -> ALignStatus.SeparatingVocals
                        job.stage == "aligning" -> ALignStatus.Aligning
                        else -> ALignStatus.Queued
                    }
                    delay(2000.milliseconds)
                    job = supabase.functions.invoke(
                        function = "forced-alignment",
                        body = buildJsonObject {
                            put("action", "status")
                            put("job_id", job.job_id)
                        }
                    ).body()
                }

                if (job.status != "completed") {
                    error(job.error ?: job.message.ifBlank { "Выравнивание не выполнено" })
                }
                val result = job.result
                    ?: error(job.error ?: job.message.ifBlank { "Выравнивание не выполнено" })

                _alignStatus.value = ALignStatus.Completed
                _alignment.value = result
                onSuccess(result)
            } catch (e: Exception) {
                val message = e.message ?: "Не удалось выполнить выравнивание"
                _error.value = message
                Log.e("LYRYXLOGGING", "Alignment error", e)
            } finally {
                uploadedPath?.let { deleteAudio(it) }
                _isLoading.value = false
            }
        }
    }

    private suspend fun uploadAudio(context: Context, uri: Uri, userId: String): String {
        val path = "$userId/${UUID.randomUUID()}.mp3"
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Не удалось прочитать аудиофайл")
        supabase.storage.from("audio").upload(path, bytes) {
            upsert = false
            contentType = ContentType.Audio.MPEG
        }
        return path
    }

    private suspend fun deleteAudio(path: String) {
        try {
            supabase.storage.from("audio").delete(path)
        } catch (e: Exception) {
            Log.e("LYRYXLOGGING", "Failed to delete uploaded audio: $path", e)
        }
    }
}







