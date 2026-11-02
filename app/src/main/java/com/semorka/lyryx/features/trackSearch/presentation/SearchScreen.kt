package com.semorka.lyryx.features.trackSearch.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.semorka.lyryx.R
import com.semorka.lyryx.core.audio.TrackSessionViewModel
import com.semorka.lyryx.core.domain.model.Track
import com.semorka.lyryx.features.lyricsSearch.presentation.LyricsSearchViewModel
import com.semorka.lyryx.features.trackSearch.data.AudioMetadataExtractor
import com.semorka.lyryx.features.trackSearch.presentation.component.SearchResults

@Composable
fun SearchScreen(
    onTrackSelected: () -> Unit,
    wordsVm: WordLyricsViewModel,
    lyricsVm: LyricsSearchViewModel = hiltViewModel(),
    deezerVm: TrackSearchViewModel = viewModel(),
    musicVm: TrackSessionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var songNameSearch by remember { mutableStateOf("") }
    var artistNameSearch by remember { mutableStateOf("") }

    val tracks by deezerVm.trackState.collectAsStateWithLifecycle()
    val isLoading by deezerVm.isLoading.collectAsStateWithLifecycle()

    val session by musicVm.currentSession.collectAsStateWithLifecycle()

    LaunchedEffect(session?.audioUri) {
        session?.audioUri?.let { uri ->
            val info = AudioMetadataExtractor.extractInfo(context, uri)
            songNameSearch = info.title
            artistNameSearch = info.artist

            if (info.artist.isNotBlank() || info.title.isNotBlank()) {
                deezerVm.findTrack("${info.artist} ${info.title}".trim())
            }
        }
    }

    Column(
        Modifier.padding(16.dp).fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.search_tracks_deezer),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = songNameSearch,
                onValueChange = { songNameSearch = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.name)) }
            )
            OutlinedTextField(
                value = artistNameSearch,
                onValueChange = { artistNameSearch = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.artist)) }
            )

            Button(
                onClick = {
                    deezerVm.findTrack("$artistNameSearch $songNameSearch".trim())
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(25),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary)
            ) {
                Text(stringResource(R.string.search), style = MaterialTheme.typography.labelMedium)
            }
        }

        SearchResults(
            tracks = tracks,
            isLoading = isLoading,
            onTrackClick = { clickedTrack ->
                musicVm.onTrackSelected(
                    Track(
                        artistName = clickedTrack.artist.name,
                        title = clickedTrack.title,
                        cover = clickedTrack.album.cover_medium ?: clickedTrack.album.cover,
                        plainLyrics = ""
                    )
                )
                lyricsVm.findLyricsByName(artistName = clickedTrack.artist.name, trackName = clickedTrack.title)
                onTrackSelected()
            }
        )
    }
}
