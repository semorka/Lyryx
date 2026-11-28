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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.semorka.lyryx.R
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
    onBack: () -> Unit = {},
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

    val trackSummary = session?.track?.let { "${it.title} — ${it.artistName}" }

    WaitingContentUI(
        alignStatus = alignStatus,
        error = error,
        isStarted = isStarted,
        trackSummary = trackSummary,
        onBack = onBack,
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
    modifier: Modifier = Modifier,
    trackSummary: String? = null,
    onBack: () -> Unit = {}
) {
    var separateVocals by remember { mutableStateOf(true) }
    var includeParenthesized by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (!isStarted) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.action_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.align_options_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!trackSummary.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = trackSummary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.align_separate_vocals),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.align_separate_vocals_desc),
                                    style = MaterialTheme.typography.bodyMedium,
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
                            modifier = Modifier.padding(vertical = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.align_parenthesized),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.align_parenthesized_desc),
                                    style = MaterialTheme.typography.bodyMedium,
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
            }

            Button(
                onClick = { onStartAlignment(separateVocals, includeParenthesized) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .height(56.dp)
            ) {
                Text(
                    text = stringResource(R.string.align_start),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else if (error != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = onReset,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.align_change_options),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))

                    val (statusText, progress) = when (alignStatus) {
                        ALignStatus.Uploading -> stringResource(R.string.align_status_uploading) to 0.2f
                        ALignStatus.Queued -> stringResource(R.string.align_status_queued) to 0.4f
                        ALignStatus.SeparatingVocals -> stringResource(R.string.align_status_separating) to 0.65f
                        ALignStatus.Aligning -> stringResource(R.string.align_status_aligning) to 0.85f
                        ALignStatus.Completed -> stringResource(R.string.align_status_completed) to 1.0f
                    }

                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Параметры выравнивания")
@Composable
fun WaitingContentOptionsPreview() {
    LyryxTheme(darkTheme = true) {
        WaitingContentUI(
            alignStatus = ALignStatus.Uploading,
            error = null,
            isStarted = false,
            trackSummary = "Blinding Lights — The Weeknd",
            onStartAlignment = { _, _ -> },
            onReset = {}
        )
    }
}

@Preview(showBackground = true, name = "Процесс выравнивания")
@Composable
fun WaitingContentLoadingPreview() {
    LyryxTheme(darkTheme = true) {
        WaitingContentUI(
            alignStatus = ALignStatus.SeparatingVocals,
            error = null,
            isStarted = true,
            onStartAlignment = { _, _ -> },
            onReset = {}
        )
    }
}
