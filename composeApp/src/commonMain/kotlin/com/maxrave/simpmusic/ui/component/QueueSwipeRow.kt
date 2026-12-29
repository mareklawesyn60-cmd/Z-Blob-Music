package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.ui.icon.Delete
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.icon.SkipNext
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Spotify/YT Music queue swipe: swipe left removes the track from the queue (trash icon),
 * swipe right moves it to play next (skip-next icon). The icons sit on a transparent
 * background (Marek: no blue or red swipe background), readable over the app/liquid-glass
 * backdrop. A short swipe springs back; past the threshold the row slides out and the
 * action fires. Horizontal only, so vertical list scrolling and the long-press drag
 * reorder keep working. [enabled] is false for the track now playing, which must never
 * be swiped away.
 */
@Composable
fun QueueSwipeRow(
    enabled: Boolean,
    onSwipeLeftRemove: () -> Unit,
    onSwipeRightPlayNext: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    // Rows are keyed by track but their queue index shifts as the queue changes; always call
    // the latest callbacks, not the ones captured when the gesture detector was created.
    val currentOnRemove by rememberUpdatedState(onSwipeLeftRemove)
    val currentOnPlayNext by rememberUpdatedState(onSwipeRightPlayNext)
    val offsetX = remember { Animatable(0f) }
    val thresholdPx = with(LocalDensity.current) { 96.dp.toPx() }
    val exitPx = with(LocalDensity.current) { 480.dp.toPx() }

    Box(modifier = modifier.clip(RoundedCornerShape(12.dp))) {
        val x = offsetX.value
        if (x != 0f) {
            val removing = x < 0f
            // Transparent background: only the icon shows in the revealed strip.
            Box(
                modifier =
                    Modifier
                        .align(if (removing) Alignment.CenterEnd else Alignment.CenterStart)
                        .width(with(LocalDensity.current) { abs(x).toDp() })
                        .fillMaxHeight()
                        .background(Color.Transparent),
                contentAlignment = if (removing) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Icon(
                    imageVector = if (removing) SimpIcons.Delete else SimpIcons.SkipNext,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 20.dp).size(24.dp),
                )
            }
        }
        Box(
            modifier =
                Modifier
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .background(Color.Transparent)
                    .then(
                        if (enabled) {
                            Modifier.pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        scope.launch {
                                            when {
                                                offsetX.value <= -thresholdPx -> {
                                                    offsetX.animateTo(-exitPx, tween(180))
                                                    currentOnRemove()
                                                    offsetX.snapTo(0f)
                                                }
                                                offsetX.value >= thresholdPx -> {
                                                    offsetX.animateTo(exitPx, tween(180))
                                                    currentOnPlayNext()
                                                    offsetX.snapTo(0f)
                                                }
                                                else -> offsetX.animateTo(0f, tween(220))
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        scope.launch { offsetX.animateTo(0f, tween(220)) }
                                    },
                                ) { change, dragAmount ->
                                    change.consume()
                                    scope.launch {
                                        offsetX.snapTo(
                                            (offsetX.value + dragAmount)
                                                .coerceIn(-exitPx, exitPx),
                                        )
                                    }
                                }
                            }
                        } else {
                            Modifier
                        },
                    ),
        ) {
            content()
        }
    }
}
