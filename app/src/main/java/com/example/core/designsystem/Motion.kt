package com.example.core.designsystem

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * FoodLens Material 3 Expressive Motion & Haptic Choreography System.
 * Physics-based spatial springs paired with calm, non-overshooting effects springs.
 */
object FoodLensMotion {
    /** Signature calm liquid deceleration curve for spatial reveals and screen transitions. */
    val SpatialEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
    val StandardOutEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val CrispEaseInOut = FastOutSlowInEasing

    /** M3 Expressive spatial springs (organic bounce allowed for spatial geometry). */
    fun <T> spatialFast() = spring<T>(
        dampingRatio = 0.65f,
        stiffness = 700f
    )

    fun <T> spatialDefault() = spring<T>(
        dampingRatio = 0.74f,
        stiffness = 380f
    )

    fun <T> spatialSlow() = spring<T>(
        dampingRatio = 0.80f,
        stiffness = 220f
    )

    /** M3 Expressive effects spring (critically damped for color/opacity/elevation). */
    fun <T> effectsDefault() = spring<T>(
        dampingRatio = 1.0f,
        stiffness = 500f
    )

    fun <T> snappySpring() = spatialFast<T>()

    fun <T> gentleSpring() = spatialSlow<T>()

    fun <T> islandNavSpring() = spatialDefault<T>()

    fun <T> bouncyPopSpring() = spring<T>(
        dampingRatio = 0.56f,
        stiffness = Spring.StiffnessMedium
    )
}

/**
 * High-contrast keyboard / D-pad focus ring modifier backed by semantic theme tokens.
 * Guarantees >= 3:1 focus indicator contrast in both light and dark modes.
 */
fun Modifier.accessibleFocusRing(
    interactionSource: InteractionSource,
    shape: Shape = CircleShape,
    ringColor: Color? = null,
    width: Dp? = null
): Modifier = composed {
    val focused by interactionSource.collectIsFocusedAsState()
    val semantic = LocalFoodLensColors.current
    val interaction = LocalFoodLensInteraction.current
    if (focused) {
        border(
            width = width ?: interaction.focusRingWidth,
            color = ringColor ?: semantic.focusRing,
            shape = shape
        )
    } else {
        this
    }
}

/** Subtle, intentional haptic cue vocabulary. */
object FoodLensHaptics {
    fun tick(haptic: HapticFeedback) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun confirm(haptic: HapticFeedback) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
}

/**
 * Reads system animator duration scale so users who disable animations
 * receive instant settled states (accessibility reduced-motion support).
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }.getOrDefault(false)
    }
}

/**
 * Tactile spring press dip bound to an existing InteractionSource so it never
 * steals click or scroll gestures. Animates exclusively via GPU-safe transform scale.
 */
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.97f
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) pressedScale else 1f,
        animationSpec = FoodLensMotion.snappySpring(),
        label = "pressScale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Heavy, calm fade + vertical glide entrance (transform + alpha only).
 * Snaps immediately to rest when reduced motion is enabled.
 */
fun Modifier.staggeredEntrance(
    index: Int,
    delayStepMs: Int = 55,
    offsetYDp: Float = 14f
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    var visible by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            visible = true
        } else {
            delay((index.coerceAtLeast(0) * delayStepMs).toLong())
            visible = true
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 420, easing = FoodLensMotion.SpatialEasing),
        label = "entranceAlpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else offsetYDp,
        animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.gentleSpring(),
        label = "entranceOffsetY"
    )

    graphicsLayer {
        this.alpha = alpha
        translationY = offsetY * density
    }
}

/**
 * Synchronized pulsing dots indicator used during Gemini explanation and barcode lookups.
 */
@Composable
fun PulsingDotsIndicator(
    color: Color = MintAccent,
    dotSize: Dp = 6.dp,
    spacing: Dp = 5.dp,
    dotCount: Int = 3,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    val transition = rememberInfiniteTransition(label = "pulsingDots")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dotPhase"
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(dotCount) { index ->
            val offset = index.toFloat() / dotCount.toFloat()
            val wave = if (reducedMotion) {
                0.75f
            } else {
                val dist = ((phase - offset) + 1f) % 1f
                val pulse = kotlin.math.sin(dist * Math.PI * 2.0).toFloat()
                ((pulse + 1f) * 0.5f)
            }
            val dotScale = 0.68f + wave * 0.42f
            val dotAlpha = 0.35f + wave * 0.65f
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .graphicsLayer {
                        scaleX = dotScale
                        scaleY = dotScale
                        alpha = dotAlpha
                    }
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

/**
 * Subtle pop animation triggered whenever [active] changes after initial composition
 * (e.g., favorite bookmark or heart toggle).
 */
@Composable
fun rememberTogglePopScale(active: Boolean): Float {
    val reducedMotion = rememberReducedMotion()
    var initialized by remember { mutableStateOf(false) }
    var pulse by remember { mutableStateOf(false) }
    LaunchedEffect(active) {
        if (!initialized) {
            initialized = true
        } else if (!reducedMotion) {
            pulse = true
            delay(110)
            pulse = false
        }
    }
    val burst by animateFloatAsState(
        targetValue = if (pulse && !reducedMotion) 1.24f else 1f,
        animationSpec = FoodLensMotion.bouncyPopSpring(),
        label = "togglePopBurst"
    )
    return burst
}
