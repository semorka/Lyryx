package com.semorka.lyryx.features.trackSearch.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.semorka.lyryx.R
import com.semorka.lyryx.core.data.deezer.DeezerAlbum
import com.semorka.lyryx.core.data.deezer.DeezerArtist
import com.semorka.lyryx.core.data.deezer.DeezerTrack
import com.semorka.lyryx.core.theme.LyryxTheme
import java.util.Locale

@Composable
fun TrackCard(
    track: DeezerTrack,
    onTrackClick: (DeezerTrack) -> Unit,
    modifier: Modifier = Modifier
) {
    val minutes = track.duration / 60
    val seconds = track.duration % 60
    val formattedDuration = String.format(Locale.ROOT, "%d:%02d", minutes, seconds)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onTrackClick(track) },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context = LocalContext.current)
                    .data(track.album.cover_medium ?: track.album.cover)
                    .build(),
                contentDescription = stringResource(R.string.cd_album_cover),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp)),
                placeholder = painterResource(id = R.drawable.cover),
                error = painterResource(id = R.drawable.ic_launcher_background)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = track.artist.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = formattedDuration,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TrackCardPreview() {
    LyryxTheme(darkTheme = true) {
        val mockTrack = DeezerTrack(
            id = 12345,
            readable = true,
            title = "Blinding Lights",
            title_short = "Blinding Lights",
            title_version = "",
            isrc = "",
            link = "",
            duration = 200,
            artist = DeezerArtist(
                id = 100,
                name = "The Weeknd",
                link = "",
                picture = ""
            ),
            album = DeezerAlbum(
                id = 200,
                title = "After Hours",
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
