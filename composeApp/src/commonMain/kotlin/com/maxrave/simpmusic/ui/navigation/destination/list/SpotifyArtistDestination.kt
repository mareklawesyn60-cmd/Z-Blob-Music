package com.maxrave.simpmusic.ui.navigation.destination.list

import kotlinx.serialization.Serializable

/** Spotify-style artist profile (Deezer data), opened by artist name. */
@Serializable
data class SpotifyArtistDestination(
    val artistName: String,
)

/** One Deezer/Apple catalog album (id negative for Apple-only), opened from the artist page. */
@Serializable
data class CatalogAlbumDestination(
    val albumId: Long,
    val artistName: String,
    val title: String,
    val coverUrl: String? = null,
    val year: String? = null,
    /** "album" / "single" / "ep" / "compile" as the catalog labels it. */
    val recordType: String? = null,
)

/** Full catalog (Deezer + Apple) Singles/Albums grid for an artist, like the YT "More" grid. */
@Serializable
data class CatalogMoreAlbumsDestination(
    val artistName: String,
    /** MoreAlbumsDestination.ALBUM_TYPE or SINGLE_TYPE. */
    val type: String,
)
