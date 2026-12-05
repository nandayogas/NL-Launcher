package com.nl.launcher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.AppInfo
import com.nl.launcher.ui.theme.NlColors

@Composable
fun Dock(
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x33FFFFFF), Color(0x12FFFFFF))
                )
            )
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(30.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        apps.forEach { app ->
            AppIcon(
                app = app,
                iconSize = if (apps.size >= 5) 40.dp else 46.dp,
                showLabel = false,
                onClick = { onLaunch(app) }
            )
        }
        DrawerButton(onClick = onOpenDrawer)
    }
}

@Composable
private fun DrawerButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(NlColors.CyanDim)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Ikon grid 3x3 digambar manual agar tidak butuh library ikon tambahan.
        Canvas(Modifier.size(20.dp)) {
            val step = size.width / 3f
            val radius = size.width / 14f
            for (row in 0..2) {
                for (col in 0..2) {
                    drawCircle(
                        color = NlColors.SoftWhite,
                        radius = radius,
                        center = Offset(step * col + step / 2f, step * row + step / 2f)
                    )
                }
            }
        }
    }
}
