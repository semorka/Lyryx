package com.semorka.lyryx.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.semorka.lyryx.core.audio.TrackSessionViewModel
import com.semorka.lyryx.features.loadtrack.presentation.LoadTrackScreen
import com.semorka.lyryx.features.lyricsLoading.presentation.LyricsLoadingScreen
import com.semorka.lyryx.features.lyrics.presentation.LyricsScreen
import com.semorka.lyryx.features.lyricsSearch.presentation.LyricsSearchScreen
import com.semorka.lyryx.features.lyricsSearch.presentation.LyricsSearchViewModel
import com.semorka.lyryx.features.trackSearch.presentation.SearchScreen
import com.semorka.lyryx.features.trackSearch.presentation.WordLyricsViewModel
import com.semorka.lyryx.features.waiting.WaitingScreen

@Composable fun AppNavigation(
    navViewModel: NavigationViewModel = hiltViewModel(),
){
    val backStack by navViewModel.backStack.collectAsStateWithLifecycle()

    val wordsVm: WordLyricsViewModel = hiltViewModel()
    val musicVm: TrackSessionViewModel = hiltViewModel()
    val lyricsSearchVm: LyricsSearchViewModel = hiltViewModel()

    NavDisplay(
        backStack = backStack,
        onBack = { navViewModel.onBack() },
        entryProvider = { key ->
            when (key) {
                Destination.LoadTrack -> NavEntry(key) {
                    LoadTrackScreen(
                        onFileSelected = { uri ->
                            musicVm.onFileSelected(uri)
                            navViewModel.navigateTo(Destination.SearchFlow.TrackSearch)
                        }
                    )
                }
                Destination.SearchFlow.TrackSearch -> NavEntry(key) {
                    SearchScreen(
                        wordsVm = wordsVm,
                        onBack = { navViewModel.onBack() },
                        onTrackSelected = {
                            val track = musicVm.currentSession.value?.track
                            wordsVm.fetchLyrics(
                                track = track?.title ?: "",
                                artist = track?.artistName ?: "",
                                durationSec = track?.durationSeconds,
                                deezerId = null
                            )
                            navViewModel.navigateTo(Destination.SearchFlow.LyricsLoading)
                        }
                    )
                }
                Destination.SearchFlow.LyricsLoading -> NavEntry(key) {
                    LyricsLoadingScreen(
                        onSuccess = { navViewModel.finishSearchAndOpenPlayer() },
                        onFallback = {
                            val track = musicVm.currentSession.value?.track
                            if (track != null) {
                                lyricsSearchVm.findLyricsByName(
                                    artistName = track.artistName,
                                    trackName = track.title,
                                    durationSec = track.durationSeconds
                                )
                            }
                            navViewModel.onBack()
                            navViewModel.navigateTo(Destination.SearchFlow.LyricsSearch)
                        }
                    )
                }
                Destination.SearchFlow.LyricsSearch -> NavEntry(key) {
                    LyricsSearchScreen(
                        lyricsVm = lyricsSearchVm,
                        onLyricsSelected = { navViewModel.navigateTo(Destination.SearchFlow.Waiting) },
                        onWordSyncedSelected = { navViewModel.finishSearchAndOpenPlayer() },
                        onBack = { navViewModel.onBack() }
                    )
                }
                Destination.SearchFlow.Waiting -> NavEntry(key) {
                    WaitingScreen(
                        onWaitingComplete = { navViewModel.finishSearchAndOpenPlayer() },
                        onBack = { navViewModel.onBack() }
                    )
                }
                Destination.Lyrics-> NavEntry(key) {
                    LyricsScreen(onBack = { navViewModel.onBack() })
                }
            }
        }
    )
}