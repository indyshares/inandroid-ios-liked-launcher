package com.ioslauncher.liquidglass.data

import android.content.Context
import com.ioslauncher.liquidglass.model.HomeItem
import com.ioslauncher.liquidglass.model.IconAppearance
import com.ioslauncher.liquidglass.model.IconSizeMode
import com.ioslauncher.liquidglass.model.LiquidGlassSettings
import org.json.JSONArray
import org.json.JSONObject

class PreferencesManager(context: Context) {

    private val prefs = context.getSharedPreferences("ios27_launcher_prefs", Context.MODE_PRIVATE)

    fun saveSettings(settings: LiquidGlassSettings) {
        prefs.edit()
            .putFloat("glass_opacity", settings.glassOpacity)
            .putString("icon_appearance", settings.iconAppearance.name)
            .putLong("tint_color_hex", settings.tintColorHex)
            .putString("icon_size", settings.iconSize.name)
            .putInt("wallpaper_index", settings.wallpaperIndex)
            .putBoolean("show_dynamic_island", settings.showDynamicIsland)
            .apply()
    }

    fun loadSettings(): LiquidGlassSettings {
        val appearanceName = prefs.getString("icon_appearance", IconAppearance.DEFAULT.name)
        val appearance = runCatching { IconAppearance.valueOf(appearanceName ?: "") }
            .getOrDefault(IconAppearance.DEFAULT)
        val sizeName = prefs.getString("icon_size", IconSizeMode.SMALL.name)
        val size = runCatching { IconSizeMode.valueOf(sizeName ?: "") }
            .getOrDefault(IconSizeMode.SMALL)
        return LiquidGlassSettings(
            glassOpacity = prefs.getFloat("glass_opacity", 0.45f).coerceIn(0f, 1f),
            iconAppearance = appearance,
            tintColorHex = prefs.getLong("tint_color_hex", 0xFF60A5FA),
            iconSize = size,
            wallpaperIndex = prefs.getInt("wallpaper_index", 0),
            showDynamicIsland = prefs.getBoolean("show_dynamic_island", true)
        )
    }

    fun saveDock(dockAppIds: List<String>) {
        val arr = JSONArray()
        dockAppIds.forEach { arr.put(it) }
        prefs.edit().putString("dock_apps", arr.toString()).apply()
    }

    fun loadDock(): List<String>? {
        val raw = prefs.getString("dock_apps", null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }
        }.getOrNull()
    }

    fun savePages(pages: List<List<HomeItem>>) {
        val root = JSONArray()
        for (page in pages) {
            val pageArr = JSONArray()
            for (item in page) {
                val obj = JSONObject()
                when (item) {
                    is HomeItem.AppShortcut -> {
                        obj.put("type", "app")
                        obj.put("id", item.id)
                        obj.put("appId", item.appId)
                    }
                    is HomeItem.Folder -> {
                        obj.put("type", "folder")
                        obj.put("id", item.id)
                        obj.put("name", item.name)
                        val appsArr = JSONArray()
                        item.appIds.forEach { appsArr.put(it) }
                        obj.put("appIds", appsArr)
                    }
                }
                pageArr.put(obj)
            }
            root.put(pageArr)
        }
        prefs.edit().putString("home_pages", root.toString()).apply()
    }

    fun loadPages(): List<List<HomeItem>>? {
        val raw = prefs.getString("home_pages", null) ?: return null
        return runCatching {
            val root = JSONArray(raw)
            List(root.length()) { pIdx ->
                val pageArr = root.getJSONArray(pIdx)
                buildList {
                    for (i in 0 until pageArr.length()) {
                        val obj = pageArr.getJSONObject(i)
                        when (obj.optString("type")) {
                            "app" -> add(
                                HomeItem.AppShortcut(
                                    id = obj.getString("id"),
                                    appId = obj.getString("appId")
                                )
                            )
                            "folder" -> {
                                val appsArr = obj.getJSONArray("appIds")
                                val appIds = List(appsArr.length()) { appsArr.getString(it) }
                                add(
                                    HomeItem.Folder(
                                        id = obj.getString("id"),
                                        name = obj.optString("name", "โฟลเดอร์"),
                                        appIds = appIds
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }.getOrNull()
    }

    fun clearLayout() {
        prefs.edit()
            .remove("home_pages")
            .remove("dock_apps")
            .apply()
    }
}
