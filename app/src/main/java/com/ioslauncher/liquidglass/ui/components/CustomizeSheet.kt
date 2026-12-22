package com.ioslauncher.liquidglass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.liquidglass.model.IconAppearance
import com.ioslauncher.liquidglass.model.IconSizeMode
import com.ioslauncher.liquidglass.model.LiquidGlassSettings
import com.ioslauncher.liquidglass.ui.theme.Ios27Wallpapers
import com.ioslauncher.liquidglass.ui.theme.IosPillShape
import com.ioslauncher.liquidglass.ui.theme.TintColorSwatches
import com.ioslauncher.liquidglass.ui.theme.liquidGlass

@Composable
fun CustomizeSheetOverlay(
    settings: LiquidGlassSettings,
    isDefaultLauncher: Boolean,
    onGlassOpacityChange: (Float) -> Unit,
    onAppearanceChange: (IconAppearance) -> Unit,
    onTintColorChange: (Long) -> Unit,
    onIconSizeChange: (IconSizeMode) -> Unit,
    onWallpaperChange: (Int) -> Unit,
    onToggleDynamicIsland: () -> Unit,
    onCreateFolder: () -> Unit,
    onResetLayout: () -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x66000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
                    glassOpacity = settings.glassOpacity,
                    darkSurface = true,
                    tintColor = Color(settings.tintColorHex),
                    extraOpacity = 0.28f
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Grabber
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(42.dp)
                    .height(5.dp)
                    .clip(IosPillShape)
                    .background(Color.White.copy(alpha = 0.32f))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ปรับแต่ง iOS 27",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Liquid Glass & ไอคอน",
                        color = Color.White.copy(alpha = 0.66f),
                        fontSize = 12.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, "ปิด", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            // Icon Appearance Selector (Light / Dark / Clear / Tinted)
            SectionLabel("สไตล์ไอคอน")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconAppearance.entries.forEach { mode ->
                    val selected = settings.iconAppearance == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) Color.White.copy(alpha = 0.92f)
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .clickable { onAppearanceChange(mode) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.labelTh,
                            color = if (selected) Color(0xFF0F172A) else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Tint color swatches
            if (settings.iconAppearance == IconAppearance.TINTED) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(TintColorSwatches) { _, (_, hex) ->
                        val selected = settings.tintColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                                .clickable { onTintColorChange(hex) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, null, tint = Color(0xFF0F172A), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // iOS 27 Signature Liquid Glass Transparency Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionLabel("ความใสของ Liquid Glass")
                    Text(
                        text = when {
                            settings.glassOpacity < 0.25f -> "ใสพิเศษ"
                            settings.glassOpacity < 0.65f -> "มาตรฐาน"
                            else -> "ทึบสี"
                        },
                        color = Color(0xFF60A5FA),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Slider(
                    value = settings.glassOpacity,
                    onValueChange = onGlassOpacityChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color(0xFF60A5FA),
                        inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Ultra Clear", color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp)
                    Text("Fully Tinted", color = Color.White.copy(alpha = 0.56f), fontSize = 11.sp)
                }
            }

            // Icon Size (Small with labels / Large without labels)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("ขนาดไอคอน")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconSizeMode.entries.forEach { sizeMode ->
                        val selected = settings.iconSize == sizeMode
                        Box(
                            modifier = Modifier
                                .clip(IosPillShape)
                                .background(
                                    if (selected) Color.White.copy(alpha = 0.92f)
                                    else Color.White.copy(alpha = 0.14f)
                                )
                                .clickable { onIconSizeChange(sizeMode) }
                                .padding(horizontal = 16.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (sizeMode == IconSizeMode.SMALL) "ปกติ" else "ใหญ่ (ซ่อนชื่อ)",
                                color = if (selected) Color(0xFF0F172A) else Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Dynamic Island toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "แสดง Dynamic Island",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = settings.showDynamicIsland,
                    onCheckedChange = { onToggleDynamicIsland() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF34D399)
                    )
                )
            }

            // Wallpaper Picker
            SectionLabel("วอลเปเปอร์")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    val selected = settings.wallpaperIndex == -1
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(92.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onWallpaperChange(-1) }
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ของ\nเครื่อง",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                itemsIndexed(Ios27Wallpapers) { idx, preset ->
                    val selected = settings.wallpaperIndex == idx
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(92.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.verticalGradient(preset.baseColors + preset.orb1))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onWallpaperChange(idx) },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 6.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Check, null, tint = Color(0xFF0F172A), modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            }

            // Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable { onCreateFolder() }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CreateNewFolder, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("สร้างโฟลเดอร์", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable { onResetLayout() }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Refresh, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("รีเซ็ตเลย์เอาต์", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Set as Default Launcher CTA
            if (!isDefaultLauncher) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF2563EB))
                        .clickable { onOpenDefaultLauncher() }
                        .padding(vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Home, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ตั้งเป็น Launcher เริ่มต้นของเครื่อง",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.85f),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
    )
}
