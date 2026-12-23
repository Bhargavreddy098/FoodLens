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

// FoodLens Botanical Editorial Palette
// Warm Limestone Paper + Deep Botanical Forest + Restrained Living Sage
val ForestPrimary = Color(0xFF0F3D2E)
val ForestDeep = Color(0xFF08241B)
val EmeraldSecondary = Color(0xFF1E6B4F)
val MintAccent = Color(0xFF55C496)
val MintSoft = Color(0xFFD6F0E4)
val MintWashLight = Color(0xFFECF7F1)
val MintContainerDark = Color(0xFF113528)
val MintSecondaryContainerDark = Color(0xFF174535)

// Warm Limestone Light Surfaces (never sterile blue-white or flat gray)
val WarmBackgroundLight = Color(0xFFF5F3EE)
val SurfaceTrayLight = Color(0xFFECE8E0)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceLowLight = Color(0xFFEFECE5)
val SurfaceContainerLight = Color(0xFFE7E3DA)
val SurfaceHighLight = Color(0xFFDDD8CE)
val SurfaceHighestLight = Color(0xFFD1CBC0)
val TextPrimaryLight = Color(0xFF121714)
val TextSecondaryLight = Color(0xFF48524D)
val TextMutedLight = Color(0xFF5C6661)
val OutlineLight = Color(0xFF6B7570)
val BorderLight = Color(0xFFDFDAD0)
val BorderSubtleLight = Color(0xFFEBE7DF)

// Deep Obsidian-Moss Dark Surfaces (zero navy, zero slate, zero neon)
val BackgroundDark = Color(0xFF0A0D0B)
val SurfaceLowestDark = Color(0xFF070908)
val SurfaceTrayDark = Color(0xFF101512)
val SurfaceDark = Color(0xFF141B17)
val SurfaceContainerDark = Color(0xFF1A221D)
val SurfaceHighDark = Color(0xFF222C26)
val SurfaceHighestDark = Color(0xFF2B3730)
val TextPrimaryDark = Color(0xFFEEF2F0)
val TextSecondaryDark = Color(0xFFAAB5AF)
val TextMutedDark = Color(0xFF8A9690)
val BorderDark = Color(0xFF232E28)
val BorderSubtleDark = Color(0xFF1B241F)
val MintPrimaryDark = Color(0xFF82D1AE)

// Semantic Data Colors (strictly for nutrition scores, warnings, and status)
val PositiveColor = Color(0xFF1D6F4B)
val AmberAccent = Color(0xFF9A6315)
val AmberContainerLight = Color(0xFFF8EED9)
val AmberContainerDark = Color(0xFF31240F)
val NegativeColor = Color(0xFFA12E2A)
val NegativeContainerLight = Color(0xFFF9E4E2)
val NegativeContainerDark = Color(0xFF3A1A19)

// Restrained Botanical / Earth Tones (replacing legacy candy/rainbow icon palette)
val IconEmerald = Color(0xFF1E6B4F)
val IconAmber = Color(0xFF9A6315)
val IconRose = Color(0xFFA12E2A)
val IconOrange = Color(0xFFB34B24)
val IconNeutral = Color(0xFF48524D)

val TagGreenBg = Color(0xFFE4F2EA)
val TagGreenFg = Color(0xFF134A32)
val TagAmberBg = Color(0xFFF8EED9)
val TagAmberFg = Color(0xFF70460C)
val TagOrangeBg = Color(0xFFF9E9DF)
val TagOrangeFg = Color(0xFF803317)
val TagRoseBg = Color(0xFFF9E4E2)
val TagRoseFg = Color(0xFF7A201D)
val TagCyanBg = Color(0xFFE7EFEA)
val TagCyanFg = Color(0xFF23473A)
val TagNeutralBg = Color(0xFFECE8E0)
val TagNeutralFg = Color(0xFF3D4742)

// Compatibility aliases
val EmeraldPrimary = ForestPrimary
val EmeraldDark = ForestDeep

// Nutri-Score Grade Palette (harmonized botanical-to-terracotta scale)
val NutriScoreA = Color(0xFF1D6F4B)
val NutriScoreB = Color(0xFF4D7B36)
val NutriScoreC = Color(0xFFA36A16)
val NutriScoreD = Color(0xFFB54E24)
val NutriScoreE = Color(0xFFA12E2A)
val NutriScoreUnknown = Color(0xFF6B7570)

// Macro bar palette (distinct, harmonious, accessible)
val MacroFatColor = Color(0xFF0F3D2E)
val MacroCarbsColor = Color(0xFF2E7D5D)
val MacroProteinColor = Color(0xFF7DA86A)

@Immutable
data class FoodLensSemanticColors(
    val positive: Color,
    val positiveContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val subtleBorder: Color,
    val hairline: Color,
    val divider: Color,
    val traySurface: Color,
    val innerHighlight: Color,
    val mutedText: Color,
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
    val neutralChipBg: Color,
    val neutralChipFg: Color,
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
    hairline = BorderSubtleLight,
    divider = BorderSubtleLight,
    traySurface = SurfaceTrayLight,
    innerHighlight = Color.White.copy(alpha = 0.85f),
    mutedText = TextMutedLight,
    primaryDark = ForestDeep,
    mint = EmeraldSecondary,
    mintContainer = MintWashLight,
    amber = AmberAccent,
    amberContainer = AmberContainerLight,
    heroInk = ForestPrimary,
    onHeroInk = Color(0xFFF6FAF8),
    forestHeroStart = ForestPrimary,
    forestHeroEnd = ForestDeep,
    cardShadow = Color(0x0D121714),
    surfaceLow = SurfaceLowLight,
    neutralChipBg = TagNeutralBg,
    neutralChipFg = TagNeutralFg,
    isDark = false
)

private val DarkSemanticColors = FoodLensSemanticColors(
    positive = Color(0xFF5FC995),
    positiveContainer = Color(0xFF133627),
    warning = Color(0xFFE6AF55),
    warningContainer = AmberContainerDark,
    negative = Color(0xFFED7973),
    negativeContainer = NegativeContainerDark,
    subtleBorder = BorderDark,
    hairline = BorderSubtleDark,
    divider = BorderSubtleDark,
    traySurface = SurfaceTrayDark,
    innerHighlight = Color.White.copy(alpha = 0.08f),
    mutedText = TextMutedDark,
    primaryDark = MintPrimaryDark,
    mint = MintAccent,
    mintContainer = MintSecondaryContainerDark,
    amber = Color(0xFFE6AF55),
    amberContainer = AmberContainerDark,
    heroInk = SurfaceContainerDark,
    onHeroInk = TextPrimaryDark,
    forestHeroStart = Color(0xFF14241C),
    forestHeroEnd = Color(0xFF0E1712),
    cardShadow = Color(0x3D000000),
    surfaceLow = SurfaceContainerDark,
    neutralChipBg = SurfaceHighDark,
    neutralChipFg = TextSecondaryDark,
    isDark = true
)

val LocalFoodLensColors = staticCompositionLocalOf { LightSemanticColors }

private val FoodLensLightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color(0xFFF7FBF9),
    primaryContainer = MintSoft,
    onPrimaryContainer = ForestDeep,
    secondary = EmeraldSecondary,
    onSecondary = Color(0xFFF7FBF9),
    secondaryContainer = MintWashLight,
    onSecondaryContainer = ForestPrimary,
    tertiary = Color(0xFF285C49),
    onTertiary = Color.White,
    tertiaryContainer = MintSoft,
    onTertiaryContainer = ForestDeep,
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
    onErrorContainer = Color(0xFF6B1B18)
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
    tertiary = Color(0xFF8FD1B4),
    onTertiary = ForestDeep,
    tertiaryContainer = Color(0xFF174031),
    onTertiaryContainer = Color(0xFFD2F1E3),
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
    outline = Color(0xFF5D6B63),
    outlineVariant = BorderDark,
    error = Color(0xFFED7973),
    onError = Color(0xFF42100E),
    errorContainer = NegativeContainerDark,
    onErrorContainer = Color(0xFFFAD7D5)
)

val FoodLensShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
