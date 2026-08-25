package com.semorka.lyryx.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.semorka.lyryx.core.ui.features.loadtrack.presentation.LoadTrackScreen
import com.semorka.lyryx.core.ui.features.lyrics.presentation.LyricsScreen
import com.semorka.lyryx.core.ui.features.lyricsSearch.presentation.LyricsSearchScreen
import com.semorka.lyryx.core.ui.features.trackSearch.presentation.SearchScreen
import com.semorka.lyryx.core.ui.features.lyricsSearch.LyricsSearchViewModel
import com.semorka.lyryx.core.ui.features.trackSearch.WordLyricsViewModel
import androidx.hilt.navigation.compose.hiltViewModel

@Composable fun AppNavigation(
    navViewModel: NavigationViewModel = hiltViewModel(),
){
    val backStack by navViewModel.backStack.collectAsStateWithLifecycle()

    val wordsVm: WordLyricsViewModel = hiltViewModel()
    val lyricsVm: LyricsSearchViewModel = hiltViewModel()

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
                        lyricsVm = lyricsVm,
                        wordLyricsViewModel = wordsVm,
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