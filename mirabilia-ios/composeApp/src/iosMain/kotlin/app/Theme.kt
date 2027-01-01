package it.vittorio.mirabilaspell

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Palette tonale in stile M3 Expressive, ricavata dal colore d'accento scelto. */
fun expressiveScheme(accent: Color, dark: Boolean): ColorScheme {
    val onAccent = if (accent.luminance() > 0.5f) Color.Black else Color.White
    fun tint(base: Long, amount: Float) = lerp(Color(base), accent, amount)
    val ink = if (dark) Color(0xFFF1EFF4) else Color(0xFF1B1B21)
    val bg = if (dark) tint(0xFF141416, 0.05f) else tint(0xFFFBF9FD, 0.05f)
    val c1 = if (dark) tint(0xFF1C1C1F, 0.07f) else tint(0xFFF5F3F7, 0.07f)
    val c2 = if (dark) tint(0xFF212125, 0.09f) else tint(0xFFEFEDF2, 0.09f)
    val c3 = if (dark) tint(0xFF2B2B30, 0.11f) else tint(0xFFE9E7EC, 0.11f)
    val c4 = if (dark) tint(0xFF36363C, 0.13f) else tint(0xFFE3E1E7, 0.13f)
    val container = lerp(bg, accent, if (dark) 0.40f else 0.28f)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent, onPrimary = onAccent,
        primaryContainer = container, onPrimaryContainer = ink,
        secondary = accent, onSecondary = onAccent,
        secondaryContainer = container, onSecondaryContainer = ink,
        background = bg, onBackground = ink, surface = bg, onSurface = ink,
        surfaceVariant = c3, onSurfaceVariant = lerp(ink, bg, 0.28f),
        outline = lerp(ink, bg, 0.50f), outlineVariant = lerp(ink, bg, 0.78f),
        surfaceContainerLowest = bg, surfaceContainerLow = c1, surfaceContainer = c2,
        surfaceContainerHigh = c3, surfaceContainerHighest = c4,
    )
}

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

val ExpressiveType: Typography = Typography().let { t ->
    t.copy(
        headlineLarge = t.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.Bold),
        labelLarge = t.labelLarge.copy(fontWeight = FontWeight.Bold),
    )
}

/** Forma che da tonda diventa squadrata mentre si preme, con rimbalzo elastico. */
@Composable
fun pressShape(source: InteractionSource, rest: Int = 50, pressed: Int = 26): Shape {
    val down by source.collectIsPressedAsState()
    val corner by animateIntAsState(
        if (down) pressed else rest,
        spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "shape",
    )
    return RoundedCornerShape(percent = corner.coerceIn(0, 50))
}
