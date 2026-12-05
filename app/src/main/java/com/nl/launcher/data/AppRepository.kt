package com.nl.launcher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AppCategory { SOCIAL, PRODUCTIVITY, GAME, MEDIA, OTHER }

data class AppInfo(
    val packageName: String,
    val label: String,
    val category: AppCategory
)

class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    /** Semua aplikasi yang bisa dibuka dari launcher, diurutkan A-Z. */
    suspend fun loadLaunchableApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        queryActivities(intent)
            .filter { it.activityInfo.packageName != context.packageName }
            .map { info ->
                AppInfo(
                    packageName = info.activityInfo.packageName,
                    label = info.loadLabel(pm).toString(),
                    category = categoryOf(info.activityInfo.applicationInfo)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    /**
     * Dock default: dialer, SMS, kamera, browser jika terpasang.
     * Sisanya diisi dari daftar aplikasi biasa.
     */
    suspend fun resolveDockApps(apps: List<AppInfo>, count: Int): List<AppInfo> = withContext(Dispatchers.IO) {
        val candidates = listOf(
            Intent(Intent.ACTION_DIAL),
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
            Intent(MediaStore.ACTION_IMAGE_CAPTURE),
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER)
        )
        val preferredPackages = candidates
            .mapNotNull { resolvePackage(it) }
            .distinct()

        val picked = preferredPackages.mapNotNull { pkg ->
            apps.find { it.packageName == pkg }
        }
        val rest = apps.filter { app -> picked.none { it.packageName == app.packageName } }

        (picked + rest).take(count)
    }

    private fun categoryOf(info: ApplicationInfo): AppCategory = when (info.category) {
        ApplicationInfo.CATEGORY_SOCIAL, ApplicationInfo.CATEGORY_NEWS -> AppCategory.SOCIAL
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
        ApplicationInfo.CATEGORY_GAME -> AppCategory.GAME
        ApplicationInfo.CATEGORY_AUDIO,
        ApplicationInfo.CATEGORY_VIDEO,
        ApplicationInfo.CATEGORY_IMAGE -> AppCategory.MEDIA
        else -> AppCategory.OTHER
    }

    @Suppress("DEPRECATION")
    private fun resolvePackage(intent: Intent): String? =
        pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName

    @Suppress("DEPRECATION")
    private fun queryActivities(intent: Intent): List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            pm.queryIntentActivities(intent, 0)
        }

    companion object {
        const val DOCK_SIZE = 4
    }
}

/** Membuka aplikasi sungguhan berdasarkan package name. */
fun launchApp(context: Context, packageName: String) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
