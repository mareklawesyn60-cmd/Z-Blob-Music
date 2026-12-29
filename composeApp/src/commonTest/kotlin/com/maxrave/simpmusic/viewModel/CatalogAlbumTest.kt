package com.maxrave.simpmusic.viewModel

import com.maxrave.domain.data.model.browse.album.Track
import kotlin.test.Test
import kotlin.test.assertEquals

class CatalogAlbumTest {
    private fun track(
        title: String,
        available: Boolean,
        durationSeconds: Int?,
    ) = Track(
        album = null,
        artists = null,
        duration = null,
        durationSeconds = durationSeconds,
        isAvailable = available,
        isExplicit = false,
        likeStatus = null,
        thumbnails = null,
        title = title,
        videoId = if (available) "yt-$title" else "catalog-unmatched:1:0:1",
        videoType = "MUSIC_VIDEO_TYPE_ATV",
        category = null,
        feedbackTokens = null,
        resultType = null,
    )

    @Test
    fun playableTracksSkipUnmatchedKeepingOrder() {
        val tracks =
            listOf(
                track("A", available = true, durationSeconds = 200),
                track("B", available = false, durationSeconds = 180),
                track("C", available = true, durationSeconds = 220),
            )
        assertEquals(listOf("A", "C"), catalogPlayableTracks(tracks).map { it.title })
    }

    @Test
    fun albumLengthFormatsMinutesAndHours() {
        assertEquals(
            "10:00",
            formatCatalogAlbumLength(
                listOf(
                    track("A", available = true, durationSeconds = 200),
                    track("B", available = false, durationSeconds = 400),
                ),
            ),
        )
        assertEquals(
            "1:28:03",
            formatCatalogAlbumLength(listOf(track("A", available = true, durationSeconds = 5283))),
        )
        assertEquals("", formatCatalogAlbumLength(emptyList()))
    }
}
