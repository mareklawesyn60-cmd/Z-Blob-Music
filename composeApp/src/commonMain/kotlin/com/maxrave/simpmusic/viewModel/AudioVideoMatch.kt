package com.maxrave.simpmusic.viewModel

/**
 * Certainty-gated matching between the audio version of a track and its real music video
 * (Marek's Audio / Teledysk toggle, Spotify-style).
 *
 * The toggle only switches when the counterpart is *certain*: same artist, same core title and
 * an official source/type — `MUSIC_VIDEO_TYPE_OMV`, the artist's own channel, a VEVO channel or
 * an explicit "official music video" marker for the video side; `MUSIC_VIDEO_TYPE_ATV` (or a
 * song result carrying its album, i.e. the original cover) for the audio side. A candidate that
 * is merely plausible — a lyric video, a live take, a cover, another artist — is rejected, the
 * caller shows a message and playback stays on the current version instead of guessing.
 */
internal data class AvCandidate(
    val videoId: String,
    val title: String,
    val artists: List<String>,
    val videoType: String?,
    val durationSeconds: Int?,
    val hasAlbum: Boolean = false,
    val albumName: String? = null,
)

internal data class AvSource(
    val videoId: String,
    val title: String,
    val artist: String,
    val durationSeconds: Int?,
)

private val DIACRITICS =
    mapOf(
        'ą' to "a", 'ć' to "c", 'ę' to "e", 'ł' to "l", 'ń' to "n", 'ó' to "o", 'ś' to "s",
        'ź' to "z", 'ż' to "z", 'à' to "a", 'á' to "a", 'â' to "a", 'ã' to "a", 'ä' to "a",
        'å' to "a", 'æ' to "ae", 'ç' to "c", 'è' to "e", 'é' to "e", 'ê' to "e", 'ë' to "e",
        'ì' to "i", 'í' to "i", 'î' to "i", 'ï' to "i", 'ð' to "d", 'ñ' to "n", 'ò' to "o",
        'ô' to "o", 'õ' to "o", 'ö' to "o", 'ø' to "o", 'ù' to "u", 'ú' to "u", 'û' to "u",
        'ü' to "u", 'ý' to "y", 'þ' to "th", 'ÿ' to "y", 'ß' to "ss", 'š' to "s", 'č' to "c",
        'ř' to "r", 'ž' to "z", 'ő' to "o", 'ű' to "u", 'ı' to "i", 'ş' to "s", 'ğ' to "g",
    )

/** Lowercase, fold diacritics, drop punctuation, collapse whitespace. */
internal fun avNormalize(text: String): String {
    val sb = StringBuilder()
    for (ch in text.lowercase()) {
        val folded = DIACRITICS[ch]
        when {
            folded != null -> sb.append(folded)
            ch.isLetterOrDigit() -> sb.append(ch)
            ch == '\'' || ch == '’' -> Unit
            else -> sb.append(' ')
        }
    }
    return sb.toString().split(' ').filter { it.isNotEmpty() }.joinToString(" ")
}

/** Qualifiers that say "this is not the plain studio track / official video". */
private val BAD_QUALIFIERS =
    listOf(
        "lyric", "lyrics", "visualizer", "visualiser", "live", "remix", "cover", "karaoke",
        "sped up", "slowed", "nightcore", "reaction", "behind the scenes", "making of",
        "teaser", "trailer", "preview", "snippet", "instrumental", "acoustic", "piano version",
        "guitar version", "dance practice", "choreography", "loop", "1 hour", "extended mix",
        "radio edit", "clean version", "tribute", "parody", "fan made", "fanmade", "ai cover",
        "8d audio", "bass boosted", "reverb", "mashup", "medley", "concert", "tour video",
        "performance video", "official audio", "audio only", "topic",
    )

/** Harmless decorations stripped before comparing core titles. */
private val STRIP_PHRASES =
    listOf(
        "official music video", "official video", "music video", "official mv", "mv",
        "official", "video", "hd", "4k", "uhd", "remastered", "remaster", "explicit",
        "clean", "album version", "single version", "original version", "full version",
        "deluxe edition", "deluxe", "expanded edition", "anniversary edition", "bonus track",
    )

/**
 * The comparable core of a title: artist prefix and bracketed/dash qualifiers that are mere
 * decoration removed, e.g. "Lady Gaga - Paparazzi (Official Music Video)" -> "paparazzi".
 * A qualifier the source itself carries (e.g. "(Live)") is kept via [keepQualifiers].
 */
internal fun avCoreTitle(
    title: String,
    artist: String,
    keepQualifiers: Set<String> = emptySet(),
): String {
    var t = avNormalize(title)
    val a = avNormalize(artist)
    if (a.isNotEmpty() && t.startsWith("$a ")) t = t.removePrefix(a).trim()
    // Drop bracket contents unless the source title carries the same qualifier.
    t =
        t.split(' ').joinToString(" ")
    for (phrase in STRIP_PHRASES.sortedByDescending { it.length }) {
        t = t.replace(" $phrase ", " ").removeSuffix(" $phrase").removePrefix("$phrase ").trim()
    }
    // A remaster year ("Bad Romance (Remastered 2024)" -> "bad romance 2024") is
    // decoration, not title — drop standalone years when other words remain.
    val words = t.split(' ').filter { it.isNotEmpty() }
    if (words.size > 1) {
        t = words.filterNot { it.length == 4 && it.all(Char::isDigit) && it.toInt() in 1900..2099 }
            .joinToString(" ")
    }
    // Anything after a featuring marker is billing, not title.
    for (marker in listOf(" feat ", " ft ", " featuring ")) {
        val idx = t.indexOf(marker)
        if (idx > 0) t = t.substring(0, idx).trim()
    }
    return t.split(' ').filter { it.isNotEmpty() }.joinToString(" ")
}

private fun badQualifiersIn(normalizedTitle: String): Set<String> =
    BAD_QUALIFIERS.filter { q -> " $normalizedTitle ".contains(" $q ") || normalizedTitle.endsWith(" $q") }.toSet()

/** Billing split into individual artists: "Lady Gaga, Beyoncé", "A feat. B", "A & B". */
internal fun avArtistNames(billing: String): List<String> =
    billing
        .split(Regex("(?i),|&|\\bfeat\\.?\\b|\\bft\\.?\\b|\\bfeaturing\\b|\\bwith\\b|\\boraz\\b|\\bi\\b"))
        .map { avNormalize(it) }
        .filter { it.isNotEmpty() }

private fun artistMatches(
    sourceArtist: String,
    candidateArtists: List<String>,
    candidateTitle: String,
): Boolean {
    // The catalog bills "Telephone" to "Lady Gaga, Beyoncé" while YouTube Music lists
    // the two names separately — comparing the whole billing string rejected every
    // featuring track. Any one billed artist matching is the same recording's billing;
    // the primary (first) artist is what a title prefix or channel must prove.
    val sourceNames = avArtistNames(sourceArtist)
    if (sourceNames.isEmpty()) return false
    val primary = sourceNames.first()
    for (name in candidateArtists) {
        var n = avNormalize(name)
        n = n.removeSuffix(" vevo").removeSuffix(" topic").removeSuffix(" official").trim()
        if (n in sourceNames) return true
        // "ladygaga" style channel names, and "Lady Gaga VEVO" already handled above.
        val squashed = n.replace(" ", "")
        if (sourceNames.any { squashed == it.replace(" ", "") }) return true
        if (squashed == primary.replace(" ", "") + "vevo") return true
        if (squashed == primary.replace(" ", "") + "official") return true
        // A channel billed with the primary artist plus billing ("Lady Gaga, Beyoncé").
        if (avArtistNames(name).contains(primary)) return true
    }
    // Title billed as "Artist - Title" also proves the artist.
    val t = avNormalize(candidateTitle)
    return t.startsWith("$primary ")
}
private fun isVevoOrArtistChannel(
    sourceArtist: String,
    candidateArtists: List<String>,
): Boolean {
    val primary = avNormalize(sourceArtist).split(',').first().trim().replace(" ", "")
    return candidateArtists.any { name ->
        val n = avNormalize(name).replace(" ", "")
        n == primary || n == primary + "vevo" || n == primary + "official"
    }
}

/**
 * Picks the certain music-video counterpart of [source], or null when none is certain.
 * Certain means: different id, artist match, exact core-title match, no bad qualifier the
 * source does not itself carry, a plausible duration, and an official signal — OMV type,
 * artist/VEVO channel, or an "official (music) video" marker in the title.
 */
internal fun pickCertainMusicVideo(
    source: AvSource,
    candidates: List<AvCandidate>,
): AvCandidate? {
    val sourceBad = badQualifiersIn(avNormalize(source.title))
    val sourceCore = avCoreTitle(source.title, source.artist)
    if (sourceCore.isEmpty()) return null
    var best: AvCandidate? = null
    var bestScore = Int.MIN_VALUE
    candidates.forEachIndexed { index, c ->
        if (c.videoId == source.videoId || c.videoId.isEmpty()) return@forEachIndexed
        val normTitle = avNormalize(c.title)
        val bad = badQualifiersIn(normTitle) - sourceBad
        if (bad.isNotEmpty()) return@forEachIndexed
        if (avCoreTitle(c.title, source.artist) != sourceCore) return@forEachIndexed
        val omvEarly = c.videoType == "MUSIC_VIDEO_TYPE_OMV"
        val markerEarly =
            normTitle.contains("official music video") || normTitle.contains("official video")
        // The artists field of a video search row can carry the row's type label
        // ("Video"/"Wideo") instead of the channel, which used to reject every official
        // video. An OMV-typed row with an exact core title and an official marker is
        // YouTube's own classification of the official video, so it stands on its own.
        // Same parser quirk, UGC edition: an official VEVO upload ("Bad Romance") can
        // come back typed UGC with artists = ["Video"] and no artist prefix in the
        // title. Exact core title + explicit official marker + no real channel name
        // to contradict it is still certain; a named foreign channel still rejects.
        val labelOnlyArtists =
            c.artists.all { avNormalize(it) in setOf("", "video", "wideo", "song", "utwor", "film") }
        if (!artistMatches(source.artist, c.artists, c.title) &&
            !(markerEarly && (omvEarly || labelOnlyArtists))
        ) {
            return@forEachIndexed
        }
        // durationSeconds 0 means "parser did not know", not a zero-length video.
        val dur = c.durationSeconds?.takeIf { it > 0 }
        val srcDur = source.durationSeconds
        if (dur != null && dur < 45) return@forEachIndexed // teaser / snippet length
        if (dur != null && srcDur != null && srcDur > 0) {
            // A real video may run much longer than the audio (Paparazzi ~7 min vs ~3 min),
            // but not absurdly so, and never a fraction of the song.
            if (dur < srcDur * 0.6) return@forEachIndexed
            if (dur > srcDur * 3 + 180) return@forEachIndexed
        }
        val omv = c.videoType == "MUSIC_VIDEO_TYPE_OMV"
        val officialMarker =
            normTitle.contains("official music video") || normTitle.contains("official video")
        val artistChannel = isVevoOrArtistChannel(source.artist, c.artists)
        if (!omv && !officialMarker && !artistChannel) return@forEachIndexed
        var score = 0
        if (omv) score += 50
        if (officialMarker) score += 30
        if (artistChannel) score += 20
        if (c.videoType == "MUSIC_VIDEO_TYPE_UGC" && !officialMarker) score -= 15
        score -= index // search rank breaks ties toward YouTube's own ordering
        if (score > bestScore) {
            bestScore = score
            best = c
        }
    }
    return best
}

/**
 * Picks the certain audio counterpart of a music video, or null when none is certain.
 * Certain means: different id, artist match, exact core-title match, no bad qualifier, and
 * an audio-track signal — ATV type, or a song result carrying its album (original cover).
 */
internal fun pickCertainAudio(
    source: AvSource,
    candidates: List<AvCandidate>,
): AvCandidate? {
    val sourceBad = badQualifiersIn(avNormalize(source.title))
    val sourceCore = avCoreTitle(source.title, source.artist)
    if (sourceCore.isEmpty()) return null
    var best: AvCandidate? = null
    var bestScore = Int.MIN_VALUE
    candidates.forEachIndexed { index, c ->
        if (c.videoId == source.videoId || c.videoId.isEmpty()) return@forEachIndexed
        val normTitle = avNormalize(c.title)
        // "Official audio" is a fault in a video candidate but a virtue here.
        val bad = badQualifiersIn(normTitle) - sourceBad - setOf("official audio", "audio only", "topic")
        if (bad.isNotEmpty()) return@forEachIndexed
        if (avCoreTitle(c.title, source.artist) != sourceCore) return@forEachIndexed
        if (!artistMatches(source.artist, c.artists, c.title)) return@forEachIndexed
        val dur = c.durationSeconds?.takeIf { it > 0 }
        if (dur != null && dur < 45) return@forEachIndexed
        val srcDur = source.durationSeconds
        if (dur != null && srcDur != null && srcDur > 0 && dur > srcDur + 60) {
            return@forEachIndexed // audio longer than the whole video is a different cut
        }
        val atv = c.videoType == "MUSIC_VIDEO_TYPE_ATV"
        if (!atv && !c.hasAlbum) return@forEachIndexed
        var score = 0
        if (atv) score += 50
        if (c.hasAlbum) score += 20
        score -= index
        if (score > bestScore) {
            bestScore = score
            best = c
        }
    }
    return best
}

/**
 * Which version is actually playing, for the toggle indicator and the cover. YouTube Music's
 * type wins (ATV = audio, OMV/UGC = video). Without a type, a known certain pair decides:
 * if the counterpart is the video, this side is the audio (and vice versa). Only with
 * neither does the item description decide — it is guessed from thumbnail shape, so an
 * audio track carrying a video-frame thumbnail would otherwise read as a music video,
 * leaving the indicator on Teledysk and the frame as the "cover" while audio plays.
 */
internal fun avIsActualVideo(
    videoType: String?,
    counterpartIsVideo: Boolean?,
    descriptionIsVideo: Boolean,
): Boolean =
    when (videoType) {
        "MUSIC_VIDEO_TYPE_ATV" -> false
        "MUSIC_VIDEO_TYPE_OMV", "MUSIC_VIDEO_TYPE_UGC" -> true
        else -> counterpartIsVideo?.let { !it } ?: descriptionIsVideo
    }

/** Artwork that is a video frame/thumbnail, never an album cover. */
internal fun avIsVideoFrameArtwork(url: String?): Boolean {
    if (url.isNullOrEmpty()) return false
    return url.contains("i.ytimg.com/vi/") ||
        url.contains("maxresdefault") ||
        url.contains("hq720") ||
        url.contains("mqdefault") ||
        url.contains("sddefault")
}

/**
 * The cover to show while the audio version plays: the album artwork, or the Spotify-style
 * cover when the item only carries a video frame. A frame is never shown as the audio
 * cover; with no album cover known yet this is null until the cover lookup lands.
 */
internal fun avCoverForAudio(
    artworkUri: String?,
    spotifyCoverUri: String?,
): String? =
    when {
        !artworkUri.isNullOrEmpty() && !avIsVideoFrameArtwork(artworkUri) -> artworkUri
        else -> spotifyCoverUri
    }

/**
 * Per-track Audio / Teledysk choice (Marek): the badge by a track starts from the global
 * "Automatycznie audio / teledysk" setting, one tap flips that track only, and the track's
 * own choice wins over the global setting when it plays. Tracks without a choice follow
 * the global setting whenever it changes.
 */
internal fun avEffectiveMode(
    trackChoice: Boolean?,
    globalModeVideo: Boolean,
): Boolean = trackChoice ?: globalModeVideo

/** One tap on the per-track badge: flip from whatever it currently shows. */
internal fun avToggledChoice(
    trackChoice: Boolean?,
    globalModeVideo: Boolean,
): Boolean = !avEffectiveMode(trackChoice, globalModeVideo)

/**
 * One automatic swap decision for a queue track. The hierarchy is: the player
 * Dźwięk/Teledysk toggle (manual, stored as the track's choice) first, then the
 * per-track badge choice, then the global setting — [avEffectiveMode] resolves the
 * latter two and a manual toggle overwrites the track's choice, so nothing automatic
 * may ever undo it. An automatic swap runs at most once per track and mode: once
 * attempted (landed, failed or no certain counterpart) the automatic side leaves
 * the track alone and the indicator simply shows the version actually playing.
 */
internal fun avShouldAutoSwap(
    actualVideo: Boolean,
    modeVideo: Boolean,
    alreadyAttempted: Boolean,
    negativeFresh: Boolean,
): Boolean = actualVideo != modeVideo && !alreadyAttempted && !negativeFresh

/**
 * Catalog album track -> YouTube Music match, in certainty tiers (Marek: every album
 * track must be found). Many Polish tracks simply have no ATV audio on YouTube Music —
 * only a remix in song search and the official video — so the tiers are:
 * 1. ATV audio from this album, 2. ATV audio from any release (single/other edition),
 * 3. a song result carrying an album, 4. the official music video as the sound source.
 * Cover/live/remix/karaoke/sped-up/lyric uploads never win over an official version;
 * they are rejected outright, so a track with only those stays unmatched.
 * Returns the candidate and its tier (1 = best), or null.
 */
internal data class CatalogMatch(val candidate: AvCandidate, val tier: Int)

internal fun pickCatalogMatch(
    source: AvSource,
    albumTitle: String?,
    songCandidates: List<AvCandidate>,
    videoCandidates: List<AvCandidate>,
): CatalogMatch? {
    val sourceBad = badQualifiersIn(avNormalize(source.title))
    val sourceCore = avCoreTitle(source.title, source.artist)
    if (sourceCore.isEmpty()) return null
    val wantedAlbum = albumTitle?.let { avNormalize(it) }.orEmpty()

    fun albumMatches(candidate: AvCandidate): Boolean {
        val got = candidate.albumName?.let { avNormalize(it) }.orEmpty()
        if (wantedAlbum.isEmpty() || got.isEmpty()) return false
        if (got == wantedAlbum) return true
        // "The Fame Monster" vs "The Fame Monster (Deluxe Edition)": same album family.
        val strip = { t: String ->
            t.replace(" deluxe edition", "").replace(" deluxe", "").trim()
        }
        return strip(got) == strip(wantedAlbum)
    }

    var best: CatalogMatch? = null
    var bestScore = Int.MIN_VALUE
    songCandidates.forEachIndexed { index, c ->
        if (c.videoId.isEmpty()) return@forEachIndexed
        val normTitle = avNormalize(c.title)
        val bad = badQualifiersIn(normTitle) - sourceBad -
            setOf("official audio", "audio only", "topic")
        if (bad.isNotEmpty()) return@forEachIndexed
        if (avCoreTitle(c.title, source.artist) != sourceCore) return@forEachIndexed
        if (!artistMatches(source.artist, c.artists, c.title)) return@forEachIndexed
        val dur = c.durationSeconds?.takeIf { it > 0 }
        if (dur != null && dur < 45) return@forEachIndexed
        val srcDur = source.durationSeconds?.takeIf { it > 0 }
        // Catalog and YouTube durations differ by intros/outros and edition trims;
        // a minute of slack still excludes a different cut of the song.
        if (dur != null && srcDur != null && kotlin.math.abs(dur - srcDur) > 60) {
            return@forEachIndexed
        }
        val atv = c.videoType == "MUSIC_VIDEO_TYPE_ATV"
        val tier = when {
            atv && albumMatches(c) -> 1
            atv -> 2
            c.hasAlbum -> 3
            else -> return@forEachIndexed
        }
        var score = (4 - tier) * 100
        if (albumMatches(c)) score += 20
        if (dur != null && srcDur != null) score -= kotlin.math.abs(dur - srcDur)
        score -= index
        if (score > bestScore) {
            bestScore = score
            best = CatalogMatch(c, tier)
        }
    }
    if (best != null) return best
    // Tier 4: the official music video. Its length may far exceed the audio
    // (Telephone 9:31 vs 3:40), so the video picker rules decide, not duration closeness.
    val video = pickCertainMusicVideo(source.copy(videoId = ""), videoCandidates)
    return video?.let { CatalogMatch(it, 4) }
}

/**
 * Cover for a track while an album queue plays (Marek): every track that came from
 * the album shows the album cover — not a single cover, not a video frame, not a
 * Spotify-style per-track cover. A track added by hand (not in [albumVideoIds]) and
 * any track outside an album queue keeps the usual cover choice.
 */
internal fun albumCoverChoice(
    albumCoverUrl: String?,
    albumVideoIds: Set<String>,
    videoId: String,
    usualCoverUrl: String?,
): String? =
    if (!albumCoverUrl.isNullOrBlank() && videoId in albumVideoIds) albumCoverUrl
    else usualCoverUrl

/**
 * Clean song title for the player in Teledysk mode: "Lady Gaga - Bad Romance
 * (Official Music Video)" shows as "Bad Romance", the same title as in Audio mode.
 * Featuring billing and real title qualifiers stay.
 */
internal fun avCleanTitle(title: String, artist: String?): String {
    var t = title.trim()
    val a = artist?.trim().orEmpty()
    if (a.isNotEmpty() && t.lowercase().startsWith(a.lowercase())) {
        t = t.removePrefix(a).trim().removePrefix("-").removePrefix("–").trim()
    }
    // Drop bracketed decorations: (Official Music Video), [Official Video], (Lyrics)...
    t = t.replace(Regex("\\s*[\\(\\[][^\\)\\]]*(?i:official|music video|lyric|visualizer|hd|4k)[^\\)\\]]*[\\)\\]]"), "")
    t = t.replace(Regex("\\s+"), " ").trim().removeSuffix("-").trim()
    return t.ifEmpty { title.trim() }
}

/**
 * Position mapping on an Audio <-> Teledysk switch. Similar lengths (within 15 s)
 * map 1:1 — the same moment of the song, no SponsorBlock intro shift (Bad Romance
 * 4:55 vs 5:08 jumped 0:03 -> 0:13 through a cached intro segment). Only a clearly
 * longer video maps through its non-song segments / intro offset.
 */
internal fun avMappedPositionMs(
    positionMs: Long,
    toVideo: Boolean,
    audioDurationSec: Int?,
    videoDurationSec: Int?,
    segments: List<Pair<Long, Long>>,
    fallbackOffsetMs: Long,
): Long {
    val similar = audioDurationSec != null && videoDurationSec != null &&
        kotlin.math.abs(videoDurationSec - audioDurationSec) <= 15
    if (similar) return positionMs
    return if (toVideo) {
        var addedMs = 0L
        if (segments.isEmpty()) {
            positionMs + fallbackOffsetMs
        } else {
            for ((startMs, endMs) in segments) {
                val segmentSongStartMs = startMs - addedMs
                if (positionMs >= segmentSongStartMs) addedMs += endMs - startMs
            }
            positionMs + addedMs
        }
    } else {
        if (segments.isEmpty()) {
            positionMs - fallbackOffsetMs
        } else {
            var skippedMs = 0L
            for ((startMs, endMs) in segments) {
                if (positionMs <= startMs) break
                skippedMs += minOf(endMs, positionMs) - startMs
            }
            positionMs - skippedMs
        }
    }
}

/** One row of a liked/downloaded list, for audio/video pair deduplication. */
internal data class AvListEntry(
    val videoId: String,
    val title: String,
    val artist: String,
    val videoType: String?,
    val thumbnail: String?,
)

/**
 * Liked/downloaded lists show one song once (Marek): like/download sync puts both
 * sides of the audio <-> video pair on the list, so the same song appeared twice.
 * Entries with the same core title and primary artist collapse to the audio side
 * (ATV) with its album cover; a video-only entry stays. Returns kept ids in list
 * order, plus a thumbnail fix for a kept entry whose own thumbnail is missing or a
 * video frame while its pair carries a real cover.
 */
internal fun dedupeAvListEntries(entries: List<AvListEntry>): Pair<List<String>, Map<String, String>> {
    fun isVideo(e: AvListEntry) =
        e.videoType == "MUSIC_VIDEO_TYPE_OMV" || e.videoType == "MUSIC_VIDEO_TYPE_UGC"
    val groups = LinkedHashMap<String, MutableList<AvListEntry>>()
    for (e in entries) {
        val key = avCoreTitle(e.title, e.artist) + "|" +
            (avArtistNames(e.artist).firstOrNull() ?: avNormalize(e.artist))
        groups.getOrPut(key) { mutableListOf() }.add(e)
    }
    val kept = mutableListOf<String>()
    val thumbFix = mutableMapOf<String, String>()
    for (group in groups.values) {
        val audio = group.firstOrNull { !isVideo(it) }
        val keep = audio ?: group.first()
        kept.add(keep.videoId)
        if (keep.thumbnail.isNullOrBlank() || avIsVideoFrameArtwork(keep.thumbnail)) {
            group.firstOrNull {
                !it.thumbnail.isNullOrBlank() && !avIsVideoFrameArtwork(it.thumbnail)
            }?.thumbnail?.let { thumbFix[keep.videoId] = it }
        }
    }
    // Preserve original list order of the kept entries.
    val keptSet = kept.toSet()
    return entries.map { it.videoId }.filter { it in keptSet } to thumbFix
}

/** Longest sane track length: beyond this a "duration" is a sentinel, not a song. */
internal const val AV_MAX_SANE_DURATION_MS: Long = 12L * 60 * 60 * 1000

/**
 * A player duration that can be shown: positive and song-sized, else null (unknown).
 * ExoPlayer answers C.TIME_UNSET (a huge negative) before the container is parsed, and a
 * merged audio+video source can report nonsense while one half fails — neither may reach
 * the clock as NA:NA forever or as an absurd length.
 */
internal fun avSaneDurationMs(durationMs: Long): Long? =
    durationMs.takeIf { it in 1..AV_MAX_SANE_DURATION_MS }

/**
 * A playback position that can be shown and seeked to: clamped into [0, duration].
 * A position past the end (or an epoch-sized sentinel like the 25197136:54 Marek saw,
 * which also left the merged video source buffering forever on a black screen) maps to
 * just before the end when the length is known, and to the start when it is not.
 */
internal fun avSanePositionMs(
    positionMs: Long,
    durationMs: Long?,
): Long {
    val saneDuration = durationMs?.let { avSaneDurationMs(it) }
    if (positionMs < 0L) return 0L
    if (saneDuration != null) {
        return positionMs.coerceAtMost((saneDuration - 2_000L).coerceAtLeast(0L))
    }
    return if (positionMs > AV_MAX_SANE_DURATION_MS) 0L else positionMs
}

/**
 * The playing track IS the music video (OMV/UGC) and Teledysk mode is on, but the item
 * in the player would still play sound only: catalog album tracks carry the square
 * album cover, so their item description guessed "Song" and the video half was never
 * merged in — the toggle showed Teledysk over the album cover (Skolim "Temperatura").
 * Such an item must be reloaded as a video item, at the same position, without pausing.
 */
internal fun avNeedsVideoPicture(
    actualVideo: Boolean,
    modeVideo: Boolean,
    descriptionIsVideo: Boolean,
    watchVideoOn: Boolean,
): Boolean = actualVideo && modeVideo && (!descriptionIsVideo || !watchVideoOn)

/**
 * After a switch to Teledysk the video must really play. Stalled = the user wants
 * playback, but after a grace period nothing is playing, or the position has not
 * advanced and no duration ever arrived (black screen, NA:NA, silence).
 */
internal fun avVideoStalled(
    playWhenReady: Boolean,
    isPlaying: Boolean,
    positionAdvancedMs: Long,
    durationKnown: Boolean,
): Boolean =
    playWhenReady && !isPlaying && (positionAdvancedMs < 1_000L || !durationKnown)
