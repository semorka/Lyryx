package com.semorka.lyryx.core.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import com.semorka.lyryx.R

@Composable
fun ImageUrl(
    imageUrl: Any?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    onSuccess: () -> Unit = {}
) {
    if (imageUrl is Painter) {
        Image(
            painter = imageUrl,
            contentDescription = null,
            modifier = modifier,
            contentScale = contentScale
        )
        onSuccess()
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = modifier,
            onSuccess = { onSuccess() },
            contentScale = contentScale
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ImageUrlPreview(modifier: Modifier = Modifier) {
    AsyncImage(
        model = R.drawable.cover,
        contentDescription = null,
        modifier = modifier
    )
}
