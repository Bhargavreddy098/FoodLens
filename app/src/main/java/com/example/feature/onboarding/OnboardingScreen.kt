package com.example.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.designsystem.FoodLensBrandMark
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.IconBlue
import com.example.core.designsystem.IconEmerald
import com.example.core.designsystem.IconPurple
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.MintSoft
import com.example.core.designsystem.MonoEyebrowStyle
import com.example.core.designsystem.PulsingDotsIndicator
import com.example.core.designsystem.TagBlueBg
import com.example.core.designsystem.TagGreenBg
import com.example.core.designsystem.TagPurpleBg
import com.example.core.designsystem.TonalIconBadge
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.staggeredEntrance
import com.example.feature.authentication.onGoogleSignInClicked
import kotlin.math.absoluteValue
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val stepLabel: String,
    val imageRes: Int,
    val titleRes: Int,
    val bodyRes: Int,
    val icon: ImageVector,
    val tint: Color,
    val lightBg: Color
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    onSignedIn: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage("01 / 03 · SCAN", R.drawable.img_onboarding_scan, R.string.onboarding_title_1, R.string.onboarding_body_1, Icons.Outlined.QrCodeScanner, IconEmerald, TagGreenBg),
            OnboardingPage("02 / 03 · UNDERSTAND", R.drawable.img_onboarding_ingredients, R.string.onboarding_title_2, R.string.onboarding_body_2, Icons.Outlined.Science, IconPurple, TagPurpleBg),
            OnboardingPage("03 / 03 · COMPARE", R.drawable.img_onboarding_compare, R.string.onboarding_title_3, R.string.onboarding_body_3, Icons.Outlined.CompareArrows, IconBlue, TagBlueBg)
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val semantic = LocalFoodLensColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberReducedMotion()
    val floatTransition = rememberInfiniteTransition(label = "onboardingFloat")
    val idleFloatY by floatTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "onboardingFloatY"
    )

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top brand & skip bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FoodLensBrandMark(size = 36.dp)
                        Text(
                            text = "FoodLens",
                            style = MaterialTheme.typography.titleLarge.copy(
                                letterSpacing = (-0.4).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    TextButton(
                        onClick = onFinished,
                        modifier = Modifier.testTag("skip_onboarding_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_skip),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIndex ->
                    val page = pages[pageIndex]
                    // Parallax scale, fade, and gentle idle float (inspired by Foodllama shots/1489 & Alma shots/1629)
                    val pageOffset = (
                        (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                        ).absoluteValue.coerceIn(0f, 1f)
                    val cardScale = if (reducedMotion) 1f else 1f - (pageOffset * 0.08f)
                    val cardAlpha = if (reducedMotion) 1f else 1f - (pageOffset * 0.42f)
                    val textShiftX = if (reducedMotion) 0f else (pagerState.currentPageOffsetFraction * -18f)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 12.dp)
                            .graphicsLayer { alpha = cardAlpha },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(248.dp)
                                .graphicsLayer {
                                    scaleX = cardScale
                                    scaleY = cardScale
                                    translationY = if (reducedMotion) 0f else idleFloatY * density
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(236.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (semantic.isDark) page.tint.copy(alpha = 0.14f)
                                        else MintSoft.copy(alpha = 0.55f)
                                    )
                            )
                            Image(
                                painter = painterResource(id = page.imageRes),
                                contentDescription = stringResource(page.titleRes),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(232.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(0.75.dp, semantic.subtleBorder, RoundedCornerShape(22.dp))
                            )
                        }
                        Spacer(modifier = Modifier.height(26.dp))
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .graphicsLayer { translationX = textShiftX * density }
                                .staggeredEntrance(0, offsetYDp = 12f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (semantic.isDark) page.tint.copy(alpha = 0.16f) else page.lightBg,
                                border = BorderStroke(0.5.dp, page.tint.copy(alpha = if (semantic.isDark) 0.3f else 0.18f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = page.icon,
                                        contentDescription = null,
                                        tint = page.tint,
                                        modifier = Modifier.size(13.5.dp)
                                    )
                                    Text(
                                        text = page.stepLabel,
                                        style = MonoEyebrowStyle,
                                        color = if (semantic.isDark) page.tint else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(page.titleRes),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 24.sp,
                                    lineHeight = 29.sp,
                                    letterSpacing = (-0.55).sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(page.bodyRes),
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                        }
                    }
                }

                // Spring-animated pill pager indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 14.dp)
                ) {
                    repeat(pages.size) { idx ->
                        val active = pagerState.currentPage == idx
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 24.dp else 6.dp,
                            animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.snappySpring(),
                            label = "onboardDotWidth_$idx"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) MaterialTheme.colorScheme.primary else semantic.subtleBorder,
                            animationSpec = if (reducedMotion) tween(0) else tween(220),
                            label = "onboardDotColor_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                if (authError != null) {
                    Text(
                        text = authError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                val isLastPage = pagerState.currentPage >= pages.lastIndex
                AnimatedContent(
                    targetState = isLastPage,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            (fadeIn(tween(240, easing = FoodLensMotion.StandardOutEasing)) +
                                slideInVertically { it / 6 }) togetherWith
                                (fadeOut(tween(140)) + slideOutVertically { -it / 8 })
                        }
                    },
                    label = "onboardingCtaSwap"
                ) { lastPage ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (!lastPage) {
                            val nextInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                },
                                interactionSource = nextInteraction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .pressScale(nextInteraction, pressedScale = 0.96f)
                                    .testTag("onboarding_next_button"),
                                shape = RoundedCornerShape(12.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.action_next),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(
                                onClick = onFinished,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.onboarding_continue_guest),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            val googleInteraction = remember { MutableInteractionSource() }
                            val guestInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isSigningIn = true
                                    authError = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            isSigningIn = false
                                            onSignedIn()
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            authError = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = { isSigningIn = false }
                                    )
                                },
                                interactionSource = googleInteraction,
                                enabled = !isSigningIn,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .pressScale(googleInteraction, pressedScale = 0.96f)
                                    .testTag("onboarding_google_signin_button"),
                                shape = RoundedCornerShape(12.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                            ) {
                                if (isSigningIn) {
                                    PulsingDotsIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        dotSize = 6.dp,
                                        spacing = 5.dp
                                    )
                                } else {
                                    Text(
                                        text = stringResource(R.string.onboarding_continue_google),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onFinished,
                                interactionSource = guestInteraction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .pressScale(guestInteraction, pressedScale = 0.96f)
                                    .testTag("onboarding_guest_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.5.dp, semantic.subtleBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.onboarding_continue_guest),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.auth_google_signin_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
