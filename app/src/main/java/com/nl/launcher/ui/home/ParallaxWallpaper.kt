package com.nl.launcher.ui.home

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.nl.launcher.ui.theme.NlColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

private const val MAX_WALLPAPER_WIDTH = 1600

/**
 * Wallpaper dengan parallax saat halaman digeser dan blur saat drawer terbuka.
 * [pageOffset] dan [blurProgress] dibaca di fase draw (lambda), sehingga animasi tidak memicu recompose.
 *
 * Blur sungguhan (RenderEffect) hanya berjalan di Android 12 (API 31) ke atas.
 */
@Composable
fun ParallaxWallpaper(
    pageOffset: () -> Float,
    wallpaperPath: String?,
    blurIntensity: Float,
    blurProgress: () -> Float = { 0f },
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val parallaxPx = with(density) { 40.dp.toPx() }
    val maxBlurPx = with(density) { (24.dp * blurIntensity).toPx() }

    val wallpaper by produceState<ImageBitmap?>(initialValue = null, key1 = wallpaperPath) {
        value = wallpaperPath?.let { path -> withContext(Dispatchers.IO) { decodeWallpaper(path) } }
    }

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
        val photo = wallpaper
        if (photo != null) {
            // Sedikit diperbesar agar tepi tidak terlihat saat parallax bergeser.
            Image(
                bitmap = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.25f
                        scaleY = 1.25f
                        translationX = -pageOffset() * parallaxPx
                    }
            )
        } else {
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
}

/** Decode gambar dengan downsample agar tidak memakan memori berlebihan. */
private fun decodeWallpaper(path: String): ImageBitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    val sample = max(1, bounds.outWidth / MAX_WALLPAPER_WIDTH)
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    BitmapFactory.decodeFile(path, options)?.asImageBitmap()
}.getOrNull()
