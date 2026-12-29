package com.maxrave.simpmusic.utils

import com.maxrave.ktorext.getEngine
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.encodeURLParameter
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Spotify-style artist profile data from the public Deezer API — no key needed.
 * Endpoints: search/artist, artist/{id}/top, artist/{id}/albums, album/{id}.
 * Session-cached; every call is background work with a short timeout.
 */
object DeezerArtist {
    data class Artist(
        val id: Long,
        val name: String,
        val pictureUrl: String?,
        val fans: Long?,
    )

    data class Album(
        val id: Long,
        val title: String,
        val coverUrl: String?,
        val releaseDate: String?,
        /** "album", "single", "ep", "compile"… as Deezer labels it. */
        val recordType: String?,
        /** Apple Music collection id when this entry came from (or was matched in) iTunes. */
        val appleId: Long? = null,
    ) {
        val year: String? get() = releaseDate?.take(4)?.takeIf { it.all(Char::isDigit) }
    }

    data class Track(
        val id: Long,
        val title: String,
        val durationSec: Int,
        val artistName: String,
        val albumTitle: String?,
        val coverUrl: String?,
    )

    data class AlbumDetail(
        val album: Album,
        val artistName: String,
        val tracks: List<Track>,
    )

    private val httpClient by lazy { HttpClient(getEngine()) }
    private val json = Json { ignoreUnknownKeys = true }
    private val cache = mutableMapOf<String, JsonObject?>()

    private suspend fun getJson(url: String): JsonObject? {
        if (cache.containsKey(url)) return cache[url]
        val result =
            withTimeoutOrNull(8000) {
                runCatching {
                    json.parseToJsonElement(httpClient.get(url).bodyAsText()) as? JsonObject
                }.getOrNull()
            }
        if (result != null) cache[url] = result
        return result
    }

    private fun JsonObject.string(field: String): String? =
        runCatching { this[field]?.jsonPrimitive?.content }.getOrNull()

    private fun JsonObject.long(field: String): Long? = string(field)?.toLongOrNull()

    private fun JsonObject.dataArray(): List<JsonObject> =
        (this["data"] as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()

    /** The artist with exactly this (normalized) name, preferring the most fans. */
    suspend fun findArtist(name: String): Artist? {
        val query = name.encodeURLParameter()
        val root = getJson("https://api.deezer.com/search/artist?q=$query&limit=10") ?: return null
        val wanted = SpotifyCoverArt.normalize(name)
        return root.dataArray()
            .mapNotNull { item ->
                val id = item.long("id") ?: return@mapNotNull null
                Artist(
                    id = id,
                    name = item.string("name") ?: return@mapNotNull null,
                    pictureUrl = item.string("picture_xl") ?: item.string("picture_big"),
                    fans = item.long("nb_fan"),
                )
            }.filter { SpotifyCoverArt.normalize(it.name) == wanted }
            .maxByOrNull { it.fans ?: 0L }
    }

    suspend fun topTracks(artistId: Long): List<Track> {
        val root = getJson("https://api.deezer.com/artist/$artistId/top?limit=10") ?: return emptyList()
        return root.dataArray().mapNotNull { it.toTrack() }
    }

    /** Full discography, newest first — albums and singles/EPs alike. */
    suspend fun albums(artistId: Long): List<Album> {
        val all = mutableListOf<JsonObject>()
        var url: String? = "https://api.deezer.com/artist/$artistId/albums?limit=100"
        var pages = 0
        while (url != null && pages < 3) {
            val root = getJson(url) ?: break
            all.addAll(root.dataArray())
            url = root.string("next")
            pages++
        }
        return all
            .mapNotNull { item ->
                val id = item.long("id") ?: return@mapNotNull null
                Album(
                    id = id,
                    title = item.string("title") ?: return@mapNotNull null,
                    coverUrl = item.string("cover_xl") ?: item.string("cover_big"),
                    releaseDate = item.string("release_date"),
                    recordType = item.string("record_type"),
                )
            }.sortedByDescending { it.releaseDate ?: "" }
    }

    suspend fun albumDetail(albumId: Long): AlbumDetail? {
        if (albumId < 0) return appleAlbumDetail(-albumId)
        val root = getJson("https://api.deezer.com/album/$albumId") ?: return null
        val album =
            Album(
                id = root.long("id") ?: albumId,
                title = root.string("title") ?: return null,
                coverUrl = root.string("cover_xl") ?: root.string("cover_big"),
                releaseDate = root.string("release_date"),
                recordType = root.string("record_type"),
            )
        val artistName = (root["artist"] as? JsonObject)?.string("name") ?: ""
        val tracks =
            (root["tracks"] as? JsonObject)?.dataArray()?.mapNotNull { item ->
                item.toTrack()?.copy(albumTitle = album.title, coverUrl = album.coverUrl)
            } ?: emptyList()
        return AlbumDetail(album, artistName, tracks)
    }


    /**
     * Discography closest to Spotify's without a Spotify key: Deezer and Apple Music
     * catalogs merged and deduplicated (normalized title + year), newest first.
     * Empty when neither catalog has a certain artist match — caller falls back to YT.
     */
    suspend fun catalog(artistName: String): List<Album> {
        val deezer =
            findArtist(artistName)?.let { albums(it.id) } ?: emptyList()
        val apple = appleAlbums(artistName)
        if (deezer.isEmpty() && apple.isEmpty()) return emptyList()
        val merged = LinkedHashMap<String, Album>()
        fun key(album: Album) =
            SpotifyCoverArt.normalize(album.title) + "|" + (album.year ?: "")
        for (album in deezer) merged[key(album)] = album
        for (album in apple) {
            val existing = merged[key(album)]
            if (existing == null) {
                merged[key(album)] = album
            } else if (existing.coverUrl == null && album.coverUrl != null) {
                merged[key(album)] = existing.copy(coverUrl = album.coverUrl, appleId = album.appleId)
            }
        }
        return merged.values.sortedByDescending { it.releaseDate ?: "" }
    }

    private suspend fun appleAlbums(artistName: String): List<Album> {
        val query = artistName.encodeURLParameter()
        val search =
            getJson("https://itunes.apple.com/search?term=$query&entity=musicArtist&limit=10")
                ?: return emptyList()
        val wanted = SpotifyCoverArt.normalize(artistName)
        val artistId =
            search.dataArray()
                .firstOrNull { SpotifyCoverArt.normalize(it.string("artistName") ?: "") == wanted }
                ?.long("artistId") ?: return emptyList()
        val lookup =
            getJson("https://itunes.apple.com/lookup?id=$artistId&entity=album&limit=200")
                ?: return emptyList()
        return lookup.dataArray()
            .filter { it.string("wrapperType") == "collection" }
            .mapNotNull { item ->
                val collectionId = item.long("collectionId") ?: return@mapNotNull null
                var title = item.string("collectionName") ?: return@mapNotNull null
                val type =
                    when {
                        title.endsWith(" - Single") -> "single"
                        title.endsWith(" - EP") -> "ep"
                        (item.long("trackCount") ?: 99) <= 3 -> "single"
                        else -> "album"
                    }
                title = title.removeSuffix(" - Single").removeSuffix(" - EP")
                Album(
                    id = -collectionId,
                    title = title,
                    coverUrl =
                        item.string("artworkUrl100")?.replace("100x100", "1000x1000"),
                    releaseDate = item.string("releaseDate")?.take(10),
                    recordType = type,
                    appleId = collectionId,
                )
            }
    }

    private suspend fun appleAlbumDetail(collectionId: Long): AlbumDetail? {
        val root =
            getJson("https://itunes.apple.com/lookup?id=$collectionId&entity=song&limit=200")
                ?: return null
        val items = root.dataArray()
        val collection =
            items.firstOrNull { it.string("wrapperType") == "collection" } ?: return null
        var title = collection.string("collectionName") ?: return null
        title = title.removeSuffix(" - Single").removeSuffix(" - EP")
        val cover = collection.string("artworkUrl100")?.replace("100x100", "1000x1000")
        val album =
            Album(
                id = -collectionId,
                title = title,
                coverUrl = cover,
                releaseDate = collection.string("releaseDate")?.take(10),
                recordType = "album",
                appleId = collectionId,
            )
        val artistName = collection.string("artistName") ?: ""
        val tracks =
            items
                .filter { it.string("wrapperType") == "track" }
                .sortedWith(
                    compareBy(
                        { it.long("discNumber") ?: 1L },
                        { it.long("trackNumber") ?: 0L },
                    ),
                ).mapNotNull { item ->
                    Track(
                        id = item.long("trackId") ?: return@mapNotNull null,
                        title = item.string("trackName") ?: return@mapNotNull null,
                        durationSec = ((item.long("trackTimeMillis") ?: 0L) / 1000).toInt(),
                        artistName = item.string("artistName") ?: artistName,
                        albumTitle = title,
                        coverUrl = cover,
                    )
                }
        return AlbumDetail(album, artistName, tracks)
    }

    private fun JsonObject.toTrack(): Track? {
        val id = long("id") ?: return null
        val album = this["album"] as? JsonObject
        return Track(
            id = id,
            title = string("title") ?: return null,
            durationSec = long("duration")?.toInt() ?: 0,
            artistName = (this["artist"] as? JsonObject)?.string("name") ?: "",
            albumTitle = album?.string("title"),
            coverUrl = album?.string("cover_xl") ?: album?.string("cover_big"),
        )
    }
}
