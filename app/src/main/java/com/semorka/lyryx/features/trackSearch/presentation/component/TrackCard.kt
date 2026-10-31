package com.semorka.lyryx.features.trackSearch.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.semorka.lyryx.R
import com.semorka.lyryx.core.data.deezer.DeezerAlbum
import com.semorka.lyryx.core.data.deezer.DeezerArtist
import com.semorka.lyryx.core.data.deezer.DeezerTrack
import com.semorka.lyryx.core.theme.LyryxTheme


@Composable
fun TrackCard(
    track: DeezerTrack,
    onTrackClick: (DeezerTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTrackClick(track) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context = LocalContext.current).data(track.album.cover_medium ?: track.album.cover).build(),
            contentDescription = "Album cover",
            modifier = Modifier.size(64.dp),
            placeholder = painterResource(id = R.drawable.cover),
            error = painterResource(id = R.drawable.ic_launcher_background)
        )
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(track.title, fontSize = 24.sp, fontWeight = FontWeight.Medium)
            Text(track.artist.name, fontSize = 20.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TrackCardPreview() {
    LyryxTheme {
        val mockTrack = DeezerTrack(
            id = 12345,
            readable = true,
            title = "Test Track",
            title_short = "Test Track",
            title_version = "",
            isrc = "",
            link = "",
            duration = 180,
            artist = DeezerArtist(
                id = 100,
                name = "Test Artist",
                link = "",
                picture = ""
            ),
            album = DeezerAlbum(
                id = 200,
                title = "Test Album",
                cover = "",
                cover_medium = null
            )
        )
        TrackCard(
            track = mockTrack,
            onTrackClick = {}
        )
    }
}
