package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AgroLightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = SproutMint,
    onPrimaryContainer = EmeraldDeep,
    secondary = WaterCyan,
    onSecondary = PureWhite,
    secondaryContainer = WaterCyanLight,
    onSecondaryContainer = InkDark,
    tertiary = HarvestGold,
    onTertiary = InkDark,
    tertiaryContainer = HarvestGoldLight,
    onTertiaryContainer = InkDark,
    background = CrispIvory,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = SoftMintSurface,
    onSurfaceVariant = InkMuted,
    outline = BorderSoft,
    error = AlertRed,
    onError = PureWhite,
    errorContainer = AlertRedLight,
    onErrorContainer = AlertRed
)

private val ColorErrorDark = androidx.compose.ui.graphics.Color(0xFFFF8A80)

private val AgroDarkColors = darkColorScheme(
    primary = EmeraldLightAccent,
    onPrimary = EmeraldDarkBg,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = MintInk,
    secondary = WaterCyanLight,
    onSecondary = EmeraldDarkBg,
    secondaryContainer = EmeraldDarkCard,
    onSecondaryContainer = WaterCyanLight,
    tertiary = HarvestGold,
    onTertiary = InkDark,
    background = EmeraldDarkBg,
    onBackground = MintInk,
    surface = EmeraldDarkSurface,
    onSurface = MintInk,
    surfaceVariant = EmeraldDarkCard,
    onSurfaceVariant = SproutMint,
    outline = EmeraldDeep,
    error = ColorErrorDark,
    onError = EmeraldDarkBg
)

private val AgroShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AgroChittiesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) AgroDarkColors else AgroLightColors
    MaterialTheme(
        colorScheme = colors,
        typography = AgroTypography,
        shapes = AgroShapes,
        content = content
    )
}
