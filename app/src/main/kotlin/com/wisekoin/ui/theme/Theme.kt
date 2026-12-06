package com.wisekoin.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * WiseKoin design system.
 *
 * One emerald brand colour drives primary actions and selection. Red is reserved for
 * expenses, errors, and destructive actions so it keeps its meaning. Every colour has a
 * light and a dark value; screens read them through MaterialTheme.colorScheme or
 * WiseKoinTheme.palette and never hardcode hex values.
 */

private val LightScheme = lightColorScheme(
    primary = Color(0xFF16684F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB4F0D6),
    onPrimaryContainer = Color(0xFF002117),
    inversePrimary = Color(0xFF8AD6B7),
    secondary = Color(0xFF4B635A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE9DC),
    onSecondaryContainer = Color(0xFF082019),
    tertiary = Color(0xFF8A5100),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCBE),
    onTertiaryContainer = Color(0xFF2C1600),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5F8F6),
    onBackground = Color(0xFF171D1A),
    surface = Color(0xFFF5F8F6),
    onSurface = Color(0xFF171D1A),
    surfaceVariant = Color(0xFFDCE5DF),
    onSurfaceVariant = Color(0xFF404944),
    surfaceTint = Color(0xFF16684F),
    inverseSurface = Color(0xFF2C322F),
    inverseOnSurface = Color(0xFFECF2ED),
    outline = Color(0xFF707974),
    outlineVariant = Color(0xFFC6D0CA),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF5F8F6),
    surfaceDim = Color(0xFFD6DCD8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF4F1),
    surfaceContainer = Color(0xFFE9EFEB),
    surfaceContainerHigh = Color(0xFFE3E9E5),
    surfaceContainerHighest = Color(0xFFDDE4DF)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF8AD6B7),
    onPrimary = Color(0xFF003828),
    primaryContainer = Color(0xFF00513C),
    onPrimaryContainer = Color(0xFFB4F0D6),
    inversePrimary = Color(0xFF16684F),
    secondary = Color(0xFFB2CCC0),
    onSecondary = Color(0xFF1D352D),
    secondaryContainer = Color(0xFF344C43),
    onSecondaryContainer = Color(0xFFCDE9DC),
    tertiary = Color(0xFFFFB870),
    onTertiary = Color(0xFF4A2800),
    tertiaryContainer = Color(0xFF693C00),
    onTertiaryContainer = Color(0xFFFFDCBE),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F1412),
    onBackground = Color(0xFFDEE4E0),
    surface = Color(0xFF0F1412),
    onSurface = Color(0xFFDEE4E0),
    surfaceVariant = Color(0xFF404944),
    onSurfaceVariant = Color(0xFFBFC9C3),
    surfaceTint = Color(0xFF8AD6B7),
    inverseSurface = Color(0xFFDEE4E0),
    inverseOnSurface = Color(0xFF2C322F),
    outline = Color(0xFF89938D),
    outlineVariant = Color(0xFF404944),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF353A38),
    surfaceDim = Color(0xFF0F1412),
    surfaceContainerLowest = Color(0xFF0A0F0D),
    surfaceContainerLow = Color(0xFF171D1A),
    surfaceContainer = Color(0xFF1B211E),
    surfaceContainerHigh = Color(0xFF252B28),
    surfaceContainerHighest = Color(0xFF303633)
)

/** Finance-specific colours that Material's scheme has no slot for. */
@Immutable
data class WiseKoinPalette(
    val isDark: Boolean,
    val income: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val onExpenseContainer: Color,
    val savings: Color,
    val savingsContainer: Color,
    val onSavingsContainer: Color,
    /** Raised card surface that separates content from the screen background. */
    val card: Color,
    /** Soft ambient shadow for cards in light mode; transparent in dark mode. */
    val cardShadow: Color,
    /** Hairline border that defines cards in dark mode where shadows are invisible. */
    val cardBorder: Color
)

private val LightPalette = WiseKoinPalette(
    isDark = false,
    income = Color(0xFF137A4B),
    incomeContainer = Color(0xFFCFF2DD),
    onIncomeContainer = Color(0xFF00210F),
    expense = Color(0xFFB3261E),
    expenseContainer = Color(0xFFFFDAD6),
    onExpenseContainer = Color(0xFF410002),
    savings = Color(0xFF8A5100),
    savingsContainer = Color(0xFFFFDCBE),
    onSavingsContainer = Color(0xFF2C1600),
    card = Color(0xFFFFFFFF),
    cardShadow = Color(0xFF0E2A20).copy(alpha = 0.07f),
    cardBorder = Color(0xFFE2E9E5)
)

private val DarkPalette = WiseKoinPalette(
    isDark = true,
    income = Color(0xFF7EDBA6),
    incomeContainer = Color(0xFF0E3B25),
    onIncomeContainer = Color(0xFFCFF2DD),
    expense = Color(0xFFFFB4AB),
    expenseContainer = Color(0xFF5C1A15),
    onExpenseContainer = Color(0xFFFFDAD6),
    savings = Color(0xFFFFB870),
    savingsContainer = Color(0xFF4F2D00),
    onSavingsContainer = Color(0xFFFFDCBE),
    card = Color(0xFF1B211E),
    cardShadow = Color.Transparent,
    cardBorder = Color(0xFF2A322E)
)

val LocalWiseKoinPalette = staticCompositionLocalOf { LightPalette }

private fun nunito(weight: FontWeight, size: Int, lineHeight: Int, letterSpacing: Double = 0.0) =
    TextStyle(
        fontFamily = NunitoSansFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp
    )

/** Material 3 type scale in Nunito Sans. Styles carry no colour so they follow content colour. */
val WiseKoinTypography = Typography(
    displayLarge = nunito(FontWeight.ExtraBold, 52, 60, -0.5),
    displayMedium = nunito(FontWeight.ExtraBold, 42, 50, -0.25),
    displaySmall = nunito(FontWeight.ExtraBold, 34, 42),
    headlineLarge = nunito(FontWeight.ExtraBold, 30, 38),
    headlineMedium = nunito(FontWeight.Bold, 26, 34),
    headlineSmall = nunito(FontWeight.Bold, 22, 30),
    titleLarge = nunito(FontWeight.Bold, 20, 28),
    titleMedium = nunito(FontWeight.Bold, 16, 24, 0.1),
    titleSmall = nunito(FontWeight.Bold, 14, 20, 0.1),
    bodyLarge = nunito(FontWeight.Normal, 16, 24, 0.15),
    bodyMedium = nunito(FontWeight.Normal, 14, 20, 0.2),
    bodySmall = nunito(FontWeight.Normal, 12, 16, 0.3),
    labelLarge = nunito(FontWeight.Bold, 14, 20, 0.1),
    labelMedium = nunito(FontWeight.SemiBold, 12, 16, 0.4),
    labelSmall = nunito(FontWeight.SemiBold, 11, 16, 0.5)
)

val WiseKoinShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object WiseKoinTheme {
    val palette: WiseKoinPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalWiseKoinPalette.current

    /** Background for hero cards (balances, totals): brand colour in light, deep tonal green in dark. */
    val heroContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = if (LocalWiseKoinPalette.current.isDark) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        }

    /** Content colour on [heroContainer]. */
    val onHero: Color
        @Composable
        @ReadOnlyComposable
        get() = if (LocalWiseKoinPalette.current.isDark) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimary
        }

    /** Legacy accessor kept for screens written against the first Profile/Login design. */
    val colors: WiseKoinColors
        @Composable
        @ReadOnlyComposable
        get() = WiseKoinColors
}

/** Legacy names mapped onto the scheme so older call sites follow light and dark mode. */
object WiseKoinColors {
    val Primary: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary
    val PrimaryContainer: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primaryContainer
    val OnPrimary: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimary
    val OnPrimaryContainer: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onPrimaryContainer
    val Secondary: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.secondary
    val SecondaryContainer: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.secondaryContainer
    val OnSecondary: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSecondary
    val Background: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background
    val OnBackground: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onBackground
    val Surface: Color @Composable @ReadOnlyComposable get() = LocalWiseKoinPalette.current.card
    val SurfaceContainerLow: Color
        @Composable @ReadOnlyComposable get() = LocalWiseKoinPalette.current.card
    val SurfaceContainer: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainer
    val SurfaceContainerHighest: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceContainerHighest
    val OnSurface: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurface
    val OnSurfaceVariant: Color
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val Outline: Color @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline
}

@Composable
fun WiseKoinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val scheme: ColorScheme = if (darkTheme) DarkScheme else LightScheme
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(LocalWiseKoinPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = WiseKoinTypography,
            shapes = WiseKoinShapes,
            content = content
        )
    }
}
