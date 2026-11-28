package com.semorka.lyryx.features.lyrics.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.semorka.lyryx.R
import com.semorka.lyryx.core.theme.LyryxTheme

@Composable
fun PlayPauseButton(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play

    IconButton(
        onClick = onPlayPause,
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = stringResource(
                if (isPlaying) R.string.action_pause else R.string.action_play
            ),
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .padding(16.dp)
                .size(32.dp)
        )
    }
}

@Preview
@Composable
private fun PlayPauseButtonPreview() {
    LyryxTheme(darkTheme = true) {
        var isPlaying by remember { mutableStateOf(false) }
        PlayPauseButton(isPlaying, { isPlaying = !isPlaying })
    }
}
