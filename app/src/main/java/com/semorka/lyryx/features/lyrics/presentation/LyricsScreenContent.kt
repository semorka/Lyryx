package com.semorka.lyryx.features.lyrics.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.semorka.lyryx.R
import com.semorka.lyryx.core.net.word_lyrics.LyricSegment
import com.semorka.lyryx.core.net.word_lyrics.WordSegment
import com.semorka.lyryx.core.presentation.component.ImageUrl
import com.semorka.lyryx.core.theme.LyryxTheme
import com.semorka.lyryx.features.lyrics.presentation.component.AlbumCoverBackground
import com.semorka.lyryx.features.lyrics.presentation.component.CenteredLyricWordView
import com.semorka.lyryx.features.lyrics.presentation.component.PlayPauseButton

@Composable
fun LyricsScreenContent(
    isPlaying: Boolean,
    formattedTime: String,
    formattedDuration: String = "00:00",
    onPlayPause: () -> Unit,
    trackName: String,
    artistName: String,
    currentSegment: LyricSegment?,
    currentTimeProvider: () -> Long,
    cover: String?,
    durationMs: Long = 0L,
    onSeekTo: (Long) -> Unit = {},
    onSeekBy: (Long) -> Unit = {},
    onBack: () -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AlbumCoverBackground(cover = cover)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.action_back),
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                ImageUrl(
                    imageUrl = cover ?: painterResource(id = R.drawable.cover),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = trackName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = artistName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                currentSegment?.let { segment ->
                    CenteredLyricWordView(
                        segment = segment,
                        currentTimeProvider = currentTimeProvider,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (durationMs > 0L) {
                    var isDragging by remember { mutableStateOf(false) }
                    var dragValue by remember { mutableFloatStateOf(0f) }
                    val progress = if (isDragging) {
                        dragValue
                    } else {
                        (currentTimeProvider().toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = progress,
                            onValueChange = {
                                isDragging = true
                                dragValue = it
                            },
                            onValueChangeFinished = {
                                onSeekTo((dragValue * durationMs).toLong())
                                isDragging = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = formattedDuration,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                } else {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable { onSeekBy(-5_000L) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.seek_back_5),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(28.dp))

                    PlayPauseButton(
                        isPlaying = isPlaying,
                        onPlayPause = onPlayPause
                    )

                    Spacer(modifier = Modifier.width(28.dp))

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable { onSeekBy(5_000L) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.seek_forward_5),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun LyricsScreenPreview() {
    LyryxTheme(darkTheme = true) {
        val sampleWords = listOf(
            WordSegment(0L, "Однажды"),
            WordSegment(400L, "вечером"),
            WordSegment(800L, "мы"),
            WordSegment(1200L, "найдём"),
            WordSegment(1600L, "прекрасный"),
            WordSegment(2200L, "пляж")
        )

        val sampleSegment = LyricSegment(
            lineTimeMillis = 0L,
            text = "Однажды вечером мы найдём прекрасный пляж",
            words = sampleWords
        )

        LyricsScreenContent(
            isPlaying = true,
            formattedTime = "00:23",
            formattedDuration = "03:20",
            onPlayPause = {},
            trackName = "Born to be",
            artistName = "Semorka",
            currentSegment = sampleSegment,
            currentTimeProvider = { 1200L },
            cover = null,
            durationMs = 200_000L
        )
    }
}
