package com.ioslauncher.liquidglass.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.ioslauncher.liquidglass.model.AppCategory
import com.ioslauncher.liquidglass.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPackage = context.packageName
        resolveInfos
            .asSequence()
            .filter { it.activityInfo.packageName != myPackage }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                val appInfo = info.activityInfo.applicationInfo
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val iconBitmap = safeLoadIcon(info.loadIcon(pm))
                val category = classifyApp(pkg, label, appInfo)
                InstalledApp(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    icon = iconBitmap,
                    category = category,
                    isSystemApp = isSystem
                )
            }
            .distinctBy { it.id }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
            .toList()
    }

    private fun safeLoadIcon(drawable: Drawable?): ImageBitmap? {
        if (drawable == null) return null
        return try {
            val size = 144
            val bitmap = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                val src = drawable.bitmap
                if (src.width == size && src.height == size) src
                else Bitmap.createScaledBitmap(src, size, size, true)
            } else {
                val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bmp
            }
            bitmap.asImageBitmap()
        } catch (_: Throwable) {
            null
        }
    }

    private fun classifyApp(
        pkg: String,
        label: String,
        appInfo: ApplicationInfo
    ): AppCategory {
        val p = pkg.lowercase()
        val l = label.lowercase()

        when {
            p.contains("line") || p.contains("facebook") || p.contains("instagram") ||
                p.contains("whatsapp") || p.contains("telegram") || p.contains("tiktok") ||
                p.contains("twitter") || p.contains("x.") || p.contains("threads") ||
                p.contains("discord") || p.contains("messenger") || p.contains("snapchat") ||
                p.contains("wechat") || p.contains("dialer") || p.contains("contacts") ||
                p.contains("messaging") || p.contains("mms") || p.contains("telecom") ->
                return AppCategory.SOCIAL

            p.contains("youtube") || p.contains("netflix") || p.contains("spotify") ||
                p.contains("music") || p.contains("disney") || p.contains("primevideo") ||
                p.contains("twitch") || p.contains("viu") || p.contains("iqiyi") ||
                p.contains("joox") || p.contains("soundcloud") || p.contains("bilibili") ->
                return AppCategory.ENTERTAINMENT

            p.contains("camera") || p.contains("gallery") || p.contains("photos") ||
                p.contains("lightroom") || p.contains("capcut") || p.contains("canva") ||
                p.contains("snapseed") || p.contains("picsart") || p.contains("vsco") ->
                return AppCategory.CREATIVITY

            p.contains("shopee") || p.contains("lazada") || p.contains("amazon") ||
                p.contains("ebay") || p.contains("aliexpress") || p.contains("grab") ||
                p.contains("lineman") || p.contains("foodpanda") || p.contains("7eleven") ->
                return AppCategory.SHOPPING

            p.contains("bank") || p.contains("kplus") || p.contains("scb") ||
                p.contains("ktb") || p.contains("krungthai") || p.contains("truemoney") ||
                p.contains("wallet") || p.contains("paotang") || p.contains("docs") ||
                p.contains("sheets") || p.contains("slides") || p.contains("drive") ||
                p.contains("gmail") || p.contains("mail") || p.contains("outlook") ||
                p.contains("notion") || p.contains("slack") || p.contains("teams") ||
                p.contains("zoom") || p.contains("calendar") || p.contains("notes") ||
                p.contains("keep") || p.contains("office") ->
                return AppCategory.PRODUCTIVITY

            p.contains("chrome") || p.contains("browser") || p.contains("firefox") ||
                p.contains("brave") || p.contains("edge") || p.contains("maps") ||
                p.contains("translate") || p.contains("news") || p.contains("kindle") ||
                p.contains("wikipedia") || p.contains("reddit") ->
                return AppCategory.INFORMATION

            p.contains("settings") || p.contains("clock") || p.contains("deskclock") ||
                p.contains("calculator") || p.contains("files") || p.contains("filemanager") ||
                p.contains("compass") || p.contains("weather") || p.contains("recorder") ||
                p.contains("play.vending") || p.contains("vending") || p.contains("flashlight") ||
                p.contains("security") || p.contains("phone") ->
                return AppCategory.UTILITIES

            p.contains("game") || p.contains("supercell") || p.contains("hoyoverse") ||
                p.contains("genshin") || p.contains("roblox") || p.contains("minecraft") ||
                p.contains("pubg") || p.contains("garena") || p.contains("rov") ||
                p.contains("steam") || l.contains("game") ->
                return AppCategory.GAMES
        }

        return when (appInfo.category) {
            ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
            ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> AppCategory.ENTERTAINMENT
            ApplicationInfo.CATEGORY_IMAGE -> AppCategory.CREATIVITY
            ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_NEWS -> AppCategory.INFORMATION
            ApplicationInfo.CATEGORY_MAPS -> AppCategory.INFORMATION
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
            else -> AppCategory.UTILITIES
        }
    }

    fun pickDefaultDockApps(apps: List<InstalledApp>): List<String> {
        val buckets = listOf(
            listOf("dialer", "phone", "telecom", "incallui"),
            listOf("chrome", "browser", "firefox", "brave", "edge"),
            listOf("messaging", "mms", "messages", "whatsapp", "line", "telegram"),
            listOf("camera", "gallery", "photos")
        )
        val picked = mutableListOf<String>()
        for (keywords in buckets) {
            val match = apps.firstOrNull { app ->
                app.id !in picked && keywords.any { kw -> app.packageName.lowercase().contains(kw) }
            }
            if (match != null) picked.add(match.id)
        }
        // Fill remaining slots up to 4
        for (app in apps) {
            if (picked.size >= 4) break
            if (app.id !in picked) picked.add(app.id)
        }
        return picked
    }
}
