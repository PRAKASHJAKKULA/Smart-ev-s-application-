package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val title: String, val subtitle: String) {
    NIGHT_DRIVING("Night Drive", "High contrast OLED black for safe night driving"),
    DARK("Standard Dark", "Futuristic dark cyan UI theme"),
    LIGHT("Daytime Light", "Clean bright daylight layout"),
    SYSTEM("System Default", "Follow Android system appearance")
}

// Ultra High Contrast OLED Black Color Scheme designed for night driving safety & reduced glare
private val NightDrivingColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF003847),
    onPrimaryContainer = Color(0xFF00E5FF),
    secondary = EnergyGreen,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF003D1E),
    onSecondaryContainer = Color(0xFF00E676),
    tertiary = AmberWarning,
    onTertiary = Color.Black,
    error = AlertRed,
    onError = Color.White,
    background = Color(0xFF000000), // OLED Pitch Black for zero cabin glare
    onBackground = Color(0xFFFFFFFF), // Maximum contrast pure white
    surface = Color(0xFF0C101A),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF161F33),
    onSurfaceVariant = Color(0xFFE2E8F0),
    outline = ElectricBlue
)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color(0xFF00363A),
    primaryContainer = Color(0xFF004D40),
    onPrimaryContainer = Color(0xFF80E8DD),
    secondary = EnergyGreen,
    onSecondary = Color(0xFF00391C),
    secondaryContainer = Color(0xFF00522B),
    onSecondaryContainer = Color(0xFF80FAAD),
    tertiary = AmberWarning,
    onTertiary = Color(0xFF452B00),
    error = AlertRed,
    onError = Color.White,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F7FA),
    onPrimaryContainer = Color(0xFF006064),
    secondary = EnergyGreenDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8F5E9),
    onSecondaryContainer = Color(0xFF1B5E20),
    tertiary = AmberWarning,
    onTertiary = Color.Black,
    error = AlertRed,
    onError = Color.White,
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightBorder
)

@Composable
fun SmartChargeTheme(
    themeMode: AppThemeMode = AppThemeMode.NIGHT_DRIVING,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val colorScheme = when (themeMode) {
        AppThemeMode.NIGHT_DRIVING -> NightDrivingColorScheme
        AppThemeMode.DARK -> DarkColorScheme
        AppThemeMode.LIGHT -> LightColorScheme
        AppThemeMode.SYSTEM -> if (isSystemDark) NightDrivingColorScheme else LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}


