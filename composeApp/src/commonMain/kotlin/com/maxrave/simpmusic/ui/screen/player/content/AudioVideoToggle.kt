package com.maxrave.simpmusic.ui.screen.player.content

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.maxrave.simpmusic.expect.ui.rememberBackdrop
import com.maxrave.simpmusic.ui.component.LiquidGlassContainer
import com.maxrave.simpmusic.ui.icon.Movie
import com.maxrave.simpmusic.ui.icon.MusicNote
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.theme.LocalLiquidGlassEnabled
import org.jetbrains.compose.resources.stringResource
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.audio
import simpmusic.composeapp.generated.resources.audio_video_toggle_video

/** Which player style the Audio / Teledysk toggle is dressing for. */
internal enum class AvToggleStyle { APPLE_MUSIC, SPOTIFY, M3_EXPRESSIVE, SOUNDCLOUD }

/**
 * The Audio / Teledysk switch in the exact style of the app's bottom navigation bar
 * (Marek's request): a liquid-glass capsule (the same [LiquidGlassContainer] mechanism
 * the nav bar's glass uses) with two segments, the active one an inner capsule with a
 * light outline, icon above label, and no divider line between the segments. Only the
 * size differs from the nav bar — smaller, fitted to the player. With liquid glass off
 * it falls back to the flat nav bar's language: surfaceContainer capsule,
 * surfaceContainerHighest indicator, primary active content.
 *
 * [videoSelected] is the version actually playing; [switchingTo] shows the search
 * spinner on the side being searched for and blocks double taps.
 */
@Composable
internal fun AudioVideoToggle(
    style: AvToggleStyle,
    videoSelected: Boolean,
    switchingTo: Boolean?,
    onSelect: (Boolean) -> Unit,
    videoUnavailable: Boolean = false,
    audioUnavailable: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val glassOn = LocalLiquidGlassEnabled.current
    val segmentWidth = 92.dp
    val barHeight = 54.dp
    val inset = 4.dp
    val indicatorOffset by animateDpAsState(
        targetValue = if (videoSelected) segmentWidth else 0.dp,
        animationSpec = spring(),
        label = "avToggleIndicator",
    )
    val content: @Composable () -> Unit = {
        Box(
            modifier = Modifier.width(segmentWidth * 2 + inset * 2).height(barHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            // Inner capsule of the active segment, sliding like the nav bar's blob.
            Box(
                modifier =
                    Modifier
                        .offset(x = inset + indicatorOffset)
                        .width(segmentWidth)
                        .height(barHeight - inset * 2)
                        .clip(CircleShape)
                        .background(
                            if (glassOn) {
                                Color.White.copy(alpha = 0.16f)
                            } else {
                                colors.surfaceContainerHighest
                            },
                        ).border(
                            width = 1.dp,
                            color =
                                if (glassOn) {
                                    Color.White.copy(alpha = 0.45f)
                                } else {
                                    colors.outline.copy(alpha = 0.35f)
                                },
                            shape = CircleShape,
                        ),
            )
            Row(modifier = Modifier.padding(horizontal = inset)) {
                AvSegment(
                    selected = !videoSelected,
                    unavailable = audioUnavailable,
                    loading = switchingTo == false,
                    enabled = switchingTo == null,
                    width = segmentWidth,
                    glassOn = glassOn,
                    icon = SimpIcons.MusicNote,
                    label = stringResource(Res.string.audio),
                    onClick = { onSelect(false) },
                )
                AvSegment(
                    selected = videoSelected,
                    unavailable = videoUnavailable,
                    loading = switchingTo == true,
                    enabled = switchingTo == null,
                    width = segmentWidth,
                    glassOn = glassOn,
                    icon = SimpIcons.Movie,
                    label = stringResource(Res.string.audio_video_toggle_video),
                    onClick = { onSelect(true) },
                )
            }
        }
    }
    if (glassOn) {
        LiquidGlassContainer(
            backdrop = rememberBackdrop(colors.surface),
            modifier = modifier,
            shape = CircleShape,
        ) {
            content()
        }
    } else {
        Box(
            modifier =
                modifier
                    .clip(CircleShape)
                    .background(colors.surfaceContainer),
        ) {
            content()
        }
    }
}

@Composable
private fun AvSegment(
    selected: Boolean,
    unavailable: Boolean = false,
    loading: Boolean,
    enabled: Boolean,
    width: androidx.compose.ui.unit.Dp,
    glassOn: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val baseColor =
        when {
            glassOn && selected -> Color.White
            glassOn -> Color.White.copy(alpha = 0.75f)
            selected -> colors.primary
            else -> colors.onSurfaceVariant
        }
    val contentColor by animateColorAsState(
        targetValue =
            if (unavailable && !selected) baseColor.copy(alpha = 0.38f) else baseColor,
        animationSpec = tween(220),
        label = "avToggleContent",
    )
    Column(
        modifier =
            Modifier
                .width(width)
                .fillMaxHeight()
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    enabled = enabled,
                    onClick = onClick,
                ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = contentColor,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}
