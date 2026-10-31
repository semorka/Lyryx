package com.semorka.lyryx.features.trackSearch.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.semorka.lyryx.R
import com.semorka.lyryx.core.data.deezer.DeezerTrack


@Composable
fun SearchResults(
    tracks: List<DeezerTrack>,
    isLoading: Boolean,
    onTrackClick: (DeezerTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isLoading) {
        if (tracks.isNotEmpty()) {
            Text(
                pluralStringResource(R.plurals.songs_found, tracks.size, tracks.size),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(stringResource(R.string.search_nothing))
        }
    } else {
        Text(stringResource(R.string.song_searching))
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tracks) { track ->
            TrackCard(track, onTrackClick = onTrackClick)
        }
    }
}
