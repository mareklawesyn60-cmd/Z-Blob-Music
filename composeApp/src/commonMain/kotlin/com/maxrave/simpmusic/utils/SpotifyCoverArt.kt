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
 * Album covers "like Spotify", without any API key. Source chain, in order:
 * 1. Apple Music / iTunes Search API (artworkUrl100 scaled up to 1000x1000),
 * 2. Deezer public API (album.cover_xl, square cover),
 * 3. null — the caller keeps the YouTube Music artwork, so there is never a blank cover.
 *
 * A result is only accepted on a certain match: same normalized artist and title (and the
 * album is preferred when known); remix/live/cover etc. are rejected unless the original
 * title itself says so. Results, including "not found", are cached for the session; the
 * caller persists them. Queries run in the background with a short timeout and never block
 * playback or scrolling.
 */
object SpotifyCoverArt {
    // "artist|title" (normalized) -> cover URL, null = no certain match in any source.
    private val cache = mutableMapOf<String, String?>()

    private val httpClient by lazy { HttpClient(getEngine()) }
    private val json = Json { ignoreUnknownKeys = true }

    private val badWords =
        listOf(
            "remix", "live", "cover", "karaoke", "instrumental", "sped up", "slowed",
            "nightcore", "tribute", "made famous", "in the style of", "8d audio",
        )

    fun normalize(text: String): String =
        text
            .lowercase()
            .replace(Regex("\\(.*?\\)|\\[.*?]"), " ")
            .replace(Regex("feat\\..*|ft\\..*"), " ")
            .replace(Regex("[^\\p{L}\\p{Nd} ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun isCertain(
        artist: String,
        title: String,
        album: String?,
        candidateArtist: String,
        candidateTitle: String,
        candidateAlbum: String?,
    ): Boolean {
        val wantedArtist = normalize(artist)
        val wantedTitle = normalize(title)
        if (wantedArtist.isEmpty() || wantedTitle.isEmpty()) return false
        val gotArtist = normalize(candidateArtist)
        val gotTitle = normalize(candidateTitle)
        val artistOk =
            gotArtist == wantedArtist ||
                gotArtist.split(" ").firstOrNull() == wantedArtist.split(" ").firstOrNull() &&
                (gotArtist.contains(wantedArtist) || wantedArtist.contains(gotArtist))
        if (!artistOk || gotTitle != wantedTitle) return false
        // A remix/live/cover is a different release with a different cover.
        val original = title.lowercase()
        val candidate = candidateTitle.lowercase()
        if (badWords.any { it in candidate && it !in original }) return false
        return true
    }

    private fun albumMatches(album: String?, candidateAlbum: String?): Boolean =
        !album.isNullOrBlank() && !candidateAlbum.isNullOrBlank() &&
            normalize(album) == normalize(candidateAlbum)

    suspend fun resolve(
        artist: String,
        title: String,
        album: String?,
    ): String? {
        val key = normalize(artist) + "|" + normalize(title)
        if (cache.containsKey(key)) return cache[key]
        val cover = fromItunes(artist, title, album) ?: fromDeezer(artist, title, album)
        cache[key] = cover
        return cover
    }

    /** One cover Marek can pick in "Wybierz okładkę" (1.5.8). */
    data class CoverCandidate(
        val url: String,
        val source: String,
        val album: String?,
    )

    /**
     * Every certain-match cover from Apple Music/iTunes and Deezer, deduplicated by
     * URL, the known album's cover first — the choices for "Wybierz okładkę".
     * Different releases (single vs album vs deluxe) give the several covers Marek
     * saw; uncertain matches are still rejected, so no wrong song's cover is offered.
     */
    suspend fun candidates(
        artist: String,
        title: String,
        album: String?,
    ): List<CoverCandidate> {
        val all = itunesCandidates(artist, title, album) + deezerCandidates(artist, title, album)
        return all
            .distinctBy { it.url }
            .sortedByDescending { albumMatches(album, it.album) }
    }

    private suspend fun itunesCandidates(
        artist: String,
        title: String,
        album: String?,
    ): List<CoverCandidate> {
        val term = "$artist $title".encodeURLParameter()
        val root =
            getJson("https://itunes.apple.com/search?term=$term&entity=song&limit=25")
                ?: return emptyList()
        val results = root["results"] as? JsonArray ?: return emptyList()
        return results.mapNotNull { it as? JsonObject }
            .filter { item ->
                isCertain(
                    artist, title, album,
                    item.string("artistName") ?: "",
                    item.string("trackName") ?: "",
                    item.string("collectionName"),
                )
            }.mapNotNull { item ->
                item.string("artworkUrl100")
                    ?.replace("100x100bb", "1000x1000bb")
                    ?.replace("100x100", "1000x1000")
                    ?.let { CoverCandidate(it, "Apple Music", item.string("collectionName")) }
            }
    }

    private suspend fun deezerCandidates(
        artist: String,
        title: String,
        album: String?,
    ): List<CoverCandidate> {
        val query = "$artist $title".encodeURLParameter()
        val root = getJson("https://api.deezer.com/search?q=$query&limit=25") ?: return emptyList()
        val results = root["data"] as? JsonArray ?: return emptyList()
        return results.mapNotNull { it as? JsonObject }
            .filter { item ->
                val itemArtist = (item["artist"] as? JsonObject)?.string("name") ?: ""
                val itemAlbum = (item["album"] as? JsonObject)?.string("title")
                isCertain(artist, title, album, itemArtist, item.string("title") ?: "", itemAlbum)
            }.mapNotNull { item ->
                val albumObject = item["album"] as? JsonObject ?: return@mapNotNull null
                (albumObject.string("cover_xl") ?: albumObject.string("cover_big"))
                    ?.let { CoverCandidate(it, "Deezer", albumObject.string("title")) }
            }
    }

    private suspend fun getJson(url: String): JsonObject? =
        withTimeoutOrNull(5000) {
            runCatching {
                json.parseToJsonElement(httpClient.get(url).bodyAsText()) as? JsonObject
            }.getOrNull()
        }

    private fun JsonObject.string(field: String): String? =
        runCatching { this[field]?.jsonPrimitive?.content }.getOrNull()

    private suspend fun fromItunes(
        artist: String,
        title: String,
        album: String?,
    ): String? {
        val term = "$artist $title".encodeURLParameter()
        val root =
            getJson("https://itunes.apple.com/search?term=$term&entity=song&limit=10")
                ?: return null
        val results = root["results"] as? JsonArray ?: return null
        val candidates =
            results.mapNotNull { it as? JsonObject }.filter { item ->
                isCertain(
                    artist, title, album,
                    item.string("artistName") ?: "",
                    item.string("trackName") ?: "",
                    item.string("collectionName"),
                )
            }
        val best =
            candidates.firstOrNull { albumMatches(album, it.string("collectionName")) }
                ?: candidates.firstOrNull()
                ?: return null
        return best.string("artworkUrl100")
            ?.replace("100x100bb", "1000x1000bb")
            ?.replace("100x100", "1000x1000")
    }

    private suspend fun fromDeezer(
        artist: String,
        title: String,
        album: String?,
    ): String? {
        val query = "$artist $title".encodeURLParameter()
        val root = getJson("https://api.deezer.com/search?q=$query&limit=10") ?: return null
        val results = root["data"] as? JsonArray ?: return null
        val candidates =
            results.mapNotNull { it as? JsonObject }.filter { item ->
                val itemArtist = (item["artist"] as? JsonObject)?.string("name") ?: ""
                val itemAlbum = (item["album"] as? JsonObject)?.string("title")
                isCertain(artist, title, album, itemArtist, item.string("title") ?: "", itemAlbum)
            }
        val best =
            candidates.firstOrNull {
                albumMatches(album, (it["album"] as? JsonObject)?.string("title"))
            } ?: candidates.firstOrNull() ?: return null
        val albumObject = best["album"] as? JsonObject ?: return null
        return albumObject.string("cover_xl") ?: albumObject.string("cover_big")
    }
}
