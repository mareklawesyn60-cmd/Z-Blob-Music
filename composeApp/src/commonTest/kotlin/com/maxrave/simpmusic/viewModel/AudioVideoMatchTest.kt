package com.maxrave.simpmusic.viewModel

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AudioVideoMatchTest {
    @Test
    fun lastChristmasOfficialVideoIsFound() {
        val source = AvSource("audio1", "Last Christmas", "Wham!", 262)
        val candidates =
            listOf(
                AvCandidate("lyric1", "Wham! - Last Christmas (Lyrics)", listOf("SomeChannel"), "MUSIC_VIDEO_TYPE_UGC", 262),
                AvCandidate("omv1", "Last Christmas (Official Video)", listOf("Wham!"), "MUSIC_VIDEO_TYPE_OMV", 264),
            )
        assertEquals("omv1", pickCertainMusicVideo(source, candidates)?.videoId)
    }

    @Test
    fun videoRowTypeLabelInArtistsDoesNotRejectOmv() {
        // Regression: video search rows could yield artists = ["Video"], duration 0,
        // which rejected every official video ("no music video" for every track).
        val source = AvSource("audio1", "Paparazzi", "Lady Gaga", 208)
        val candidates =
            listOf(
                AvCandidate("omv2", "Lady Gaga - Paparazzi (Official Music Video)", listOf("Video"), "MUSIC_VIDEO_TYPE_OMV", 0),
            )
        assertEquals("omv2", pickCertainMusicVideo(source, candidates)?.videoId)
    }

    @Test
    fun badRomanceVevoUgcIsFound() {
        val source = AvSource("audio2", "Bad Romance", "Lady Gaga", 295)
        val candidates =
            listOf(
                AvCandidate("omv3", "Lady Gaga - Bad Romance (Official Music Video)", listOf("LadyGagaVEVO"), "MUSIC_VIDEO_TYPE_UGC", 308),
            )
        assertEquals("omv3", pickCertainMusicVideo(source, candidates)?.videoId)
    }

    @Test
    fun uncertainCandidatesStayRejected() {
        val source = AvSource("audio1", "Last Christmas", "Wham!", 262)
        val candidates =
            listOf(
                AvCandidate("cover1", "Last Christmas (Official Video)", listOf("Tribute Band"), "MUSIC_VIDEO_TYPE_UGC", 260),
                AvCandidate("live1", "Wham! - Last Christmas (Live)", listOf("Wham!"), "MUSIC_VIDEO_TYPE_OMV", 300),
            )
        assertNull(pickCertainMusicVideo(source, candidates))
    }

    @Test
    fun audioCounterpartWithZeroDurationIsFound() {
        val source = AvSource("omv1", "Last Christmas (Official Video)", "Wham!", 264)
        val candidates =
            listOf(
                AvCandidate("audio1", "Last Christmas", listOf("Wham!"), "MUSIC_VIDEO_TYPE_ATV", 0, hasAlbum = true),
            )
        assertEquals("audio1", pickCertainAudio(source, candidates)?.videoId)
    }

    @Test
    fun badRomanceUgcWithTypeLabelArtistsIsFound() {
        // 1.1 regression: the official VEVO upload came back typed UGC with the
        // row's type label ("Video") instead of the channel, and no artist prefix
        // in the title — the toggle said "no music video" for Bad Romance.
        val source = AvSource("audio2", "Bad Romance", "Lady Gaga", 295)
        val candidates =
            listOf(
                AvCandidate("omv3", "Bad Romance (Official Music Video)", listOf("Video"), "MUSIC_VIDEO_TYPE_UGC", 308),
                AvCandidate("cover1", "Bad Romance (Official Music Video)", listOf("Tribute Band"), "MUSIC_VIDEO_TYPE_UGC", 308),
            )
        assertEquals("omv3", pickCertainMusicVideo(source, candidates)?.videoId)
    }

    @Test
    fun hierarchyManualAndBadgeBeatGlobal() {
        // Global Audio, no choice: next song starts as audio.
        assertFalse(avEffectiveMode(trackChoice = null, globalModeVideo = false))
        // Badge choice (video) beats global Audio; manual toggle overwrites the
        // track's choice, so it beats the badge and the global alike.
        assertTrue(avEffectiveMode(trackChoice = true, globalModeVideo = false))
        assertFalse(avEffectiveMode(trackChoice = false, globalModeVideo = true))
    }

    @Test
    fun automaticSwapRunsAtMostOncePerTrack() {
        // Scenario: global Audio, video track starts -> one automatic swap to audio.
        var attempted = false
        var swaps = 0
        repeat(5) {
            if (avShouldAutoSwap(actualVideo = true, modeVideo = false, alreadyAttempted = attempted, negativeFresh = false)) {
                swaps++
                attempted = true // marked before the swap, as in the observer
            }
        }
        assertEquals(1, swaps)
        // Manual toggle to video afterwards: choice makes mode == actual, no fight.
        assertFalse(avShouldAutoSwap(actualVideo = true, modeVideo = true, alreadyAttempted = attempted, negativeFresh = false))
        // Failed swap / no certain counterpart: negative answer stops the automatic side.
        assertFalse(avShouldAutoSwap(actualVideo = true, modeVideo = false, alreadyAttempted = false, negativeFresh = true))
        // Badge choice opposite the global: one swap toward the choice, then quiet.
        assertTrue(avShouldAutoSwap(actualVideo = false, modeVideo = true, alreadyAttempted = false, negativeFresh = false))
        assertFalse(avShouldAutoSwap(actualVideo = false, modeVideo = true, alreadyAttempted = true, negativeFresh = false))
    }

    // --- Catalog album matching (1.3): every album track must be found ---

    @Test
    fun catalogTelephoneFeaturingArtistMatchesAtv() {
        // Catalog billing "Lady Gaga, Beyoncé" / title with feat. must not reject
        // the ATV whose artists are listed separately.
        val source = AvSource("", "Telephone (feat. Beyoncé)", "Lady Gaga, Beyoncé", 220)
        val songs = listOf(
            AvCandidate("cover", "Telephone", listOf("Orchestral Empire"), "MUSIC_VIDEO_TYPE_ATV", 262, hasAlbum = true, albumName = "Telephone"),
            AvCandidate("atv", "Telephone", listOf("Lady Gaga", "Beyoncé"), "MUSIC_VIDEO_TYPE_ATV", 221, hasAlbum = true, albumName = "The Fame Monster (Deluxe Edition)"),
        )
        val match = pickCatalogMatch(source, "The Fame Monster (Deluxe Edition)", songs, emptyList())
        assertEquals("atv", match?.candidate?.videoId)
        assertEquals(1, match?.tier)
    }

    @Test
    fun catalogSkolimTrackWithoutAtvFallsBackToOfficialVideo() {
        // Real "Król Latino" shape (checked against YouTube Music 2026-12-23):
        // no ATV audio exists, song search offers only the remix, the official
        // video is OMV on the artist channel. Tier 4 must find it.
        val source = AvSource("", "Wyglądasz Idealnie", "Skolim", 190)
        val songs = listOf(
            AvCandidate("remix", "Wyglądasz Idealnie (Remix)", listOf("Skolim", "Dance 2 Disco"), "MUSIC_VIDEO_TYPE_ATV", 234, hasAlbum = true, albumName = "REMIXY"),
            AvCandidate("other", "Daj mi jedno słowo", listOf("Skolim"), "MUSIC_VIDEO_TYPE_ATV", 169, hasAlbum = true, albumName = "Daj mi jedno słowo"),
        )
        val videos = listOf(
            AvCandidate("omv", "Wyglądasz Idealnie", listOf("Skolim"), "MUSIC_VIDEO_TYPE_OMV", 191),
            AvCandidate("live", "Skolim - Wyglądasz Idealnie - Dni Nadarzyna 2026.", listOf("Nadarzyn30"), "MUSIC_VIDEO_TYPE_UGC", 250),
        )
        val match = pickCatalogMatch(source, "Król Latino", songs, videos)
        assertEquals("omv", match?.candidate?.videoId)
        assertEquals(4, match?.tier)
    }

    @Test
    fun catalogPolishDiacriticsAndCaseFold() {
        // Video title without Polish diacritics, catalog title shouting with them.
        val source = AvSource("", "WEJDĘ WYJDĘ", "Skolim", 124)
        val videos = listOf(
            AvCandidate("omv", "SKOLIM - WEJDE WYJDE (Official Video)", listOf("SKOLIM Official"), "MUSIC_VIDEO_TYPE_OMV", 125),
        )
        assertEquals("omv", pickCatalogMatch(source, "Król Latino", emptyList(), videos)?.candidate?.videoId)
        // "oraz" billing on YouTube Music vs plain catalog artist.
        val source2 = AvSource("", "Dziewczyno Piękna", "Skolim", 145)
        val songs = listOf(
            AvCandidate("atv", "Dziewczyno Piękna", listOf("Cleo oraz Skolim"), "MUSIC_VIDEO_TYPE_ATV", 146, hasAlbum = true, albumName = "Dziewczyno Piękna"),
        )
        assertEquals("atv", pickCatalogMatch(source2, "Król Latino", songs, emptyList())?.candidate?.videoId)
    }

    @Test
    fun catalogRemasterAndDurationSlackMatch() {
        val source = AvSource("", "Bad Romance", "Lady Gaga", 294)
        val songs = listOf(
            AvCandidate("atv", "Bad Romance (Remastered 2024)", listOf("Lady Gaga"), "MUSIC_VIDEO_TYPE_ATV", 340, hasAlbum = true, albumName = "The Fame Monster"),
        )
        val match = pickCatalogMatch(source, "The Fame Monster (Deluxe Edition)", songs, emptyList())
        assertEquals("atv", match?.candidate?.videoId)
        assertEquals(1, match?.tier)
    }

    @Test
    fun catalogCoverLiveRemixNeverMatch() {
        val source = AvSource("", "Temperatura", "Skolim", 187)
        val songs = listOf(
            AvCandidate("remix", "Temperatura (Remix)", listOf("Skolim"), "MUSIC_VIDEO_TYPE_ATV", 189, hasAlbum = true, albumName = "REMIXY"),
            AvCandidate("cover", "Temperatura", listOf("Napz Beatzkilla"), "MUSIC_VIDEO_TYPE_ATV", 159, hasAlbum = true, albumName = "Temperatura"),
        )
        val videos = listOf(
            AvCandidate("lyric", "SKOLIM - Temperatura (TEKST)", listOf("PIOSENKI Z TEKSTEM"), "MUSIC_VIDEO_TYPE_UGC", 188),
        )
        assertNull(pickCatalogMatch(source, "Król Latino", songs, videos))
    }

    @Test
    fun albumCoverWinsOnlyForAlbumTracks() {
        val albumIds = setOf("a1", "a2")
        // Album track: album cover beats single/Spotify-style cover.
        assertEquals("album.jpg", albumCoverChoice("album.jpg", albumIds, "a1", "single.jpg"))
        // Track added by hand to the album queue: keeps its own cover.
        assertEquals("own.jpg", albumCoverChoice("album.jpg", albumIds, "manual", "own.jpg"))
        // Outside an album queue: usual cover, unchanged.
        assertEquals("spotify.jpg", albumCoverChoice(null, emptySet(), "a1", "spotify.jpg"))
        assertEquals("yt.jpg", albumCoverChoice("", albumIds, "a1", "yt.jpg"))
    }

    @Test
    fun cleanTitleInVideoMode() {
        assertEquals("Bad Romance", avCleanTitle("Bad Romance (Official Music Video)", "Lady Gaga"))
        assertEquals("Bad Romance", avCleanTitle("Lady Gaga - Bad Romance (Official Music Video)", "Lady Gaga"))
        assertEquals("Telephone (feat. Beyoncé)", avCleanTitle("Telephone (feat. Beyoncé)", "Lady Gaga"))
    }

    @Test
    fun similarLengthsMapOneToOne() {
        // Bad Romance audio 295 s, video 308 s: 0:03 stays 0:03, no intro jump.
        val segments = listOf(0L to 10_000L)
        assertEquals(3_000L, avMappedPositionMs(3_000L, true, 295, 308, segments, 13_000L))
        assertEquals(3_000L, avMappedPositionMs(3_000L, false, 295, 308, segments, 13_000L))
        // Clearly longer video still maps through the intro.
        assertEquals(123_000L, avMappedPositionMs(3_000L, true, 200, 420, listOf(0L to 120_000L), 0L))
    }

    @Test
    fun likedListCollapsesAvPairToAudio() {
        val entries = listOf(
            AvListEntry("vid1", "Paparazzi (Official Music Video)", "Lady Gaga", "MUSIC_VIDEO_TYPE_OMV", "https://i.ytimg.com/vi/vid1/hqdefault.jpg"),
            AvListEntry("aud1", "Paparazzi", "Lady Gaga", "MUSIC_VIDEO_TYPE_ATV", "https://lh3.googleusercontent.com/cover=w544-h544"),
            AvListEntry("vid2", "Snowman (Official Video)", "Sia", "MUSIC_VIDEO_TYPE_OMV", null),
            AvListEntry("aud2", "Snowman", "Sia", "MUSIC_VIDEO_TYPE_ATV", null),
        )
        val (kept, thumbFix) = dedupeAvListEntries(entries)
        assertEquals(listOf("aud1", "aud2"), kept)
        assertEquals(emptyMap(), thumbFix)
    }

    @Test
    fun badRomanceFromCatalogAlbumSwitchKeepsMomentAndSaneClock() {
        // Catalog album audio 4:55 -> official video 5:08: same moment, true length.
        assertEquals(180_000L, avMappedPositionMs(180_000L, true, 295, 308, emptyList(), 0L))
        assertEquals(308_000L, avSaneDurationMs(308_000L))
        assertEquals(180_000L, avSanePositionMs(180_000L, 308_000L))
        // The absurd position Marek saw (25197136:54) can never be shown or seeked to.
        val absurdMs = (25_197_136L * 60 + 54) * 1000
        assertEquals(306_000L, avSanePositionMs(absurdMs, 308_000L))
        assertEquals(0L, avSanePositionMs(absurdMs, null))
        // Sentinels are unknown duration, not a length.
        assertNull(avSaneDurationMs(-9_223_372_036_854_775_807L))
        assertNull(avSaneDurationMs(0L))
        assertEquals(0L, avSanePositionMs(-1L, 308_000L))
    }

    @Test
    fun temperaturaVideoOnlyTrackNeedsVideoPicture() {
        // Skolim "Temperatura": only the official video exists. From the catalog album
        // it carries the square album cover, so the item guessed "Song" and played
        // sound under the cover while the toggle showed Teledysk.
        val source = AvSource("", "Temperatura", "Skolim", 187)
        val videos = listOf(
            AvCandidate("omv", "SKOLIM - Temperatura (Official Video)", listOf("SKOLIM Official"), "MUSIC_VIDEO_TYPE_OMV", 188),
        )
        val match = pickCatalogMatch(source, "Król Latino", emptyList(), videos)
        assertEquals("omv", match?.candidate?.videoId)
        assertEquals(4, match?.tier)
        // Actual video + Teledysk mode + Song description => reload as video item.
        assertTrue(avNeedsVideoPicture(actualVideo = true, modeVideo = true, descriptionIsVideo = false, watchVideoOn = true))
        assertTrue(avNeedsVideoPicture(actualVideo = true, modeVideo = true, descriptionIsVideo = true, watchVideoOn = false))
        assertFalse(avNeedsVideoPicture(actualVideo = true, modeVideo = true, descriptionIsVideo = true, watchVideoOn = true))
        assertFalse(avNeedsVideoPicture(actualVideo = false, modeVideo = true, descriptionIsVideo = false, watchVideoOn = false))
        // No audio version exists: the Audio side is the unavailable one.
        assertNull(pickCertainAudio(AvSource("omv", "Temperatura", "Skolim", 188), emptyList()))
    }

    @Test
    fun stalledVideoIsDetectedForRetryAndFallback() {
        // Black screen, silence, NA:NA after the grace period: stalled.
        assertTrue(avVideoStalled(playWhenReady = true, isPlaying = false, positionAdvancedMs = 0L, durationKnown = false))
        // Really playing: healthy, whatever the metadata says.
        assertFalse(avVideoStalled(playWhenReady = true, isPlaying = true, positionAdvancedMs = 0L, durationKnown = false))
        // User paused: never a stall, never auto-resumed.
        assertFalse(avVideoStalled(playWhenReady = false, isPlaying = false, positionAdvancedMs = 0L, durationKnown = false))
    }
}
