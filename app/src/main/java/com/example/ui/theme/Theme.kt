package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SlatePrimary,
    onPrimary = SlateOnPrimary,
    primaryContainer = EspressoTintContainer,
    onPrimaryContainer = EspressoTintOnContainer,
    secondary = CopperSecondary,
    onSecondary = CopperOnSecondary,
    secondaryContainer = CopperSoftContainer,
    onSecondaryContainer = CopperSoftOnContainer,
    tertiary = EmeraldTertiary,
    onTertiary = EmeraldOnTertiary,
    tertiaryContainer = EmeraldSoftContainer,
    onTertiaryContainer = EmeraldSoftOnContainer,
    background = PorcelainBackground,
    onBackground = InkTextPrimary,
    surface = PureWhiteSurface,
    onSurface = InkTextPrimary,
    surfaceVariant = SubtleSurfaceVariant,
    onSurfaceVariant = InkTextSecondary,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = HairlineOutline,
    outlineVariant = HairlineOutlineVariant,
    error = ErrorRedLight,
    errorContainer = ErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = IvoryPrimaryDark,
    onPrimary = IvoryOnPrimaryDark,
    primaryContainer = SlateContainerDark,
    onPrimaryContainer = SlateOnContainerDark,
    secondary = CopperSecondaryDark,
    onSecondary = CopperOnSecondaryDark,
    secondaryContainer = CopperContainerDark,
    onSecondaryContainer = CopperOnContainerDark,
    tertiary = MintTertiaryDark,
    onTertiary = MintOnTertiaryDark,
    tertiaryContainer = MintContainerDark,
    onTertiaryContainer = MintOnContainerDark,
    background = MidnightBackgroundDark,
    onBackground = CrispTextDark,
    surface = SlateSurfaceDark,
    onSurface = CrispTextDark,
    surfaceVariant = SlateSurfaceVariantDark,
    onSurfaceVariant = MutedTextDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorRedDark,
    errorContainer = ErrorContainerDark,
)

val KasirShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun KasirKopiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KasirShapes,
        content = content,
    )
}
