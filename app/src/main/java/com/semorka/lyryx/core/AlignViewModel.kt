package com.semorka.lyryx.core

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semorka.lyryx.R
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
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

@HiltViewModel
class AlignViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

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
        if (_isLoading.value) {
            Log.w("LYRYXLOGGING", "Ignoring duplicate alignment request while another upload is running")
            return
        }
        _isLoading.value = true

        viewModelScope.launch {
            _alignStatus.value = ALignStatus.Uploading
            _error.value = null
            var uploadedPath: String? = null
            var terminalResponseReceived = false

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
                            segments.mapNotNull { line ->
                                val processedText = if (includeParenthesized) {
                                    line.text.trim()
                                } else {
                                    line.text.replace(Regex("\\(.*?\\)|\\[.*?]"), "").replace(Regex("\\s+"), " ").trim()
                                }
                                if (processedText.isBlank()) null else line to processedText
                            }.forEach { (line, text) ->
                                addJsonObject {
                                    put("start", line.lineTimeMillis / 1000.0)
                                    put("text", text)
                                    put("language", "en")
                                }
                            }
                        }
                    }
                )

                var job = createResponse.body<AlignmentJobResponse>()
                while (job.status == "queued" || job.status == "running") {
                    _alignStatus.value = when (job.stage) {
                        "separating_vocals" -> ALignStatus.SeparatingVocals
                        "aligning" -> ALignStatus.Aligning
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

                terminalResponseReceived = job.status == "completed" || job.status == "failed"
                Log.d("LYRYXLOGGING", "Alignment terminal response received: status=${job.status}, path=${path}")

                if (job.status != "completed") {
                    error(job.error ?: job.message.ifBlank { context.getString(R.string.align_error_failed) })
                }
                val result = job.result
                    ?: error(job.error ?: job.message.ifBlank { context.getString(R.string.align_error_failed) })

                _alignStatus.value = ALignStatus.Completed
                _alignment.value = result
                onSuccess(result)
            } catch (e: Exception) {
                val message = e.message ?: context.getString(R.string.align_error_generic)
                _error.value = message
                Log.e("LYRYXLOGGING", "Alignment error", e)
            } finally {
                if (terminalResponseReceived) {
                    uploadedPath?.let { deleteAudio(it) }
                } else if (uploadedPath != null) {
                    Log.w(
                        "LYRYXLOGGING",
                        "Keeping uploaded audio because no terminal response was received: path=$uploadedPath"
                    )
                }
                _isLoading.value = false
            }
        }
    }

    private suspend fun uploadAudio(context: Context, uri: Uri, userId: String): String {
        val path = "$userId/${UUID.randomUUID()}.mp3"
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error(context.getString(R.string.align_error_read_audio))
        supabase.storage.from("audio").upload(path, bytes) {
            upsert = false
            contentType = ContentType.Audio.MPEG
        }
        return path
    }

    private suspend fun deleteAudio(path: String) {
        if (path.isBlank()) {
            Log.w("LYRYXLOGGING", "Skipping audio deletion because the storage path is blank")
            return
        }

        Log.d("LYRYXLOGGING", "Deleting uploaded audio from bucket=audio, path=$path")
        try {
            supabase.storage.from("audio").delete(path)
            Log.d("LYRYXLOGGING", "Uploaded audio deletion request completed: path=$path")

            delay(1000.milliseconds)

            val parent = path.substringBeforeLast("/", "")
            val fileName = path.substringAfterLast("/")
            val exists = supabase.storage
                .from("audio")
                .list(parent)
                .any { it.name == fileName }

            Log.d(
                "LYRYXLOGGING",
                "Delete check: path=$path exists=$exists"
            )

            logAllAudioFiles()
        } catch (e: Exception) {
            Log.e("LYRYXLOGGING", "Failed to delete uploaded audio: bucket=audio, path=$path", e)
        }
    }

    private suspend fun logAllAudioFiles() {
        Log.d("LYRYXLOGGING", "Audio bucket listing started")
        logAudioFolder("")
        Log.d("LYRYXLOGGING", "Audio bucket listing finished")
    }

    private suspend fun logAudioFolder(folder: String) {
        val entries = supabase.storage.from("audio").list(folder)
        for (entry in entries) {
            val entryPath = if (folder.isBlank()) entry.name else "\$folder/\${entry.name}"
            if (entry.id == null) logAudioFolder(entryPath)
            else Log.d("LYRYXLOGGING", "Audio bucket file: \$entryPath")
        }
    }
}