package com.ioslauncher.liquidglass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.liquidglass.model.AppCategory
import com.ioslauncher.liquidglass.model.DeviceStatus
import com.ioslauncher.liquidglass.model.HomeItem
import com.ioslauncher.liquidglass.model.InstalledApp
import com.ioslauncher.liquidglass.model.LiquidGlassSettings
import com.ioslauncher.liquidglass.ui.theme.IosPillShape
import com.ioslauncher.liquidglass.ui.theme.IosWidgetShape
import com.ioslauncher.liquidglass.ui.theme.liquidGlass

@Composable
fun SpotlightSearchOverlay(
    allApps: List<InstalledApp>,
    settings: LiquidGlassSettings,
    onLaunchApp: (InstalledApp) -> Unit,
    onWebSearch: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val suggestions = remember(allApps) { allApps.take(4) }
    val results = remember(query, allApps) {
        val q = query.trim()
        if (q.isEmpty()) emptyList()
        else allApps.filter {
            it.label.contains(q, ignoreCase = true) ||
                it.packageName.contains(q, ignoreCase = true)
        }.take(20)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99060913))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .liquidGlass(
                            shape = IosPillShape,
                            glassOpacity = settings.glassOpacity,
                            darkSurface = true,
                            tintColor = Color(settings.tintColorHex),
                            extraOpacity = 0.14f
                        )
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "ค้นหาแอปหรือเว็บ...",
                                color = Color.White.copy(alpha = 0.56f),
                                fontSize = 15.sp
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                            cursorBrush = SolidColor(Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "ล้าง",
                            tint = Color.White.copy(alpha = 0.75f),
                            modifier = Modifier
                                .size(19.dp)
                                .clickable { query = "" }
                        )
                    }
                }
                Text(
                    text = "ยกเลิก",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onDismiss() }
                )
            }

            if (query.isBlank()) {
                // Siri Suggestions Liquid Glass Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            shape = IosWidgetShape,
                            glassOpacity = settings.glassOpacity,
                            darkSurface = true,
                            tintColor = Color(settings.tintColorHex),
                            extraOpacity = 0.12f
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "คำแนะนำโดย Siri",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        suggestions.forEach { app ->
                            IosAppIconItem(
                                app = app,
                                settings = settings,
                                isEditMode = false,
                                showLabel = true,
                                iconSize = 54.dp,
                                onClick = { onLaunchApp(app) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(results, key = { it.id }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    shape = RoundedCornerShape(18.dp),
                                    glassOpacity = settings.glassOpacity,
                                    darkSurface = true,
                                    tintColor = Color(settings.tintColorHex),
                                    extraOpacity = 0.1f
                                )
                                .clickable { onLaunchApp(app) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconArtwork(app = app, settings = settings, size = 42.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(app.category.titleTh, color = Color.White.copy(alpha = 0.56f), fontSize = 12.sp)
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlass(
                                    shape = RoundedCornerShape(18.dp),
                                    glassOpacity = settings.glassOpacity,
                                    darkSurface = true,
                                    tintColor = Color(0xFF38BDF8),
                                    extraOpacity = 0.12f
                                )
                                .clickable { onWebSearch(query) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.Public, null, tint = Color(0xFF38BDF8), modifier = Modifier.size(22.dp))
                            Text(
                                text = "ค้นหา \"$query\" บนเว็บ",
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ControlCenterOverlay(
    deviceStatus: DeviceStatus,
    settings: LiquidGlassSettings,
    onToggleAirplane: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleRotation: () -> Unit,
    onCycleGlassMode: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCustomize: () -> Unit,
    onDismiss: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x9E050711))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() }
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -18f) onDismiss()
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar handle & dismiss pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ศูนย์ควบคุม",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .liquidGlass(shape = CircleShape, glassOpacity = settings.glassOpacity, darkSurface = true)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, "ปิด", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            // Row 1: Connectivity 2x2 Pod + Media Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(166.dp)
                        .liquidGlass(
                            shape = RoundedCornerShape(30.dp),
                            glassOpacity = settings.glassOpacity,
                            darkSurface = true,
                            tintColor = Color(settings.tintColorHex),
                            extraOpacity = 0.1f
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ControlCircleButton(
                            icon = Icons.Rounded.AirplanemodeActive,
                            active = deviceStatus.airplaneMode,
                            activeColor = Color(0xFFF59E0B),
                            onClick = onToggleAirplane
                        )
                        ControlCircleButton(
                            icon = Icons.Rounded.SignalCellularAlt,
                            active = true,
                            activeColor = Color(0xFF34D399),
                            onClick = onOpenWifi
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ControlCircleButton(
                            icon = Icons.Rounded.Wifi,
                            active = deviceStatus.wifiEnabled,
                            activeColor = Color(0xFF3B82F6),
                            onClick = onOpenWifi
                        )
                        ControlCircleButton(
                            icon = Icons.Rounded.Bluetooth,
                            active = deviceStatus.bluetoothEnabled,
                            activeColor = Color(0xFF3B82F6),
                            onClick = onOpenBluetooth
                        )
                    }
                }

                // Media Now Playing Glass Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(166.dp)
                        .liquidGlass(
                            shape = RoundedCornerShape(30.dp),
                            glassOpacity = settings.glassOpacity,
                            darkSurface = true,
                            tintColor = Color(settings.tintColorHex),
                            extraOpacity = 0.1f
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(28.dp)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isPlaying) "กำลังเล่น" else "ไม่ได้เล่น",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Apple Music",
                            color = Color.White.copy(alpha = 0.56f),
                            fontSize = 11.5.sp
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "เล่น/หยุด",
                            tint = Color.White,
                            modifier = Modifier
                                .size(30.dp)
                                .clickable { isPlaying = !isPlaying }
                        )
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "ถัดไป",
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Row 2: Brightness & Volume Vertical Liquid Glass Sliders + Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                VerticalGlassSlider(
                    value = deviceStatus.brightness,
                    icon = Icons.Rounded.WbSunny,
                    glassOpacity = settings.glassOpacity,
                    onChange = onBrightnessChange,
                    modifier = Modifier
                        .weight(0.5f)
                        .height(176.dp)
                )
                VerticalGlassSlider(
                    value = deviceStatus.volume,
                    icon = Icons.Rounded.VolumeUp,
                    glassOpacity = settings.glassOpacity,
                    onChange = onVolumeChange,
                    modifier = Modifier
                        .weight(0.5f)
                        .height(176.dp)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(176.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ControlRoundTile(
                            icon = Icons.Rounded.ScreenLockRotation,
                            active = deviceStatus.rotationLocked,
                            activeColor = Color(0xFFFB7185),
                            glassOpacity = settings.glassOpacity,
                            onClick = onToggleRotation
                        )
                        ControlRoundTile(
                            icon = Icons.Rounded.AutoAwesome,
                            active = settings.glassOpacity < 0.32f,
                            activeColor = Color(0xFF38BDF8),
                            glassOpacity = settings.glassOpacity,
                            onClick = onCycleGlassMode
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .liquidGlass(
                                shape = RoundedCornerShape(30.dp),
                                glassOpacity = settings.glassOpacity,
                                darkSurface = true,
                                tintColor = if (deviceStatus.dndEnabled) Color(0xFF818CF8) else Color.White,
                                extraOpacity = if (deviceStatus.dndEnabled) 0.25f else 0.08f
                            )
                            .clickable { onToggleDnd() }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (deviceStatus.dndEnabled) Color(0xFF6366F1)
                                    else Color.White.copy(alpha = 0.16f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Bedtime, null, tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        Text(
                            text = if (deviceStatus.dndEnabled) "ห้ามรบกวน" else "โฟกัส",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Row 3: Flashlight, Camera, Customize, System Settings circular glass pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ControlRoundTile(
                    icon = Icons.Rounded.FlashlightOn,
                    active = deviceStatus.flashlightOn,
                    activeColor = Color(0xFFFBBF24),
                    glassOpacity = settings.glassOpacity,
                    onClick = onToggleFlashlight
                )
                ControlRoundTile(
                    icon = Icons.Rounded.CameraAlt,
                    active = false,
                    activeColor = Color.White,
                    glassOpacity = settings.glassOpacity,
                    onClick = onOpenCamera
                )
                ControlRoundTile(
                    icon = Icons.Rounded.Palette,
                    active = false,
                    activeColor = Color(0xFF60A5FA),
                    glassOpacity = settings.glassOpacity,
                    onClick = onOpenCustomize
                )
                ControlRoundTile(
                    icon = Icons.Rounded.Settings,
                    active = false,
                    activeColor = Color.White,
                    glassOpacity = settings.glassOpacity,
                    onClick = onOpenSettings
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            // Bottom swipe-up hint pill
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(120.dp)
                    .height(5.dp)
                    .clip(IosPillShape)
                    .background(Color.White.copy(alpha = 0.45f))
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ControlCircleButton(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun ControlRoundTile(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    glassOpacity: Float,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .liquidGlass(
                shape = CircleShape,
                glassOpacity = glassOpacity,
                darkSurface = !active,
                tintColor = if (active) activeColor else Color.White,
                extraOpacity = if (active) 0.28f else 0.08f
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) Color.White else Color.White.copy(alpha = 0.92f),
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun VerticalGlassSlider(
    value: Float,
    icon: ImageVector,
    glassOpacity: Float,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .liquidGlass(
                shape = RoundedCornerShape(30.dp),
                glassOpacity = glassOpacity,
                darkSurface = true,
                extraOpacity = 0.12f
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    val fraction = 1f - (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onChange(fraction)
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(value.coerceIn(0.05f, 1f))
                .background(Color.White.copy(alpha = 0.88f))
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (value > 0.26f) Color(0xFF1F2937) else Color.White,
            modifier = Modifier
                .padding(bottom = 18.dp)
                .size(24.dp)
        )
    }
}

@Composable
fun FolderExpandedModal(
    folder: HomeItem.Folder,
    appMap: Map<String, InstalledApp>,
    settings: LiquidGlassSettings,
    onRename: (String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(folder.id, folder.name) { mutableStateOf(folder.name) }
    val apps = remember(folder.appIds, appMap) { folder.appIds.mapNotNull { appMap[it] } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99060913))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onRename(name)
                onDismiss()
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .liquidGlass(
                        shape = RoundedCornerShape(36.dp),
                        glassOpacity = settings.glassOpacity,
                        darkSurface = false,
                        tintColor = Color(settings.tintColorHex),
                        extraOpacity = 0.08f
                    )
                    .padding(16.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(apps, key = { it.id }) { app ->
                        IosAppIconItem(
                            app = app,
                            settings = settings,
                            isEditMode = false,
                            showLabel = true,
                            iconSize = 58.dp,
                            onClick = { onLaunchApp(app) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryExpandedModal(
    category: AppCategory,
    apps: List<InstalledApp>,
    settings: LiquidGlassSettings,
    onLaunchApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99060913))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            Text(
                text = category.titleTh,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .liquidGlass(
                        shape = RoundedCornerShape(36.dp),
                        glassOpacity = settings.glassOpacity,
                        darkSurface = false,
                        tintColor = Color(settings.tintColorHex),
                        extraOpacity = 0.1f
                    )
                    .padding(16.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(apps, key = { it.id }) { app ->
                        IosAppIconItem(
                            app = app,
                            settings = settings,
                            isEditMode = false,
                            showLabel = true,
                            iconSize = 54.dp,
                            onClick = { onLaunchApp(app) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeContextMenuOverlay(
    item: HomeItem,
    appMap: Map<String, InstalledApp>,
    settings: LiquidGlassSettings,
    onEditHome: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onRemoveFromHome: () -> Unit,
    onAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val app = if (item is HomeItem.AppShortcut) appMap[item.appId] else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x8804060D))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(250.dp)
                .liquidGlass(
                    shape = RoundedCornerShape(24.dp),
                    glassOpacity = settings.glassOpacity,
                    darkSurface = true,
                    tintColor = Color(settings.tintColorHex),
                    extraOpacity = 0.24f
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = when (item) {
                    is HomeItem.AppShortcut -> app?.label ?: "แอป"
                    is HomeItem.Folder -> item.name
                },
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
            )
            Box(Modifier.fillMaxWidth().height(0.6.dp).background(Color.White.copy(alpha = 0.16f)))
            ContextMenuRow("แก้ไขหน้าจอโฮม", Icons.Rounded.Edit, Color.White, onEditHome)
            ContextMenuRow("เลื่อนไปทางซ้าย", Icons.Rounded.ArrowBack, Color.White, onMoveLeft)
            ContextMenuRow("เลื่อนไปทางขวา", Icons.Rounded.ArrowForward, Color.White, onMoveRight)
            if (app != null) {
                ContextMenuRow("ข้อมูลแอป", Icons.Rounded.Info, Color.White) { onAppInfo(app.packageName) }
            }
            Box(Modifier.fillMaxWidth().height(0.6.dp).background(Color.White.copy(alpha = 0.16f)))
            ContextMenuRow("นำออกจากหน้าจอโฮม", Icons.Rounded.RemoveCircleOutline, Color(0xFFFBBF24), onRemoveFromHome)
            if (app != null) {
                ContextMenuRow("ถอนการติดตั้ง", Icons.Rounded.DeleteOutline, Color(0xFFFB7185)) { onUninstall(app.packageName) }
            }
        }
    }
}

@Composable
private fun ContextMenuRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = tint, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
        Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
    }
}
