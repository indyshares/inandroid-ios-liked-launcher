package com.ioslauncher.liquidglass.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Authentic iOS continuous squircle shape (superellipse n ≈ 4.6)
 * used for app icons, folders, and glass tiles.
 */
fun iosSquircleShape(exponent: Double = 4.6, segments: Int = 48): Shape = GenericShape { size, _ ->
    val w = size.width / 2f
    val h = size.height / 2f
    val path = Path()
    for (i in 0..segments) {
        val theta = (2.0 * Math.PI * i) / segments
        val cosT = cos(theta)
        val sinT = sin(theta)
        val x = w + w * sign(cosT).toFloat() * abs(cosT).pow(2.0 / exponent).toFloat()
        val y = h + h * sign(sinT).toFloat() * abs(sinT).pow(2.0 / exponent).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    addPath(path)
}

val IosIconShape: Shape = iosSquircleShape(exponent = 4.6)
val IosFolderShape: Shape = RoundedCornerShape(22.dp)
val IosWidgetShape: Shape = RoundedCornerShape(26.dp)
val IosDockShape: Shape = RoundedCornerShape(34.dp)
val IosPillShape: Shape = RoundedCornerShape(50)

data class GlassPalette(
    val fillStart: Color,
    val fillEnd: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val shadowColor: Color,
    val contentPrimary: Color,
    val contentSecondary: Color
)

/**
 * Computes Liquid Glass surface colors driven by iOS 27's transparency slider:
 * - opacity 0.0 -> Ultra Clear (optical crystal glass with crisp specular rim)
 * - opacity 0.45 -> Default Liquid Glass
 * - opacity 1.0 -> Fully Tinted (rich frosted opacity for legibility)
 */
fun computeGlassPalette(
    glassOpacity: Float,
    darkSurface: Boolean = true,
    tint: Color = Color.White,
    extraOpacity: Float = 0f
): GlassPalette {
    val t = glassOpacity.coerceIn(0f, 1f)
    val baseFillAlpha = (if (darkSurface) 0.14f + t * 0.56f else 0.18f + t * 0.52f) + extraOpacity
    val fillA = baseFillAlpha.coerceIn(0.08f, 0.88f)
    val fillB = (fillA * 0.72f).coerceIn(0.05f, 0.82f)

    val fillStart = if (darkSurface) {
        Color(
            red = lerp(0.16f, tint.red * 0.25f + 0.08f, t * 0.45f),
            green = lerp(0.19f, tint.green * 0.25f + 0.10f, t * 0.45f),
            blue = lerp(0.25f, tint.blue * 0.25f + 0.14f, t * 0.45f),
            alpha = fillA
        )
    } else {
        Color.White.copy(alpha = fillA)
    }

    val fillEnd = if (darkSurface) {
        Color(
            red = 0.09f,
            green = 0.11f,
            blue = 0.16f,
            alpha = fillB
        )
    } else {
        tint.copy(alpha = fillB * 0.9f)
    }

    val rimAlpha = 0.24f + (1f - t) * 0.28f
    return GlassPalette(
        fillStart = fillStart,
        fillEnd = fillEnd,
        borderTop = Color.White.copy(alpha = rimAlpha.coerceIn(0.20f, 0.56f)),
        borderBottom = Color.White.copy(alpha = (rimAlpha * 0.28f).coerceIn(0.08f, 0.22f)),
        shadowColor = Color.Black.copy(alpha = 0.22f + t * 0.16f),
        contentPrimary = Color.White,
        contentSecondary = Color.White.copy(alpha = 0.74f)
    )
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}

/**
 * Reusable Liquid Glass modifier with optical gradient fill, specular rim refraction,
 * and subtle depth shadow.
 */
fun Modifier.liquidGlass(
    shape: Shape = IosWidgetShape,
    glassOpacity: Float = 0.45f,
    darkSurface: Boolean = false,
    tintColor: Color = Color.White,
    borderWidth: Dp = 0.9.dp,
    elevation: Dp = 8.dp,
    extraOpacity: Float = 0f
): Modifier {
    val palette = computeGlassPalette(
        glassOpacity = glassOpacity,
        darkSurface = darkSurface,
        tint = tintColor,
        extraOpacity = extraOpacity
    )
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = palette.shadowColor,
            spotColor = palette.shadowColor,
            clip = false
        )
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(palette.fillStart, palette.fillEnd),
                start = Offset(0f, 0f),
                end = Offset(450f, 650f)
            ),
            shape = shape
        )
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(
                colors = listOf(
                    palette.borderTop,
                    Color.White.copy(alpha = 0.14f),
                    palette.borderBottom,
                    Color.White.copy(alpha = 0.22f)
                ),
                start = Offset(0f, 0f),
                end = Offset(500f, 500f)
            ),
            shape = shape
        )
}

data class WallpaperPreset(
    val nameTh: String,
    val baseColors: List<Color>,
    val orb1: Color,
    val orb2: Color,
    val orb3: Color
)

val Ios27Wallpapers: List<WallpaperPreset> = listOf(
    WallpaperPreset(
        nameTh = "ออโรร่า (Burgundy)",
        baseColors = listOf(Color(0xFF0D0A1A), Color(0xFF2B1233), Color(0xFF141835)),
        orb1 = Color(0xFF8B264D),
        orb2 = Color(0xFF4F46E5),
        orb3 = Color(0xFF0EA5E9)
    ),
    WallpaperPreset(
        nameTh = "คริสตัลบลู",
        baseColors = listOf(Color(0xFF061529), Color(0xFF0B2E52), Color(0xFF123B66)),
        orb1 = Color(0xFF38BDF8),
        orb2 = Color(0xFF6366F1),
        orb3 = Color(0xFF2DD4BF)
    ),
    WallpaperPreset(
        nameTh = "ไทเทเนียมดาร์ก",
        baseColors = listOf(Color(0xFF0B0E14), Color(0xFF1A202C), Color(0xFF111827)),
        orb1 = Color(0xFF64748B),
        orb2 = Color(0xFF3B82F6),
        orb3 = Color(0xFF94A3B8)
    ),
    WallpaperPreset(
        nameTh = "ซันเซ็ตโกลด์",
        baseColors = listOf(Color(0xFF1B1026), Color(0xFF4A1D42), Color(0xFF1F2A44)),
        orb1 = Color(0xFFFB7185),
        orb2 = Color(0xFFF59E0B),
        orb3 = Color(0xFFA855F7)
    ),
    WallpaperPreset(
        nameTh = "เอเมอรัลด์กลาส",
        baseColors = listOf(Color(0xFF051A1C), Color(0xFF0A3336), Color(0xFF0F2A3F)),
        orb1 = Color(0xFF10B981),
        orb2 = Color(0xFF06B6D4),
        orb3 = Color(0xFF6366F1)
    ),
    WallpaperPreset(
        nameTh = "ลาเวนเดอร์มิสต์",
        baseColors = listOf(Color(0xFF16132E), Color(0xFF30245C), Color(0xFF1B2447)),
        orb1 = Color(0xFFC084FC),
        orb2 = Color(0xFF60A5FA),
        orb3 = Color(0xFFF472B6)
    )
)

val TintColorSwatches: List<Pair<String, Long>> = listOf(
    "ฟ้า" to 0xFF60A5FA,
    "ม่วง" to 0xFFA78BFA,
    "แดงเบอร์กันดี" to 0xFFE11D48,
    "เขียว" to 0xFF34D399,
    "ทอง" to 0xFFFBBF24,
    "ชมพู" to 0xFFF472B6,
    "ฟ้าอ่อน" to 0xFF22D3EE,
    "เงิน" to 0xFFE2E8F0
)

@Composable
fun LiquidWallpaperBackdrop(
    wallpaperIndex: Int,
    modifier: Modifier = Modifier
) {
    if (wallpaperIndex < 0) {
        // Transparent to reveal Android system/live wallpaper
        Box(modifier = modifier.fillMaxSize())
        return
    }
    val preset = Ios27Wallpapers[wallpaperIndex.coerceIn(0, Ios27Wallpapers.lastIndex)]
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(colors = preset.baseColors)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(preset.orb1.copy(alpha = 0.72f), Color.Transparent),
                center = Offset(size.width * 0.22f, size.height * 0.24f),
                radius = size.width * 0.92f
            ),
            radius = size.width * 0.92f,
            center = Offset(size.width * 0.22f, size.height * 0.24f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(preset.orb2.copy(alpha = 0.62f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.42f),
                radius = size.width * 0.88f
            ),
            radius = size.width * 0.88f,
            center = Offset(size.width * 0.85f, size.height * 0.42f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(preset.orb3.copy(alpha = 0.48f), Color.Transparent),
                center = Offset(size.width * 0.35f, size.height * 0.82f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.35f, size.height * 0.82f)
        )
        // Subtle diagonal glass light sheen
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.08f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.16f)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
    }
}
