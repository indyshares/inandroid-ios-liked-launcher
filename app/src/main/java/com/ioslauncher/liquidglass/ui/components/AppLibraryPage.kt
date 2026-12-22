package com.ioslauncher.liquidglass.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ioslauncher.liquidglass.model.AppCategory
import com.ioslauncher.liquidglass.model.InstalledApp
import com.ioslauncher.liquidglass.model.LiquidGlassSettings
import com.ioslauncher.liquidglass.ui.theme.IosIconShape
import com.ioslauncher.liquidglass.ui.theme.IosPillShape
import com.ioslauncher.liquidglass.ui.theme.IosWidgetShape
import com.ioslauncher.liquidglass.ui.theme.liquidGlass

@Composable
fun AppLibraryPage(
    categorizedApps: Map<AppCategory, List<InstalledApp>>,
    allApps: List<InstalledApp>,
    settings: LiquidGlassSettings,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenCategory: (AppCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, allApps) {
        val q = query.trim()
        if (q.isEmpty()) emptyList()
        else allApps.filter {
            it.label.contains(q, ignoreCase = true) ||
                it.packageName.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        // App Library Search Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .liquidGlass(
                    shape = IosPillShape,
                    glassOpacity = settings.glassOpacity,
                    darkSurface = true,
                    tintColor = Color(settings.tintColorHex),
                    elevation = 6.dp
                )
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = "คลังแอป",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "ล้าง",
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable { query = "" }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (query.isNotBlank()) {
            // Alphabetical Search List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlass(
                                shape = RoundedCornerShape(18.dp),
                                glassOpacity = settings.glassOpacity,
                                darkSurface = true,
                                tintColor = Color(settings.tintColorHex),
                                elevation = 2.dp
                            )
                            .clickable { onLaunchApp(app) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconArtwork(app = app, settings = settings, size = 44.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = app.category.titleTh,
                                color = Color.White.copy(alpha = 0.58f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        } else {
            val entries = remember(categorizedApps) { categorizedApps.entries.toList() }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(entries, key = { it.key.name }) { (category, apps) ->
                    AppLibraryCategoryPod(
                        category = category,
                        apps = apps,
                        settings = settings,
                        onLaunchApp = onLaunchApp,
                        onOpenCategory = { onOpenCategory(category) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppLibraryCategoryPod(
    category: AppCategory,
    apps: List<InstalledApp>,
    settings: LiquidGlassSettings,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenCategory: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .liquidGlass(
                    shape = IosWidgetShape,
                    glassOpacity = settings.glassOpacity,
                    darkSurface = false,
                    tintColor = Color(settings.tintColorHex),
                    elevation = 8.dp
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    apps.getOrNull(0)?.let { app ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable { onLaunchApp(app) },
                            contentAlignment = Alignment.Center
                        ) {
                            AppIconArtwork(app = app, settings = settings, size = 56.dp)
                        }
                    } ?: Spacer(Modifier.weight(1f))

                    apps.getOrNull(1)?.let { app ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable { onLaunchApp(app) },
                            contentAlignment = Alignment.Center
                        ) {
                            AppIconArtwork(app = app, settings = settings, size = 56.dp)
                        }
                    } ?: Spacer(Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    apps.getOrNull(2)?.let { app ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable { onLaunchApp(app) },
                            contentAlignment = Alignment.Center
                        ) {
                            AppIconArtwork(app = app, settings = settings, size = 56.dp)
                        }
                    } ?: Spacer(Modifier.weight(1f))

                    // Bottom-right mini 2x2 cluster to expand category
                    val overflow = apps.drop(3).take(4)
                    if (overflow.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(IosIconShape)
                                .clickable { onOpenCategory() }
                                .padding(3.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MiniLibraryDot(overflow.getOrNull(0), Modifier.weight(1f))
                                MiniLibraryDot(overflow.getOrNull(1), Modifier.weight(1f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MiniLibraryDot(overflow.getOrNull(2), Modifier.weight(1f))
                                MiniLibraryDot(overflow.getOrNull(3), Modifier.weight(1f))
                            }
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.titleTh,
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable { onOpenCategory() }
        )
    }
}

@Composable
private fun MiniLibraryDot(app: InstalledApp?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(6.dp))
            .background(if (app != null) Color.White.copy(alpha = 0.08f) else Color.Transparent)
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
