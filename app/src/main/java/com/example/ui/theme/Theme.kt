package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TinyCrayonColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = PaperWhite,
    primaryContainer = CoralContainer,
    onPrimaryContainer = NavyInk,
    secondary = SkyBlue,
    onSecondary = PaperWhite,
    secondaryContainer = SkyContainer,
    onSecondaryContainer = NavyInk,
    tertiary = MintGreen,
    onTertiary = PaperWhite,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = NavyInk,
    background = CreamBackground,
    onBackground = NavyInk,
    surface = WarmWhite,
    onSurface = NavyInk,
    surfaceVariant = SoftButter,
    onSurfaceVariant = MutedInk,
    outline = OutlineSoft,
    outlineVariant = SoftButter
)

val TinyCrayonShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp)
)

@Composable
fun TinyCrayonClubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TinyCrayonColorScheme,
        typography = AppTypography,
        shapes = TinyCrayonShapes,
        content = content
    )
}
