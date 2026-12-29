package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.maxrave.domain.data.model.browse.album.Track
import com.maxrave.simpmusic.expect.ui.PlatformBackHandler
import com.maxrave.simpmusic.ui.component.rememberHolderPainter
import com.maxrave.simpmusic.ui.theme.typo
import com.maxrave.simpmusic.utils.DeezerArtist
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.avCoreTitle
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.albums
import simpmusic.composeapp.generated.resources.loading_profile
import simpmusic.composeapp.generated.resources.matching_tracks
import simpmusic.composeapp.generated.resources.play
import simpmusic.composeapp.generated.resources.popular_tracks
import simpmusic.composeapp.generated.resources.profile_not_found
import simpmusic.composeapp.generated.resources.show_all
import simpmusic.composeapp.generated.resources.shuffle_play
import simpmusic.composeapp.generated.resources.singles_eps
import simpmusic.composeapp.generated.resources.track_unavailable
import simpmusic.composeapp.generated.resources.tracks_skipped

/**
 * Full Spotify-style artist profile without a Spotify key: discography, popular tracks and
 * album pages come from the public Deezer API; playing a track matches it to the certain
 * audio version on YouTube Music (see SharedViewModel.matchProfileTrack). Tracks with no
 * certain match stay visible, dimmed, and are skipped when playing a whole album.
 */
@Composable
fun SpotifyArtistScreen(
    artistName: String,
    navController: NavController,
    sharedViewModel: SharedViewModel = koinInject(),
) {
    var artist by remember { mutableStateOf<DeezerArtist.Artist?>(null) }
    var topTracks by remember { mutableStateOf<List<DeezerArtist.Track>>(emptyList()) }
    var albums by remember { mutableStateOf<List<DeezerArtist.Album>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var openAlbum by remember { mutableStateOf<DeezerArtist.Album?>(null) }
    var showAllAlbums by remember { mutableStateOf(false) }
    var showAllSingles by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var matching by remember { mutableStateOf(false) }
    val skippedText = stringResource(Res.string.tracks_skipped)

    LaunchedEffect(artistName) {
        loading = true
        val found = DeezerArtist.findArtist(artistName)
        artist = found
        if (found != null) {
            topTracks = DeezerArtist.topTracks(found.id)
            albums = DeezerArtist.albums(found.id)
        }
        loading = false
    }

    // Match a list of Deezer tracks in order and play the ones that certainly exist.
    fun playTracks(
        tracks: List<DeezerArtist.Track>,
        startAt: Int,
        playlistName: String,
        shuffle: Boolean = false,
    ) {
        if (matching || tracks.isEmpty()) return
        matching = true
        scope.launch {
            // Match four at a time (a 23-track album one-by-one would take a minute),
            // keeping the album order for the queue.
            val results =
                coroutineScope {
                    tracks.chunked(4).flatMap { chunk ->
                        chunk.map { track ->
                            async {
                                sharedViewModel.matchProfileTrack(
                                    artist = track.artistName.ifBlank { artistName },
                                    title = track.title,
                                    durationSec = track.durationSec,
                                    albumTitle = track.albumTitle,
                                    coverUrl = track.coverUrl,
                                )
                            }
                        }.map { it.await() }
                    }
                }
            val matched = mutableListOf<Track>()
            var matchedStart = 0
            results.forEachIndexed { index, yt ->
                if (yt != null) {
                    if (index == startAt) matchedStart = matched.size
                    matched.add(yt)
                }
            }
            matching = false
            if (matched.isEmpty()) {
                sharedViewModel.makeToast(skippedText)
            } else {
                if (matched.size < tracks.size) sharedViewModel.makeToast(skippedText)
                sharedViewModel.playProfileTracks(matched, matchedStart, playlistName, shuffle)
            }
        }
    }

    PlatformBackHandler(enabled = openAlbum != null) { openAlbum = null }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when {
            loading -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(Res.string.loading_profile), style = typo().bodyMedium)
                }
            }
            artist == null -> {
                Text(
                    stringResource(Res.string.profile_not_found),
                    style = typo().titleMedium,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            openAlbum != null -> {
                SpotifyAlbumView(
                    album = openAlbum!!,
                    artistName = artist!!.name,
                    matching = matching,
                    onBack = { openAlbum = null },
                    onPlay = { tracks, startAt, shuffle ->
                        playTracks(tracks, startAt, openAlbum!!.title, shuffle)
                    },
                )
            }
            else -> {
                val profile = artist!!
                val albumList = albums.filter { it.recordType == "album" || it.recordType == "compile" }
                val singles = albums.filter { it.recordType == "single" || it.recordType == "ep" }
                LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                    item {
                        Box {
                            AsyncImage(
                                model = profile.pictureUrl,
                                placeholder = rememberHolderPainter(),
                                error = rememberHolderPainter(),
                                contentDescription = profile.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().aspectRatio(1.2f),
                            )
                            Text(
                                text = profile.name,
                                style = typo().headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier =
                                    Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(20.dp)
                                        .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (topTracks.isNotEmpty()) {
                        item { SectionTitle(stringResource(Res.string.popular_tracks)) }
                        itemsIndexed(topTracks.take(5), key = { _, t -> t.id }) { index, track ->
                            ProfileTrackRow(
                                index = index,
                                track = track,
                                onClick = { playTracks(topTracks.take(5), index, profile.name) },
                            )
                        }
                    }
                    if (albumList.isNotEmpty()) {
                        item {
                            SectionTitle(
                                stringResource(Res.string.albums),
                                showAll = albumList.size > 10 && !showAllAlbums,
                                onShowAll = { showAllAlbums = true },
                            )
                        }
                        item {
                            AlbumRow(
                                albums = if (showAllAlbums) albumList else albumList.take(10),
                                onClick = { openAlbum = it },
                            )
                        }
                    }
                    if (singles.isNotEmpty()) {
                        item {
                            SectionTitle(
                                stringResource(Res.string.singles_eps),
                                showAll = singles.size > 10 && !showAllSingles,
                                onShowAll = { showAllSingles = true },
                            )
                        }
                        item {
                            AlbumRow(
                                albums = if (showAllSingles) singles else singles.take(10),
                                onClick = { openAlbum = it },
                            )
                        }
                    }
                }
            }
        }
        if (matching) {
            Row(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 110.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(Res.string.matching_tracks), style = typo().bodySmall)
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    showAll: Boolean = false,
    onShowAll: () -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = typo().titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (showAll) {
            Text(
                stringResource(Res.string.show_all),
                style = typo().labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onShowAll() }.padding(6.dp),
            )
        }
    }
}

@Composable
private fun AlbumRow(
    albums: List<DeezerArtist.Album>,
    onClick: (DeezerArtist.Album) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(albums, key = { it.id }) { album ->
            Column(modifier = Modifier.width(150.dp).clickable { onClick(album) }) {
                AsyncImage(
                    model = album.coverUrl,
                    placeholder = rememberHolderPainter(),
                    error = rememberHolderPainter(),
                    contentDescription = album.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(150.dp).clip(RoundedCornerShape(10.dp)),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    album.title,
                    style = typo().bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOfNotNull(album.year, album.recordType?.replaceFirstChar { it.uppercase() })
                        .joinToString(" • "),
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProfileTrackRow(
    index: Int,
    track: DeezerArtist.Track,
    unavailable: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .alpha(if (unavailable) 0.45f else 1f)
                .clickable(enabled = !unavailable) { onClick() }
                .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${index + 1}",
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(28.dp),
        )
        AsyncImage(
            model = track.coverUrl,
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            contentDescription = track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(6.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(track.title, style = typo().bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (unavailable) stringResource(Res.string.track_unavailable) else track.artistName,
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            "${track.durationSec / 60}:${(track.durationSec % 60).toString().padStart(2, '0')}",
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SpotifyAlbumView(
    album: DeezerArtist.Album,
    artistName: String,
    matching: Boolean,
    onBack: () -> Unit,
    onPlay: (tracks: List<DeezerArtist.Track>, startAt: Int, shuffle: Boolean) -> Unit,
    onTracksLoaded: (List<DeezerArtist.Track>) -> Unit = {},
) {
    var detail by remember(album.id) { mutableStateOf<DeezerArtist.AlbumDetail?>(null) }
    var detailFailed by remember(album.id) { mutableStateOf(false) }
    LaunchedEffect(album.id) {
        detail = DeezerArtist.albumDetail(album.id)
        detailFailed = detail == null
        detail?.tracks?.takeIf { it.isNotEmpty() }?.let(onTracksLoaded)
    }
    val tracks = detail?.tracks ?: emptyList()

    LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AsyncImage(
                    model = album.coverUrl,
                    placeholder = rememberHolderPainter(),
                    error = rememberHolderPainter(),
                    contentDescription = album.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(240.dp).clip(RoundedCornerShape(12.dp)),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    album.title,
                    style = typo().headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    listOfNotNull(artistName, album.year).joinToString(" • "),
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { onPlay(tracks, 0, false) },
                        enabled = tracks.isNotEmpty() && !matching,
                    ) {
                        Text(stringResource(Res.string.play))
                    }
                    OutlinedButton(
                        onClick = { onPlay(tracks, 0, true) },
                        enabled = tracks.isNotEmpty() && !matching,
                    ) {
                        Text(stringResource(Res.string.shuffle_play))
                    }
                }
            }
        }
        if (detail == null) {
            item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    if (detailFailed) {
                        Text(stringResource(Res.string.profile_not_found), style = typo().bodyMedium)
                    } else {
                        CircularProgressIndicator()
                    }
                }
            }
        }
        itemsIndexed(tracks, key = { index, t -> "${t.id}_$index" }) { index, track ->
            ProfileTrackRow(
                index = index,
                track = track,
                onClick = { onPlay(tracks, index, false) },
            )
        }
    }
}


/**
 * Catalog (Deezer + Apple) album/single page opened from the artist screen's
 * Singles/Albums sections. It renders the very same album page as a YouTube Music
 * album ([AlbumScreen]) fed with catalog data — only the content differs, never the
 * look. Track matches to certain YouTube Music audio are prefetched in the
 * background as soon as the tracklist loads (cached in DataStore by
 * matchProfileTrack) and swapped into the rows in place, so pressing Play — and
 * every following track — does not wait on a search, exactly like a YouTube Music
 * album. A track with no certain match stays visible, dimmed, and is skipped with
 * a message when the album plays.
 */
@Composable
fun CatalogAlbumScreen(
    albumId: Long,
    artistName: String,
    title: String,
    coverUrl: String?,
    year: String?,
    navController: NavController,
    recordType: String? = null,
    sharedViewModel: SharedViewModel = koinInject(),
    albumViewModel: com.maxrave.simpmusic.viewModel.AlbumViewModel =
        org.koin.compose.viewmodel.koinViewModel(),
) {
    val browseId = "catalog:$albumId"
    val notFoundText = stringResource(Res.string.profile_not_found)

    LaunchedEffect(albumId) {
        // Header first, like the YouTube Music album page: cover, title, artist, year
        // are known before the tracklist arrives.
        albumViewModel.setCatalogAlbum(
            browseId = browseId,
            title = title,
            artistName = artistName,
            year = year,
            thumbnail = coverUrl,
            recordType = recordType,
            tracks = emptyList(),
            matching = true,
        )
        val album =
            DeezerArtist.Album(
                id = albumId,
                title = title,
                coverUrl = coverUrl,
                releaseDate = year,
                recordType = recordType ?: "album",
                appleId = if (albumId < 0) -albumId else null,
            )
        val detail = DeezerArtist.albumDetail(album.id)
        if (detail == null || detail.tracks.isEmpty()) {
            sharedViewModel.makeToast(notFoundText)
            navController.navigateUp()
            return@LaunchedEffect
        }
        val catalogTracks = detail.tracks
        // Catalog rows first (dimmed placeholders), then each certain YouTube Music
        // match replaces its placeholder in place as prefetching resolves it.
        val rows = catalogTracks.mapIndexed { index, track -> catalogPlaceholderTrack(albumId, index, track, title, artistName) }.toMutableList()
        albumViewModel.updateCatalogTracks(rows.toList(), matching = true)
        // The same album on YouTube Music first: its own ATV tracks include songs
        // song search never surfaces (Telephone, Alejandro). Whatever it does not
        // cover falls through to the per-track tiered match below.
        val ytAlbum = sharedViewModel.ytAlbumTracks(artistName, title)
        if (ytAlbum.isNotEmpty()) {
            catalogTracks.forEachIndexed { index, track ->
                val yt = ytAlbum[avCoreTitle(track.title, track.artistName.ifBlank { artistName })]
                if (yt != null) {
                    rows[index] = yt.copy(
                        album = com.maxrave.domain.data.model.searchResult.songs.Album(id = "", name = title),
                        artists = listOf(
                            com.maxrave.domain.data.model.searchResult.songs.Artist(
                                id = null,
                                name = track.artistName.ifBlank { artistName },
                            ),
                        ),
                        duration = formatTrackDuration(yt.durationSeconds?.takeIf { it > 0 } ?: track.durationSec),
                        durationSeconds = yt.durationSeconds ?: track.durationSec.takeIf { it > 0 },
                        thumbnails = coverUrl?.let {
                            listOf(
                                com.maxrave.domain.data.model.searchResult.songs.Thumbnail(
                                    height = 1000,
                                    url = it,
                                    width = 1000,
                                ),
                            )
                        } ?: yt.thumbnails,
                        title = track.title,
                        isAvailable = true,
                    )
                }
            }
            albumViewModel.updateCatalogTracks(rows.toList(), matching = true)
        }
        catalogTracks.chunked(4).forEachIndexed { chunkIndex, chunk ->
            val matched =
                coroutineScope {
                    chunk.map { track ->
                        async {
                            sharedViewModel.matchProfileTrack(
                                artist = track.artistName.ifBlank { artistName },
                                title = track.title,
                                durationSec = track.durationSec,
                                albumTitle = track.albumTitle ?: title,
                                coverUrl = coverUrl ?: track.coverUrl,
                            )
                        }
                    }.map { it.await() }
                }
            matched.forEachIndexed { offset, yt ->
                if (yt != null && !rows[chunkIndex * 4 + offset].isAvailable) {
                    val index = chunkIndex * 4 + offset
                    val catalogTrack = catalogTracks[index]
                    // Catalog content (title, artist, cover, duration) on the matched
                    // YouTube Music song, so the page and queue read as this album.
                    rows[index] =
                        yt.copy(
                            album =
                                com.maxrave.domain.data.model.searchResult.songs.Album(
                                    id = "",
                                    name = title,
                                ),
                            artists =
                                listOf(
                                    com.maxrave.domain.data.model.searchResult.songs.Artist(
                                        id = null,
                                        name = catalogTrack.artistName.ifBlank { artistName },
                                    ),
                                ),
                            duration = formatTrackDuration(yt.durationSeconds?.takeIf { it > 0 } ?: catalogTrack.durationSec),
                            durationSeconds = yt.durationSeconds ?: catalogTrack.durationSec.takeIf { it > 0 },
                            thumbnails =
                                (coverUrl ?: catalogTrack.coverUrl)?.let {
                                    listOf(
                                        com.maxrave.domain.data.model.searchResult.songs.Thumbnail(
                                            height = 1000,
                                            url = it,
                                            width = 1000,
                                        ),
                                    )
                                } ?: yt.thumbnails,
                            title = catalogTrack.title,
                        )
                }
            }
            albumViewModel.updateCatalogTracks(rows.toList(), matching = true)
        }
        albumViewModel.updateCatalogTracks(rows.toList(), matching = false)
    }

    AlbumScreen(
        browseId = browseId,
        navController = navController,
        viewModel = albumViewModel,
        sharedViewModel = sharedViewModel,
    )
}

private fun formatTrackDuration(durationSec: Int): String? =
    if (durationSec > 0) {
        "${durationSec / 60}:${(durationSec % 60).toString().padStart(2, '0')}"
    } else {
        null
    }

/** Catalog track before/without a certain YouTube Music match: visible, not playable. */
private fun catalogPlaceholderTrack(
    albumId: Long,
    index: Int,
    track: DeezerArtist.Track,
    albumTitle: String,
    artistName: String,
): Track =
    Track(
        album =
            com.maxrave.domain.data.model.searchResult.songs.Album(
                id = "",
                name = albumTitle,
            ),
        artists =
            listOf(
                com.maxrave.domain.data.model.searchResult.songs.Artist(
                    id = null,
                    name = track.artistName.ifBlank { artistName },
                ),
            ),
        duration = formatTrackDuration(track.durationSec),
        durationSeconds = track.durationSec.takeIf { it > 0 },
        isAvailable = false,
        isExplicit = false,
        likeStatus = null,
        thumbnails =
            track.coverUrl?.let {
                listOf(
                    com.maxrave.domain.data.model.searchResult.songs.Thumbnail(
                        height = 1000,
                        url = it,
                        width = 1000,
                    ),
                )
            },
        title = track.title,
        videoId = "catalog-unmatched:$albumId:$index:${track.id}",
        videoType = "MUSIC_VIDEO_TYPE_ATV",
        category = null,
        feedbackTokens = null,
        resultType = null,
    )
