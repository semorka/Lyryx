package com.semorka.lyryx.features.lyrics.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.semorka.lyryx.R
import com.semorka.lyryx.core.presentation.component.ImageUrl
import com.semorka.lyryx.core.theme.LyryxTheme

@Composable
fun AlbumCoverBackground(
    modifier: Modifier = Modifier,
    cover: Any?
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF131318))
    ) {
        ImageUrl(
            imageUrl = cover ?: painterResource(id = R.drawable.cover),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 25.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.55f),
                            Color.Black.copy(alpha = 0.38f),
                            Color.Black.copy(alpha = 0.80f)
                        )
                    )
                )
        )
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
