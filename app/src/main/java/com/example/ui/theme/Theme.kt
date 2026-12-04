package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.core.model.ThemePreference

private val NurulLightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = CreamCardElevated,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldOnContainerLight,
    secondary = GoldDeep,
    onSecondary = CreamCardElevated,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = GoldOnContainerLight,
    tertiary = OliveAccent,
    tertiaryContainer = OliveContainerLight,
    background = IvoryBackground,
    onBackground = InkDark,
    surface = IvoryBackground,
    onSurface = InkDark,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = CreamCardElevated,
    surfaceContainerLow = CreamSurface,
    surfaceContainer = CreamSurface,
    outline = WarmOutline
)

private val NurulDarkColorScheme = darkColorScheme(
    primary = EmeraldBrightDark,
    onPrimary = EmeraldOnContainerLight,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldContainerLight,
    secondary = GoldSoftDark,
    onSecondary = GoldOnContainerLight,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldContainerLight,
    tertiary = OliveContainerLight,
    background = NightEmeraldBg,
    onBackground = CreamTextDark,
    surface = NightEmeraldSurface,
    onSurface = CreamTextDark,
    surfaceVariant = NightEmeraldCard,
    onSurfaceVariant = MutedTextDark,
    surfaceContainerLowest = NightEmeraldBg,
    surfaceContainerLow = NightEmeraldSurface,
    surfaceContainer = NightEmeraldCard,
    outline = DarkOutline
)

val NurulShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NurulQuranTheme(
    themePreference: ThemePreference = ThemePreference.WARM_LIGHT,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.WARM_LIGHT -> false
        ThemePreference.NIGHT_EMERALD -> true
    }

    MaterialTheme(
        colorScheme = if (useDark) NurulDarkColorScheme else NurulLightColorScheme,
        typography = AppTypography,
        shapes = NurulShapes,
        content = content
    )
}
