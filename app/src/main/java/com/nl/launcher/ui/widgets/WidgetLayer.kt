package com.nl.launcher.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.nl.launcher.data.PlacedWidget
import com.nl.launcher.ui.theme.NlColors
import kotlin.math.roundToInt

private const val MIN_WIDGET_W = 96f
private const val MIN_WIDGET_H = 72f

/**
 * Lapisan widget di atas halaman Home.
 * Mode atur: seret untuk memindah, seret pojok kanan bawah untuk ubah ukuran, tombol ✕ untuk menghapus.
 */
@Composable
fun WidgetLayer(
    widgets: List<PlacedWidget>,
    editMode: Boolean,
    hostManager: WidgetHostManager,
    onPlace: (id: Long, x: Float, y: Float) -> Unit,
    onSize: (id: Long, width: Float, height: Float) -> Unit,
    onRemove: (PlacedWidget) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Widget aplikasi hanya menerima update saat Home terlihat.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, hostManager) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> hostManager.start()
                Lifecycle.Event.ON_STOP -> hostManager.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val boundsW = maxWidth.value
        val boundsH = maxHeight.value

        if (editMode) {
            // Ketuk area kosong untuk keluar dari mode atur.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { onDone() })
                    }
            )
        }

        widgets.forEach { widget ->
            key(widget.id) {
                WidgetItem(
                    widget = widget,
                    editMode = editMode,
                    boundsW = boundsW,
                    boundsH = boundsH,
                    hostManager = hostManager,
                    onPlace = onPlace,
                    onSize = onSize,
                    onRemove = onRemove
                )
            }
        }

        if (editMode) {
            Button(
                onClick = onDone,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NlColors.Cyan,
                    contentColor = NlColors.Obsidian
                )
            ) {
                Text("Selesai")
            }
        }
    }
}

@Composable
private fun WidgetItem(
    widget: PlacedWidget,
    editMode: Boolean,
    boundsW: Float,
    boundsH: Float,
    hostManager: WidgetHostManager,
    onPlace: (id: Long, x: Float, y: Float) -> Unit,
    onSize: (id: Long, width: Float, height: Float) -> Unit,
    onRemove: (PlacedWidget) -> Unit
) {
    val density = LocalDensity.current.density
    val latest by rememberUpdatedState(widget)

    // Gerakan sementara selama seret; baru disimpan saat jari dilepas.
    var dragDx by remember(widget.id) { mutableFloatStateOf(0f) }
    var dragDy by remember(widget.id) { mutableFloatStateOf(0f) }
    var resizeDw by remember(widget.id) { mutableFloatStateOf(0f) }
    var resizeDh by remember(widget.id) { mutableFloatStateOf(0f) }

    val currentWidth = (widget.width + resizeDw).coerceAtLeast(MIN_WIDGET_W)
    val currentHeight = (widget.height + resizeDh).coerceAtLeast(MIN_WIDGET_H)

    Box(
        modifier = Modifier
            .offset(x = widget.x.dp, y = widget.y.dp)
            .size(width = currentWidth.dp, height = currentHeight.dp)
            .graphicsLayer {
                translationX = dragDx * density
                translationY = dragDy * density
            }
    ) {
        val kind = widget.kind
        if (kind != null) {
            NativeWidgetView(kind = kind, modifier = Modifier.fillMaxSize())
        } else {
            AppWidgetContent(
                appWidgetId = widget.appWidgetId,
                widthDp = currentWidth,
                heightDp = currentHeight,
                hostManager = hostManager
            )
        }

        if (editMode) {
            // Lapisan penangkap sentuh di atas widget aplikasi agar seret tetap bekerja.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(1.dp, NlColors.Cyan, RoundedCornerShape(24.dp))
                    .pointerInput(widget.id) {
                        detectDragGestures(
                            onDrag = { change, drag ->
                                change.consume()
                                dragDx += drag.x / density
                                dragDy += drag.y / density
                            },
                            onDragEnd = {
                                val w = latest
                                val nx = (w.x + dragDx).coerceIn(0f, (boundsW - w.width).coerceAtLeast(0f))
                                val ny = (w.y + dragDy).coerceIn(0f, (boundsH - w.height).coerceAtLeast(0f))
                                dragDx = 0f
                                dragDy = 0f
                                onPlace(w.id, nx, ny)
                            },
                            onDragCancel = {
                                dragDx = 0f
                                dragDy = 0f
                            }
                        )
                    }
            )

            // Tombol hapus
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(NlColors.Graphite)
                    .clickable { onRemove(latest) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✕",
                    style = MaterialTheme.typography.labelMedium,
                    color = NlColors.SoftWhite
                )
            }

            // Pegangan ubah ukuran
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(NlColors.Cyan)
                    .pointerInput(widget.id) {
                        detectDragGestures(
                            onDrag = { change, drag ->
                                change.consume()
                                resizeDw += drag.x / density
                                resizeDh += drag.y / density
                            },
                            onDragEnd = {
                                val w = latest
                                val nw = (w.width + resizeDw).coerceIn(
                                    MIN_WIDGET_W,
                                    (boundsW - w.x).coerceAtLeast(MIN_WIDGET_W)
                                )
                                val nh = (w.height + resizeDh).coerceIn(
                                    MIN_WIDGET_H,
                                    (boundsH - w.y).coerceAtLeast(MIN_WIDGET_H)
                                )
                                resizeDw = 0f
                                resizeDh = 0f
                                onSize(w.id, nw, nh)
                            },
                            onDragCancel = {
                                resizeDw = 0f
                                resizeDh = 0f
                            }
                        )
                    }
            )
        }
    }
}

@Composable
private fun AppWidgetContent(
    appWidgetId: Int,
    widthDp: Float,
    heightDp: Float,
    hostManager: WidgetHostManager
) {
    val context = LocalContext.current
    val view = remember(appWidgetId) { hostManager.view(appWidgetId, context) }
    AndroidView(
        factory = { view },
        update = {
            // Beri tahu provider ukuran baru agar layout-nya menyesuaikan.
            val w = widthDp.roundToInt()
            val h = heightDp.roundToInt()
            it.updateAppWidgetSize(null, w, h, w, h)
        },
        modifier = Modifier.fillMaxSize()
    )
}
