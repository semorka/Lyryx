package com.semorka.lyryx.features.waiting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.semorka.lyryx.core.ALignStatus
import com.semorka.lyryx.core.AlignViewModel
import com.semorka.lyryx.core.audio.TrackSessionViewModel
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import com.semorka.lyryx.core.net.word_lyrics.WordSegment
import com.semorka.lyryx.core.theme.LyryxTheme
import com.semorka.lyryx.features.lyricsSearch.presentation.LyricsSearchViewModel

@Composable
fun WaitingContent(
    onWaitingComplete: () -> Unit,
    musicVm: TrackSessionViewModel = hiltViewModel(),
    alignVm: AlignViewModel = hiltViewModel(),
    lyricsVm: LyricsSearchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val session by musicVm.currentSession.collectAsStateWithLifecycle()
    val alignStatus by alignVm.alignStatus.collectAsStateWithLifecycle()
    val error by alignVm.error.collectAsStateWithLifecycle()

    var isStarted by remember { mutableStateOf(false) }

    fun startAlignment(separateVocals: Boolean, includeParenthesized: Boolean) {
        val currentSession = session ?: return
        isStarted = true

        alignVm.alignTrack(
            uri = currentSession.audioUri,
            context = context,
            segments = currentSession.lyricsSegments,
            separateVocals = separateVocals,
            includeParenthesized = includeParenthesized,
            onSuccess = { response ->
                val newSegments = response.segments.map { segment ->
                    val lineMs = ((segment.start ?: 0.0) * 1000).toLong()
                    val wordSegments = segment.words.map { word ->
                        WordSegment(
                            timeMillis = (word.start * 1000).toLong(),
                            word = word.word
                        )
                    }
                    LyricSegment(
                        lineTimeMillis = lineMs,
                        text = segment.text ?: "",
                        words = wordSegments
                    )
                }
                musicVm.updateSegments(newSegments)
                onWaitingComplete()
            }
        )
    }

    WaitingContentUI(
        alignStatus = alignStatus,
        error = error,
        isStarted = isStarted,
        onStartAlignment = { separateVocals, includeParenthesized ->
            startAlignment(separateVocals, includeParenthesized)
        },
        onReset = {
            isStarted = false
        }
    )
}

@Composable
fun WaitingContentUI(
    alignStatus: ALignStatus,
    error: String?,
    isStarted: Boolean,
    onStartAlignment: (separateVocals: Boolean, includeParenthesized: Boolean) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var separateVocals by remember { mutableStateOf(true) }
    var includeParenthesized by remember { mutableStateOf(true) }

    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            if (!isStarted) {
                Text(
                    text = "Параметры выравнивания",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Разделение вокала",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Обработка занимает заметно больше времени, но качество выравнивания будет выше",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = separateVocals,
                                onCheckedChange = { separateVocals = it }
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Текст в скобках",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Включает бэк-вокал и фразы в скобках. Точность может снизиться, и некоторые слова могут не обработаться",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = includeParenthesized,
                                onCheckedChange = { includeParenthesized = it }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { onStartAlignment(separateVocals, includeParenthesized) },
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    Text(
                        text = "Запустить выравнивание",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else if (error != null) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedButton(onClick = onReset) {
                    Text("Изменить параметры и повторить")
                }
            } else {
                CircularProgressIndicator()

                Spacer(modifier = Modifier.height(20.dp))

                val statusText = when (alignStatus) {
                    ALignStatus.Uploading -> "Загрузка аудио..."
                    ALignStatus.Queued -> "Запрос в очереди..."
                    ALignStatus.SeparatingVocals -> "Разделение вокала..."
                    ALignStatus.Aligning -> "Выравнивание текста..."
                    ALignStatus.Completed -> "Готово!"
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Параметры выравнивания")
@Composable
fun WaitingContentOptionsPreview() {
    LyryxTheme {
        WaitingContentUI(
            alignStatus = ALignStatus.Uploading,
            error = null,
            isStarted = false,
            onStartAlignment = { _, _ -> },
            onReset = {}
        )
    }
}

@Preview(showBackground = true, name = "Процесс выравнивания")
@Composable
fun WaitingContentLoadingPreview() {
    LyryxTheme {
        WaitingContentUI(
            alignStatus = ALignStatus.SeparatingVocals,
            error = null,
            isStarted = true,
            onStartAlignment = { _, _ -> },
            onReset = {}
        )
    }
}
