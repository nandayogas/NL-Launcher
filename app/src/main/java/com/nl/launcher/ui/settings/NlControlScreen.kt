package com.nl.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.Appearance
import com.nl.launcher.data.DoubleTapAction
import com.nl.launcher.data.SortMode
import com.nl.launcher.ui.theme.NlColors
import kotlin.math.roundToInt

@Composable
fun NlControlScreen(
    appearance: Appearance,
    columns: Int,
    sortMode: SortMode,
    doubleTapAction: DoubleTapAction,
    hiddenCount: Int,
    onColumnsChange: (Int) -> Unit,
    onSortChange: (SortMode) -> Unit,
    onDoubleTapChange: (DoubleTapAction) -> Unit,
    onOpenStudio: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NlColors.Obsidian)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Kembali",
            style = MaterialTheme.typography.labelLarge,
            color = NlColors.Cyan,
            modifier = Modifier
                .clickable(onClick = onClose)
                .padding(8.dp)
        )
        Text(
            text = "NL Control",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = NlColors.SoftWhite
        )
        Text(
            text = "Atur NL Launcher dari satu tempat.",
            style = MaterialTheme.typography.bodyMedium,
            color = NlColors.Silver
        )
        Spacer(Modifier.height(20.dp))

        SectionCard(title = "Tampilan") {
            ActionRow(
                title = "Personalisasi Studio",
                summary = "Ikon ${(appearance.iconScale * 100).roundToInt()}%, " +
                    "${appearance.iconShape.label.lowercase()}, " +
                    "dock ${appearance.dockSlots} ikon, blur ${(appearance.blurIntensity * 100).roundToInt()}%",
                onClick = onOpenStudio
            )
        }

        SectionCard(title = "App Drawer") {
            ChoiceRow(
                title = "Kolom",
                options = listOf(3, 4, 5),
                selected = columns,
                label = { "$it kolom" },
                onSelect = onColumnsChange
            )
            ChoiceRow(
                title = "Urutan",
                options = SortMode.entries.toList(),
                selected = sortMode,
                label = { if (it == SortMode.AZ) "A-Z" else "Terbaru" },
                onSelect = onSortChange
            )
            Text(
                text = "$hiddenCount aplikasi disembunyikan. Buka filter Tersembunyi di drawer untuk mengelolanya.",
                style = MaterialTheme.typography.bodySmall,
                color = NlColors.Silver,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        SectionCard(title = "Gestur") {
            ChoiceRow(
                title = "Ketuk dua kali",
                options = DoubleTapAction.entries.toList(),
                selected = doubleTapAction,
                label = { it.label },
                onSelect = onDoubleTapChange
            )
            Text(
                text = "Swipe ke atas: App Drawer. Swipe ke bawah: pencarian. Tekan lama di Home: menu Home.",
                style = MaterialTheme.typography.bodySmall,
                color = NlColors.Silver,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        SectionCard(title = "Panduan") {
            ActionRow(
                title = "Tampilkan ulang panduan awal",
                summary = "Buka kembali langkah pengenalan NL Launcher",
                onClick = onReplayOnboarding
            )
        }

        SectionCard(title = "Tentang") {
            Text(
                text = "NL Launcher 1.0.0",
                style = MaterialTheme.typography.bodyLarge,
                color = NlColors.SoftWhite
            )
            Text(
                text = "Redefine Your Android Experience.",
                style = MaterialTheme.typography.bodySmall,
                color = NlColors.Silver
            )
            Text(
                text = "com.nl.launcher",
                style = MaterialTheme.typography.labelSmall,
                color = NlColors.Silver,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(NlColors.Graphite)
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = NlColors.Cyan
        )
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun ActionRow(title: String, summary: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = NlColors.SoftWhite
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = NlColors.Silver
            )
        }
        Text(
            text = "›",
            style = MaterialTheme.typography.titleMedium,
            color = NlColors.Silver
        )
    }
}

@Composable
private fun <T> ChoiceRow(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = NlColors.Silver
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    label = { Text(label(option)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = NlColors.GraphiteLight,
                        labelColor = NlColors.Silver,
                        selectedContainerColor = NlColors.CyanDim,
                        selectedLabelColor = NlColors.Cyan
                    )
                )
            }
        }
    }
}
