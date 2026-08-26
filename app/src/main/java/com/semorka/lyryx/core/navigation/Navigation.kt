package com.semorka.lyryx.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.semorka.lyryx.features.loadtrack.presentation.LoadTrackScreen
import com.semorka.lyryx.features.lyrics.presentation.LyricsScreen
import com.semorka.lyryx.features.lyricsSearch.presentation.LyricsSearchScreen
import com.semorka.lyryx.features.trackSearch.presentation.SearchScreen
import com.semorka.lyryx.features.trackSearch.presentation.WordLyricsViewModel
import androidx.hilt.navigation.compose.hiltViewModel

@Composable fun AppNavigation(
    navViewModel: NavigationViewModel = hiltViewModel(),
){
    val backStack by navViewModel.backStack.collectAsStateWithLifecycle()

    val wordsVm: WordLyricsViewModel = hiltViewModel()

    NavDisplay(
        backStack = backStack,
        onBack = { navViewModel.onBack() },
        entryProvider = { key ->
            when (key) {
                Destination.LoadTrack -> NavEntry(key) {
                    LoadTrackScreen { navViewModel.navigateTo(Destination.SearchFlow.TrackSearch) }
                }
                Destination.SearchFlow.TrackSearch -> NavEntry(key) {
                    SearchScreen(
                        wordsVm = wordsVm,
                        onTrackSelected = { navViewModel.navigateTo(Destination.SearchFlow.LyricsSearch)}
                    )
                }
                Destination.SearchFlow.LyricsSearch -> NavEntry(key) {
                    LyricsSearchScreen(
                        wordsVm = wordsVm,
                        onLyricsSelected = { navViewModel.finishSearchAndOpenPlayer() }
                    )
                }
                Destination.Lyrics-> NavEntry(key) {
                    LyricsScreen()
                }
            }
        }
    )
}