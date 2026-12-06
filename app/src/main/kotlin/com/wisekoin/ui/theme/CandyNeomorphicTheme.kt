package com.wisekoin.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Legacy colour names from the first "candy neomorphic" design. They now resolve to
 * theme tokens so every existing call site follows light and dark mode. Prefer
 * MaterialTheme.colorScheme or WiseKoinTheme.palette in new code.
 */

/** Screen background. */
val CandyBg: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background

/** Raised card / input surface (white in light mode, tonal in dark mode). */
val CardSurface: Color @Composable @ReadOnlyComposable get() = LocalWiseKoinPalette.current.card

/** Content drawn on top of the brand colour (buttons, hero cards). */
val OnAccent: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimary

/** Brand accent used for primary actions, links, and selection. */
val PrimaryRed: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary

/** Expense amounts, errors, and destructive actions. */
val ExpenseRed: Color @Composable @ReadOnlyComposable get() = LocalWiseKoinPalette.current.expense

/** Income amounts and positive trends. */
val MintDark: Color @Composable @ReadOnlyComposable get() = LocalWiseKoinPalette.current.income

val PeachDark: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.tertiaryContainer
val LavenderDark: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.secondary

/** Selected chip / segment background. */
val LemonDark: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primaryContainer
val LemonLight: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.tertiaryContainer

/** Primary text. */
val TextDark: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurface

/** Secondary text; meets 4.5:1 contrast on background and cards in both modes. */
val TextLight: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant

val BrandGreenDark: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary
val NeoSunkenBg: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerHigh
val DashedBorderColor: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outlineVariant

// Camera and recorder screens are always dark, independent of the app theme.
val DarkBg = Color(0xFF111413)
val ReticleRed = Color(0xFFFF6B5E)
val ControlBtnBg = Color(0xFF2E3431)

val NeoShadowDark = Color(0xFFD1D9E6)
val NeoShadowLight = Color(0xFFFFFFFF)

/**
 * Soft elevation for a card-like element: an ambient shadow in light mode and a
 * hairline border in dark mode, where shadows cannot be seen.
 */
private fun Modifier.softElevation(shape: Shape, elevation: Dp): Modifier = composed {
    val palette = LocalWiseKoinPalette.current
    val shadowColor = palette.cardShadow
    val borderColor = palette.cardBorder
    val fillColor = palette.card
    this
        .drawBehind {
            if (shadowColor.alpha == 0f) return@drawBehind
            val outline = shape.createOutline(size, layoutDirection, this)
            drawIntoCanvas { canvas ->
                val paint = Paint().apply {
                    color = fillColor
                    asFrameworkPaint().apply {
                        isAntiAlias = true
                        setShadowLayer(
                            elevation.toPx() * 2.2f,
                            0f,
                            elevation.toPx() * 0.7f,
                            shadowColor.toArgb()
                        )
                    }
                }
                canvas.drawOutline(outline, paint)
            }
        }
        .drawWithContent {
            drawContent()
            if (palette.isDark) {
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    color = borderColor,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
}

@Suppress("UNUSED_PARAMETER")
fun Modifier.neomorphicBox(
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 6.dp,
    lightShadowColor: Color = Color.Unspecified,
    darkShadowColor: Color = Color.Unspecified
): Modifier = softElevation(RoundedCornerShape(cornerRadius), elevation)

fun Modifier.neomorphicCardShadow(
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 6.dp
): Modifier = softElevation(shape, elevation)

@Suppress("UNUSED_PARAMETER")
fun Modifier.neomorphicCircle(
    shadowColor: Color = Color.Unspecified,
    lightColor: Color = Color.Unspecified,
    offset: Dp = 3.dp,
    blur: Dp = 6.dp
): Modifier = softElevation(CircleShape, blur / 2)

/** Recessed input well. */
@Suppress("UNUSED_PARAMETER")
fun Modifier.neomorphicInset(
    cornerRadius: Dp = 16.dp,
    elevation: Dp = 3.5.dp,
    darkShadowColor: Color = Color.Unspecified,
    lightShadowColor: Color = Color.Unspecified,
    backgroundColor: Color = Color.Unspecified
): Modifier = composed {
    val fill = if (backgroundColor.isSpecified()) {
        backgroundColor
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    this
        .clip(RoundedCornerShape(cornerRadius))
        .background(fill)
}

private fun Color.isSpecified(): Boolean = this != Color.Unspecified

fun Modifier.dashedBorder(
    width: Dp = 1.5.dp,
    color: Color = Color.Unspecified,
    cornerRadius: Dp = 20.dp,
    dashLength: Dp = 6.dp,
    gapLength: Dp = 4.dp
): Modifier = composed {
    val strokeColor = if (color.isSpecified()) color else MaterialTheme.colorScheme.outlineVariant
    this.drawBehind {
        val strokeWidthPx = width.toPx()
        val cornerPx = cornerRadius.toPx()
        val halfStroke = strokeWidthPx / 2f
        drawRoundRect(
            color = strokeColor,
            topLeft = Offset(halfStroke, halfStroke),
            size = Size(size.width - strokeWidthPx, size.height - strokeWidthPx),
            cornerRadius = CornerRadius(cornerPx, cornerPx),
            style = Stroke(
                width = strokeWidthPx,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(dashLength.toPx(), gapLength.toPx()),
                    0f
                )
            )
        )
    }
}

/** Kept for call sites that still reference the original theme entry point. */
@Composable
fun CandyNeomorphicTheme(content: @Composable () -> Unit) {
    WiseKoinTheme(content = content)
}
