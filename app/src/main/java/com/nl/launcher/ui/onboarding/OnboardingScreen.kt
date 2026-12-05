package com.nl.launcher.ui.onboarding

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.nl.launcher.data.AppearancePreferences
import com.nl.launcher.ui.home.PageIndicator
import com.nl.launcher.ui.home.ParallaxWallpaper
import com.nl.launcher.ui.theme.LocalAppearance
import com.nl.launcher.ui.theme.NlColors
import com.nl.launcher.util.DefaultLauncherHelper
import kotlinx.coroutines.launch

private const val STEP_COUNT = 5

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    appearancePrefs: AppearancePreferences,
    onFinish: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { STEP_COUNT })
    val isLast = pagerState.currentPage == STEP_COUNT - 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NlColors.Obsidian)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (!isLast) {
                TextButton(onClick = onFinish) {
                    Text("Lewati", color = NlColors.Silver)
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> WelcomeStep()
                1 -> FeatureStep()
                2 -> WallpaperStep(appearancePrefs)
                3 -> DefaultHomeStep()
                else -> GestureStep()
            }
        }

        PageIndicator(
            count = STEP_COUNT,
            current = pagerState.currentPage
        )
        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                if (isLast) {
                    onFinish()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = NlColors.Cyan,
                contentColor = NlColors.Obsidian
            )
        ) {
            Text(if (isLast) "Mulai" else "Lanjut")
        }
    }
}

@Composable
private fun StepColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        content()
    }
}

@Composable
private fun WelcomeStep() = StepColumn {
    Text(
        text = "NL LAUNCHER",
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        color = NlColors.Cyan
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = "Redefine Your Android Experience.",
        style = MaterialTheme.typography.bodyLarge,
        color = NlColors.Silver,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun FeatureStep() = StepColumn {
    Text(
        text = "Yang bisa kamu atur",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        color = NlColors.SoftWhite
    )
    Spacer(Modifier.height(16.dp))
    listOf(
        "Home dengan wallpaper dan efek parallax",
        "App Drawer dengan pencarian dan kategori",
        "Widget bawaan dan widget aplikasi",
        "Personalisasi ikon, dock, dan blur"
    ).forEach { line ->
        Text(
            text = "• $line",
            style = MaterialTheme.typography.bodyMedium,
            color = NlColors.SoftWhite,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}

@Composable
private fun WallpaperStep(appearancePrefs: AppearancePreferences) {
    val appearance = LocalAppearance.current
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) scope.launch { appearancePrefs.saveWallpaper(uri) }
    }

    StepColumn {
        Text(
            text = "Pilih wallpaper",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = NlColors.SoftWhite
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Opsional. Bisa diubah kapan saja di Personalisasi Studio.",
            style = MaterialTheme.typography.bodySmall,
            color = NlColors.Silver,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(24.dp))
        ) {
            ParallaxWallpaper(
                pageOffset = { 0f },
                wallpaperPath = appearance.wallpaperPath,
                blurIntensity = 0f
            )
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { picker.launch("image/*") },
            colors = ButtonDefaults.buttonColors(
                containerColor = NlColors.GraphiteLight,
                contentColor = NlColors.SoftWhite
            )
        ) {
            Text("Pilih dari galeri")
        }
    }
}

@Composable
private fun DefaultHomeStep() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isDefault by remember { mutableStateOf(DefaultLauncherHelper.isDefaultLauncher(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefault = DefaultLauncherHelper.isDefaultLauncher(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val requestRole = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        isDefault = DefaultLauncherHelper.isDefaultLauncher(context)
    }

    StepColumn {
        Text(
            text = "Jadikan Home default",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = NlColors.SoftWhite
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Agar NL Launcher terbuka saat kamu menekan tombol Home.",
            style = MaterialTheme.typography.bodyMedium,
            color = NlColors.Silver,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (isDefault) "Sudah menjadi Home default." else "Belum menjadi Home default.",
            style = MaterialTheme.typography.labelLarge,
            color = if (isDefault) NlColors.Cyan else NlColors.Silver
        )
        Spacer(Modifier.height(16.dp))
        if (!isDefault) {
            Button(
                onClick = {
                    requestRole.launch(DefaultLauncherHelper.createRequestIntent(context))
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NlColors.Cyan,
                    contentColor = NlColors.Obsidian
                )
            ) {
                Text("Atur sebagai Home")
            }
        }
    }
}

@Composable
private fun GestureStep() = StepColumn {
    Text(
        text = "Gestur dasar",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        color = NlColors.SoftWhite
    )
    Spacer(Modifier.height(16.dp))
    listOf(
        "Swipe ke atas: buka App Drawer",
        "Swipe ke bawah: buka pencarian",
        "Ketuk dua kali: sesuai pengaturan di menu Home",
        "Tekan lama di Home: menu Home"
    ).forEach { line ->
        Text(
            text = "• $line",
            style = MaterialTheme.typography.bodyMedium,
            color = NlColors.SoftWhite,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}
