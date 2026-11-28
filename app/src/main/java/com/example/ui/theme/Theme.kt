package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.preferences.NexusThemeMode

@Immutable
data class NexusPalette(
    val ink: Color,
    val panel: Color,
    val card: Color,
    val border: Color,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val goldAccent: Color,
    val tealAccent: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val isDark: Boolean
)

val LocalNexusPalette = staticCompositionLocalOf {
    NexusPalette(
        ink = CosmicInk,
        panel = CosmicPanel,
        card = CosmicCard,
        border = CosmicBorder,
        primaryGlow = NeonPurple,
        secondaryGlow = ElectricCyan,
        goldAccent = NexusGold,
        tealAccent = NexusTeal,
        textPrimary = TextBright,
        textMuted = TextMuted,
        isDark = true
    )
}

private val CosmicDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    primaryContainer = CosmicCard,
    onPrimaryContainer = NeonPurpleBright,
    secondary = ElectricCyan,
    onSecondary = CosmicInk,
    secondaryContainer = CosmicVoid,
    onSecondaryContainer = ElectricCyan,
    tertiary = NexusGold,
    onTertiary = CosmicInk,
    background = CosmicInk,
    onBackground = TextBright,
    surface = CosmicPanel,
    onSurface = TextBright,
    surfaceVariant = CosmicCard,
    onSurfaceVariant = TextMuted,
    outline = CosmicBorder,
    error = CosmicRose,
    onError = Color.White
)

private val MidnightColorScheme = darkColorScheme(
    primary = MidnightPrimary,
    onPrimary = MidnightInk,
    primaryContainer = MidnightCard,
    onPrimaryContainer = MidnightPrimary,
    secondary = MidnightSecondary,
    onSecondary = MidnightInk,
    secondaryContainer = MidnightPanel,
    onSecondaryContainer = MidnightSecondary,
    tertiary = NexusGold,
    onTertiary = MidnightInk,
    background = MidnightInk,
    onBackground = TextBright,
    surface = MidnightPanel,
    onSurface = TextBright,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = TextMuted,
    outline = MidnightBorder,
    error = CosmicRose,
    onError = Color.White
)

private val DaylightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightCard,
    onPrimaryContainer = LightPrimary,
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightCard,
    onSecondaryContainer = LightSecondary,
    tertiary = NexusGold,
    onTertiary = LightText,
    background = LightInk,
    onBackground = LightText,
    surface = LightPanel,
    onSurface = LightText,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightMuted,
    outline = LightBorder,
    error = CosmicRose,
    onError = Color.White
)

private val NexusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NexusTheme(
    themeMode: NexusThemeMode = NexusThemeMode.COSMIC_DARK,
    content: @Composable () -> Unit
) {
    val (colorScheme, palette) = when (themeMode) {
        NexusThemeMode.COSMIC_DARK -> CosmicDarkColorScheme to NexusPalette(
            ink = CosmicInk,
            panel = CosmicPanel,
            card = CosmicCard,
            border = CosmicBorder,
            primaryGlow = NeonPurple,
            secondaryGlow = ElectricCyan,
            goldAccent = NexusGold,
            tealAccent = NexusTeal,
            textPrimary = TextBright,
            textMuted = TextMuted,
            isDark = true
        )
        NexusThemeMode.MIDNIGHT_BLUE -> MidnightColorScheme to NexusPalette(
            ink = MidnightInk,
            panel = MidnightPanel,
            card = MidnightCard,
            border = MidnightBorder,
            primaryGlow = MidnightPrimary,
            secondaryGlow = MidnightSecondary,
            goldAccent = NexusGold,
            tealAccent = MidnightSecondary,
            textPrimary = TextBright,
            textMuted = TextMuted,
            isDark = true
        )
        NexusThemeMode.CLEAN_LIGHT -> DaylightColorScheme to NexusPalette(
            ink = LightInk,
            panel = LightPanel,
            card = LightCard,
            border = LightBorder,
            primaryGlow = LightPrimary,
            secondaryGlow = LightSecondary,
            goldAccent = NexusGold,
            tealAccent = LightSecondary,
            textPrimary = LightText,
            textMuted = LightMuted,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalNexusPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NexusTypography,
            shapes = NexusShapes,
            content = content
        )
    }
}
