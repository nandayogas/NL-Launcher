package com.nl.launcher.ui.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.AppCategory
import com.nl.launcher.data.AppInfo
import com.nl.launcher.data.SortMode
import com.nl.launcher.ui.home.AppIcon
import com.nl.launcher.ui.theme.NlColors

private const val RECENT_ROW_SIZE = 6

enum class DrawerFilter(val label: String) {
    ALL("Semua"),
    SOCIAL("Sosial"),
    PRODUCTIVITY("Produktivitas"),
    GAME("Game"),
    MEDIA("Media"),
    OTHER("Lainnya"),
    HIDDEN("Tersembunyi")
}

private fun DrawerFilter.matches(app: AppInfo): Boolean = when (this) {
    DrawerFilter.ALL -> true
    DrawerFilter.SOCIAL -> app.category == AppCategory.SOCIAL
    DrawerFilter.PRODUCTIVITY -> app.category == AppCategory.PRODUCTIVITY
    DrawerFilter.GAME -> app.category == AppCategory.GAME
    DrawerFilter.MEDIA -> app.category == AppCategory.MEDIA
    DrawerFilter.OTHER -> app.category == AppCategory.OTHER
    DrawerFilter.HIDDEN -> false
}

private fun recentRank(recent: List<String>, packageName: String): Int =
    recent.indexOf(packageName).let { if (it < 0) Int.MAX_VALUE else it }

private fun tileIconSize(columns: Int): Dp = when (columns) {
    3 -> 64.dp
    5 -> 48.dp
    else -> 56.dp
}

@Composable
fun AppDrawer(
    apps: List<AppInfo>,
    hiddenPackages: Set<String>,
    recentPackages: List<String>,
    columns: Int,
    sortMode: SortMode,
    onLaunch: (AppInfo) -> Unit,
    onToggleHidden: (AppInfo, Boolean) -> Unit,
    onColumnsChange: (Int) -> Unit,
    onSortChange: (SortMode) -> Unit,
    onClose: () -> Unit,
    focusSearch: Boolean = false,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(DrawerFilter.ALL) }
    var pendingApp by remember { mutableStateOf<AppInfo?>(null) }

    val searchFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(focusSearch) {
        if (focusSearch) {
            // Fokus hanya bisa diminta setelah field tampil; abaikan jika belum siap.
            runCatching {
                searchFocus.requestFocus()
                keyboard?.show()
            }
        }
    }

    val shownApps = remember(apps, hiddenPackages, query, filter, sortMode, recentPackages) {
        val base = if (filter == DrawerFilter.HIDDEN) {
            apps.filter { it.packageName in hiddenPackages }
        } else {
            apps.filter { it.packageName !in hiddenPackages && filter.matches(it) }
        }
        val searched = if (query.isBlank()) {
            base
        } else {
            base.filter { it.label.contains(query.trim(), ignoreCase = true) }
        }
        when (sortMode) {
            SortMode.AZ -> searched.sortedBy { it.label.lowercase() }
            SortMode.RECENT -> searched.sortedWith(
                compareBy<AppInfo>(
                    { recentRank(recentPackages, it.packageName) },
                    { it.label.lowercase() }
                )
            )
        }
    }

    val recentApps = remember(apps, hiddenPackages, recentPackages) {
        recentPackages
            .mapNotNull { pkg ->
                apps.find { it.packageName == pkg && it.packageName !in hiddenPackages }
            }
            .take(RECENT_ROW_SIZE)
    }
    val showRecentRow = query.isBlank() && filter == DrawerFilter.ALL && recentApps.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NlColors.Obsidian)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Aplikasi",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = NlColors.SoftWhite,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Tutup",
                style = MaterialTheme.typography.labelLarge,
                color = NlColors.Cyan,
                modifier = Modifier
                    .clickable(onClick = onClose)
                    .padding(8.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        // Pencarian realtime
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(searchFocus),
            placeholder = { Text("Cari aplikasi…", color = NlColors.Silver) },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = NlColors.SoftWhite,
                unfocusedTextColor = NlColors.SoftWhite,
                focusedContainerColor = NlColors.Graphite,
                unfocusedContainerColor = NlColors.Graphite,
                focusedBorderColor = NlColors.Cyan,
                unfocusedBorderColor = NlColors.GraphiteLight,
                cursorColor = NlColors.Cyan
            ),
            trailingIcon = {
                if (query.isNotEmpty()) {
                    Text(
                        text = "Hapus",
                        color = NlColors.Silver,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .clickable { query = "" }
                            .padding(end = 4.dp)
                    )
                }
            }
        )

        Spacer(Modifier.height(12.dp))

        // Filter kategori
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(DrawerFilter.entries) { item ->
                FilterChip(
                    selected = filter == item,
                    onClick = { filter = item },
                    label = { Text(item.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = NlColors.Graphite,
                        labelColor = NlColors.Silver,
                        selectedContainerColor = NlColors.CyanDim,
                        selectedLabelColor = NlColors.Cyan
                    )
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Urutan dan jumlah kolom
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row {
                TextButton(
                    onClick = { onSortChange(SortMode.AZ) },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (sortMode == SortMode.AZ) NlColors.Cyan else NlColors.Silver
                    )
                ) { Text("A-Z") }
                TextButton(
                    onClick = { onSortChange(SortMode.RECENT) },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (sortMode == SortMode.RECENT) NlColors.Cyan else NlColors.Silver
                    )
                ) { Text("Terbaru") }
            }
            TextButton(
                onClick = { onColumnsChange(if (columns >= 5) 3 else columns + 1) },
                colors = ButtonDefaults.textButtonColors(contentColor = NlColors.Cyan)
            ) {
                Text("Kolom $columns")
            }
        }

        // Aplikasi terbaru dibuka
        if (showRecentRow) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Aplikasi terbaru",
                style = MaterialTheme.typography.labelLarge,
                color = NlColors.Silver
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentApps, key = { it.packageName }) { app ->
                    AppIcon(
                        app = app,
                        iconSize = 52.dp,
                        showLabel = true,
                        onClick = { onLaunch(app) }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Grid aplikasi
        if (shownApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        query.isNotBlank() -> "Tidak ditemukan untuk \"${query.trim()}\""
                        filter == DrawerFilter.HIDDEN -> "Tidak ada aplikasi tersembunyi"
                        else -> "Tidak ada aplikasi di kategori ini"
                    },
                    color = NlColors.Silver,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items(shownApps, key = { it.packageName }) { app ->
                    AppIcon(
                        app = app,
                        iconSize = tileIconSize(columns),
                        showLabel = true,
                        onClick = { onLaunch(app) },
                        onLongClick = { pendingApp = app }
                    )
                }
            }
        }
    }

    // Konfirmasi sembunyikan / tampilkan (tekan lama pada ikon)
    val pending = pendingApp
    if (pending != null) {
        val hiding = pending.packageName !in hiddenPackages
        AlertDialog(
            onDismissRequest = { pendingApp = null },
            containerColor = NlColors.Graphite,
            titleContentColor = NlColors.SoftWhite,
            textContentColor = NlColors.Silver,
            title = { Text(if (hiding) "Sembunyikan aplikasi?" else "Tampilkan lagi?") },
            text = {
                Text(
                    if (hiding) {
                        "${pending.label} tidak akan muncul di drawer maupun Home. " +
                            "Buka filter Tersembunyi untuk mengembalikannya."
                    } else {
                        "${pending.label} akan kembali muncul di drawer dan Home."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onToggleHidden(pending, hiding)
                    pendingApp = null
                }) {
                    Text(
                        text = if (hiding) "Sembunyikan" else "Tampilkan",
                        color = NlColors.Cyan
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingApp = null }) {
                    Text("Batal", color = NlColors.Silver)
                }
            }
        )
    }
}
