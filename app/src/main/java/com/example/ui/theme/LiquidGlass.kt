package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Monochrome iOS 26 Liquid Glass design tokens & reusable modifiers.
 * Strictly Black, White, and Grey — zero green or colored tinting.
 */
object LiquidGlassTokens {
    val BgTop = Color(0xFF000000)
    val BgMid = Color(0xFF070708)
    val BgBottom = Color(0xFF000000)

    val GlowWhite = Color(0xFFFFFFFF)
    val GlowSilver = Color(0xFFB8B8BE)
    val GlowGraphite = Color(0xFF6E6E73)

    val GlassFillLight = Color(0x2BFFFFFF)
    val GlassFillMedium = Color(0x1EFFFFFF)
    val GlassFillDark = Color(0xC2101012)
    val GlassFillDeep = Color(0xD90A0A0C)

    val SpecularTop = Color(0x78FFFFFF)
    val SpecularMid = Color(0x26FFFFFF)
    val SpecularBottom = Color(0x0EFFFFFF)
}

/**
 * Pure black canvas with subtle soft white/silver radial light haze so frosted
 * monochrome Liquid Glass cards, pills, and thumbnails visibly refract light.
 */
@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            LiquidGlassTokens.BgTop,
                            LiquidGlassTokens.BgMid,
                            LiquidGlassTokens.BgBottom,
                        )
                    )
                )
                val w = size.width
                val h = size.height
                // Soft silver-white top-left light bloom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LiquidGlassTokens.GlowWhite.copy(alpha = 0.09f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.14f, h * 0.09f),
                        radius = w * 0.85f,
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.14f, h * 0.09f),
                )
                // Soft grey-silver upper-right sheen
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LiquidGlassTokens.GlowSilver.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.92f, h * 0.34f),
                        radius = w * 0.78f,
                    ),
                    radius = w * 0.78f,
                    center = Offset(w * 0.92f, h * 0.34f),
                )
                // Subtle graphite lower-left depth haze
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LiquidGlassTokens.GlowGraphite.copy(alpha = 0.10f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.18f, h * 0.86f),
                        radius = w * 0.84f,
                    ),
                    radius = w * 0.84f,
                    center = Offset(w * 0.18f, h * 0.86f),
                )
            },
        content = content,
    )
}

/**
 * Applies frosted monochrome Liquid Glass surface styling:
 * - Soft neutral drop shadow
 * - Multi-stop translucent frosted grey/black fill with glossy top highlight
 * - Specular top-to-bottom white/silver border
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(22.dp),
    tint: Color = Color(0xFF141416),
    fillAlpha: Float = 0.62f,
    accentBorder: Color? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 10.dp,
): Modifier {
    val borderBrush = if (accentBorder != null) {
        Brush.verticalGradient(
            colors = listOf(
                accentBorder.copy(alpha = 0.88f),
                accentBorder.copy(alpha = 0.30f),
                accentBorder.copy(alpha = 0.48f),
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                LiquidGlassTokens.SpecularTop,
                LiquidGlassTokens.SpecularMid,
                LiquidGlassTokens.SpecularBottom,
            )
        )
    }

    val fillBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.14f),
            tint.copy(alpha = fillAlpha),
            tint.copy(alpha = (fillAlpha + 0.16f).coerceAtMost(0.92f)),
        )
    )

    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.65f),
            spotColor = (accentBorder ?: Color.White).copy(alpha = 0.16f),
            clip = false,
        )
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .border(width = borderWidth, brush = borderBrush, shape = shape)
}

/**
 * Liquid water-drop jelly squash & bounce click feedback with soft ripple and haptic tick.
 */
fun Modifier.liquidBounceClick(
    enabled: Boolean = true,
    rippleColor: Color = Color.White,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val scaleX by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "liquid_scale_x",
    )
    val scaleY by animateFloatAsState(
        targetValue = if (isPressed) 0.89f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "liquid_scale_y",
    )

    this
        .graphicsLayer {
            this.scaleX = scaleX
            this.scaleY = scaleY
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(bounded = true, color = rippleColor.copy(alpha = 0.35f)),
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        )
}

/**
 * Reusable glossy monochrome Liquid Glass pill button with jelly bounce press animation.
 */
@Composable
fun LiquidGlassPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(999.dp),
    tint: Color = Color(0xFF1C1C1E),
    fillAlpha: Float = 0.66f,
    accentBorder: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .liquidGlass(
                shape = shape,
                tint = tint,
                fillAlpha = fillAlpha,
                accentBorder = accentBorder,
                elevation = 8.dp,
            )
            .liquidBounceClick(
                rippleColor = accentBorder ?: Color.White,
                onClick = onClick,
            )
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
