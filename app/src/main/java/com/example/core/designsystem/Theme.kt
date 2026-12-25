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

// Cal AI–inspired monochrome precision palette + muted semantic macro colors
val InkBlack = Color(0xFF111114)
val InkCharcoal = Color(0xFF222226)
val InkMuted = Color(0xFF6B7280)
val InkSubtle = Color(0xFF9CA3AF)

val PureWhite = Color(0xFFFFFFFF)
val SoftCanvasLight = Color(0xFFFAFAFC)
val SoftCardLight = Color(0xFFF5F6F8)
val SoftPillLight = Color(0xFFF2F3F5)
val TrackLight = Color(0xFFECEEF2)
val BorderHairlineLight = Color(0xFFE6E8EC)
val BorderStrongLight = Color(0xFFD1D5DB)

val ObsidianDark = Color(0xFF0B0B0D)
val SurfaceLowestDark = Color(0xFF070709)
val SurfaceDark = Color(0xFF141417)
val SurfaceContainerDark = Color(0xFF1C1C20)
val SurfaceHighDark = Color(0xFF25252A)
val SurfaceHighestDark = Color(0xFF303036)
val TextPrimaryDark = Color(0xFFF5F5F7)
val TextSecondaryDark = Color(0xFFA1A1AA)
val BorderHairlineDark = Color(0xFF27272C)

// Deep forest green reserved strictly for verified data, positive nutrition badges, & trust indicators
val ForestPrimary = Color(0xFF1E5A3E)
val ForestDeep = Color(0xFF0F3524)
val EmeraldSecondary = Color(0xFF1E5A3E)
val MintAccent = Color(0xFF34A874)
val MintSoft = Color(0xFFE6F4EC)
val MintWashLight = Color(0xFFF1F8F4)
val MintContainerDark = Color(0xFF143827)
val MintSecondaryContainerDark = Color(0xFF18422F)

// Compatibility aliases keeping existing screens coherent with the crisp monochrome system
val WarmBackgroundLight = PureWhite
val SurfaceLight = PureWhite
val SurfaceLowLight = SoftCardLight
val SurfaceContainerLight = SoftPillLight
val SurfaceHighLight = TrackLight
val SurfaceHighestLight = BorderStrongLight
val TextPrimaryLight = InkBlack
val TextSecondaryLight = InkMuted
val OutlineLight = InkSubtle
val BorderLight = BorderHairlineLight
val BackgroundDark = ObsidianDark
val BorderDark = BorderHairlineDark
val MintPrimaryDark = Color(0xFF7DD3A8)

// Semantic status colors (restrained & accessible)
val PositiveColor = Color(0xFF1E6F46)
val AmberAccent = Color(0xFFC27A2C)
val AmberContainerLight = Color(0xFFFCF3E6)
val NegativeColor = Color(0xFFC23B3B)
val NegativeContainerLight = Color(0xFFFCEBEB)

// Muted macro category colors matching the Cal AI visual reference
val MacroCaloriesColor = InkBlack
val MacroCaloriesColorDark = TextPrimaryDark
val MacroProteinColor = Color(0xFFD96B52) // muted coral / terracotta
val MacroCarbsColor = Color(0xFFD49552)   // warm amber / wheat
val MacroFatColor = Color(0xFF5B82C4)     // muted slate blue
val HydrationColor = Color(0xFF3B82A6)    // calm slate teal-blue
val FiberColor = Color(0xFF3E8E63)        // muted sage green
val SugarColor = Color(0xFFC77B8B)        // muted dusty rose
val SodiumColor = Color(0xFF7A7F8A)       // cool slate

// Tag palettes (soft, calm, restrained)
val IconBlue = Color(0xFF3B6FC4)
val IconSky = Color(0xFF3B82A6)
val IconOrange = Color(0xFFD47B42)
val IconPurple = Color(0xFF6B5BA6)
val IconEmerald = Color(0xFF1E6F46)
val IconRose = Color(0xFFC75B6B)
val IconAmber = Color(0xFFC27A2C)

val TagBlueBg = Color(0xFFEBF2FB)
val TagBlueFg = Color(0xFF28508E)
val TagGreenBg = Color(0xFFE8F5EE)
val TagGreenFg = Color(0xFF175736)
val TagAmberBg = Color(0xFFFCF3E6)
val TagAmberFg = Color(0xFF8C5314)
val TagOrangeBg = Color(0xFFFCF0E8)
val TagOrangeFg = Color(0xFF944C21)
val TagPurpleBg = Color(0xFFF1EFF9)
val TagPurpleFg = Color(0xFF4A3D7A)
val TagRoseBg = Color(0xFFFCEEEF)
val TagRoseFg = Color(0xFF8E2B3A)
val TagCyanBg = Color(0xFFEBF5F8)
val TagCyanFg = Color(0xFF235A70)

// Compatibility aliases
val EmeraldPrimary = InkBlack
val EmeraldDark = InkBlack

// Grade palette (A–E)
val NutriScoreA = Color(0xFF1E6F46)
val NutriScoreB = Color(0xFF5D8A38)
val NutriScoreC = Color(0xFFC2822C)
val NutriScoreD = Color(0xFFCC6432)
val NutriScoreE = Color(0xFFC23B3B)
val NutriScoreUnknown = Color(0xFF8E95A2)

@Immutable
data class FoodLensSemanticColors(
    val positive: Color,
    val positiveContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val subtleBorder: Color,
    val strongBorder: Color,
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
    val softPill: Color,
    val track: Color,
    val protein: Color,
    val carbs: Color,
    val fats: Color,
    val calories: Color,
    val hydration: Color,
    val isDark: Boolean
)

private val LightSemanticColors = FoodLensSemanticColors(
    positive = PositiveColor,
    positiveContainer = TagGreenBg,
    warning = AmberAccent,
    warningContainer = AmberContainerLight,
    negative = NegativeColor,
    negativeContainer = NegativeContainerLight,
    subtleBorder = BorderHairlineLight,
    strongBorder = BorderStrongLight,
    divider = BorderHairlineLight,
    primaryDark = InkBlack,
    mint = ForestPrimary,
    mintContainer = MintWashLight,
    amber = AmberAccent,
    amberContainer = AmberContainerLight,
    heroInk = InkBlack,
    onHeroInk = PureWhite,
    forestHeroStart = InkBlack,
    forestHeroEnd = InkCharcoal,
    cardShadow = Color(0x0A111114),
    surfaceLow = SoftCardLight,
    softPill = SoftPillLight,
    track = TrackLight,
    protein = MacroProteinColor,
    carbs = MacroCarbsColor,
    fats = MacroFatColor,
    calories = MacroCaloriesColor,
    hydration = HydrationColor,
    isDark = false
)

private val DarkSemanticColors = FoodLensSemanticColors(
    positive = Color(0xFF56C28A),
    positiveContainer = Color(0xFF143625),
    warning = Color(0xFFE5AA5E),
    warningContainer = Color(0xFF332614),
    negative = Color(0xFFE87C7C),
    negativeContainer = Color(0xFF381919),
    subtleBorder = BorderHairlineDark,
    strongBorder = Color(0xFF3A3A42),
    divider = BorderHairlineDark,
    primaryDark = TextPrimaryDark,
    mint = MintPrimaryDark,
    mintContainer = MintSecondaryContainerDark,
    amber = Color(0xFFE5AA5E),
    amberContainer = Color(0xFF332614),
    heroInk = SurfaceContainerDark,
    onHeroInk = TextPrimaryDark,
    forestHeroStart = SurfaceContainerDark,
    forestHeroEnd = SurfaceDark,
    cardShadow = Color(0x40000000),
    surfaceLow = SurfaceContainerDark,
    softPill = SurfaceHighDark,
    track = SurfaceHighDark,
    protein = Color(0xFFE5836B),
    carbs = Color(0xFFE3A868),
    fats = Color(0xFF7B9FD9),
    calories = MacroCaloriesColorDark,
    hydration = Color(0xFF5CA4C7),
    isDark = true
)

val LocalFoodLensColors = staticCompositionLocalOf { LightSemanticColors }

private val FoodLensLightColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = PureWhite,
    primaryContainer = SoftPillLight,
    onPrimaryContainer = InkBlack,
    secondary = ForestPrimary,
    onSecondary = PureWhite,
    secondaryContainer = MintWashLight,
    onSecondaryContainer = ForestPrimary,
    tertiary = HydrationColor,
    onTertiary = PureWhite,
    tertiaryContainer = TagBlueBg,
    onTertiaryContainer = TagBlueFg,
    background = PureWhite,
    onBackground = InkBlack,
    surface = PureWhite,
    onSurface = InkBlack,
    surfaceVariant = SoftCardLight,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SoftCanvasLight,
    surfaceContainer = SoftCardLight,
    surfaceContainerHigh = TrackLight,
    surfaceContainerHighest = BorderStrongLight,
    outline = InkSubtle,
    outlineVariant = BorderHairlineLight,
    error = NegativeColor,
    onError = PureWhite,
    errorContainer = NegativeContainerLight,
    onErrorContainer = Color(0xFF7A1D1D)
)

private val FoodLensDarkColorScheme = darkColorScheme(
    primary = TextPrimaryDark,
    onPrimary = InkBlack,
    primaryContainer = SurfaceHighDark,
    onPrimaryContainer = TextPrimaryDark,
    secondary = MintPrimaryDark,
    onSecondary = ForestDeep,
    secondaryContainer = MintSecondaryContainerDark,
    onSecondaryContainer = MintWashLight,
    tertiary = Color(0xFF72B4D4),
    onTertiary = Color(0xFF0A2A3A),
    tertiaryContainer = Color(0xFF15384A),
    onTertiaryContainer = Color(0xFFD5EFFC),
    background = ObsidianDark,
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
    outline = TextSecondaryDark,
    outlineVariant = BorderHairlineDark,
    error = Color(0xFFE87C7C),
    onError = Color(0xFF3E1010),
    errorContainer = Color(0xFF4D1A1A),
    onErrorContainer = Color(0xFFFFD6D6)
)

val FoodLensShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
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
