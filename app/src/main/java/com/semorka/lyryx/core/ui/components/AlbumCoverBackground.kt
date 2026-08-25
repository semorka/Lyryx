package com.semorka.lyryx.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.semorka.lyryx.R
import com.semorka.lyryx.core.ui.theme.LyryxTheme
import com.skydoves.cloudy.cloudy

@Composable
fun AlbumCoverBackgroundContent(
    painter: Painter,
    isLoaded: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize().cloudy(50),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isLoaded) Modifier.cloudy(5) else Modifier)
            )

            if (isLoaded) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
                )
            }
        }
    }
}

@Composable
fun AlbumCoverBackground(
    cover: String?
) {
    var isLoaded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize().cloudy(50),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            ImageUrl(
                imageUrl = cover,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isLoaded) Modifier.cloudy(5) else Modifier),
                onSuccess = { isLoaded = true }
            )

            if (isLoaded) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlbumCoverBackgroundPreview() {
    LyryxTheme {
        AlbumCoverBackgroundContent(
            painter = painterResource(id = R.drawable.cover),
            isLoaded = true
        )
    }
}