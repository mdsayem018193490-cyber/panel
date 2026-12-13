package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FrgDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = TextPrimary,
    primaryContainer = CrimsonDeep,
    onPrimaryContainer = TextPrimary,
    secondary = MoltenGold,
    onSecondary = ObsidianBg,
    tertiary = ReadyGreen,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderActive,
)

@Composable
fun FrgPanelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FrgDarkColorScheme,
        typography = FrgTypography,
        content = content,
    )
}
