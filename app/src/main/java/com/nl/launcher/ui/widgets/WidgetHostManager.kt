package com.nl.launcher.ui.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** Satu entri di daftar widget aplikasi yang terpasang. */
data class ProviderItem(
    val key: String,
    val label: String,
    val subtitle: String,
    val info: AppWidgetProviderInfo
)

/**
 * Pembungkus AppWidgetHost. Satu instance dipakai selama Home aktif.
 * Dibuat dengan context aplikasi; view widget dibuat dengan context Activity di [view].
 */
class WidgetHostManager(context: Context) {

    private val appContext = context.applicationContext
    private val appWidgetManager = AppWidgetManager.getInstance(appContext)
    private val host = AppWidgetHost(appContext, HOST_ID)
    private val views = HashMap<Int, AppWidgetHostView>()

    fun installedProviders(): List<AppWidgetProviderInfo> = appWidgetManager.installedProviders

    fun providerItems(packageManager: PackageManager): List<ProviderItem> =
        installedProviders()
            .map { info ->
                ProviderItem(
                    key = info.provider.flattenToString(),
                    label = info.loadLabel(packageManager).toString(),
                    subtitle = info.provider.packageName,
                    info = info
                )
            }
            .sortedBy { it.label.lowercase() }

    fun allocateId(): Int = host.allocateAppWidgetId()

    fun bindIfAllowed(appWidgetId: Int, provider: ComponentName): Boolean =
        appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, provider)

    /** Meminta izin bind ke pengguna (dipakai di Android 10 ke atas untuk aplikasi biasa). */
    fun bindIntent(appWidgetId: Int, provider: ComponentName): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)

    fun configureIntent(appWidgetId: Int, configure: ComponentName): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
            .setComponent(configure)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)

    /** View widget untuk id yang sudah terikat. Disimpan agar tidak dibuat ulang saat recompose. */
    fun view(appWidgetId: Int, activityContext: Context): AppWidgetHostView =
        views.getOrPut(appWidgetId) {
            host.createView(activityContext, appWidgetId, appWidgetManager.getAppWidgetInfo(appWidgetId))
        }

    fun release(appWidgetId: Int) {
        views.remove(appWidgetId)
        host.deleteAppWidgetId(appWidgetId)
    }

    fun start() = host.startListening()

    fun stop() = host.stopListening()

    companion object {
        private const val HOST_ID = 1024
    }
}
