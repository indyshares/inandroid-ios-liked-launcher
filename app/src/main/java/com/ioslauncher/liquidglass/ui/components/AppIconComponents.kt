package com.ioslauncher.liquidglass.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.liquidglass.model.DeviceStatus
import com.ioslauncher.liquidglass.model.HomeItem
import com.ioslauncher.liquidglass.model.IconAppearance
import com.ioslauncher.liquidglass.model.IconSizeMode
import com.ioslauncher.liquidglass.model.InstalledApp
import com.ioslauncher.liquidglass.model.LiquidGlassSettings
import com.ioslauncher.liquidglass.ui.theme.IosFolderShape
import com.ioslauncher.liquidglass.ui.theme.IosIconShape
import com.ioslauncher.liquidglass.ui.theme.liquidGlass

@Composable
fun buildIconColorFilter(settings: LiquidGlassSettings): ColorFilter? {
    return when (settings.iconAppearance) {
        IconAppearance.DEFAULT -> null
        IconAppearance.DARK -> {
            val matrix = ColorMatrix(
                floatArrayOf(
                    0.72f, 0f, 0f, 0f, -12f,
                    0f, 0.72f, 0f, 0f, -12f,
                    0f, 0f, 0.78f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            ColorFilter.colorMatrix(matrix)
        }
        IconAppearance.CLEAR -> {
            val matrix = ColorMatrix().apply { setToSaturation(0f) }
            ColorFilter.colorMatrix(matrix)
        }
        IconAppearance.TINTED -> {
            val tint = Color(settings.tintColorHex)
            val matrix = ColorMatrix(
                floatArrayOf(
                    0.299f * tint.red * 1.15f, 0.587f * tint.red * 1.15f, 0.114f * tint.red * 1.15f, 0f, 10f,
                    0.299f * tint.green * 1.15f, 0.587f * tint.green * 1.15f, 0.114f * tint.green * 1.15f, 0f, 10f,
                    0.299f * tint.blue * 1.15f, 0.587f * tint.blue * 1.15f, 0.114f * tint.blue * 1.15f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            ColorFilter.colorMatrix(matrix)
        }
    }
}

@Composable
fun rememberJiggleAngle(enabled: Boolean, seed: Int = 0): Float {
    if (!enabled) return 0f
    val infinite = rememberInfiniteTransition(label = "jiggle")
    val phase = (seed % 5) * 40
    val angle by infinite.animateFloat(
        initialValue = -1.9f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 140 + (phase % 60), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggleAngle"
    )
    return angle
}

@Composable
fun AppIconArtwork(
    app: InstalledApp,
    settings: LiquidGlassSettings,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val colorFilter = remember(settings.iconAppearance, settings.tintColorHex) {
        buildIconColorFilter(settings)
    }
    val overlayBrush = when (settings.iconAppearance) {
        IconAppearance.DEFAULT -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.12f), Color.Transparent)
        )
        IconAppearance.DARK -> Brush.verticalGradient(
            listOf(Color(0x550F172A), Color(0x88020617))
        )
        IconAppearance.CLEAR -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f))
        )
        IconAppearance.TINTED -> Brush.linearGradient(
            listOf(Color(settings.tintColorHex).copy(alpha = 0.22f), Color(0x44000000))
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (settings.iconAppearance == IconAppearance.CLEAR) 4.dp else 7.dp,
                shape = IosIconShape,
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.35f)
            )
            .clip(IosIconShape)
            .background(
                color = when (settings.iconAppearance) {
                    IconAppearance.DARK -> Color(0xFF141821)
                    IconAppearance.CLEAR -> Color.White.copy(alpha = 0.22f + settings.glassOpacity * 0.25f)
                    IconAppearance.TINTED -> Color(0xFF0E131D)
                    IconAppearance.DEFAULT -> Color(0xFF1E293B)
                },
                shape = IosIconShape
            )
            .border(
                width = if (settings.iconAppearance == IconAppearance.CLEAR) 1.dp else 0.7.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (settings.iconAppearance == IconAppearance.CLEAR) 0.65f else 0.32f),
                        Color.White.copy(alpha = 0.08f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(120f, 120f)
                ),
                shape = IosIconShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (app.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                alpha = if (settings.iconAppearance == IconAppearance.CLEAR) 0.88f else 1f,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = app.label,
                tint = Color.White,
                modifier = Modifier.size(size * 0.55f)
            )
        }
        // Subtle specular sheen layer for Liquid Glass depth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(overlayBrush)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosAppIconItem(
    app: InstalledApp,
    settings: LiquidGlassSettings,
    isEditMode: Boolean,
    showLabel: Boolean = settings.iconSize == IconSizeMode.SMALL,
    iconSize: Dp = if (settings.iconSize == IconSizeMode.LARGE) 68.dp else 60.dp,
    seed: Int = 0,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onRemove: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "iconPressScale"
    )
    val jiggle = rememberJiggleAngle(isEditMode, seed)

    Column(
        modifier = modifier
            .scale(scale)
            .rotate(jiggle)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            AppIconArtwork(
                app = app,
                settings = settings,
                size = iconSize
            )
            if (isEditMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xD9D1D5DB))
                        .border(0.6.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        .clickable { onRemove() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "นำออก",
                        tint = Color(0xFF1F2937),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IosFolderTile(
    folder: HomeItem.Folder,
    appMap: Map<String, InstalledApp>,
    settings: LiquidGlassSettings,
    isEditMode: Boolean,
    showLabel: Boolean = settings.iconSize == IconSizeMode.SMALL,
    tileSize: Dp = if (settings.iconSize == IconSizeMode.LARGE) 68.dp else 60.dp,
    seed: Int = 0,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onRemove: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val jiggle = rememberJiggleAngle(isEditMode, seed)
    val previewApps = folder.appIds.mapNotNull { appMap[it] }.take(9)

    Column(
        modifier = modifier
            .rotate(jiggle)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(tileSize)
                    .liquidGlass(
                        shape = IosFolderShape,
                        glassOpacity = settings.glassOpacity,
                        darkSurface = false,
                        tintColor = Color(settings.tintColorHex),
                        borderWidth = 0.9.dp,
                        elevation = 6.dp
                    )
                    .padding(6.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(2.5.dp)
                ) {
                    for (r in 0 until 3) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                        ) {
                            for (c in 0 until 3) {
                                val app = previewApps.getOrNull(r * 3 + c)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(4.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (app?.icon != null) {
                                        Image(
                                            bitmap = app.icon,
                                            contentDescription = app.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (isEditMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xD9D1D5DB))
                        .border(0.6.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        .clickable { onRemove() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "นำออก",
                        tint = Color(0xFF1F2937),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = folder.name,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun DynamicIslandPill(
    timeText: String,
    deviceStatus: DeviceStatus,
    onOpenControlCenter: () -> Unit,
    onOpenCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .animateContentSize(spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
            .clip(RoundedCornerShape(if (expanded) 28.dp else 50.dp))
            .background(Color(0xFF050507))
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(if (expanded) 28.dp else 50.dp)
            )
            .clickable { expanded = !expanded }
            .padding(
                horizontal = if (expanded) 16.dp else 14.dp,
                vertical = if (expanded) 12.dp else 6.dp
            )
    ) {
        if (!expanded) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (deviceStatus.isCharging) Color(0xFF34D399)
                            else Color(0xFF60A5FA)
                        )
                )
                Text(
                    text = timeText,
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${deviceStatus.batteryPercent}%",
                    color = if (deviceStatus.isCharging) Color(0xFF34D399) else Color.White.copy(alpha = 0.78f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            Column(
                modifier = Modifier.width(236.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (deviceStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                            contentDescription = null,
                            tint = if (deviceStatus.isCharging) Color(0xFF34D399) else Color(0xFF60A5FA),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (deviceStatus.isCharging) "กำลังชาร์จ • ${deviceStatus.batteryPercent}%"
                            else "แบตเตอรี่ ${deviceStatus.batteryPercent}%",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = timeText,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                expanded = false
                                onOpenControlCenter()
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Tune, null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("ควบคุม", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                expanded = false
                                onOpenCustomize()
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Widgets, null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("ปรับแต่ง", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
