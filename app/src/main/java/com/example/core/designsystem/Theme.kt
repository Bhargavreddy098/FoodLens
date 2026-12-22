package com.example.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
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

// FoodLens Signature Palette: Crisp Warm-White Canvas + Deep Pine + Restrained Mint & Amber
val ForestPrimary = Color(0xFF0E5A3A)
val ForestDeep = Color(0xFF0B3F29)
val MintAccent = Color(0xFF289668)
val MintSoft = Color(0xFFE2F2EA)
val MintContainerDark = Color(0xFF123224)

val WarmBackgroundLight = Color(0xFFF5F6F2)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceTintLight = Color(0xFFECEDE7)
val TextPrimaryLight = Color(0xFF121C16)
val TextSecondaryLight = Color(0xFF5D6A62)
val BorderLight = Color(0xFFE2E5DD)

val BackgroundDark = Color(0xFF0A0F0C)
val SurfaceDark = Color(0xFF131A15)
val SurfaceVariantDark = Color(0xFF1B241E)
val TextPrimaryDark = Color(0xFFEDF2EE)
val TextSecondaryDark = Color(0xFF93A399)
val BorderDark = Color(0xFF233028)
val MintPrimaryDark = Color(0xFF4CC792)

val PositiveColor = Color(0xFF177E4E)
val AmberAccent = Color(0xFFB8731B)
val AmberContainerLight = Color(0xFFFAF0DF)
val NegativeColor = Color(0xFFC6453C)
val NegativeContainerLight = Color(0xFFFBEAE9)

// Keep aliases for compatibility across existing screens
val EmeraldPrimary = ForestPrimary
val EmeraldDark = ForestDeep

// Official Nutri-Score reference palette (paired with text labels for accessibility)
val NutriScoreA = Color(0xFF068142)
val NutriScoreB = Color(0xFF75B02E)
val NutriScoreC = Color(0xFFC79400)
val NutriScoreD = Color(0xFFE3780B)
val NutriScoreE = Color(0xFFD63B1B)
val NutriScoreUnknown = Color(0xFF6A776F)

// Macro chart palette (refined clinical saturation)
val MacroCarbsColor = Color(0xFF2E9E70)
val MacroFatColor = Color(0xFFD18A2A)
val MacroProteinColor = Color(0xFF0E5A3A)

@Immutable
data class FoodLensSemanticColors(
    val positive: Color,
    val positiveContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val subtleBorder: Color,
    val divider: Color,
    val primaryDark: Color,
    val mint: Color,
    val mintContainer: Color,
    val amber: Color,
    val amberContainer: Color,
    val heroInk: Color,
    val onHeroInk: Color,
    val forestHeroStart: Color,
    val forestHeroEnd: Color,
    val cardShadow: Color
)

private val LightSemanticColors = FoodLensSemanticColors(
    positive = PositiveColor,
    positiveContainer = Color(0xFFE2F3EB),
    warning = AmberAccent,
    warningContainer = AmberContainerLight,
    negative = NegativeColor,
    negativeContainer = NegativeContainerLight,
    subtleBorder = BorderLight,
    divider = Color(0xFFEAECE6),
    primaryDark = ForestDeep,
    mint = MintAccent,
    mintContainer = MintSoft,
    amber = AmberAccent,
    amberContainer = AmberContainerLight,
    heroInk = Color(0xFF12231B),
    onHeroInk = Color(0xFFF6F7F4),
    forestHeroStart = Color(0xFF12231B),
    forestHeroEnd = Color(0xFF12231B),
    cardShadow = Color(0x0A121C16)
)

private val DarkSemanticColors = FoodLensSemanticColors(
    positive = Color(0xFF53CE97),
    positiveContainer = Color(0xFF123022),
    warning = Color(0xFFF0B14E),
    warningContainer = Color(0xFF33240B),
    negative = Color(0xFFFC7D76),
    negativeContainer = Color(0xFF351917),
    subtleBorder = BorderDark,
    divider = Color(0xFF1D2821),
    primaryDark = Color(0xFF2AA370),
    mint = Color(0xFF53CE97),
    mintContainer = MintContainerDark,
    amber = Color(0xFFF0B14E),
    amberContainer = Color(0xFF33240B),
    heroInk = Color(0xFF1A3327),
    onHeroInk = Color(0xFFEDF2EE),
    forestHeroStart = Color(0xFF1A3327),
    forestHeroEnd = Color(0xFF1A3327),
    cardShadow = Color(0x30000000)
)

val LocalFoodLensColors = staticCompositionLocalOf { LightSemanticColors }

private val FoodLensLightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = MintSoft,
    onPrimaryContainer = ForestDeep,
    secondary = Color(0xFF3B5A4A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7ECE7),
    onSecondaryContainer = TextPrimaryLight,
    tertiary = AmberAccent,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = Color(0xFF6B3E00),
    background = WarmBackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceTintLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = Color(0xFFF2F3EE),
    surfaceContainer = SurfaceTintLight,
    surfaceContainerHigh = Color(0xFFE5E8E0),
    surfaceContainerHighest = Color(0xFFDCDFD6),
    outline = BorderLight,
    outlineVariant = Color(0xFFE8EAE3),
    error = NegativeColor,
    onError = Color.White,
    errorContainer = NegativeContainerLight,
    onErrorContainer = Color(0xFF8C241E)
)

private val FoodLensDarkColorScheme = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = Color(0xFF062014),
    primaryContainer = MintContainerDark,
    onPrimaryContainer = Color(0xFFC2F0DB),
    secondary = Color(0xFF96BDA9),
    onSecondary = Color(0xFF102219),
    secondaryContainer = Color(0xFF1D2E24),
    onSecondaryContainer = TextPrimaryDark,
    tertiary = Color(0xFFF0B14E),
    onTertiary = Color(0xFF2E1C00),
    tertiaryContainer = Color(0xFF33240B),
    onTertiaryContainer = Color(0xFFFFDFAA),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = Color(0xFF080C0A),
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceVariantDark,
    surfaceContainerHigh = Color(0xFF202D25),
    surfaceContainerHighest = Color(0xFF27362D),
    outline = BorderDark,
    outlineVariant = Color(0xFF1D2921),
    error = Color(0xFFFC7D76),
    onError = Color(0xFF490D0D),
    errorContainer = Color(0xFF351917),
    onErrorContainer = Color(0xFFFFDAD7)
)

val FoodLensShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun FoodLensTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FoodLensDarkColorScheme else FoodLensLightColorScheme
    val semantic = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalFoodLensColors provides semantic) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FoodLensTypography,
            shapes = FoodLensShapes,
            content = content
        )
    }
}
