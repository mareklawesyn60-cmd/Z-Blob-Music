package com.maxrave.simpmusic.viewModel

import com.maxrave.domain.utils.AvPairCache
import com.maxrave.domain.utils.isAutoSongRadioQueue
import com.maxrave.domain.utils.shouldLoadAutoSongRadio
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Like/download sync between the audio and the music video of one song (Z-Blob Music 1.1).
 * The pair itself comes only from the certainty-gated match (AudioVideoMatchTest covers
 * cover/remix/live rejection); here: parsing that pair and the reconcile decisions.
 */
class AvPairSyncTest {
    private fun stored(
        id: String,
        title: String,
        artist: String,
        description: String,
        duration: Int,
    ): String = listOf(id, title, artist, "", "https://img/$id", description, duration.toString()).joinToString("\u0001")

    @Test
    fun certainPairParsesBothWays() {
        val video = AvPairCache.parse(stored("vid1", "To co masz Ty!", "Dawid Podsiadło", "Video", 291))
        assertEquals("vid1", video?.videoId)
        assertEquals("Video", video?.description)
        val audio = AvPairCache.parse(stored("aud1", "To co masz Ty!", "Dawid Podsiadło", "Song", 214))
        assertEquals("aud1", audio?.videoId)
        assertEquals(214, audio?.durationSeconds)
    }

    @Test
    fun uncertainPairSyncsNothing() {
        // No cached certain pair (never resolved, or match was uncertain): no sync.
        assertNull(AvPairCache.parse(null))
        assertNull(AvPairCache.parse(""))
        assertNull(AvPairCache.parse("garbage"))
        assertNull(AvPairCache.parse(stored("", "X", "Y", "Video", 10)))
    }

    @Test
    fun existingLikeOnEitherSideLikesBoth() {
        // Liked video, audio not yet: both become liked. And the reverse.
        assertEquals(true, AvPairCache.reconciledLiked(likedA = false, likedB = true))
        assertEquals(true, AvPairCache.reconciledLiked(likedA = true, likedB = false))
        assertEquals(true, AvPairCache.reconciledLiked(likedA = true, likedB = true))
    }

    @Test
    fun neitherLikedNeedsNoWrite() {
        assertNull(AvPairCache.reconciledLiked(likedA = false, likedB = false))
    }

    @Test
    fun downloadedOneSideNeedsCounterpartDownload() {
        assertTrue(AvPairCache.needsCounterpartDownload(downloadedA = true, downloadedB = false))
        assertTrue(AvPairCache.needsCounterpartDownload(downloadedA = false, downloadedB = true))
        assertFalse(AvPairCache.needsCounterpartDownload(downloadedA = true, downloadedB = true))
        assertFalse(AvPairCache.needsCounterpartDownload(downloadedA = false, downloadedB = false))
    }

    @Test
    fun queueVideoSwappedToAudioShowsAudioIndicatorAndAlbumCover() {
        // Next queue track is the music video, mode is Audio: after the swap the audio
        // side plays. Its queue item may carry a video-frame thumbnail and a "Video"
        // description guessed from that shape — indicator must still read Dźwięk and
        // the cover must be the album cover, never the frame.
        assertFalse(
            avIsActualVideo(
                videoType = "MUSIC_VIDEO_TYPE_ATV",
                counterpartIsVideo = true,
                descriptionIsVideo = true,
            ),
        )
        // Type unknown, pair known: counterpart is the video, so this side is audio.
        assertFalse(
            avIsActualVideo(
                videoType = null,
                counterpartIsVideo = true,
                descriptionIsVideo = true,
            ),
        )
        val frame = "https://i.ytimg.com/vi/vid1/maxresdefault.jpg"
        assertTrue(avIsVideoFrameArtwork(frame))
        assertEquals(
            "https://is1-ssl.mzstatic.com/album/1000x1000.jpg",
            avCoverForAudio(frame, "https://is1-ssl.mzstatic.com/album/1000x1000.jpg"),
        )
        // No album cover known yet: null (lookup lands later), not the frame.
        assertNull(avCoverForAudio(frame, null))
        // Real album artwork stays.
        val album = "https://lh3.googleusercontent.com/cover=w544-h544"
        assertEquals(album, avCoverForAudio(album, null))
    }

    @Test
    fun manualToggleBothWaysKeepsIndicatorOnActualVersion() {
        // To Teledysk: OMV plays, indicator Teledysk even if description says Song.
        assertTrue(
            avIsActualVideo(
                videoType = "MUSIC_VIDEO_TYPE_OMV",
                counterpartIsVideo = false,
                descriptionIsVideo = false,
            ),
        )
        // Back to Dźwięk: ATV plays, indicator Dźwięk even with a frame thumbnail.
        assertFalse(
            avIsActualVideo(
                videoType = "MUSIC_VIDEO_TYPE_ATV",
                counterpartIsVideo = true,
                descriptionIsVideo = true,
            ),
        )
        // No type and no pair: description is the only signal left.
        assertTrue(avIsActualVideo(null, null, descriptionIsVideo = true))
        assertFalse(avIsActualVideo(null, null, descriptionIsVideo = false))
    }

    @Test
    fun coverAndRemixAreNotCertainPairs() {
        // The gate that decides what may enter the pair cache at all: a cover/remix/live
        // candidate is never picked, so it can never be synced as "the same song".
        val source = AvSource("aud1", "Bad Romance", "Lady Gaga", 295)
        val candidates =
            listOf(
                AvCandidate("cover1", "Bad Romance (Cover)", listOf("Some Singer"), "MUSIC_VIDEO_TYPE_UGC", 290),
                AvCandidate("remix1", "Lady Gaga - Bad Romance (Remix)", listOf("Lady Gaga"), "MUSIC_VIDEO_TYPE_OMV", 300),
                AvCandidate("live1", "Lady Gaga - Bad Romance (Live)", listOf("Lady Gaga"), "MUSIC_VIDEO_TYPE_OMV", 310),
            )
        assertNull(pickCertainMusicVideo(source, candidates))
    }
}

class SwipeQueueActionTest {
    @Test
    fun autoFollowsQueue() {
        // Ordinary queue / album: append. Radio and Endless queue (blocked): play next.
        assertEquals(
            SwipeQueueAction.ADD_TO_QUEUE,
            swipeQueueAction(SwipeQueueSetting.AUTO, blocked = false, last = null),
        )
        assertEquals(
            SwipeQueueAction.PLAY_NEXT,
            swipeQueueAction(SwipeQueueSetting.AUTO, blocked = true, last = null),
        )
    }

    @Test
    fun lastUsedWinsAndFallsBackToAuto() {
        assertEquals(
            SwipeQueueAction.PLAY_NEXT,
            swipeQueueAction(SwipeQueueSetting.LAST, blocked = false, last = SwipeQueueAction.PLAY_NEXT),
        )
        assertEquals(
            SwipeQueueAction.ADD_TO_QUEUE,
            swipeQueueAction(SwipeQueueSetting.LAST, blocked = true, last = SwipeQueueAction.ADD_TO_QUEUE),
        )
        // Nothing used yet: behaves like Automatically.
        assertEquals(
            SwipeQueueAction.ADD_TO_QUEUE,
            swipeQueueAction(SwipeQueueSetting.LAST, blocked = false, last = null),
        )
        assertEquals(
            SwipeQueueAction.PLAY_NEXT,
            swipeQueueAction(SwipeQueueSetting.LAST, blocked = true, last = null),
        )
    }

    @Test
    fun alwaysOptionsIgnoreQueue() {
        for (blocked in listOf(false, true)) {
            assertEquals(
                SwipeQueueAction.ADD_TO_QUEUE,
                swipeQueueAction(SwipeQueueSetting.ALWAYS_ADD, blocked, SwipeQueueAction.PLAY_NEXT),
            )
            assertEquals(
                SwipeQueueAction.PLAY_NEXT,
                swipeQueueAction(SwipeQueueSetting.ALWAYS_NEXT, blocked, SwipeQueueAction.ADD_TO_QUEUE),
            )
        }
    }

    @Test
    fun storedValuesRoundTrip() {
        assertEquals(SwipeQueueSetting.AUTO, SwipeQueueSetting.parse(null))
        assertEquals(SwipeQueueSetting.AUTO, SwipeQueueSetting.parse("auto"))
        assertEquals(SwipeQueueSetting.LAST, SwipeQueueSetting.parse("last"))
        assertEquals(SwipeQueueSetting.ALWAYS_ADD, SwipeQueueSetting.parse("always_add"))
        assertEquals(SwipeQueueSetting.ALWAYS_NEXT, SwipeQueueSetting.parse("always_next"))
        assertEquals(null, SwipeQueueAction.parse(null))
        assertEquals(SwipeQueueAction.ADD_TO_QUEUE, SwipeQueueAction.parse("add"))
        assertEquals(SwipeQueueAction.PLAY_NEXT, SwipeQueueAction.parse("next"))
    }
}

class AvTrackChoiceTest {
    @Test
    fun badgeStartsFromGlobalSetting() {
        assertEquals(false, avEffectiveMode(trackChoice = null, globalModeVideo = false))
        assertEquals(true, avEffectiveMode(trackChoice = null, globalModeVideo = true))
    }

    @Test
    fun trackChoiceWinsOverGlobal() {
        assertEquals(true, avEffectiveMode(trackChoice = true, globalModeVideo = false))
        assertEquals(false, avEffectiveMode(trackChoice = false, globalModeVideo = true))
    }

    @Test
    fun oneTapFlipsWhatBadgeShows() {
        // Global Audio, no choice: tap -> teledysk. Global Teledysk, no choice: tap -> audio.
        assertEquals(true, avToggledChoice(trackChoice = null, globalModeVideo = false))
        assertEquals(false, avToggledChoice(trackChoice = null, globalModeVideo = true))
        // Own choice flips against itself, whatever the global says.
        assertEquals(false, avToggledChoice(trackChoice = true, globalModeVideo = false))
        assertEquals(true, avToggledChoice(trackChoice = false, globalModeVideo = true))
    }
}

class AutoSongRadioTest {
    @Test
    fun singleSongRadioQueueIsRecognised() {
        assertTrue(isAutoSongRadioQueue(1, "RDAMVMabc", "abc"))
        assertTrue(shouldLoadAutoSongRadio(autoSongRadioEnabled = true))
        assertFalse(shouldLoadAutoSongRadio(autoSongRadioEnabled = false))
    }

    @Test
    fun albumPlaylistAndExplicitRadioAreUntouched() {
        // Album/playlist queues hold many tracks; explicit radio uses other ids.
        assertFalse(isAutoSongRadioQueue(12, "RDAMVMabc", "abc"))
        assertFalse(isAutoSongRadioQueue(1, "OLAK5uy_album", "abc"))
        assertFalse(isAutoSongRadioQueue(1, "RDAMPLPLabc", "abc"))
        assertFalse(isAutoSongRadioQueue(1, null, "abc"))
        assertFalse(isAutoSongRadioQueue(0, "RDAMVMabc", null))
    }
}
