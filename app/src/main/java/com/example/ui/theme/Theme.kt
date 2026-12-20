package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class SakinaThemeMode {
    MIDNIGHT_BLUE,
    TWILIGHT_PURPLE,
    CALM_LIGHT,
    AMOLED_BLACK,
    WARM_NIGHT
}

private val MidnightColorScheme = darkColorScheme(
    primary = LavenderPrimary,
    onPrimary = Color(0xFF140D33),
    primaryContainer = LavenderContainer,
    onPrimaryContainer = SoftIndigoText,
    secondary = CalmTeal,
    onSecondary = Color(0xFF062624),
    secondaryContainer = TealContainer,
    onSecondaryContainer = CalmTeal,
    tertiary = MutedPeriwinkle,
    background = MidnightBg,
    onBackground = SoftIndigoText,
    surface = MidnightSurface,
    onSurface = SoftIndigoText,
    surfaceVariant = MidnightSurfaceElevated,
    onSurfaceVariant = MutedPeriwinkle,
    outline = SoftOutline,
    error = GentleCoral,
    errorContainer = CoralContainer,
    onErrorContainer = GentleCoral
)

private val TwilightColorScheme = darkColorScheme(
    primary = LavenderPrimary,
    onPrimary = Color(0xFF140D33),
    primaryContainer = Color(0xFF35286B),
    onPrimaryContainer = SoftIndigoText,
    secondary = CalmTeal,
    onSecondary = Color(0xFF062624),
    secondaryContainer = TealContainer,
    onSecondaryContainer = CalmTeal,
    tertiary = MutedPeriwinkle,
    background = TwilightBg,
    onBackground = SoftIndigoText,
    surface = TwilightSurface,
    onSurface = SoftIndigoText,
    surfaceVariant = TwilightSurfaceElevated,
    onSurfaceVariant = MutedPeriwinkle,
    outline = Color(0xFF3B3066),
    error = GentleCoral,
    errorContainer = CoralContainer,
    onErrorContainer = GentleCoral
)

private val CalmLightColorScheme = lightColorScheme(
    primary = CalmLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3DFFF),
    onPrimaryContainer = Color(0xFF211859),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF0B3B36),
    background = CalmLightBg,
    onBackground = CalmLightText,
    surface = CalmLightSurface,
    onSurface = CalmLightText,
    surfaceVariant = CalmLightSurfaceElevated,
    onSurfaceVariant = CalmLightMuted,
    outline = CalmLightOutline,
    error = Color(0xFFDC2626),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

private val AmoledColorScheme = darkColorScheme(
    primary = AmoledPrimary,
    onPrimary = Color(0xFF1A1033),
    primaryContainer = AmoledPrimaryContainer,
    onPrimaryContainer = Color(0xFFEDE8FF),
    secondary = AmoledSecondary,
    onSecondary = Color(0xFF00201C),
    secondaryContainer = AmoledSecondaryContainer,
    onSecondaryContainer = Color(0xFF8FF3E6),
    tertiary = Color(0xFFA9B6FF),
    background = AmoledBg,
    onBackground = AmoledText,
    surface = AmoledSurface,
    onSurface = AmoledText,
    surfaceVariant = AmoledSurfaceElevated,
    onSurfaceVariant = AmoledMuted,
    outline = AmoledOutline,
    error = Color(0xFFFCA5A5),
    errorContainer = Color(0xFF3A1414),
    onErrorContainer = Color(0xFFFCA5A5)
)

private val WarmNightColorScheme = darkColorScheme(
    primary = WarmPrimary,
    onPrimary = Color(0xFF2A1C08),
    primaryContainer = WarmPrimaryContainer,
    onPrimaryContainer = Color(0xFFF0DFC4),
    secondary = WarmSecondary,
    onSecondary = Color(0xFF1B2417),
    secondaryContainer = WarmSecondaryContainer,
    onSecondaryContainer = Color(0xFFC9D6BC),
    tertiary = Color(0xFFC9A88A),
    background = WarmBg,
    onBackground = WarmText,
    surface = WarmSurface,
    onSurface = WarmText,
    surfaceVariant = WarmSurfaceElevated,
    onSurfaceVariant = WarmMuted,
    outline = WarmOutline,
    error = Color(0xFFE0A48F),
    errorContainer = Color(0xFF3D2620),
    onErrorContainer = Color(0xFFE8BCA9)
)

val SakinaShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SakinaTheme(
    themeMode: SakinaThemeMode = SakinaThemeMode.MIDNIGHT_BLUE,
    language: com.example.i18n.AppLanguage = com.example.i18n.AppLanguage.AR,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        SakinaThemeMode.MIDNIGHT_BLUE -> MidnightColorScheme
        SakinaThemeMode.TWILIGHT_PURPLE -> TwilightColorScheme
        SakinaThemeMode.CALM_LIGHT -> CalmLightColorScheme
        SakinaThemeMode.AMOLED_BLACK -> AmoledColorScheme
        SakinaThemeMode.WARM_NIGHT -> WarmNightColorScheme
    }
    val fontFamily = if (language == com.example.i18n.AppLanguage.AR) CairoFontFamily else PlusJakartaFontFamily

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typographyFor(fontFamily),
        shapes = SakinaShapes,
        content = content
    )
}
