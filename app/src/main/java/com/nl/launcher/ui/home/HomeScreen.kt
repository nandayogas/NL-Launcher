package com.nl.launcher.ui.home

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.AppInfo
import com.nl.launcher.data.AppRepository
import com.nl.launcher.data.launchApp

/** Jumlah ikon per halaman: 4 kolom x 4 baris. */
private const val PAGE_SIZE = 16
private const val COLUMNS = 4

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val repository = remember(context) { AppRepository(context.applicationContext) }

    val apps by produceState(initialValue = emptyList<AppInfo>(), key1 = repository) {
        value = repository.loadLaunchableApps()
    }
    val dockApps by produceState(initialValue = emptyList<AppInfo>(), key1 = apps) {
        value = repository.resolveDockApps(apps)
    }

    val pages = remember(apps) { apps.chunked(PAGE_SIZE) }
    val pageCount = maxOf(pages.size, 1)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    var drawerOpen by remember { mutableStateOf(false) }

    val onLaunch: (AppInfo) -> Unit = { app -> launchApp(context, app.packageName) }

    Box(modifier = Modifier.fillMaxSize()) {
        ParallaxWallpaper(
            pageOffset = { pagerState.currentPage + pagerState.currentPageOffsetFraction }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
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

        if (drawerOpen) {
            AllAppsSheet(
                apps = apps,
                onLaunch = { app ->
                    drawerOpen = false
                    onLaunch(app)
                },
                onDismiss = { drawerOpen = false }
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
