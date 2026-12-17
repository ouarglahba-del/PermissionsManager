package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SecuritySemanticColors(
    val critical: Color,
    val criticalContainer: Color,
    val onCriticalContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val safe: Color,
    val safeContainer: Color,
    val onSafeContainer: Color
)

val LocalSecurityColors = staticCompositionLocalOf {
    SecuritySemanticColors(
        critical = CriticalRed,
        criticalContainer = CriticalRedContainerLight,
        onCriticalContainer = CriticalRedOnContainerLight,
        warning = WarningAmber,
        warningContainer = WarningAmberContainerLight,
        onWarningContainer = WarningAmberOnContainerLight,
        safe = SafeEmerald,
        safeContainer = SafeEmeraldContainerLight,
        onSafeContainer = SafeEmeraldOnContainerLight
    )
}

private fun lightSchemeFor(palette: AppColorPalette): ColorScheme {
    val (primary, primaryContainer, onPrimaryContainer) = when (palette) {
        AppColorPalette.EMERALD -> Triple(EmeraldPrimary, EmeraldPrimaryContainer, EmeraldOnPrimaryContainer)
        AppColorPalette.OCEAN -> Triple(OceanPrimary, OceanPrimaryContainer, OceanOnPrimaryContainer)
        AppColorPalette.INDIGO -> Triple(IndigoPrimary, IndigoPrimaryContainer, IndigoOnPrimaryContainer)
        AppColorPalette.SLATE -> Triple(SlatePrimary, SlatePrimaryContainer, SlateOnPrimaryContainer)
    }
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = SlateSecondary,
        onSecondary = SlateOnSecondary,
        secondaryContainer = SlateSecondaryContainer,
        onSecondaryContainer = SlateOnSecondaryContainer,
        tertiary = primary,
        onTertiary = Color.White,
        tertiaryContainer = primaryContainer,
        onTertiaryContainer = onPrimaryContainer,
        background = LightBackground,
        onBackground = LightOnSurface,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = LightOnSurfaceVariant,
        outline = LightOutline,
        error = CriticalRed,
        errorContainer = CriticalRedContainerLight,
        onErrorContainer = CriticalRedOnContainerLight
    )
}

private fun darkSchemeFor(palette: AppColorPalette): ColorScheme {
    val (primary, onPrimary, primaryContainer, onPrimaryContainer) = when (palette) {
        AppColorPalette.EMERALD -> QuadColor(EmeraldDarkPrimary, EmeraldDarkOnPrimary, EmeraldDarkPrimaryContainer, EmeraldPrimaryContainer)
        AppColorPalette.OCEAN -> QuadColor(OceanDarkPrimary, OceanDarkOnPrimary, OceanDarkPrimaryContainer, OceanPrimaryContainer)
        AppColorPalette.INDIGO -> QuadColor(IndigoDarkPrimary, IndigoDarkOnPrimary, IndigoDarkPrimaryContainer, IndigoPrimaryContainer)
        AppColorPalette.SLATE -> QuadColor(SlateDarkPrimary, SlateDarkOnPrimary, SlateDarkPrimaryContainer, SlatePrimaryContainer)
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = DarkSecondary,
        onSecondary = DarkOnSecondary,
        secondaryContainer = DarkSecondaryContainer,
        onSecondaryContainer = DarkOnSecondaryContainer,
        background = DarkBackground,
        onBackground = DarkOnSurface,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkOnSurfaceVariant,
        outline = DarkOutline,
        error = CriticalRedDark,
        errorContainer = CriticalRedContainerDark,
        onErrorContainer = CriticalRedDark
    )
}

private data class QuadColor(
    val primary: Color,
    val onPrimary: Color,
    val container: Color,
    val onContainer: Color
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AmanShieldTheme(
    palette: AppColorPalette = AppColorPalette.EMERALD,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) darkSchemeFor(palette) else lightSchemeFor(palette)
    val semanticColors = if (darkTheme) {
        SecuritySemanticColors(
            critical = CriticalRedDark,
            criticalContainer = CriticalRedContainerDark,
            onCriticalContainer = CriticalRedDark,
            warning = WarningAmberDark,
            warningContainer = WarningAmberContainerDark,
            onWarningContainer = WarningAmberDark,
            safe = SafeEmeraldDark,
            safeContainer = SafeEmeraldContainerDark,
            onSafeContainer = SafeEmeraldDark
        )
    } else {
        SecuritySemanticColors(
            critical = CriticalRed,
            criticalContainer = CriticalRedContainerLight,
            onCriticalContainer = CriticalRedOnContainerLight,
            warning = WarningAmber,
            warningContainer = WarningAmberContainerLight,
            onWarningContainer = WarningAmberOnContainerLight,
            safe = SafeEmerald,
            safeContainer = SafeEmeraldContainerLight,
            onSafeContainer = SafeEmeraldOnContainerLight
        )
    }

    CompositionLocalProvider(
        LocalSecurityColors provides semanticColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
