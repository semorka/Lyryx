package com.semorka.lyryx.features.lyrics.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import com.semorka.lyryx.R
import com.semorka.lyryx.core.presentation.component.ImageUrl
import com.semorka.lyryx.core.theme.LyryxTheme
import com.skydoves.cloudy.cloudy

@Composable
fun AlbumCoverBackground(
    modifier: Modifier = Modifier,
    cover: Any?
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            ImageUrl(
                imageUrl = cover,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlbumCoverBackgroundPreview() {
    LyryxTheme {
        AlbumCoverBackground(
            cover = painterResource(id = R.drawable.cover)
        )
    }
}