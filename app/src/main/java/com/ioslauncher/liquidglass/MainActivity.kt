package com.ioslauncher.liquidglass

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.liquidglass.model.HomeItem
import com.ioslauncher.liquidglass.ui.LauncherViewModel
import com.ioslauncher.liquidglass.ui.components.AppLibraryPage
import com.ioslauncher.liquidglass.ui.components.CategoryExpandedModal
import com.ioslauncher.liquidglass.ui.components.ControlCenterOverlay
import com.ioslauncher.liquidglass.ui.components.CustomizeSheetOverlay
import com.ioslauncher.liquidglass.ui.components.DynamicIslandPill
import com.ioslauncher.liquidglass.ui.components.FloatingDockSection
import com.ioslauncher.liquidglass.ui.components.FolderExpandedModal
import com.ioslauncher.liquidglass.ui.components.HomeContextMenuOverlay
import com.ioslauncher.liquidglass.ui.components.HomePageGrid
import com.ioslauncher.liquidglass.ui.components.SpotlightSearchOverlay
import com.ioslauncher.liquidglass.ui.components.TodayViewPage
import com.ioslauncher.liquidglass.ui.theme.IosPillShape
import com.ioslauncher.liquidglass.ui.theme.LiquidWallpaperBackdrop
import com.ioslauncher.liquidglass.ui.theme.liquidGlass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshApps()
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshDeviceStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        registerReceiver(packageReceiver, pkgFilter)
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

        setContent {
            Ios27LauncherScreen(
                activity = this,
                viewModel = viewModel
            )
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDeviceStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        runCatching { unregisterReceiver(packageReceiver) }
        runCatching { unregisterReceiver(batteryReceiver) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Ios27LauncherScreen(
    activity: ComponentActivity,
    viewModel: LauncherViewModel
) {
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()

    // Live clock ticker
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }

    val homePageCount = state.pages.size.coerceAtLeast(1)
    // Page 0 = Today View, Pages 1..homePageCount = Home Screens, Last page = App Library
    val totalPagerPages = 1 + homePageCount + 1
    val pagerState = rememberPagerState(
        initialPage = 1,
        pageCount = { totalPagerPages }
    )

    val hasOverlay = state.isSpotlightOpen ||
        state.isControlCenterOpen ||
        state.isCustomizeSheetOpen ||
        state.openFolderId != null ||
        state.openCategory != null ||
        state.contextMenuItem != null

    // Handle Android Back button gracefully inside launcher
    BackHandler(enabled = true) {
        when {
            state.contextMenuItem != null -> viewModel.showContextMenu(null)
            state.openFolderId != null -> viewModel.openFolder(null)
            state.openCategory != null -> viewModel.openCategory(null)
            state.isCustomizeSheetOpen -> viewModel.setCustomizeSheetOpen(false)
            state.isControlCenterOpen -> viewModel.setControlCenterOpen(false)
            state.isSpotlightOpen -> viewModel.setSpotlightOpen(false)
            state.isEditMode -> viewModel.setEditMode(false)
            pagerState.currentPage != 1 -> scope.launch { pagerState.animateScrollToPage(1) }
        }
    }

    val blurModifier = if (hasOverlay && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.graphicsLayer {
            renderEffect = RenderEffect.createBlurEffect(
                36f, 36f, Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        }
    } else {
        Modifier
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper + Main Launcher content (blurred on Android 12+ when an overlay is open)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, dragAmount ->
                        if (dragAmount > 28f && !hasOverlay) {
                            val isTopRight = change.position.x > size.width * 0.68f && change.position.y < size.height * 0.45f
                            if (isTopRight) {
                                viewModel.setControlCenterOpen(true)
                            } else {
                                viewModel.setSpotlightOpen(true)
                            }
                        }
                    }
                }
        ) {
            LiquidWallpaperBackdrop(wallpaperIndex = state.settings.wallpaperIndex)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (state.isEditMode) viewModel.setEditMode(false)
                        },
                        onLongClick = {
                            if (!hasOverlay) viewModel.setEditMode(true)
                        }
                    )
            ) {
                // Top Bar: Dynamic Island + Edit/Done pills or quick Control Center button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .height(40.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.isEditMode) {
                        Box(
                            modifier = Modifier
                                .liquidGlass(
                                    shape = IosPillShape,
                                    glassOpacity = state.settings.glassOpacity,
                                    darkSurface = false
                                )
                                .clickable { viewModel.setCustomizeSheetOpen(true) }
                                .padding(horizontal = 16.dp, vertical = 7.dp)
                        ) {
                            Text("แก้ไข", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Spacer(modifier = Modifier.size(36.dp))
                    }

                    if (state.settings.showDynamicIsland) {
                        DynamicIslandPill(
                            timeText = timeText,
                            deviceStatus = state.deviceStatus,
                            onOpenControlCenter = { viewModel.setControlCenterOpen(true) },
                            onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) }
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (state.isEditMode) {
                        Box(
                            modifier = Modifier
                                .liquidGlass(
                                    shape = IosPillShape,
                                    glassOpacity = state.settings.glassOpacity,
                                    darkSurface = false
                                )
                                .clickable { viewModel.setEditMode(false) }
                                .padding(horizontal = 16.dp, vertical = 7.dp)
                        ) {
                            Text("เสร็จสิ้น", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .liquidGlass(
                                    shape = IosPillShape,
                                    glassOpacity = state.settings.glassOpacity,
                                    darkSurface = true,
                                    elevation = 4.dp
                                )
                                .clickable { viewModel.setControlCenterOpen(true) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "ศูนย์ควบคุม",
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                // Main Pager (Today View <-> Home Screens <-> App Library)
                Box(modifier = Modifier.weight(1f)) {
                    if (state.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    } else {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            when {
                                page == 0 -> TodayViewPage(
                                    deviceStatus = state.deviceStatus,
                                    settings = state.settings,
                                    currentTimeMillis = nowMillis,
                                    onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) },
                                    onOpenControlCenter = { viewModel.setControlCenterOpen(true) }
                                )
                                page == totalPagerPages - 1 -> AppLibraryPage(
                                    categorizedApps = state.categorizedApps,
                                    allApps = state.allApps,
                                    settings = state.settings,
                                    onLaunchApp = { viewModel.launchApp(it) },
                                    onOpenCategory = { viewModel.openCategory(it) }
                                )
                                else -> {
                                    val homeIdx = (page - 1).coerceIn(0, state.pages.lastIndex)
                                    val items = state.pages.getOrNull(homeIdx).orEmpty()
                                    HomePageGrid(
                                        items = items,
                                        appMap = state.appMap,
                                        settings = state.settings,
                                        isEditMode = state.isEditMode,
                                        onLaunchApp = { viewModel.launchApp(it) },
                                        onOpenFolder = { viewModel.openFolder(it) },
                                        onLongPressItem = { item -> viewModel.showContextMenu(item, homeIdx) },
                                        onRemoveItem = { id -> viewModel.removeItemFromHome(id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Liquid Glass Dock & Search Pill on Home Screen pages
                val isOnHomeScreen = pagerState.currentPage in 1..homePageCount
                AnimatedVisibility(
                    visible = isOnHomeScreen && !state.isLoading,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 }
                ) {
                    val dockApps = remember(state.dockAppIds, state.appMap) {
                        state.dockAppIds.mapNotNull { state.appMap[it] }
                    }
                    FloatingDockSection(
                        dockApps = dockApps,
                        settings = state.settings,
                        totalHomePages = homePageCount,
                        currentHomePageIndex = (pagerState.currentPage - 1).coerceIn(0, homePageCount - 1),
                        onPageDotClick = { idx ->
                            scope.launch { pagerState.animateScrollToPage(idx + 1) }
                        },
                        onSearchClick = { viewModel.setSpotlightOpen(true) },
                        onLaunchApp = { viewModel.launchApp(it) },
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
            }
        }

        // ---- Overlays ----
        AnimatedVisibility(
            visible = state.isSpotlightOpen,
            enter = fadeIn() + slideInVertically { -it / 8 },
            exit = fadeOut() + slideOutVertically { -it / 8 }
        ) {
            SpotlightSearchOverlay(
                allApps = state.allApps,
                settings = state.settings,
                onLaunchApp = { viewModel.launchApp(it) },
                onWebSearch = { viewModel.webSearch(it) },
                onDismiss = { viewModel.setSpotlightOpen(false) }
            )
        }

        AnimatedVisibility(
            visible = state.isControlCenterOpen,
            enter = fadeIn() + slideInVertically { -it / 6 },
            exit = fadeOut() + slideOutVertically { -it / 6 }
        ) {
            ControlCenterOverlay(
                deviceStatus = state.deviceStatus,
                settings = state.settings,
                onToggleAirplane = { viewModel.toggleAirplaneUi() },
                onOpenWifi = { viewModel.toggleWifiPanel() },
                onOpenBluetooth = { viewModel.toggleBluetoothPanel() },
                onToggleFlashlight = { viewModel.toggleFlashlight() },
                onToggleDnd = { viewModel.toggleDnd() },
                onToggleRotation = { viewModel.toggleRotationLock() },
                onCycleGlassMode = { viewModel.cycleGlassMode() },
                onBrightnessChange = { viewModel.setBrightness(activity, it) },
                onVolumeChange = { viewModel.setVolume(it) },
                onOpenCamera = { viewModel.openCamera() },
                onOpenSettings = { viewModel.openSystemSettings() },
                onOpenCustomize = { viewModel.setCustomizeSheetOpen(true) },
                onDismiss = { viewModel.setControlCenterOpen(false) }
            )
        }

        val openFolder = state.openFolderId?.let { fId ->
            state.pages.flatten().filterIsInstance<HomeItem.Folder>().firstOrNull { it.id == fId }
        }
        AnimatedVisibility(
            visible = openFolder != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (openFolder != null) {
                FolderExpandedModal(
                    folder = openFolder,
                    appMap = state.appMap,
                    settings = state.settings,
                    onRename = { newName -> viewModel.renameFolder(openFolder.id, newName) },
                    onLaunchApp = { viewModel.launchApp(it) },
                    onDismiss = { viewModel.openFolder(null) }
                )
            }
        }

        AnimatedVisibility(
            visible = state.openCategory != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val cat = state.openCategory
            if (cat != null) {
                CategoryExpandedModal(
                    category = cat,
                    apps = state.categorizedApps[cat].orEmpty(),
                    settings = state.settings,
                    onLaunchApp = { viewModel.launchApp(it) },
                    onDismiss = { viewModel.openCategory(null) }
                )
            }
        }

        AnimatedVisibility(
            visible = state.contextMenuItem != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val item = state.contextMenuItem
            if (item != null) {
                HomeContextMenuOverlay(
                    item = item,
                    appMap = state.appMap,
                    settings = state.settings,
                    onEditHome = { viewModel.setEditMode(true) },
                    onMoveLeft = { viewModel.moveItemLeft(state.contextMenuPageIndex, item.id) },
                    onMoveRight = { viewModel.moveItemRight(state.contextMenuPageIndex, item.id) },
                    onRemoveFromHome = { viewModel.removeItemFromHome(item.id) },
                    onAppInfo = { pkg -> viewModel.handleAppInfo(pkg) },
                    onUninstall = { pkg -> viewModel.handleUninstall(pkg) },
                    onDismiss = { viewModel.showContextMenu(null) }
                )
            }
        }

        AnimatedVisibility(
            visible = state.isCustomizeSheetOpen,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it }
        ) {
            CustomizeSheetOverlay(
                settings = state.settings,
                isDefaultLauncher = state.isDefaultLauncher,
                onGlassOpacityChange = { viewModel.updateGlassOpacity(it) },
                onAppearanceChange = { viewModel.updateIconAppearance(it) },
                onTintColorChange = { viewModel.updateTintColor(it) },
                onIconSizeChange = { viewModel.updateIconSize(it) },
                onWallpaperChange = { viewModel.updateWallpaper(it) },
                onToggleDynamicIsland = { viewModel.toggleDynamicIsland() },
                onCreateFolder = { viewModel.createQuickFolder() },
                onResetLayout = { viewModel.resetLayout() },
                onOpenDefaultLauncher = { viewModel.openDefaultLauncherSettings() },
                onDismiss = { viewModel.setCustomizeSheetOpen(false) }
            )
        }
    }
}
