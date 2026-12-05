package com.nl.launcher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.nl.launcher.ui.theme.NlColors

/**
 * Wallpaper gradien dengan parallax saat halaman digeser dan blur saat drawer terbuka.
 * [pageOffset] dan [blurProgress] dibaca di fase draw (lambda), sehingga animasi tidak memicu recompose.
 *
 * Catatan: RenderEffect hanya berjalan di Android 12 (API 31) ke atas. Di versi lebih lama,
 * blur diabaikan dan efek gelap dari HomeScreen tetap memberi kesan fokus ke drawer.
 */
@Composable
fun ParallaxWallpaper(
    pageOffset: () -> Float,
    blurProgress: () -> Float = { 0f },
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val parallaxPx = with(density) { 60.dp.toPx() }
    val maxBlurPx = with(density) { 18.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                val blur = blurProgress() * maxBlurPx
                renderEffect = if (blur > 0.5f) BlurEffect(blur, blur) else null
            }
            .background(
                Brush.verticalGradient(
                    listOf(NlColors.Obsidian, NlColors.Graphite, NlColors.Obsidian)
                )
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = -pageOffset() * parallaxPx }
        ) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x3322D3EE), Color.Transparent),
                    center = Offset(size.width * 0.8f, size.height * 0.18f),
                    radius = size.maxDimension * 0.55f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1FB8BCC4), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.75f),
                    radius = size.maxDimension * 0.5f
                )
            )
        }
    }
}
