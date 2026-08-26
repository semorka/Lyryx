package com.semorka.lyryx.features.trackSearch.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.semorka.lyryx.R
import com.semorka.lyryx.core.audio.TrackSessionViewModel
import com.semorka.lyryx.core.domain.model.Track
import com.semorka.lyryx.features.trackSearch.data.AudioMetadataExtractor

@Composable
fun SearchScreen(
    onTrackSelected: () -> Unit,
    wordsVm: WordLyricsViewModel,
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

        if (!isLoading) {
            if (tracks.isNotEmpty()) {
                Text(pluralStringResource(R.plurals.songs_found, tracks.size, tracks.size))
            } else {
                Text(stringResource(R.string.search_nothing))
            }
        } else {
            Text(stringResource(R.string.song_searching))
        }

        LazyColumn {
            items(tracks) { track ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            musicVm.onTrackSelected(
                                Track(
                                    artistName = track.artist.name,
                                    title = track.title,
                                    cover = track.album.cover_medium ?: track.album.cover,
                                    plainLyrics = ""
                                )
                            )
                            wordsVm.fetchLyrics(
                                track = track.title,
                                artist = track.artist.name,
                                durationSec = track.duration.toLong(),
                                deezerId = track.id.toString()
                            )
                            onTrackSelected()
                        }
                ) {
                    AsyncImage(
                        model = track.album.cover_medium ?: track.album.cover,
                        contentDescription = "Album cover",
                        modifier = Modifier.size(64.dp)
                    )
                    Text(track.title)
                }
            }
        }
    }
}