package com.nl.launcher.data

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.content.pm.PackageManager
import org.xmlpull.v1.XmlPullParser
import java.util.concurrent.ConcurrentHashMap

/**
 * Membaca icon pack yang mengikuti format standar (res/xml/appfilter.xml).
 * Pack yang memakai format lain tidak akan menampilkan ikon barunya dan akan memakai ikon asli.
 */
object IconPacks {

    data class PackInfo(val packageName: String, val label: String)

    /** Action yang dipakai launcher-launcher populer untuk mengenali icon pack. */
    private val pickerActions = listOf(
        "org.adw.launcher.THEMES",
        "com.novalauncher.THEME",
        "com.anddoes.launcher.THEME",
        "com.teslacoilsw.launcher.THEME",
        "com.gau.go.launcherex.theme"
    )

    /** Cache pemetaan per pack: komponen aplikasi -> nama drawable. */
    private val mappingCache = ConcurrentHashMap<String, Map<String, String>>()

    @Suppress("DEPRECATION")
    fun installed(packageManager: PackageManager): List<PackInfo> {
        val found = LinkedHashMap<String, PackInfo>()
        pickerActions.forEach { action ->
            packageManager.queryIntentActivities(Intent(action), 0).forEach { info ->
                val pkg = info.activityInfo.packageName
                if (!found.containsKey(pkg)) {
                    found[pkg] = PackInfo(pkg, info.loadLabel(packageManager).toString())
                }
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }

    /** Ikon untuk satu aplikasi dari icon pack, atau null jika pack tidak punya ikonnya. */
    fun loadIcon(context: Context, packPackage: String, appPackage: String): Drawable? {
        return try {
            val pm = context.packageManager
            val component = pm.getLaunchIntentForPackage(appPackage)?.component ?: return null
            val key = "ComponentInfo{${component.flattenToString()}}"
            val drawableName = mapping(context, packPackage)[key] ?: return null

            val resources = pm.getResourcesForApplication(packPackage)
            val id = resources.getIdentifier(drawableName, "drawable", packPackage)
            if (id == 0) null else resources.getDrawable(id, null)
        } catch (e: Exception) {
            null
        }
    }

    private fun mapping(context: Context, packPackage: String): Map<String, String> =
        mappingCache.getOrPut(packPackage) { parseAppFilter(context, packPackage) }

    private fun parseAppFilter(context: Context, packPackage: String): Map<String, String> {
        return try {
            val resources = context.packageManager.getResourcesForApplication(packPackage)
            val id = resources.getIdentifier("appfilter", "xml", packPackage)
            if (id == 0) {
                emptyMap()
            } else {
                val parser = resources.getXml(id)
                val map = HashMap<String, String>()
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name == "item") {
                        val component = parser.getAttributeValue(null, "component")
                        val drawable = parser.getAttributeValue(null, "drawable")
                        if (component != null && drawable != null) {
                            map[component] = drawable
                        }
                    }
                    event = parser.next()
                }
                map
            }
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
