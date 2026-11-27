package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MonochromeLightColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = SurfaceVariantGray,
    onPrimaryContainer = PureBlack,
    secondary = DarkGraySecondary,
    onSecondary = PureWhite,
    secondaryContainer = SurfaceLow,
    onSecondaryContainer = PureBlack,
    tertiary = CharcoalText,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = SurfaceVariantGray,
    onSurfaceVariant = CharcoalText,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SurfaceLow,
    surfaceContainer = SurfaceLow,
    surfaceContainerHigh = SurfaceVariantGray,
    surfaceContainerHighest = SurfaceVariantGray,
    outline = OutlineGray,
    outlineVariant = OutlineVariantGray,
)

val RepIndexShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun RepIndexTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MonochromeLightColorScheme,
        typography = RepIndexTypography,
        shapes = RepIndexShapes,
        content = content,
    )
}
