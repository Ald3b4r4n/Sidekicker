package br.com.antoniorafael.sidekicker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import br.com.antoniorafael.sidekicker.data.ThemeMode

val BrandViolet = Color(0xFF7C5CFF)
val BrandCyan = Color(0xFF22D3EE)
val BrandGradient = Brush.linearGradient(listOf(BrandViolet, BrandCyan))

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA996FF),
    onPrimary = Color(0xFF1B0F4A),
    primaryContainer = Color(0xFF3A2A8C),
    onPrimaryContainer = Color(0xFFE6E0FF),
    secondary = Color(0xFF5EE3F5),
    onSecondary = Color(0xFF00363D),
    secondaryContainer = Color(0xFF0F4A55),
    onSecondaryContainer = Color(0xFFB9F3FB),
    tertiary = Color(0xFF6EE7B7),
    background = Color(0xFF0B0E17),
    onBackground = Color(0xFFE7E9F2),
    surface = Color(0xFF0B0E17),
    onSurface = Color(0xFFE7E9F2),
    surfaceVariant = Color(0xFF232A3D),
    onSurfaceVariant = Color(0xFFA3A9BD),
    surfaceContainerLowest = Color(0xFF080A11),
    surfaceContainerLow = Color(0xFF10141F),
    surfaceContainer = Color(0xFF151A28),
    surfaceContainerHigh = Color(0xFF1C2233),
    surfaceContainerHighest = Color(0xFF242B3F),
    outline = Color(0xFF454D66),
    outlineVariant = Color(0xFF2A3043),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF5B3FE0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6E0FF),
    onPrimaryContainer = Color(0xFF1B0F4A),
    secondary = Color(0xFF0E8FA3),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFF6FB),
    onSecondaryContainer = Color(0xFF00363D),
    tertiary = Color(0xFF047857),
    background = Color(0xFFF7F7FB),
    onBackground = Color(0xFF161827),
    surface = Color(0xFFF7F7FB),
    onSurface = Color(0xFF161827),
    surfaceVariant = Color(0xFFE4E5F0),
    onSurfaceVariant = Color(0xFF5B6075),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F2F9),
    surfaceContainer = Color(0xFFECECF5),
    surfaceContainerHigh = Color(0xFFE6E6F0),
    surfaceContainerHighest = Color(0xFFDFDFEB),
    outline = Color(0xFFB9BCCC),
    outlineVariant = Color(0xFFD9DBE6),
)

private val base = Typography()
private val AppTypography = base.copy(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.25).sp),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

val SectionLabel = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)

@Composable
fun isDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun SidekickerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = isDark(themeMode)
    val context = LocalContext.current
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, typography = AppTypography, content = content)
}
