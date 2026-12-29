package com.maxrave.simpmusic.ui.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.repository.CommonRepository
import com.maxrave.simpmusic.ui.theme.LocalExtendedLiquidGlass
import kotlinx.coroutines.delay
import org.koin.compose.koinInject
import kotlin.math.ceil

/**
 * Marek 1.5.1: behind the big glass cards (Library, Analytics) his own recently
 * played songs' covers show through — a dimmed, blurred collage that slowly rotates
 * through that artwork (liked songs when nothing was played yet). Only with extended
 * liquid glass; no covers at all, no background.
 * The dim follows the "Liquid glass look" slider so cards stay readable.
 */
@Composable
fun LikedCoversBackground(
    modifier: Modifier = Modifier,
    commonRepository: CommonRepository = koinInject(),
) {
    if (!LocalExtendedLiquidGlass.current) return
    val glassBgMode by koinInject<DataStoreManager>().glassBackgroundMode.collectAsStateWithLifecycle(initialValue = DataStoreManager.GLASS_BG_COVERS)
    if (glassBgMode == DataStoreManager.GLASS_BG_ACCENT) {
        // Marek 1.5.2: theme-color accent background instead of covers.
        val accent = MaterialTheme.colorScheme.primary
        val tint = LiquidGlassLook.tint
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                accent.copy(alpha = 0.7f - 0.25f * tint),
                                Color.Black.copy(alpha = 0.55f + 0.2f * tint),
                            ),
                        ),
                    ),
        )
        return
    }
    val recent by commonRepository.getRecentSongThumbnails(24).collectAsStateWithLifecycle(initialValue = emptyList())
    val liked by commonRepository.getLikedSongThumbnails(24).collectAsStateWithLifecycle(initialValue = emptyList())
    val covers = if (recent.isNotEmpty()) recent else liked
    val distinct = remember(covers) { covers.distinct() }
    if (distinct.isEmpty()) return

    var offset by remember { mutableIntStateOf(0) }
    LaunchedEffect(distinct) {
        while (true) {
            delay(15_000)
            offset += 6
        }
    }
    val tint = LiquidGlassLook.tint
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = 3
        val cell = maxWidth / columns
        val rows = ceil(maxHeight / cell).toInt() + 1
        Crossfade(
            targetState = offset,
            animationSpec = tween(durationMillis = 1_200),
            modifier = Modifier.fillMaxSize().blur(10.dp),
        ) { start ->
            Column {
                repeat(rows) { row ->
                    Row {
                        repeat(columns) { column ->
                            val url = distinct[(start + row * columns + column) % distinct.size]
                            AsyncImage(
                                model =
                                    ImageRequest
                                        .Builder(LocalPlatformContext.current)
                                        .data(url)
                                        .crossfade(true)
                                        .build(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(cell),
                            )
                        }
                    }
                }
            }
        }
        // Dim over the collage: Clear lets more cover through, Tinted darkens it.
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.36f + 0.34f * tint)),
        )
    }
}
