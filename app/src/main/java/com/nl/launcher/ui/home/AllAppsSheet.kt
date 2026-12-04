package com.nl.launcher.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.AppInfo
import com.nl.launcher.ui.theme.NlColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllAppsSheet(
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NlColors.Graphite,
        contentColor = NlColors.SoftWhite
    ) {
        Text(
            text = "Semua Aplikasi",
            style = MaterialTheme.typography.titleMedium,
            color = NlColors.SoftWhite,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items(items = apps, key = { it.packageName }) { app ->
                AppIcon(
                    app = app,
                    iconSize = 56.dp,
                    showLabel = true,
                    onClick = { onLaunch(app) }
                )
            }
        }
    }
}
