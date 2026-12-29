package com.maxrave.simpmusic.ui.screen.player

import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Marek, 2026-12-25: "Napraw przewijanie co 10 s", "Czasem złe działa".
//
// The old gesture used detectTapGestures, which failed him in several ways at once:
//  - its double-tap window is the platform default (~300 ms), so a slightly slower
//    double tap fell apart into two single taps (overlay toggled twice, no seek);
//  - pointerInput(Unit) captured the first composition's callbacks, so the seek was
//    computed from a stale timeline position;
//  - a third/fourth quick tap started a brand-new pair instead of adding another
//    10 s the way YouTube does.
//
// This detector: 450 ms to complete a double tap, then every further tap on the same
// side within 800 ms adds another 10 s immediately. A single tap is only reported
// once the double-tap window has passed, so it can never fire on the first half of
// a double tap. Callbacks are read through rememberUpdatedState, never captured stale.
private const val DOUBLE_TAP_WINDOW_MS = 450L
private const val SEEK_CHAIN_WINDOW_MS = 800L
private const val MAX_TAP_DURATION_MS = 400L

@Composable
internal fun Modifier.doubleTapSeek(
    onTap: (Offset, IntSize) -> Unit,
    onSeek: (Int) -> Unit,
): Modifier {
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnSeek by rememberUpdatedState(onSeek)
    return pointerInput(Unit) {
        coroutineScope {
        var pendingTap: Offset? = null
        var pendingTapTime = 0L
        var pendingJob: Job? = null
        var chainSide = 0 // -1 left, +1 right, 0 no chain
        var chainUntil = 0L

        fun flushPendingTap() {
            val tap = pendingTap ?: return
            pendingTap = null
            pendingJob?.cancel()
            pendingJob = null
            currentOnTap(tap, size)
        }

        awaitPointerEventScope {
            while (true) {
                val down = awaitFirstDown(requireUnconsumed = false)
                down.consume()
                val up = waitForUpOrCancellation()
                if (up == null) {
                    // Dragged (pager swipe / scroll) or cancelled: not a tap, and it
                    // must not eat a pending single tap either.
                    continue
                }
                up.consume()
                if (up.uptimeMillis - down.uptimeMillis > MAX_TAP_DURATION_MS) {
                    // Long press: not a tap.
                    continue
                }
                val now = up.uptimeMillis
                val side = if (up.position.x < size.width / 2f) -1 else 1

                when {
                    // Already seeking: each extra tap on the same side adds 10 s now.
                    chainSide == side && now <= chainUntil -> {
                        currentOnSeek(side * 10)
                        chainUntil = now + SEEK_CHAIN_WINDOW_MS
                    }
                    // Second tap of a double tap on the same side.
                    pendingTap != null &&
                        now - pendingTapTime <= DOUBLE_TAP_WINDOW_MS &&
                        (pendingTap!!.x < size.width / 2f) == (side < 0) -> {
                        pendingTap = null
                        pendingJob?.cancel()
                        pendingJob = null
                        currentOnSeek(side * 10)
                        chainSide = side
                        chainUntil = now + SEEK_CHAIN_WINDOW_MS
                    }
                    // A fresh first tap. A pending tap on the other side is a real
                    // single tap, so report it before starting over.
                    else -> {
                        flushPendingTap()
                        chainSide = 0
                        pendingTap = up.position
                        pendingTapTime = now
                        pendingJob = launch {
                            delay(DOUBLE_TAP_WINDOW_MS)
                            flushPendingTap()
                        }
                    }
                }
            }
        }
    }
    }
}
