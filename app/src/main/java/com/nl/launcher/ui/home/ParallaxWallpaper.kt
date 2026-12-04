package com.nl.launcher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.nl.launcher.ui.theme.NlColors

/**
 * Wallpaper sementara berupa gradien obsidian dengan dua cahaya lembut.
 * [pageOffset] dibaca di fase layout (lambda), jadi geser halaman tidak memicu recompose.
 */
@Composable
fun ParallaxWallpaper(
    pageOffset: () -> Float,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val parallaxPx = with(density) { 60.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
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
