package com.ioslauncher.liquidglass.ui

import android.app.Activity
import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ioslauncher.liquidglass.data.AppRepository
import com.ioslauncher.liquidglass.data.PreferencesManager
import com.ioslauncher.liquidglass.data.SystemHelper
import com.ioslauncher.liquidglass.model.AppCategory
import com.ioslauncher.liquidglass.model.HomeItem
import com.ioslauncher.liquidglass.model.IconAppearance
import com.ioslauncher.liquidglass.model.IconSizeMode
import com.ioslauncher.liquidglass.model.InstalledApp
import com.ioslauncher.liquidglass.model.LauncherState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppRepository(application)
    private val prefs = PreferencesManager(application)

    private val _state = MutableStateFlow(
        LauncherState(
            settings = prefs.loadSettings(),
            isDefaultLauncher = SystemHelper.isDefaultLauncher(application)
        )
    )
    val state: StateFlow<LauncherState> = _state.asStateFlow()

    init {
        refreshApps()
        refreshDeviceStatus()
    }

    fun refreshApps() {
        viewModelScope.launch {
            val apps = repo.loadInstalledApps()
            val appMap = apps.associateBy { it.id }

            // Saved or auto-picked dock
            val savedDock = prefs.loadDock()?.filter { it in appMap }.orEmpty()
            val dock = if (savedDock.isNotEmpty()) savedDock.take(4) else repo.pickDefaultDockApps(apps)
            if (savedDock.isEmpty()) prefs.saveDock(dock)

            // Saved or auto-built pages
            val savedPages = prefs.loadPages()
            val pages = if (!savedPages.isNullOrEmpty()) {
                savedPages.map { page ->
                    page.mapNotNull { item ->
                        when (item) {
                            is HomeItem.AppShortcut -> if (item.appId in appMap) item else null
                            is HomeItem.Folder -> {
                                val valid = item.appIds.filter { it in appMap }
                                if (valid.isNotEmpty()) item.copy(appIds = valid) else null
                            }
                        }
                    }
                }.filter { it.isNotEmpty() }.ifEmpty { buildDefaultPages(apps, dock) }
            } else {
                buildDefaultPages(apps, dock).also { prefs.savePages(it) }
            }

            // Build App Library categories
            val grouped = linkedMapOf<AppCategory, List<InstalledApp>>()
            if (apps.isNotEmpty()) {
                grouped[AppCategory.SUGGESTIONS] = apps.take(8)
                grouped[AppCategory.RECENTLY_ADDED] = apps.takeLast(8).reversed()
            }
            val byCategory = apps.groupBy { it.category }
            listOf(
                AppCategory.SOCIAL,
                AppCategory.ENTERTAINMENT,
                AppCategory.UTILITIES,
                AppCategory.PRODUCTIVITY,
                AppCategory.CREATIVITY,
                AppCategory.INFORMATION,
                AppCategory.SHOPPING,
                AppCategory.GAMES,
                AppCategory.OTHER
            ).forEach { cat ->
                val list = byCategory[cat].orEmpty()
                if (list.isNotEmpty()) {
                    grouped[cat] = list
                }
            }

            _state.update {
                it.copy(
                    isLoading = false,
                    allApps = apps,
                    appMap = appMap,
                    dockAppIds = dock,
                    pages = pages,
                    categorizedApps = grouped,
                    isDefaultLauncher = SystemHelper.isDefaultLauncher(getApplication())
                )
            }
        }
    }

    private fun buildDefaultPages(apps: List<InstalledApp>, dock: List<String>): List<List<HomeItem>> {
        val remaining = apps.filter { it.id !in dock }
        if (remaining.isEmpty()) return listOf(emptyList())

        val pageSize = 20 // Clean iOS layout leaving airy breathing room on page 1
        val result = mutableListOf<List<HomeItem>>()

        // Put a smart starter folder at end of page 1 if there are enough apps
        val firstBatch: MutableList<HomeItem> = remaining.take(15).map {
            HomeItem.AppShortcut(id = "app_${it.id}", appId = it.id)
        }.toMutableList()

        val overflowForFolder = remaining.drop(15).take(9)
        if (overflowForFolder.size >= 4) {
            firstBatch.add(
                HomeItem.Folder(
                    id = "folder_utilities_default",
                    name = "เครื่องมือ",
                    appIds = overflowForFolder.map { it.id }
                )
            )
            result.add(firstBatch)
            val rest = remaining.drop(15 + overflowForFolder.size)
            rest.chunked(pageSize).forEach { chunk ->
                result.add(chunk.map { HomeItem.AppShortcut(id = "app_${it.id}", appId = it.id) })
            }
        } else {
            remaining.chunked(pageSize).forEach { chunk ->
                result.add(chunk.map { HomeItem.AppShortcut(id = "app_${it.id}", appId = it.id) })
            }
        }
        return result
    }

    fun refreshDeviceStatus() {
        val status = SystemHelper.readDeviceStatus(getApplication(), _state.value.deviceStatus)
        _state.update {
            it.copy(
                deviceStatus = status,
                isDefaultLauncher = SystemHelper.isDefaultLauncher(getApplication())
            )
        }
    }

    fun launchApp(app: InstalledApp) {
        SystemHelper.launchApp(getApplication(), app)
        _state.update {
            it.copy(
                isSpotlightOpen = false,
                openFolderId = null,
                openCategory = null,
                contextMenuItem = null
            )
        }
    }

    fun launchAppById(appId: String) {
        _state.value.appMap[appId]?.let { launchApp(it) }
    }

    // ---- Overlays & Modes ----
    fun setEditMode(enabled: Boolean) {
        _state.update { it.copy(isEditMode = enabled, contextMenuItem = null) }
    }

    fun openFolder(folderId: String?) {
        _state.update { it.copy(openFolderId = folderId, contextMenuItem = null) }
    }

    fun openCategory(category: AppCategory?) {
        _state.update { it.copy(openCategory = category) }
    }

    fun setSpotlightOpen(open: Boolean) {
        _state.update {
            it.copy(
                isSpotlightOpen = open,
                isControlCenterOpen = if (open) false else it.isControlCenterOpen,
                contextMenuItem = null
            )
        }
    }

    fun setControlCenterOpen(open: Boolean) {
        if (open) refreshDeviceStatus()
        _state.update {
            it.copy(
                isControlCenterOpen = open,
                isSpotlightOpen = if (open) false else it.isSpotlightOpen,
                contextMenuItem = null
            )
        }
    }

    fun setCustomizeSheetOpen(open: Boolean) {
        _state.update {
            it.copy(
                isCustomizeSheetOpen = open,
                isControlCenterOpen = if (open) false else it.isControlCenterOpen,
                contextMenuItem = null
            )
        }
    }

    fun showContextMenu(item: HomeItem?, pageIndex: Int = 0) {
        _state.update { it.copy(contextMenuItem = item, contextMenuPageIndex = pageIndex) }
    }

    // ---- Home Screen Editing ----
    fun removeItemFromHome(itemId: String) {
        val updatedPages = _state.value.pages.map { page ->
            page.filterNot { it.id == itemId }
        }.filter { it.isNotEmpty() }.ifEmpty { listOf(emptyList()) }
        prefs.savePages(updatedPages)
        _state.update { it.copy(pages = updatedPages, contextMenuItem = null) }
    }

    fun moveItemLeft(pageIndex: Int, itemId: String) {
        val pages = _state.value.pages.map { it.toMutableList() }.toMutableList()
        if (pageIndex !in pages.indices) return
        val page = pages[pageIndex]
        val idx = page.indexOfFirst { it.id == itemId }
        if (idx > 0) {
            val tmp = page[idx - 1]
            page[idx - 1] = page[idx]
            page[idx] = tmp
            prefs.savePages(pages)
            _state.update { it.copy(pages = pages) }
        }
    }

    fun moveItemRight(pageIndex: Int, itemId: String) {
        val pages = _state.value.pages.map { it.toMutableList() }.toMutableList()
        if (pageIndex !in pages.indices) return
        val page = pages[pageIndex]
        val idx = page.indexOfFirst { it.id == itemId }
        if (idx >= 0 && idx < page.lastIndex) {
            val tmp = page[idx + 1]
            page[idx + 1] = page[idx]
            page[idx] = tmp
            prefs.savePages(pages)
            _state.update { it.copy(pages = pages) }
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        val clean = newName.trim().ifEmpty { "โฟลเดอร์" }
        val updated = _state.value.pages.map { page ->
            page.map { item ->
                if (item is HomeItem.Folder && item.id == folderId) item.copy(name = clean) else item
            }
        }
        prefs.savePages(updated)
        _state.update { it.copy(pages = updated) }
    }

    fun createQuickFolder() {
        val currentApps = _state.value.allApps
        if (currentApps.size < 2) return
        val folder = HomeItem.Folder(
            id = "folder_${UUID.randomUUID()}",
            name = "โฟลเดอร์ใหม่",
            appIds = currentApps.take(4).map { it.id }
        )
        val pages = _state.value.pages.map { it.toMutableList() }.toMutableList()
        if (pages.isEmpty()) pages.add(mutableListOf(folder))
        else pages[0].add(folder)
        prefs.savePages(pages)
        _state.update { it.copy(pages = pages, isCustomizeSheetOpen = false) }
    }

    fun resetLayout() {
        prefs.clearLayout()
        refreshApps()
        _state.update { it.copy(isCustomizeSheetOpen = false, isEditMode = false) }
    }

    // ---- Liquid Glass Settings (iOS 27) ----
    fun updateGlassOpacity(value: Float) {
        val next = _state.value.settings.copy(glassOpacity = value.coerceIn(0f, 1f))
        prefs.saveSettings(next)
        _state.update { it.copy(settings = next) }
    }

    fun updateIconAppearance(appearance: IconAppearance) {
        val next = _state.value.settings.copy(iconAppearance = appearance)
        prefs.saveSettings(next)
        _state.update { it.copy(settings = next) }
    }

    fun updateTintColor(colorHex: Long) {
        val next = _state.value.settings.copy(
            tintColorHex = colorHex,
            iconAppearance = IconAppearance.TINTED
        )
        prefs.saveSettings(next)
        _state.update { it.copy(settings = next) }
    }

    fun updateIconSize(size: IconSizeMode) {
        val next = _state.value.settings.copy(iconSize = size)
        prefs.saveSettings(next)
        _state.update { it.copy(settings = next) }
    }

    fun updateWallpaper(index: Int) {
        val next = _state.value.settings.copy(wallpaperIndex = index)
        prefs.saveSettings(next)
        _state.update { it.copy(settings = next) }
    }

    fun toggleDynamicIsland() {
        val next = _state.value.settings.copy(showDynamicIsland = !_state.value.settings.showDynamicIsland)
        prefs.saveSettings(next)
        _state.update { it.copy(settings = next) }
    }

    // ---- Control Center Actions ----
    fun toggleFlashlight() {
        val target = !_state.value.deviceStatus.flashlightOn
        val result = SystemHelper.toggleFlashlight(getApplication(), target)
        _state.update { it.copy(deviceStatus = it.deviceStatus.copy(flashlightOn = result)) }
    }

    fun toggleAirplaneUi() {
        _state.update { it.copy(deviceStatus = it.deviceStatus.copy(airplaneMode = !it.deviceStatus.airplaneMode)) }
        SystemHelper.openSettings(getApplication(), Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    }

    fun toggleWifiPanel() {
        SystemHelper.openSettings(getApplication(), Settings.ACTION_WIFI_SETTINGS)
    }

    fun toggleBluetoothPanel() {
        SystemHelper.openSettings(getApplication(), Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun toggleDnd() {
        _state.update { it.copy(deviceStatus = it.deviceStatus.copy(dndEnabled = !it.deviceStatus.dndEnabled)) }
    }

    fun toggleRotationLock() {
        _state.update { it.copy(deviceStatus = it.deviceStatus.copy(rotationLocked = !it.deviceStatus.rotationLocked)) }
    }

    fun cycleGlassMode() {
        val current = _state.value.settings.glassOpacity
        val next = when {
            current < 0.30f -> 0.50f
            current < 0.72f -> 0.90f
            else -> 0.12f
        }
        updateGlassOpacity(next)
    }

    fun setBrightness(activity: Activity?, value: Float) {
        val clamped = value.coerceIn(0.05f, 1f)
        SystemHelper.setWindowBrightness(activity, clamped)
        _state.update { it.copy(deviceStatus = it.deviceStatus.copy(brightness = clamped)) }
    }

    fun setVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        SystemHelper.setMusicVolume(getApplication(), clamped)
        _state.update { it.copy(deviceStatus = it.deviceStatus.copy(volume = clamped)) }
    }

    fun openCamera() {
        setControlCenterOpen(false)
        SystemHelper.openCamera(getApplication())
    }

    fun openSystemSettings() {
        setControlCenterOpen(false)
        SystemHelper.openSettings(getApplication())
    }

    fun openDefaultLauncherSettings() {
        SystemHelper.openDefaultHomeSettings(getApplication())
    }

    fun handleAppInfo(packageName: String) {
        _state.update { it.copy(contextMenuItem = null) }
        SystemHelper.openAppInfo(getApplication(), packageName)
    }

    fun handleUninstall(packageName: String) {
        _state.update { it.copy(contextMenuItem = null) }
        SystemHelper.requestUninstall(getApplication(), packageName)
    }

    fun webSearch(query: String) {
        if (query.isBlank()) return
        _state.update { it.copy(isSpotlightOpen = false) }
        SystemHelper.openWebSearch(getApplication(), query)
    }
}
