package com.ioslauncher.liquidglass.model

import androidx.compose.ui.graphics.ImageBitmap

enum class IconAppearance(val labelTh: String, val labelEn: String) {
    DEFAULT("ปกติ", "Light"),
    DARK("มืด", "Dark"),
    CLEAR("ใส", "Clear"),
    TINTED("ย้อมสี", "Tinted")
}

enum class IconSizeMode(val labelTh: String) {
    SMALL("ปกติ"),
    LARGE("ใหญ่")
}

enum class AppCategory(val titleTh: String, val titleEn: String) {
    SUGGESTIONS("คำแนะนำ", "Suggestions"),
    RECENTLY_ADDED("เพิ่มล่าสุด", "Recently Added"),
    SOCIAL("โซเชียล", "Social"),
    ENTERTAINMENT("บันเทิง", "Entertainment"),
    UTILITIES("เครื่องมือ", "Utilities"),
    PRODUCTIVITY("ทำงานและการเงิน", "Productivity"),
    CREATIVITY("สร้างสรรค์", "Creativity"),
    INFORMATION("ข้อมูลและการอ่าน", "Information"),
    GAMES("เกม", "Games"),
    SHOPPING("ช้อปปิ้ง", "Shopping"),
    OTHER("อื่นๆ", "Other")
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val category: AppCategory,
    val isSystemApp: Boolean = false
) {
    val id: String get() = "$packageName/$activityName"
}

sealed class HomeItem {
    abstract val id: String

    data class AppShortcut(
        override val id: String,
        val appId: String
    ) : HomeItem()

    data class Folder(
        override val id: String,
        val name: String,
        val appIds: List<String>
    ) : HomeItem()
}

data class LiquidGlassSettings(
    /** iOS 27 signature slider: 0.0 (Ultra Clear) -> 0.5 (Default) -> 1.0 (Fully Tinted) */
    val glassOpacity: Float = 0.45f,
    val iconAppearance: IconAppearance = IconAppearance.DEFAULT,
    val tintColorHex: Long = 0xFF60A5FA,
    val iconSize: IconSizeMode = IconSizeMode.SMALL,
    /** -1 uses Android system wallpaper; 0..5 uses curated iOS 27 aurora wallpapers */
    val wallpaperIndex: Int = 0,
    val showDynamicIsland: Boolean = true
)

data class DeviceStatus(
    val batteryPercent: Int = 88,
    val isCharging: Boolean = false,
    val wifiEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = true,
    val airplaneMode: Boolean = false,
    val dndEnabled: Boolean = false,
    val rotationLocked: Boolean = true,
    val flashlightOn: Boolean = false,
    val brightness: Float = 0.72f,
    val volume: Float = 0.55f,
    val storageUsedPercent: Float = 0.42f,
    val storageSummary: String = "54 / 128 GB",
    val ramUsedPercent: Float = 0.58f,
    val ramSummary: String = "4.6 / 8 GB"
)

data class LauncherState(
    val isLoading: Boolean = true,
    val allApps: List<InstalledApp> = emptyList(),
    val appMap: Map<String, InstalledApp> = emptyMap(),
    /** Home screen pages (each page holds up to 24 items in 4x6 grid) */
    val pages: List<List<HomeItem>> = emptyList(),
    val dockAppIds: List<String> = emptyList(),
    val categorizedApps: Map<AppCategory, List<InstalledApp>> = emptyMap(),
    val settings: LiquidGlassSettings = LiquidGlassSettings(),
    val deviceStatus: DeviceStatus = DeviceStatus(),
    val isEditMode: Boolean = false,
    val openFolderId: String? = null,
    val openCategory: AppCategory? = null,
    val isSpotlightOpen: Boolean = false,
    val isControlCenterOpen: Boolean = false,
    val isCustomizeSheetOpen: Boolean = false,
    val contextMenuItem: HomeItem? = null,
    val contextMenuPageIndex: Int = 0,
    val isDefaultLauncher: Boolean = false
)
