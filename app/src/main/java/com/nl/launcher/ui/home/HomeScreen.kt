package com.nl.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.AppInfo
import com.nl.launcher.data.AppRepository
import com.nl.launcher.data.DrawerPreferences
import com.nl.launcher.data.SortMode
import com.nl.launcher.data.launchApp
import com.nl.launcher.ui.drawer.AppDrawer
import kotlinx.coroutines.launch

private const val PAGE_SIZE = 16
private const val COLUMNS = 4

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { AppRepository(context.applicationContext) }
    val prefs = remember(context) { DrawerPreferences(context.applicationContext) }

    val allApps by produceState(initialValue = emptyList<AppInfo>(), key1 = repository) {
        value = repository.loadLaunchableApps()
    }
    val hidden by prefs.hiddenPackages.collectAsState(initial = emptySet())
    val recent by prefs.recentPackages.collectAsState(initial = emptyList())
    val columns by prefs.gridColumns.collectAsState(initial = 4)
    val sortMode by prefs.sortMode.collectAsState(initial = SortMode.AZ)

    val visibleApps = remember(allApps, hidden) {
        allApps.filter { it.packageName !in hidden }
    }
    val dockApps by produceState(
        initialValue = emptyList<AppInfo>(),
        key1 = visibleApps
    ) {
        value = repository.resolveDockApps(visibleApps)
    }

    val pages = remember(visibleApps) { visibleApps.chunked(PAGE_SIZE) }
    val pageCount = maxOf(pages.size, 1)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    var drawerOpen by remember { mutableStateOf(false) }
    val drawerProgress by animateFloatAsState(
        targetValue = if (drawerOpen) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "drawerProgress"
    )

    // Tombol kembali menutup drawer dulu, bukan keluar dari Home.
    BackHandler(enabled = drawerOpen) { drawerOpen = false }

    val onLaunch: (AppInfo) -> Unit = { app ->
        scope.launch { prefs.recordLaunch(app.packageName) }
        launchApp(context, app.packageName)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ParallaxWallpaper(
            pageOffset = { pagerState.currentPage + pagerState.currentPageOffsetFraction }
        )

        // Home mengecil dan meredup saat drawer terbuka.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .graphicsLayer {
                    val scale = 1f - 0.05f * drawerProgress
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - 0.4f * drawerProgress
                }
        ) {
            ClockHeader()

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                AppPage(
                    apps = pages.getOrElse(page) { emptyList() },
                    onLaunch = onLaunch
                )
            }

            PageIndicator(
                count = pageCount,
                current = pagerState.currentPage
            )

            Dock(
                apps = dockApps,
                onLaunch = onLaunch,
                onOpenDrawer = { drawerOpen = true },
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        AnimatedVisibility(
            visible = drawerOpen,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(260)) +
                slideInVertically(tween(420, easing = FastOutSlowInEasing)) { it / 6 },
            exit = fadeOut(tween(220)) +
                slideOutVertically(tween(300)) { it / 6 }
        ) {
            AppDrawer(
                apps = allApps,
                hiddenPackages = hidden,
                recentPackages = recent,
                columns = columns,
                sortMode = sortMode,
                onLaunch = { app ->
                    drawerOpen = false
                    onLaunch(app)
                },
                onToggleHidden = { app, hide ->
                    scope.launch { prefs.setHidden(app.packageName, hide) }
                },
                onColumnsChange = { value ->
                    scope.launch { prefs.setGridColumns(value) }
                },
                onSortChange = { mode ->
                    scope.launch { prefs.setSortMode(mode) }
                },
                onClose = { drawerOpen = false }
            )
        }
    }
}

@Composable
private fun AppPage(
    apps: List<AppInfo>,
    onLaunch: (AppInfo) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        apps.chunked(COLUMNS).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { app ->
                    AppIcon(
                        app = app,
                        iconSize = 60.dp,
                        showLabel = true,
                        onClick = { onLaunch(app) }
                    )
                }
            }
        }
    }
}
