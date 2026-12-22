package com.ioslauncher.liquidglass.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.liquidglass.model.DeviceStatus
import com.ioslauncher.liquidglass.model.HomeItem
import com.ioslauncher.liquidglass.model.InstalledApp
import com.ioslauncher.liquidglass.model.LiquidGlassSettings
import com.ioslauncher.liquidglass.ui.theme.IosDockShape
import com.ioslauncher.liquidglass.ui.theme.IosPillShape
import com.ioslauncher.liquidglass.ui.theme.IosWidgetShape
import com.ioslauncher.liquidglass.ui.theme.liquidGlass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TodayViewPage(
    deviceStatus: DeviceStatus,
    settings: LiquidGlassSettings,
    currentTimeMillis: Long,
    onOpenCustomize: () -> Unit,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val date = remember(currentTimeMillis) { Date(currentTimeMillis) }
    val timeStr = remember(currentTimeMillis) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(date) }
    val weekdayThai = remember(currentTimeMillis) { SimpleDateFormat("EEEE", Locale("th", "TH")).format(date) }
    val dayNum = remember(currentTimeMillis) { SimpleDateFormat("d", Locale.getDefault()).format(date) }
    val monthThai = remember(currentTimeMillis) { SimpleDateFormat("MMMM", Locale("th", "TH")).format(date) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Large iOS 27 Clock & Date Glass Hero Widget
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    shape = IosWidgetShape,
                    glassOpacity = settings.glassOpacity,
                    darkSurface = false,
                    tintColor = Color(settings.tintColorHex),
                    elevation = 10.dp
                )
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = weekdayThai,
                    color = Color(0xFFFB7185),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = timeStr,
                    color = Color.White,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.5).sp
                )
                Text(
                    text = "$dayNum $monthThai",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            AnalogClockGlassDial(currentTimeMillis = currentTimeMillis, modifier = Modifier.size(84.dp))
        }

        // Pair of Medium Square Glass Widgets (Battery + Weather Style)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Battery Radial Ring Widget
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(156.dp)
                    .liquidGlass(
                        shape = IosWidgetShape,
                        glassOpacity = settings.glassOpacity,
                        darkSurface = true,
                        tintColor = Color(settings.tintColorHex)
                    )
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "แบตเตอรี่",
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = if (deviceStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                            val pct = deviceStatus.batteryPercent / 100f
                            val ringColor = when {
                                deviceStatus.isCharging -> Color(0xFF34D399)
                                deviceStatus.batteryPercent <= 20 -> Color(0xFFFB7185)
                                else -> Color(0xFF34D399)
                            }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = Color.White.copy(alpha = 0.16f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = ringColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * pct,
                                    useCenter = false,
                                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "${deviceStatus.batteryPercent}%",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text(
                                text = if (deviceStatus.isCharging) "กำลังชาร์จ" else "พร้อมใช้งาน",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "iPhone Battery",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Liquid Glass Style Weather Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(156.dp)
                    .liquidGlass(
                        shape = IosWidgetShape,
                        glassOpacity = settings.glassOpacity,
                        darkSurface = false,
                        tintColor = Color(0xFF38BDF8)
                    )
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "กรุงเทพมหานคร",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "31°",
                        color = Color.White,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Light
                    )
                    Column {
                        Text(
                            text = "ท้องฟ้าแจ่มใส",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "สูงสุด 33°  ต่ำสุด 25°",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Real Device Storage & RAM Liquid Glass Widget
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    shape = IosWidgetShape,
                    glassOpacity = settings.glassOpacity,
                    darkSurface = true,
                    tintColor = Color(settings.tintColorHex)
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "สถานะเครื่อง",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            GlassMetricBar(
                icon = Icons.Rounded.Storage,
                label = "พื้นที่จัดเก็บ",
                valueText = deviceStatus.storageSummary,
                progress = deviceStatus.storageUsedPercent,
                color = Color(0xFF60A5FA)
            )
            GlassMetricBar(
                icon = Icons.Rounded.Memory,
                label = "หน่วยความจำ (RAM)",
                valueText = deviceStatus.ramSummary,
                progress = deviceStatus.ramUsedPercent,
                color = Color(0xFFA78BFA)
            )
        }

        // Quick Customization Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .liquidGlass(
                        shape = RoundedCornerShape(22.dp),
                        glassOpacity = settings.glassOpacity,
                        darkSurface = false,
                        tintColor = Color(settings.tintColorHex)
                    )
                    .clickable { onOpenCustomize() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Palette, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Column {
                    Text("Liquid Glass", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("ปรับธีมและไอคอน", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                }
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .liquidGlass(
                        shape = RoundedCornerShape(22.dp),
                        glassOpacity = settings.glassOpacity,
                        darkSurface = false,
                        tintColor = Color(settings.tintColorHex)
                    )
                    .clickable { onOpenControlCenter() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Tune, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Column {
                    Text("Control Center", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("ศูนย์ควบคุม iOS", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun GlassMetricBar(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    valueText: String,
    progress: Float,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 12.5.sp)
            }
            Text(valueText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(IosPillShape)
                .background(Color.White.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                    .height(7.dp)
                    .clip(IosPillShape)
                    .background(color)
            )
        }
    }
}

@Composable
private fun AnalogClockGlassDial(currentTimeMillis: Long, modifier: Modifier = Modifier) {
    val cal = remember(currentTimeMillis) {
        java.util.Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    }
    val hour = cal.get(java.util.Calendar.HOUR)
    val minute = cal.get(java.util.Calendar.MINUTE)

    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(radius, radius)

        drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = radius,
            center = center
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = radius,
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val start = Offset(
                center.x + (radius * 0.78f) * cos(angle).toFloat(),
                center.y + (radius * 0.78f) * sin(angle).toFloat()
            )
            val end = Offset(
                center.x + (radius * 0.9f) * cos(angle).toFloat(),
                center.y + (radius * 0.9f) * sin(angle).toFloat()
            )
            drawLine(
                color = Color.White.copy(alpha = if (i % 3 == 0) 0.95f else 0.45f),
                start = start,
                end = end,
                strokeWidth = if (i % 3 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        val hourAngle = Math.toRadians(((hour + minute / 60f) * 30 - 90).toDouble())
        drawLine(
            color = Color.White,
            start = center,
            end = Offset(
                center.x + (radius * 0.48f) * cos(hourAngle).toFloat(),
                center.y + (radius * 0.48f) * sin(hourAngle).toFloat()
            ),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        val minAngle = Math.toRadians((minute * 6 - 90).toDouble())
        drawLine(
            color = Color(0xFFFB7185),
            start = center,
            end = Offset(
                center.x + (radius * 0.68f) * cos(minAngle).toFloat(),
                center.y + (radius * 0.68f) * sin(minAngle).toFloat()
            ),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = Color.White, radius = 3.dp.toPx(), center = center)
    }
}

@Composable
fun HomePageGrid(
    items: List<HomeItem>,
    appMap: Map<String, InstalledApp>,
    settings: LiquidGlassSettings,
    isEditMode: Boolean,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenFolder: (String) -> Unit,
    onLongPressItem: (HomeItem) -> Unit,
    onRemoveItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        userScrollEnabled = false
    ) {
        itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
            when (item) {
                is HomeItem.AppShortcut -> {
                    val app = appMap[item.appId]
                    if (app != null) {
                        IosAppIconItem(
                            app = app,
                            settings = settings,
                            isEditMode = isEditMode,
                            seed = index,
                            onClick = {
                                if (!isEditMode) onLaunchApp(app)
                            },
                            onLongClick = { onLongPressItem(item) },
                            onRemove = { onRemoveItem(item.id) }
                        )
                    }
                }
                is HomeItem.Folder -> {
                    IosFolderTile(
                        folder = item,
                        appMap = appMap,
                        settings = settings,
                        isEditMode = isEditMode,
                        seed = index,
                        onClick = {
                            if (!isEditMode) onOpenFolder(item.id)
                        },
                        onLongClick = { onLongPressItem(item) },
                        onRemove = { onRemoveItem(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingDockSection(
    dockApps: List<InstalledApp>,
    settings: LiquidGlassSettings,
    totalHomePages: Int,
    currentHomePageIndex: Int,
    onPageDotClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // iOS 27 Search Pill + Page Dots row
        Row(
            modifier = Modifier
                .liquidGlass(
                    shape = IosPillShape,
                    glassOpacity = settings.glassOpacity,
                    darkSurface = false,
                    tintColor = Color(settings.tintColorHex),
                    borderWidth = 0.8.dp,
                    elevation = 4.dp
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onSearchClick() }
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "ค้นหา",
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "ค้นหา",
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Subtle Page Indicator Dots
        if (totalHomePages > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until totalHomePages) {
                    val selected = i == currentHomePageIndex
                    val width by animateDpAsState(if (selected) 16.dp else 6.dp, label = "dotW")
                    val color by animateColorAsState(
                        if (selected) Color.White else Color.White.copy(alpha = 0.38f),
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                            .clickable { onPageDotClick(i) }
                    )
                }
            }
        }

        // Floating Liquid Glass Dock Capsule
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp)
                .liquidGlass(
                    shape = IosDockShape,
                    glassOpacity = settings.glassOpacity,
                    darkSurface = false,
                    tintColor = Color(settings.tintColorHex),
                    borderWidth = 1.dp,
                    elevation = 14.dp,
                    extraOpacity = 0.06f
                )
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.forEach { app ->
                IosAppIconItem(
                    app = app,
                    settings = settings,
                    isEditMode = false,
                    showLabel = false,
                    iconSize = 60.dp,
                    onClick = { onLaunchApp(app) }
                )
            }
        }
    }
}
