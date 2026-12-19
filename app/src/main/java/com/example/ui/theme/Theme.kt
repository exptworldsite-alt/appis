package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SafeWatchDarkScheme = darkColorScheme(
    primary = SafeEmerald,
    onPrimary = OnSafeEmerald,
    primaryContainer = SafeEmeraldContainer,
    onPrimaryContainer = SafeEmeraldBright,
    secondary = SkipCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = SkipCyanContainer,
    onSecondaryContainer = SkipCyan,
    tertiary = BlurAmber,
    onTertiary = ObsidianBg,
    tertiaryContainer = BlurAmberContainer,
    onTertiaryContainer = BlurAmber,
    error = CinemaCrimson,
    onError = TextPrimary,
    errorContainer = CinemaCrimsonContainer,
    onErrorContainer = CinemaCrimsonSoft,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceBase,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SurfaceBase,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = Color(0xFF2C2C2E),
    outline = HairlineBorder,
    outlineVariant = Color(0xFF1E1E20),
)

private val SafeWatchShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SafeWatchTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SafeWatchDarkScheme,
        typography = SafeWatchTypography,
        shapes = SafeWatchShapes,
        content = content,
    )
}
