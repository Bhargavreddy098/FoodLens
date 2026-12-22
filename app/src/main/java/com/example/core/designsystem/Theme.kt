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

// FoodLens Stitch HealthTech Redesign Palette: Warm Paper + Deep Forest Emerald
val ForestPrimary = Color(0xFF064E3B)
val ForestDeep = Color(0xFF022C22)
val EmeraldSecondary = Color(0xFF047857)
val MintAccent = Color(0xFF34D399)
val MintSoft = Color(0xFFD1FAE5)
val MintWashLight = Color(0xFFECFDF5)
val MintContainerDark = Color(0xFF064E3B)
val MintSecondaryContainerDark = Color(0xFF065F46)

val WarmBackgroundLight = Color(0xFFF8F7F4)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceLowLight = Color(0xFFF2F0EC)
val SurfaceContainerLight = Color(0xFFEAE7E1)
val SurfaceHighLight = Color(0xFFE0DDD5)
val SurfaceHighestLight = Color(0xFFD3CFC5)
val TextPrimaryLight = Color(0xFF141816)
val TextSecondaryLight = Color(0xFF4B5550)
val OutlineLight = Color(0xFF6E7772)
val BorderLight = Color(0xFFE2DFD7)

val BackgroundDark = Color(0xFF0B0F0D)
val SurfaceLowestDark = Color(0xFF070A08)
val SurfaceDark = Color(0xFF121815)
val SurfaceContainerDark = Color(0xFF19211D)
val SurfaceHighDark = Color(0xFF222C27)
val SurfaceHighestDark = Color(0xFF2C3832)
val TextPrimaryDark = Color(0xFFF3F5F4)
val TextSecondaryDark = Color(0xFF9CA8A2)
val BorderDark = Color(0xFF232D28)
val MintPrimaryDark = Color(0xFF6EE7B7)

val PositiveColor = Color(0xFF15803D)
val AmberAccent = Color(0xFFB45309)
val AmberContainerLight = Color(0xFFFEF3C7)
val NegativeColor = Color(0xFFBA1A1A)
val NegativeContainerLight = Color(0xFFFFDAD6)

// Colorful icon / tag palette from Stitch design tokens
val IconBlue = Color(0xFF2563EB)
val IconSky = Color(0xFF0284C7)
val IconOrange = Color(0xFFEA580C)
val IconPurple = Color(0xFF7C3AED)
val IconEmerald = Color(0xFF059669)
val IconRose = Color(0xFFE11D48)
val IconAmber = Color(0xFFD97706)

val TagBlueBg = Color(0xFFDBEAFE)
val TagBlueFg = Color(0xFF1E40AF)
val TagGreenBg = Color(0xFFDCFCE7)
val TagGreenFg = Color(0xFF166534)
val TagAmberBg = Color(0xFFFEF3C7)
val TagAmberFg = Color(0xFF92400E)
val TagOrangeBg = Color(0xFFFFEDD5)
val TagOrangeFg = Color(0xFF9A3412)
val TagPurpleBg = Color(0xFFEDE9FE)
val TagPurpleFg = Color(0xFF5B21B6)
val TagRoseBg = Color(0xFFFFE4E6)
val TagRoseFg = Color(0xFF9F1239)
val TagCyanBg = Color(0xFFCFFAFE)
val TagCyanFg = Color(0xFF155E75)

// Compatibility aliases
val EmeraldPrimary = ForestPrimary
val EmeraldDark = ForestDeep

// Grade palette (A-E)
val NutriScoreA = Color(0xFF15803D)
val NutriScoreB = Color(0xFF4D7C0F)
val NutriScoreC = Color(0xFFB45309)
val NutriScoreD = Color(0xFFC2410C)
val NutriScoreE = Color(0xFFB91C1C)
val NutriScoreUnknown = Color(0xFF6E7772)

// Macro bar palette matching Stitch
val MacroFatColor = Color(0xFF064E3B)
val MacroCarbsColor = Color(0xFF047857)
val MacroProteinColor = Color(0xFF4D7C0F)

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
    val cardShadow: Color,
    val surfaceLow: Color,
    val isDark: Boolean
)

private val LightSemanticColors = FoodLensSemanticColors(
    positive = PositiveColor,
    positiveContainer = TagGreenBg,
    warning = AmberAccent,
    warningContainer = AmberContainerLight,
    negative = NegativeColor,
    negativeContainer = NegativeContainerLight,
    subtleBorder = BorderLight,
    divider = BorderLight,
    primaryDark = ForestDeep,
    mint = EmeraldSecondary,
    mintContainer = MintWashLight,
    amber = AmberAccent,
    amberContainer = AmberContainerLight,
    heroInk = ForestPrimary,
    onHeroInk = Color.White,
    forestHeroStart = ForestPrimary,
    forestHeroEnd = ForestPrimary,
    cardShadow = Color(0x0A141816),
    surfaceLow = SurfaceLowLight,
    isDark = false
)

private val DarkSemanticColors = FoodLensSemanticColors(
    positive = Color(0xFF34D399),
    positiveContainer = Color(0xFF064E3B),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF3B2506),
    negative = Color(0xFFFFB4AB),
    negativeContainer = Color(0xFF93000A),
    subtleBorder = BorderDark,
    divider = BorderDark,
    primaryDark = MintPrimaryDark,
    mint = MintAccent,
    mintContainer = MintSecondaryContainerDark,
    amber = Color(0xFFFBBF24),
    amberContainer = Color(0xFF3B2506),
    heroInk = SurfaceDark,
    onHeroInk = TextPrimaryDark,
    forestHeroStart = SurfaceDark,
    forestHeroEnd = SurfaceDark,
    cardShadow = Color(0x30000000),
    surfaceLow = SurfaceContainerDark,
    isDark = true
)

val LocalFoodLensColors = staticCompositionLocalOf { LightSemanticColors }

private val FoodLensLightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = MintSoft,
    onPrimaryContainer = ForestDeep,
    secondary = EmeraldSecondary,
    onSecondary = Color.White,
    secondaryContainer = MintWashLight,
    onSecondaryContainer = ForestPrimary,
    tertiary = Color(0xFF1B6A52),
    onTertiary = Color.White,
    tertiaryContainer = MintSoft,
    onTertiaryContainer = Color(0xFF003829),
    background = WarmBackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceLowLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = SurfaceLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceHighLight,
    surfaceContainerHighest = SurfaceHighestLight,
    outline = OutlineLight,
    outlineVariant = BorderLight,
    error = NegativeColor,
    onError = Color.White,
    errorContainer = NegativeContainerLight,
    onErrorContainer = Color(0xFF93000A)
)

private val FoodLensDarkColorScheme = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = ForestDeep,
    primaryContainer = MintContainerDark,
    onPrimaryContainer = MintSoft,
    secondary = MintAccent,
    onSecondary = ForestDeep,
    secondaryContainer = MintSecondaryContainerDark,
    onSecondaryContainer = MintWashLight,
    tertiary = Color(0xFF8BD5B8),
    onTertiary = Color(0xFF003829),
    tertiaryContainer = Color(0xFF00513C),
    onTertiaryContainer = Color(0xFFA6F2D3),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = SurfaceLowestDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceHighDark,
    surfaceContainerHighest = SurfaceHighestDark,
    outline = OutlineLight,
    outlineVariant = BorderDark,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

val FoodLensShapes = Shapes(
    small = RoundedCornerShape(8.dp),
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
