package com.semorka.lyryx.features.trackSearch.presentation

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
    onBack: () -> Unit = {},
    lyricsVm: LyricsSearchViewModel = hiltViewModel(),
    deezerVm: TrackSearchViewModel = viewModel(),
    musicVm: TrackSessionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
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

    fun triggerSearch() {
        focusManager.clearFocus()
        val query = "$artistNameSearch $songNameSearch".trim()
        if (query.isNotBlank()) {
            deezerVm.findTrack(query)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.search_track_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = songNameSearch,
                onValueChange = { songNameSearch = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                label = { Text(stringResource(R.string.name)) },
                trailingIcon = {
                    if (songNameSearch.isNotEmpty()) {
                        IconButton(onClick = { songNameSearch = "" }) {
                            Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.action_clear))
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            OutlinedTextField(
                value = artistNameSearch,
                onValueChange = { artistNameSearch = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                label = { Text(stringResource(R.string.artist)) },
                trailingIcon = {
                    if (artistNameSearch.isNotEmpty()) {
                        IconButton(onClick = { artistNameSearch = "" }) {
                            Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.action_clear))
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { triggerSearch() })
            )

            Button(
                onClick = { triggerSearch() },
                enabled = !isLoading && (songNameSearch.isNotBlank() || artistNameSearch.isNotBlank()),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.search),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        SearchResults(
            tracks = tracks,
            isLoading = isLoading,
            onTrackClick = { clickedTrack ->
                wordsVm.resetResult()
                musicVm.onTrackSelected(
                    Track(
                        artistName = clickedTrack.artist.name,
                        title = clickedTrack.title,
                        cover = clickedTrack.album.cover_medium ?: clickedTrack.album.cover,
                        plainLyrics = "",
                        durationSeconds = clickedTrack.duration.toLong()
                    )
                )
                onTrackSelected()
            },
            modifier = Modifier.weight(1f)
        )
    }
}
