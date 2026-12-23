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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// FoodLens Material 3 Expressive + Organic Biophilic Palette
// Warm Cream Linen + Living Canopy Moss + Grounded Terracotta Clay + Sunlit Ochre
val ForestPrimary = Color(0xFF1F5A3D)
val ForestDeep = Color(0xFF0C2D1D)
val EmeraldSecondary = Color(0xFF2A6F50)
val MintAccent = Color(0xFF6BD4A1)
val MintSoft = Color(0xFFCFEBD9)
val MintWashLight = Color(0xFFE3F3E8)
val MintContainerDark = Color(0xFF1A4732)
val MintSecondaryContainerDark = Color(0xFF1D4F39)

// Warm Terracotta / Earth Clay Tertiary (expressive organic counterpoint to moss green)
val TerracottaPrimary = Color(0xFF95462B)
val TerracottaContainerLight = Color(0xFFF8DDD0)
val TerracottaOnContainerLight = Color(0xFF4C1F10)
val TerracottaPrimaryDark = Color(0xFFF2B094)
val TerracottaContainerDark = Color(0xFF5E2A17)
val TerracottaOnContainerDark = Color(0xFFFBE3D8)

// Warm Cream Linen Light Surfaces (organic stone & unbleached paper — zero sterile blue-white)
val WarmBackgroundLight = Color(0xFFF4F1E8)
val SurfaceTrayLight = Color(0xFFEAE5D8)
val SurfaceLight = Color(0xFFFCFBF6)
val SurfaceLowLight = Color(0xFFEFEBE0)
val SurfaceContainerLight = Color(0xFFE8E2D4)
val SurfaceHighLight = Color(0xFFDED7C6)
val SurfaceHighestLight = Color(0xFFD3CBB8)
val TextPrimaryLight = Color(0xFF17201A)
val TextSecondaryLight = Color(0xFF465249)
val TextMutedLight = Color(0xFF56645A)
val OutlineLight = Color(0xFF69756C)
val BorderLight = Color(0xFFD9D2C3)
val BorderSubtleLight = Color(0xFFE7E1D3)

// Deep Woodland Moss Dark Surfaces (earthy night canopy — zero navy, zero slate, zero harsh black)
val BackgroundDark = Color(0xFF0E1410)
val SurfaceLowestDark = Color(0xFF090E0B)
val SurfaceTrayDark = Color(0xFF111813)
val SurfaceDark = Color(0xFF141C16)
val SurfaceContainerDark = Color(0xFF1B251E)
val SurfaceHighDark = Color(0xFF243127)
val SurfaceHighestDark = Color(0xFF2E3E32)
val TextPrimaryDark = Color(0xFFF0F3EC)
val TextSecondaryDark = Color(0xFFB6C4B9)
val TextMutedDark = Color(0xFF94A598)
val OutlineDark = Color(0xFF67786B)
val BorderDark = Color(0xFF2A382E)
val BorderSubtleDark = Color(0xFF202B23)
val MintPrimaryDark = Color(0xFF8ADBB0)

// Semantic Data Colors (WCAG AA >= 4.5:1 verified on both light and dark surfaces)
val PositiveColor = Color(0xFF1B6B46)
val PositiveColorDark = Color(0xFF73D9A6)
val AmberAccent = Color(0xFF8C5609)
val AmberAccentDark = Color(0xFFF1C165)
val AmberContainerLight = Color(0xFFF8ECD2)
val AmberContainerDark = Color(0xFF3B2A10)
val NegativeColor = Color(0xFFA62B27)
val NegativeColorDark = Color(0xFFF58A83)
val NegativeContainerLight = Color(0xFFF9E3DF)
val NegativeContainerDark = Color(0xFF471E1B)

// Restrained Botanical / Earth Tones
val IconEmerald = Color(0xFF2A6F50)
val IconAmber = Color(0xFF8C5609)
val IconRose = Color(0xFFA62B27)
val IconOrange = Color(0xFF95462B)
val IconNeutral = Color(0xFF465249)

val TagGreenBg = Color(0xFFDFEFE4)
val TagGreenFg = Color(0xFF14492F)
val TagGreenDarkBg = Color(0xFF143B29)
val TagGreenDarkFg = Color(0xFF86E2B3)

val TagAmberBg = Color(0xFFF8ECD2)
val TagAmberFg = Color(0xFF6B4006)
val TagAmberDarkBg = AmberContainerDark
val TagAmberDarkFg = Color(0xFFF4CA7A)

val TagOrangeBg = Color(0xFFF8E3D7)
val TagOrangeFg = Color(0xFF78321A)
val TagOrangeDarkBg = Color(0xFF442317)
val TagOrangeDarkFg = Color(0xFFF4B699)

val TagRoseBg = Color(0xFFF9E3DF)
val TagRoseFg = Color(0xFF781D1A)
val TagRoseDarkBg = NegativeContainerDark
val TagRoseDarkFg = Color(0xFFF7A39D)

val TagCyanBg = Color(0xFFDFEFEC)
val TagCyanFg = Color(0xFF1C4842)
val TagCyanDarkBg = Color(0xFF133734)
val TagCyanDarkFg = Color(0xFF7FDAD2)

val TagNeutralBg = Color(0xFFEAE5D8)
val TagNeutralFg = Color(0xFF3D4740)

// Hero & Overlay Biophilic Scrims / Camera Viewfinder Tokens
val HeroStartLight = Color(0xFF1F5A3D)
val HeroEndLight = Color(0xFF113825)
val HeroStartDark = Color(0xFF182920)
val HeroEndDark = Color(0xFF101C15)
val HeroWarmWarning = Color(0xFFF7D27A)
val HeroCoolRing = Color(0xFF87D8CF)
val OnHeroLight = Color(0xFFF6FAF5)
val OnScrimLight = Color(0xFFF6FAF5)
val OverlayBackdropDark = Color(0xFF090E0B)
val OverlaySurfaceDark = Color(0xFF111813)
val OverlaySurfaceElevatedDark = Color(0xFF1B251E)
val OverlayBorderDark = Color(0xFF2A382E)
val OverlayBorderElevatedDark = Color(0xFF334438)
val OverlayContentDark = Color(0xFFF1F5EE)
val OverlayMutedDark = Color(0xFFB2C0B5)

// Compatibility aliases
val EmeraldPrimary = ForestPrimary
val EmeraldDark = ForestDeep

// Nutri-Score Grade Palette (harmonized botanical-to-terracotta scale, >= 5.7:1 with white text)
val NutriScoreA = Color(0xFF1B6B46)
val NutriScoreB = Color(0xFF467031)
val NutriScoreC = Color(0xFF8F5A0E)
val NutriScoreD = Color(0xFFA5441E)
val NutriScoreE = Color(0xFFA62B27)
val NutriScoreUnknown = Color(0xFF5A675E)

// Macro bar palette (distinct, organic, accessible)
val MacroFatColor = Color(0xFF1F5A3D)
val MacroCarbsColor = Color(0xFF2A6F50)
val MacroProteinColor = Color(0xFF95462B)

@Immutable
data class FoodLensSpacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val xxl: Dp = 24.dp,
    val section: Dp = 28.dp,
    val hero: Dp = 32.dp
)

@Immutable
data class FoodLensRadii(
    val xs: Dp = 10.dp,
    val sm: Dp = 14.dp,
    val md: Dp = 20.dp,
    val lg: Dp = 26.dp,
    val xl: Dp = 30.dp,
    val xxl: Dp = 36.dp
)

@Immutable
data class FoodLensElevation(
    val none: Dp = 0.dp,
    val subtle: Dp = 1.dp,
    val card: Dp = 2.dp,
    val floating: Dp = 6.dp,
    val sheet: Dp = 8.dp
)

@Immutable
data class FoodLensInteraction(
    val minTouchTarget: Dp = 48.dp,
    val focusRingWidth: Dp = 2.dp,
    val pressedScale: Float = 0.96f,
    val pressedScaleSubtle: Float = 0.98f,
    val disabledAlpha: Float = 0.48f,
    val stateHoverAlpha: Float = 0.08f,
    val stateFocusAlpha: Float = 0.12f,
    val statePressedAlpha: Float = 0.14f
)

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
    val earthAccent: Color,
    val earthContainer: Color,
    val onEarthContainer: Color,
    val heroInk: Color,
    val onHeroInk: Color,
    val onHeroMuted: Color,
    val onHeroAccent: Color,
    val heroWarmWarning: Color,
    val heroCoolRing: Color,
    val forestHeroStart: Color,
    val forestHeroEnd: Color,
    val scrimStart: Color,
    val scrimMid: Color,
    val scrimEnd: Color,
    val scrimSubtle: Color,
    val onScrim: Color,
    val onScrimMuted: Color,
    val overlayBackdrop: Color,
    val overlaySurface: Color,
    val overlaySurfaceElevated: Color,
    val overlayBorder: Color,
    val overlayBorderElevated: Color,
    val overlayContent: Color,
    val overlayMuted: Color,
    val overlayTrack: Color,
    val overlayGlass: Color,
    val overlayGlassSubtle: Color,
    val overlayGlassBorder: Color,
    val focusRing: Color,
    val cardShadow: Color,
    val surfaceLow: Color,
    val neutralChipBg: Color,
    val neutralChipFg: Color,
    val tagGreenBg: Color,
    val tagGreenFg: Color,
    val tagCyanBg: Color,
    val tagCyanFg: Color,
    val tagAmberBg: Color,
    val tagAmberFg: Color,
    val tagOrangeBg: Color,
    val tagOrangeFg: Color,
    val tagRoseBg: Color,
    val tagRoseFg: Color,
    val onNutriScore: Color,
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
    innerHighlight = SurfaceLight.copy(alpha = 0.88f),
    mutedText = TextMutedLight,
    primaryDark = ForestDeep,
    mint = EmeraldSecondary,
    mintContainer = MintWashLight,
    amber = AmberAccent,
    amberContainer = AmberContainerLight,
    earthAccent = TerracottaPrimary,
    earthContainer = TerracottaContainerLight,
    onEarthContainer = TerracottaOnContainerLight,
    heroInk = ForestPrimary,
    onHeroInk = OnHeroLight,
    onHeroMuted = MintSoft.copy(alpha = 0.92f),
    onHeroAccent = ForestDeep,
    heroWarmWarning = HeroWarmWarning,
    heroCoolRing = HeroCoolRing,
    forestHeroStart = HeroStartLight,
    forestHeroEnd = HeroEndLight,
    scrimStart = Color(0x210B140E),
    scrimMid = Color(0x5A0B140E),
    scrimEnd = Color(0xEE0B140E),
    scrimSubtle = Color(0x4D0B140E),
    onScrim = OnScrimLight,
    onScrimMuted = OnScrimLight.copy(alpha = 0.88f),
    overlayBackdrop = OverlayBackdropDark,
    overlaySurface = OverlaySurfaceDark,
    overlaySurfaceElevated = OverlaySurfaceElevatedDark,
    overlayBorder = OverlayBorderDark,
    overlayBorderElevated = OverlayBorderElevatedDark,
    overlayContent = OverlayContentDark,
    overlayMuted = OverlayMutedDark,
    overlayTrack = OnScrimLight.copy(alpha = 0.22f),
    overlayGlass = OnScrimLight.copy(alpha = 0.14f),
    overlayGlassSubtle = OnScrimLight.copy(alpha = 0.08f),
    overlayGlassBorder = OnScrimLight.copy(alpha = 0.20f),
    focusRing = ForestPrimary,
    cardShadow = Color(0x1417201A),
    surfaceLow = SurfaceLowLight,
    neutralChipBg = TagNeutralBg,
    neutralChipFg = TagNeutralFg,
    tagGreenBg = TagGreenBg,
    tagGreenFg = TagGreenFg,
    tagCyanBg = TagCyanBg,
    tagCyanFg = TagCyanFg,
    tagAmberBg = TagAmberBg,
    tagAmberFg = TagAmberFg,
    tagOrangeBg = TagOrangeBg,
    tagOrangeFg = TagOrangeFg,
    tagRoseBg = TagRoseBg,
    tagRoseFg = TagRoseFg,
    onNutriScore = Color.White,
    isDark = false
)

private val DarkSemanticColors = FoodLensSemanticColors(
    positive = PositiveColorDark,
    positiveContainer = TagGreenDarkBg,
    warning = AmberAccentDark,
    warningContainer = AmberContainerDark,
    negative = NegativeColorDark,
    negativeContainer = NegativeContainerDark,
    subtleBorder = BorderDark,
    hairline = BorderSubtleDark,
    divider = BorderSubtleDark,
    traySurface = SurfaceTrayDark,
    innerHighlight = Color(0xFFEDF5EF).copy(alpha = 0.08f),
    mutedText = TextMutedDark,
    primaryDark = MintPrimaryDark,
    mint = MintAccent,
    mintContainer = MintSecondaryContainerDark,
    amber = AmberAccentDark,
    amberContainer = AmberContainerDark,
    earthAccent = TerracottaPrimaryDark,
    earthContainer = TerracottaContainerDark,
    onEarthContainer = TerracottaOnContainerDark,
    heroInk = SurfaceContainerDark,
    onHeroInk = TextPrimaryDark,
    onHeroMuted = TextSecondaryDark,
    onHeroAccent = ForestDeep,
    heroWarmWarning = HeroWarmWarning,
    heroCoolRing = HeroCoolRing,
    forestHeroStart = HeroStartDark,
    forestHeroEnd = HeroEndDark,
    scrimStart = Color(0x2B090E0B),
    scrimMid = Color(0x66090E0B),
    scrimEnd = Color(0xF2090E0B),
    scrimSubtle = Color(0x5A090E0B),
    onScrim = OverlayContentDark,
    onScrimMuted = OverlayMutedDark,
    overlayBackdrop = OverlayBackdropDark,
    overlaySurface = OverlaySurfaceDark,
    overlaySurfaceElevated = OverlaySurfaceElevatedDark,
    overlayBorder = OverlayBorderDark,
    overlayBorderElevated = OverlayBorderElevatedDark,
    overlayContent = OverlayContentDark,
    overlayMuted = OverlayMutedDark,
    overlayTrack = OverlayContentDark.copy(alpha = 0.22f),
    overlayGlass = OverlayContentDark.copy(alpha = 0.12f),
    overlayGlassSubtle = OverlayContentDark.copy(alpha = 0.06f),
    overlayGlassBorder = OverlayContentDark.copy(alpha = 0.16f),
    focusRing = MintPrimaryDark,
    cardShadow = Color(0x47000000),
    surfaceLow = SurfaceContainerDark,
    neutralChipBg = SurfaceHighDark,
    neutralChipFg = TextSecondaryDark,
    tagGreenBg = TagGreenDarkBg,
    tagGreenFg = TagGreenDarkFg,
    tagCyanBg = TagCyanDarkBg,
    tagCyanFg = TagCyanDarkFg,
    tagAmberBg = TagAmberDarkBg,
    tagAmberFg = TagAmberDarkFg,
    tagOrangeBg = TagOrangeDarkBg,
    tagOrangeFg = TagOrangeDarkFg,
    tagRoseBg = TagRoseDarkBg,
    tagRoseFg = TagRoseDarkFg,
    onNutriScore = Color.White,
    isDark = true
)

val LocalFoodLensColors = staticCompositionLocalOf { LightSemanticColors }
val LocalFoodLensSpacing = staticCompositionLocalOf { FoodLensSpacing() }
val LocalFoodLensRadii = staticCompositionLocalOf { FoodLensRadii() }
val LocalFoodLensElevation = staticCompositionLocalOf { FoodLensElevation() }
val LocalFoodLensInteraction = staticCompositionLocalOf { FoodLensInteraction() }

private val FoodLensLightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color(0xFFF7FBF6),
    primaryContainer = MintSoft,
    onPrimaryContainer = Color(0xFF0F3623),
    secondary = EmeraldSecondary,
    onSecondary = Color(0xFFF7FBF6),
    secondaryContainer = MintWashLight,
    onSecondaryContainer = Color(0xFF164530),
    tertiary = TerracottaPrimary,
    onTertiary = Color(0xFFFFF9F6),
    tertiaryContainer = TerracottaContainerLight,
    onTertiaryContainer = TerracottaOnContainerLight,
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
    onErrorContainer = Color(0xFF661714)
)

private val FoodLensDarkColorScheme = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = ForestDeep,
    primaryContainer = MintContainerDark,
    onPrimaryContainer = Color(0xFFD2F2DF),
    secondary = MintAccent,
    onSecondary = Color(0xFF0B281A),
    secondaryContainer = MintSecondaryContainerDark,
    onSecondaryContainer = Color(0xFFE6F5EC),
    tertiary = TerracottaPrimaryDark,
    onTertiary = Color(0xFF4A1D0E),
    tertiaryContainer = TerracottaContainerDark,
    onTertiaryContainer = TerracottaOnContainerDark,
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
    outline = OutlineDark,
    outlineVariant = BorderDark,
    error = NegativeColorDark,
    onError = Color(0xFF47100D),
    errorContainer = NegativeContainerDark,
    onErrorContainer = Color(0xFFFCE0DD)
)

// Material 3 Expressive Organic Shapes (soft, generous pebble-like curvature)
val FoodLensShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FoodLensTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FoodLensDarkColorScheme else FoodLensLightColorScheme
    val semantic = if (darkTheme) DarkSemanticColors else LightSemanticColors
    val spacing = FoodLensSpacing()
    val radii = FoodLensRadii()
    val elevation = FoodLensElevation()
    val interaction = FoodLensInteraction()

    CompositionLocalProvider(
        LocalFoodLensColors provides semantic,
        LocalFoodLensSpacing provides spacing,
        LocalFoodLensRadii provides radii,
        LocalFoodLensElevation provides elevation,
        LocalFoodLensInteraction provides interaction
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FoodLensTypography,
            shapes = FoodLensShapes,
            content = content
        )
    }
}
