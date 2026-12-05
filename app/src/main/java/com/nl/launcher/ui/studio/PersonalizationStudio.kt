package com.nl.launcher.ui.studio

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.AccentColor
import com.nl.launcher.data.Appearance
import com.nl.launcher.data.IconPacks
import com.nl.launcher.data.ThemeMode
import com.nl.launcher.data.AppInfo
import com.nl.launcher.data.ICON_SCALE_MAX
import com.nl.launcher.data.ICON_SCALE_MIN
import com.nl.launcher.data.IconShape
import com.nl.launcher.data.LABEL_SCALE_MAX
import com.nl.launcher.data.LABEL_SCALE_MIN
import com.nl.launcher.ui.home.AppIcon
import com.nl.launcher.ui.home.Dock
import com.nl.launcher.ui.home.ParallaxWallpaper
import com.nl.launcher.ui.theme.NlColors
import kotlin.math.roundToInt

@Composable
fun PersonalizationStudio(
    appearance: Appearance,
    previewApps: List<AppInfo>,
    onWallpaperPicked: (Uri) -> Unit,
    onResetWallpaper: () -> Unit,
    onIconScale: (Float) -> Unit,
    onIconShape: (IconShape) -> Unit,
    onLabelScale: (Float) -> Unit,
    onHomeColumns: (Int) -> Unit,
    onDockSlots: (Int) -> Unit,
    onBlur: (Float) -> Unit,
    iconPacks: List<IconPacks.PackInfo>,
    onThemeMode: (ThemeMode) -> Unit,
    onAccent: (AccentColor) -> Unit,
    onIconPack: (String?) -> Unit,
    onClose: () -> Unit
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onWallpaperPicked(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NlColors.Obsidian)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Kembali",
                style = MaterialTheme.typography.labelLarge,
                color = NlColors.Cyan,
                modifier = Modifier
                    .clickable(onClick = onClose)
                    .padding(8.dp)
            )
        }

        Text(
            text = "Personalisasi Studio",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = NlColors.SoftWhite
        )
        Spacer(Modifier.height(16.dp))

        // Live preview memakai pengaturan aktif dan aplikasi sungguhan.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(28.dp))
        ) {
            ParallaxWallpaper(
                pageOffset = { 0f },
                wallpaperPath = appearance.wallpaperPath,
                blurIntensity = 0f
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 20.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (previewApps.isEmpty()) {
                    Text(
                        text = "Memuat aplikasi…",
                        color = NlColors.Silver,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    previewApps
                        .take(appearance.homeColumns * 2)
                        .chunked(appearance.homeColumns)
                        .forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                row.forEach { app ->
                                    AppIcon(
                                        app = app,
                                        iconSize = 52.dp,
                                        showLabel = true,
                                        onClick = {}
                                    )
                                }
                            }
                        }
                }

                Spacer(Modifier.weight(1f))

                Dock(
                    apps = previewApps.take(appearance.dockSlots),
                    onLaunch = {},
                    onOpenDrawer = {},
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Wallpaper
        Text(
            text = "Wallpaper",
            style = MaterialTheme.typography.labelLarge,
            color = NlColors.Silver
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = { picker.launch("image/*") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NlColors.Cyan,
                    contentColor = NlColors.Obsidian
                )
            ) {
                Text("Pilih dari galeri")
            }
            Spacer(Modifier.width(8.dp))
            TextButton(
                onClick = onResetWallpaper,
                enabled = appearance.wallpaperPath != null
            ) {
                Text("Hapus", color = NlColors.Silver)
            }
        }

        Spacer(Modifier.height(16.dp))

        SliderRow(
            title = "Ukuran ikon",
            valueText = percentText,
            value = appearance.iconScale,
            range = ICON_SCALE_MIN..ICON_SCALE_MAX,
            onChange = onIconScale
        )
        ChoiceRow(
            title = "Bentuk ikon",
            options = IconShape.entries.toList(),
            selected = appearance.iconShape,
            label = { it.label },
            onSelect = onIconShape
        )
        SliderRow(
            title = "Ukuran font label",
            valueText = percentText,
            value = appearance.labelScale,
            range = LABEL_SCALE_MIN..LABEL_SCALE_MAX,
            onChange = onLabelScale
        )
        ChoiceRow(
            title = "Kolom Home",
            options = listOf(4, 5),
            selected = appearance.homeColumns,
            label = { "$it kolom" },
            onSelect = onHomeColumns
        )
        ChoiceRow(
            title = "Jumlah ikon dock",
            options = listOf(3, 4, 5),
            selected = appearance.dockSlots,
            label = { "$it ikon" },
            onSelect = onDockSlots
        )
        SliderRow(
            title = "Intensitas blur",
            valueText = percentText,
            value = appearance.blurIntensity,
            range = 0f..1f,
            onChange = onBlur
        )

        Spacer(Modifier.height(16.dp))

        ChoiceRow(
            title = "Mode tampilan",
            options = ThemeMode.entries.toList(),
            selected = appearance.themeMode,
            label = { it.label },
            onSelect = onThemeMode
        )
        ChoiceRow(
            title = "Warna aksen",
            options = AccentColor.entries.toList(),
            selected = appearance.accent,
            label = { it.label },
            onSelect = onAccent
        )
        ChoiceRow(
            title = "Icon pack",
            options = listOf<String?>(null) + iconPacks.map { it.packageName },
            selected = appearance.iconPack,
            label = { pkg ->
                if (pkg == null) "Bawaan" else iconPacks.find { it.packageName == pkg }?.label ?: pkg
            },
            onSelect = onIconPack
        )
        if (iconPacks.isEmpty()) {
            Text(
                text = "Belum ada icon pack terpasang. Pasang icon pack dari Play Store untuk memakainya.",
                style = MaterialTheme.typography.bodySmall,
                color = NlColors.Silver,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

private val percentText: (Float) -> String = { "${(it * 100).roundToInt()}%" }

@Composable
private fun SliderRow(
    title: String,
    valueText: (Float) -> String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    // Geser slider terasa instan; nilai disimpan lalu disinkronkan dengan data tersimpan.
    var draft by remember { mutableFloatStateOf(value) }
    LaunchedEffect(value) { draft = value }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = NlColors.Silver
            )
            Text(
                text = valueText(draft),
                style = MaterialTheme.typography.labelLarge,
                color = NlColors.Cyan
            )
        }
        Slider(
            value = draft,
            onValueChange = {
                draft = it
                onChange(it)
            },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = NlColors.Cyan,
                activeTrackColor = NlColors.Cyan,
                inactiveTrackColor = NlColors.GraphiteLight
            )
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
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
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
                        containerColor = NlColors.Graphite,
                        labelColor = NlColors.Silver,
                        selectedContainerColor = NlColors.CyanDim,
                        selectedLabelColor = NlColors.Cyan
                    )
                )
            }
        }
    }
}
