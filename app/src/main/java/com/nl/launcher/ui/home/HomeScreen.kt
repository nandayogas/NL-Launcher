package com.nl.launcher.ui.home

import android.app.Activity
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.*
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.nl.launcher.data.Appearance
import com.nl.launcher.data.AppInfo
import com.nl.launcher.data.AppRepository
import com.nl.launcher.data.AppearancePreferences
import com.nl.launcher.data.DoubleTapAction
import com.nl.launcher.data.DrawerPreferences
import com.nl.launcher.data.GesturePreferences
import com.nl.launcher.data.IconPacks
import com.nl.launcher.data.NativeWidgetKind
import com.nl.launcher.data.PlacedWidget
import com.nl.launcher.data.SortMode
import com.nl.launcher.data.WidgetPreferences
import com.nl.launcher.data.launchApp
import com.nl.launcher.data.LauncherPreferences
import com.nl.launcher.ui.control.QuickControlsSheet
import com.nl.launcher.ui.onboarding.OnboardingScreen
import com.nl.launcher.ui.settings.NlControlScreen
import com.nl.launcher.ui.drawer.AppDrawer
import com.nl.launcher.ui.studio.PersonalizationStudio
import com.nl.launcher.ui.theme.LocalAppearance
import com.nl.launcher.ui.theme.NlColors
import com.nl.launcher.ui.widgets.ProviderItem
import com.nl.launcher.ui.widgets.WidgetHostManager
import com.nl.launcher.ui.widgets.WidgetLayer
import com.nl.launcher.ui.widgets.WidgetPickerSheet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Jumlah baris ikon per halaman Home. Kolom diatur di Personalization Studio. */
private const val HOME_ROWS = 4

/** Ukuran awal widget bawaan dalam dp. */
private fun nativeSize(kind: NativeWidgetKind): Pair<Float, Float> = when (kind) {
    NativeWidgetKind.CLOCK -> 200f to 110f
    NativeWidgetKind.BATTERY -> 180f to 120f
    NativeWidgetKind.CALENDAR -> 280f to 300f
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val appearancePrefs = remember(context) { AppearancePreferences(context.applicationContext) }
    val appearance by appearancePrefs.appearance.collectAsState(initial = Appearance())
    val launcherPrefs = remember(context) { LauncherPreferences(context.applicationContext) }
    val onboardingDone by launcherPrefs.onboardingDone.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    CompositionLocalProvider(LocalAppearance provides appearance) {
        when (onboardingDone) {
            // Menunggu data tersimpan agar tidak berkedip ke onboarding.
            null -> Box(modifier = Modifier.fillMaxSize().background(NlColors.Obsidian))
            false -> OnboardingScreen(
                appearancePrefs = appearancePrefs,
                onFinish = { scope.launch { launcherPrefs.setOnboardingDone(true) } }
            )
            true -> HomeContent(
                appearancePrefs = appearancePrefs,
                onReplayOnboarding = { scope.launch { launcherPrefs.setOnboardingDone(false) } }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeContent(
    appearancePrefs: AppearancePreferences,
    onReplayOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val appearance = LocalAppearance.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val swipeThresholdPx = with(density) { 80.dp.toPx() }

    val repository = remember(context) { AppRepository(context.applicationContext) }
    val prefs = remember(context) { DrawerPreferences(context.applicationContext) }
    val gestures = remember(context) { GesturePreferences(context.applicationContext) }
    val widgetPrefs = remember(context) { WidgetPreferences(context.applicationContext) }
    val hostManager = remember(context) { WidgetHostManager(context) }

    val allApps by produceState(initialValue = emptyList<AppInfo>(), key1 = repository) {
        value = repository.loadLaunchableApps()
    }
    val hidden by prefs.hiddenPackages.collectAsState(initial = emptySet())
    val recent by prefs.recentPackages.collectAsState(initial = emptyList())
    val columns by prefs.gridColumns.collectAsState(initial = 4)
    val sortMode by prefs.sortMode.collectAsState(initial = SortMode.AZ)
    val doubleTapAction by gestures.doubleTapAction.collectAsState(initial = DoubleTapAction.NONE)
    val currentDoubleTap by rememberUpdatedState(doubleTapAction)
    val widgets by widgetPrefs.placed.collectAsState(initial = emptyList())

    val providers by produceState(initialValue = emptyList<ProviderItem>(), key1 = hostManager) {
        value = withContext(Dispatchers.IO) { hostManager.providerItems(context.packageManager) }
    }

    val iconPacks by produceState(initialValue = emptyList<IconPacks.PackInfo>()) {
        value = withContext(Dispatchers.IO) { IconPacks.installed(context.packageManager) }
    }

    val visibleApps = remember(allApps, hidden) {
        allApps.filter { it.packageName !in hidden }
    }
    val dockApps by produceState(
        initialValue = emptyList<AppInfo>(),
        key1 = visibleApps,
        key2 = appearance.dockSlots
    ) {
        value = repository.resolveDockApps(visibleApps, appearance.dockSlots)
    }

    val pages = remember(visibleApps, appearance.homeColumns) {
        visibleApps.chunked(appearance.homeColumns * HOME_ROWS)
    }
    val pageCount = maxOf(pages.size, 1)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    // 0f = Home, 1f = App Drawer. Nilai ini mengikuti jari saat swipe up.
    val drawerProgress = remember { Animatable(0f) }
    var drawerOpen by remember { mutableStateOf(false) }
    var focusSearch by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var studioOpen by remember { mutableStateOf(false) }
    var nlControlOpen by remember { mutableStateOf(false) }
    var editWidgets by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(false) }
    val showDrawer by remember { derivedStateOf { drawerProgress.value > 0f } }

    // Widget aplikasi yang sedang dalam proses bind atau konfigurasi.
    var pendingAppWidgetId by remember { mutableIntStateOf(-1) }
    var pendingProvider by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }

    fun openDrawer(withSearch: Boolean) {
        drawerOpen = true
        focusSearch = withSearch
        scope.launch {
            drawerProgress.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
    }

    fun closeDrawer() {
        drawerOpen = false
        focusSearch = false
        scope.launch {
            drawerProgress.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
    }

    fun placeWidget(kind: NativeWidgetKind?, appWidgetId: Int, provider: String?, width: Float, height: Float) {
        val offset = 24f + (widgets.size % 4) * 16f
        scope.launch {
            widgetPrefs.update { list ->
                list + PlacedWidget(
                    id = System.currentTimeMillis(),
                    appWidgetId = appWidgetId,
                    kind = kind,
                    provider = provider,
                    x = offset,
                    y = offset,
                    width = width,
                    height = height
                )
            }
        }
    }

    fun placeProvider(appWidgetId: Int, info: AppWidgetProviderInfo) {
        val width = info.minWidth.coerceAtLeast(120).toFloat()
        val height = info.minHeight.coerceAtLeast(80).toFloat()
        placeWidget(null, appWidgetId, info.provider.flattenToString(), width, height)
        pendingAppWidgetId = -1
        pendingProvider = null
    }

    fun cancelPending() {
        if (pendingAppWidgetId >= 0) hostManager.release(pendingAppWidgetId)
        pendingAppWidgetId = -1
        pendingProvider = null
    }

    val configureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val info = pendingProvider
        if (result.resultCode == Activity.RESULT_OK && info != null) {
            placeProvider(pendingAppWidgetId, info)
        } else {
            cancelPending()
        }
    }

    fun continueAfterBind(appWidgetId: Int, info: AppWidgetProviderInfo) {
        val configure = info.configure
        if (configure != null) {
            configureLauncher.launch(hostManager.configureIntent(appWidgetId, configure))
        } else {
            placeProvider(appWidgetId, info)
        }
    }

    val bindLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val info = pendingProvider
        if (result.resultCode == Activity.RESULT_OK && info != null) {
            continueAfterBind(pendingAppWidgetId, info)
        } else {
            cancelPending()
        }
    }

    fun startAddProvider(item: ProviderItem) {
        val id = hostManager.allocateId()
        pendingAppWidgetId = id
        pendingProvider = item.info
        if (hostManager.bindIfAllowed(id, item.info.provider)) {
            continueAfterBind(id, item.info)
        } else {
            bindLauncher.launch(hostManager.bindIntent(id, item.info.provider))
        }
    }

    // Tombol kembali menutup lapisan paling atas dulu, bukan keluar dari Home.
    BackHandler(enabled = studioOpen) { studioOpen = false }
    BackHandler(enabled = nlControlOpen && !studioOpen) { nlControlOpen = false }
    BackHandler(enabled = drawerOpen && !studioOpen) { closeDrawer() }
    BackHandler(enabled = editWidgets && !drawerOpen && !studioOpen) { editWidgets = false }

    val onLaunch: (AppInfo) -> Unit = { app ->
        scope.launch { prefs.recordLaunch(app.packageName) }
        launchApp(context, app.packageName)
    }

    val onPlaceWidget: (Long, Float, Float) -> Unit = { id, x, y ->
        scope.launch {
            widgetPrefs.update { list ->
                list.map { if (it.id == id) it.copy(x = x, y = y) else it }
            }
        }
    }

    val onSizeWidget: (Long, Float, Float) -> Unit = { id, width, height ->
        scope.launch {
            widgetPrefs.update { list ->
                list.map { if (it.id == id) it.copy(width = width, height = height) else it }
            }
        }
    }

    val onRemoveWidget: (PlacedWidget) -> Unit = { widget ->
        scope.launch {
            widgetPrefs.update { list -> list.filterNot { it.id == widget.id } }
            if (widget.appWidgetId >= 0) hostManager.release(widget.appWidgetId)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ParallaxWallpaper(
            pageOffset = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
            wallpaperPath = appearance.wallpaperPath,
            blurIntensity = appearance.blurIntensity,
            blurProgress = { drawerProgress.value }
        )

        // Lapisan gelap tambahan agar fokus ke drawer tetap terasa di Android 10–11 (tanpa blur).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = drawerProgress.value * 0.45f }
                .background(NlColors.Obsidian)
        )

        // Home mengecil dan meredup saat drawer terbuka.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .graphicsLayer {
                    val scale = 1f - 0.05f * drawerProgress.value
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - 0.4f * drawerProgress.value
                }
                // Swipe vertikal: naik = buka drawer (mengikuti jari), turun = pencarian.
                .pointerInput(Unit) {
                    var totalDrag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            totalDrag += dragAmount
                            if (dragAmount < 0f) {
                                scope.launch {
                                    drawerProgress.snapTo(
                                        (drawerProgress.value - dragAmount / screenHeightPx)
                                            .coerceIn(0f, 1f)
                                    )
                                }
                            }
                        },
                        onDragEnd = {
                            when {
                                totalDrag < -swipeThresholdPx || drawerProgress.value > 0.3f -> {
                                    if (totalDrag < 0f) openDrawer(withSearch = false) else closeDrawer()
                                }
                                totalDrag > swipeThresholdPx -> openDrawer(withSearch = true)
                                else -> closeDrawer()
                            }
                        },
                        onDragCancel = { closeDrawer() }
                    )
                }
                // Ketuk dua kali dan tekan lama di area Home.
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            when (currentDoubleTap) {
                                DoubleTapAction.OPEN_DRAWER -> openDrawer(withSearch = false)
                                DoubleTapAction.OPEN_SEARCH -> openDrawer(withSearch = true)
                                DoubleTapAction.NONE -> Unit
                            }
                        },
                        onLongPress = { showMenu = true }
                    )
                }
        ) {
            ClockHeader()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    AppPage(
                        apps = pages.getOrElse(page) { emptyList() },
                        columns = appearance.homeColumns,
                        onLaunch = onLaunch
                    )
                }

                WidgetLayer(
                    widgets = widgets,
                    editMode = editWidgets,
                    hostManager = hostManager,
                    onPlace = onPlaceWidget,
                    onSize = onSizeWidget,
                    onRemove = onRemoveWidget,
                    onDone = { editWidgets = false }
                )
            }

            PageIndicator(
                count = pageCount,
                current = pagerState.currentPage
            )

            Dock(
                apps = dockApps,
                onLaunch = onLaunch,
                onOpenDrawer = { openDrawer(withSearch = false) },
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (showDrawer) {
            AppDrawer(
                apps = allApps,
                hiddenPackages = hidden,
                recentPackages = recent,
                columns = columns,
                sortMode = sortMode,
                focusSearch = focusSearch,
                onLaunch = { app ->
                    closeDrawer()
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
                onClose = { closeDrawer() },
                modifier = Modifier.graphicsLayer {
                    translationY = (1f - drawerProgress.value) * screenHeightPx
                }
            )
        }

        AnimatedVisibility(
            visible = nlControlOpen,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(240)) +
                slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it / 8 },
            exit = fadeOut(tween(200)) +
                slideOutVertically(tween(260)) { it / 8 }
        ) {
            NlControlScreen(
                appearance = appearance,
                columns = columns,
                sortMode = sortMode,
                doubleTapAction = doubleTapAction,
                hiddenCount = hidden.size,
                onColumnsChange = { value -> scope.launch { prefs.setGridColumns(value) } },
                onSortChange = { mode -> scope.launch { prefs.setSortMode(mode) } },
                onDoubleTapChange = { action -> scope.launch { gestures.setDoubleTapAction(action) } },
                onOpenStudio = { studioOpen = true },
                onReplayOnboarding = {
                    nlControlOpen = false
                    onReplayOnboarding()
                },
                onClose = { nlControlOpen = false }
            )
        }

        AnimatedVisibility(
            visible = studioOpen,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(240)) +
                slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it / 8 },
            exit = fadeOut(tween(200)) +
                slideOutVertically(tween(260)) { it / 8 }
        ) {
            PersonalizationStudio(
                appearance = appearance,
                previewApps = visibleApps,
                onWallpaperPicked = { uri ->
                    scope.launch { appearancePrefs.saveWallpaper(uri) }
                },
                onResetWallpaper = {
                    scope.launch { appearancePrefs.resetWallpaper() }
                },
                onIconScale = { value ->
                    scope.launch { appearancePrefs.setIconScale(value) }
                },
                onIconShape = { shape ->
                    scope.launch { appearancePrefs.setIconShape(shape) }
                },
                onLabelScale = { value ->
                    scope.launch { appearancePrefs.setLabelScale(value) }
                },
                onHomeColumns = { value ->
                    scope.launch { appearancePrefs.setHomeColumns(value) }
                },
                onDockSlots = { value ->
                    scope.launch { appearancePrefs.setDockSlots(value) }
                },
                onBlur = { value ->
                    scope.launch { appearancePrefs.setBlurIntensity(value) }
                },
                iconPacks = iconPacks,
                onThemeMode = { mode -> scope.launch { appearancePrefs.setThemeMode(mode) } },
                onAccent = { accent -> scope.launch { appearancePrefs.setAccent(accent) } },
                onIconPack = { pkg -> scope.launch { appearancePrefs.setIconPack(pkg) } },
                onClose = { studioOpen = false }
            )
        }
    }

    if (showMenu) {
        HomeMenuSheet(
            doubleTapAction = doubleTapAction,
            onDoubleTapChange = { action ->
                scope.launch { gestures.setDoubleTapAction(action) }
            },
            onOpenDrawer = {
                showMenu = false
                openDrawer(withSearch = false)
            },
            onOpenSearch = {
                showMenu = false
                openDrawer(withSearch = true)
            },
            onAddWidget = {
                showMenu = false
                showPicker = true
            },
            onEditWidgets = {
                showMenu = false
                editWidgets = true
            },
            onOpenNlControl = {
                showMenu = false
                nlControlOpen = true
            },
            onOpenStudio = {
                showMenu = false
                studioOpen = true
            },
            onOpenControls = {
                showMenu = false
                showControls = true
            },
            onOpenHomeSettings = {
                showMenu = false
                context.startActivity(
                    Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            },
            onDismiss = { showMenu = false }
        )
    }

    if (showPicker) {
        WidgetPickerSheet(
            providers = providers,
            onPickNative = { kind ->
                showPicker = false
                val (width, height) = nativeSize(kind)
                placeWidget(kind, -1, null, width, height)
            },
            onPickProvider = { item ->
                showPicker = false
                startAddProvider(item)
            },
            onDismiss = { showPicker = false }
        )
    }

    if (showControls) {
        QuickControlsSheet(onDismiss = { showControls = false })
    }
}

@Composable
private fun AppPage(
    apps: List<AppInfo>,
    columns: Int,
    onLaunch: (AppInfo) -> Unit
) {
    val iconSize = if (columns >= 5) 52.dp else 60.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        apps.chunked(columns).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { app ->
                    AppIcon(
                        app = app,
                        iconSize = iconSize,
                        showLabel = true,
                        onClick = { onLaunch(app) }
                    )
                }
            }
        }
    }
}
