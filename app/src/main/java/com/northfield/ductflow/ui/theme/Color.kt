package com.northfield.ductflow.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object DuctFlowColors {
    val ThermalCyan = Color(0xFF00838F)
    val ThermalAmber = Color(0xFFFF6D00)

    // Light Theme (Verified >= 4.5:1 foreground/background contrast)
    val LightBackground = Color(0xFFF3F6FA)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVariant = Color(0xFFE4ECF4)
    val LightOnSurface = Color(0xFF0D1B2A)
    val LightOnSurfaceVariant = Color(0xFF3E4F61)
    val LightPrimary = Color(0xFF006D77)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFCBEFF3)
    val LightOnPrimaryContainer = Color(0xFF002C31)
    val LightSecondary = Color(0xFFB04400)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightSecondaryContainer = Color(0xFFFFE0C7)
    val LightOnSecondaryContainer = Color(0xFF291100)
    val LightTertiary = Color(0xFF1D5B9E)
    val LightOnTertiary = Color(0xFFFFFFFF)
    val LightOutline = Color(0xFF60778F)
    val LightError = Color(0xFFBA1A1A)
    val LightOnError = Color(0xFFFFFFFF)

    // Dark Theme (Verified >= 4.5:1 foreground/background contrast)
    val DarkBackground = Color(0xFF0D1B2A)
    val DarkSurface = Color(0xFF132437)
    val DarkSurfaceVariant = Color(0xFF1C3147)
    val DarkOnSurface = Color(0xFFEEF4FA)
    val DarkOnSurfaceVariant = Color(0xFFB5C5D6)
    val DarkPrimary = Color(0xFF4DD0E1)
    val DarkOnPrimary = Color(0xFF00282D)
    val DarkPrimaryContainer = Color(0xFF004D56)
    val DarkOnPrimaryContainer = Color(0xFFB8F2FA)
    val DarkSecondary = Color(0xFFFF9142)
    val DarkOnSecondary = Color(0xFF291100)
    val DarkSecondaryContainer = Color(0xFF5C2600)
    val DarkOnSecondaryContainer = Color(0xFFFFDCC4)
    val DarkTertiary = Color(0xFF7EB6FF)
    val DarkOnTertiary = Color(0xFF00244D)
    val DarkOutline = Color(0xFF6685A4)
    val DarkError = Color(0xFFFFB4AB)
    val DarkOnError = Color(0xFF690005)

    // Acoustic velocity zone palette
    val AcousticQuietLight = Color(0xFF0B6E4F)
    val AcousticOptimalLight = Color(0xFF006D77)
    val AcousticCautionLight = Color(0xFFB85600)
    val AcousticNoisyLight = Color(0xFFB3261E)

    val AcousticQuietDark = Color(0xFF4CE0A8)
    val AcousticOptimalDark = Color(0xFF4DD0E1)
    val AcousticCautionDark = Color(0xFFFFB74D)
    val AcousticNoisyDark = Color(0xFFFF8A80)
}

val DuctFlowLightScheme = lightColorScheme(
    primary = DuctFlowColors.LightPrimary,
    onPrimary = DuctFlowColors.LightOnPrimary,
    primaryContainer = DuctFlowColors.LightPrimaryContainer,
    onPrimaryContainer = DuctFlowColors.LightOnPrimaryContainer,
    secondary = DuctFlowColors.LightSecondary,
    onSecondary = DuctFlowColors.LightOnSecondary,
    secondaryContainer = DuctFlowColors.LightSecondaryContainer,
    onSecondaryContainer = DuctFlowColors.LightOnSecondaryContainer,
    tertiary = DuctFlowColors.LightTertiary,
    onTertiary = DuctFlowColors.LightOnTertiary,
    background = DuctFlowColors.LightBackground,
    onBackground = DuctFlowColors.LightOnSurface,
    surface = DuctFlowColors.LightSurface,
    onSurface = DuctFlowColors.LightOnSurface,
    surfaceVariant = DuctFlowColors.LightSurfaceVariant,
    onSurfaceVariant = DuctFlowColors.LightOnSurfaceVariant,
    outline = DuctFlowColors.LightOutline,
    error = DuctFlowColors.LightError,
    onError = DuctFlowColors.LightOnError,
)

val DuctFlowDarkScheme = darkColorScheme(
    primary = DuctFlowColors.DarkPrimary,
    onPrimary = DuctFlowColors.DarkOnPrimary,
    primaryContainer = DuctFlowColors.DarkPrimaryContainer,
    onPrimaryContainer = DuctFlowColors.DarkOnPrimaryContainer,
    secondary = DuctFlowColors.DarkSecondary,
    onSecondary = DuctFlowColors.DarkOnSecondary,
    secondaryContainer = DuctFlowColors.DarkSecondaryContainer,
    onSecondaryContainer = DuctFlowColors.DarkOnSecondaryContainer,
    tertiary = DuctFlowColors.DarkTertiary,
    onTertiary = DuctFlowColors.DarkOnTertiary,
    background = DuctFlowColors.DarkBackground,
    onBackground = DuctFlowColors.DarkOnSurface,
    surface = DuctFlowColors.DarkSurface,
    onSurface = DuctFlowColors.DarkOnSurface,
    surfaceVariant = DuctFlowColors.DarkSurfaceVariant,
    onSurfaceVariant = DuctFlowColors.DarkOnSurfaceVariant,
    outline = DuctFlowColors.DarkOutline,
    error = DuctFlowColors.DarkError,
    onError = DuctFlowColors.DarkOnError,
)
