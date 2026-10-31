package com.semorka.lyryx.features.waiting

import androidx.compose.runtime.Composable

@Composable
fun WaitingScreen(
    onWaitingComplete: () -> Unit
) {
    WaitingContent(onWaitingComplete = onWaitingComplete)
}