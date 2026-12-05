package com.nl.launcher.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.DoubleTapAction
import com.nl.launcher.ui.theme.NlColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeMenuSheet(
    doubleTapAction: DoubleTapAction,
    onDoubleTapChange: (DoubleTapAction) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onAddWidget: () -> Unit,
    onEditWidgets: () -> Unit,
    onOpenNlControl: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenControls: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NlColors.Graphite,
        contentColor = NlColors.SoftWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Menu Home",
                style = MaterialTheme.typography.titleMedium,
                color = NlColors.SoftWhite
            )
            Spacer(Modifier.height(12.dp))

            MenuRow(label = "Buka App Drawer", onClick = onOpenDrawer)
            MenuRow(label = "Pencarian", onClick = onOpenSearch)
            MenuRow(label = "Tambah widget", onClick = onAddWidget)
            MenuRow(label = "Atur widget", onClick = onEditWidgets)
            MenuRow(label = "NL Control", onClick = onOpenNlControl)
            MenuRow(label = "Personalisasi", onClick = onOpenStudio)
            MenuRow(label = "Kontrol cepat", onClick = onOpenControls)
            MenuRow(label = "Pengaturan Home Android", onClick = onOpenHomeSettings)

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Aksi ketuk dua kali",
                style = MaterialTheme.typography.labelLarge,
                color = NlColors.Silver
            )
            Spacer(Modifier.height(4.dp))

            DoubleTapAction.entries.forEach { action ->
                MenuRow(
                    label = action.label,
                    selected = action == doubleTapAction,
                    onClick = { onDoubleTapChange(action) }
                )
            }
        }
    }
}

@Composable
private fun MenuRow(
    label: String,
    onClick: () -> Unit,
    selected: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (selected) NlColors.Cyan else NlColors.SoftWhite,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Text(text = "✓", color = NlColors.Cyan)
        }
    }
}
