package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FoldStandDarkScheme = darkColorScheme(
    primary = OneUiIceBlue,
    onPrimary = ObsidianBackground,
    primaryContainer = OneUiDeepBlue,
    onPrimaryContainer = OneUiSoftBlue,
    secondary = AmberGlow,
    onSecondary = ObsidianBackground,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberGlow,
    tertiary = MintGlow,
    onTertiary = ObsidianBackground,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = MintGlow,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceContainer,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PureOledBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline
)

@Composable
fun FoldStandTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FoldStandDarkScheme,
        typography = Typography,
        content = content
    )
}
