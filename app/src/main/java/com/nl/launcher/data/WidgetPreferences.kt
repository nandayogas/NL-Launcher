package com.nl.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

/** Widget bawaan yang digambar langsung oleh NL Launcher dengan data sungguhan. */
enum class NativeWidgetKind(val label: String) {
    CLOCK("Jam"),
    BATTERY("Baterai"),
    CALENDAR("Kalender")
}

/**
 * Satu widget di Home. Posisi dan ukuran dalam dp, relatif terhadap area widget.
 * [appWidgetId] = -1 untuk widget bawaan NL, sedangkan widget aplikasi memakai id dari AppWidgetHost.
 */
data class PlacedWidget(
    val id: Long,
    val appWidgetId: Int,
    val kind: NativeWidgetKind?,
    val provider: String?,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
)

private val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nl_widget_prefs"
)

class WidgetPreferences(private val context: Context) {

    private val placedKey = stringPreferencesKey("placed_widgets")

    val placed: Flow<List<PlacedWidget>> = context.widgetDataStore.data
        .map { prefs -> decode(prefs[placedKey]) }

    suspend fun update(transform: (List<PlacedWidget>) -> List<PlacedWidget>) {
        context.widgetDataStore.edit { prefs ->
            prefs[placedKey] = encode(transform(decode(prefs[placedKey])))
        }
    }

    private fun encode(list: List<PlacedWidget>): String {
        val array = JSONArray()
        list.forEach { widget ->
            val obj = JSONObject()
            obj.put("id", widget.id)
            obj.put("appWidgetId", widget.appWidgetId)
            widget.kind?.let { obj.put("kind", it.name) }
            widget.provider?.let { obj.put("provider", it) }
            obj.put("x", widget.x.toDouble())
            obj.put("y", widget.y.toDouble())
            obj.put("w", widget.width.toDouble())
            obj.put("h", widget.height.toDouble())
            array.put(obj)
        }
        return array.toString()
    }

    private fun decode(raw: String?): List<PlacedWidget> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val obj = array.getJSONObject(index)
                PlacedWidget(
                    id = obj.getLong("id"),
                    appWidgetId = obj.optInt("appWidgetId", -1),
                    kind = obj.optString("kind")
                        .takeIf { it.isNotEmpty() }
                        ?.let { name -> runCatching { NativeWidgetKind.valueOf(name) }.getOrNull() },
                    provider = obj.optString("provider").takeIf { it.isNotEmpty() },
                    x = obj.optDouble("x", 0.0).toFloat(),
                    y = obj.optDouble("y", 0.0).toFloat(),
                    width = obj.optDouble("w", 180.0).toFloat(),
                    height = obj.optDouble("h", 110.0).toFloat()
                )
            }
        }.getOrDefault(emptyList())
    }
}
