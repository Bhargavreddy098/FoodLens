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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.core.designsystem.DoubleBezelCard
import com.example.core.designsystem.FoodLensBrandMark
import com.example.core.designsystem.FoodLensHaptics
import com.example.core.designsystem.FoodLensMotion
import com.example.core.designsystem.IslandPrimaryButton
import com.example.core.designsystem.LocalFoodLensColors
import com.example.core.designsystem.pressScale
import com.example.core.designsystem.rememberReducedMotion
import com.example.core.designsystem.staggeredEntrance
import com.example.core.designsystem.tabular
import com.example.feature.authentication.onGoogleSignInClicked
import kotlin.math.absoluteValue
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val stepLabel: String,
    val imageRes: Int,
    val titleRes: Int,
    val bodyRes: Int
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    onSignedIn: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage("Step 1 of 3 · Scan", R.drawable.img_onboarding_scan, R.string.onboarding_title_1, R.string.onboarding_body_1),
            OnboardingPage("Step 2 of 3 · Understand", R.drawable.img_onboarding_ingredients, R.string.onboarding_title_2, R.string.onboarding_body_2),
            OnboardingPage("Step 3 of 3 · Compare", R.drawable.img_onboarding_compare, R.string.onboarding_title_3, R.string.onboarding_body_3)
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
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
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
                // Minimal editorial brand & skip header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FoodLensBrandMark(size = 34.dp)
                        Text(
                            text = "FoodLens",
                            style = MaterialTheme.typography.titleLarge,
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
                            color = semantic.mutedText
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
                    val pageOffset = (
                        (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                        ).absoluteValue.coerceIn(0f, 1f)
                    val cardScale = if (reducedMotion) 1f else 1f - (pageOffset * 0.06f)
                    val cardAlpha = if (reducedMotion) 1f else 1f - (pageOffset * 0.35f)
                    val textShiftX = if (reducedMotion) 0f else (pagerState.currentPageOffsetFraction * -14f)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 8.dp)
                            .graphicsLayer { alpha = cardAlpha },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        DoubleBezelCard(
                            outerRadius = 28.dp,
                            bezelPadding = 6.dp,
                            modifier = Modifier.graphicsLayer {
                                scaleX = cardScale
                                scaleY = cardScale
                                translationY = if (reducedMotion) 0f else idleFloatY * density
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(276.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = page.imageRes),
                                    contentDescription = stringResource(page.titleRes),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colorStops = arrayOf(
                                                    0.55f to Color.Transparent,
                                                    1f to Color(0x4D0A0D0B)
                                                )
                                            )
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .graphicsLayer { translationX = textShiftX * density }
                                .staggeredEntrance(0, offsetYDp = 12f)
                        ) {
                            Text(
                                text = page.stepLabel,
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(page.titleRes),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontSize = 27.sp,
                                    lineHeight = 32.sp,
                                    letterSpacing = (-0.8).sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(page.bodyRes),
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }

                // Spring-animated minimal pill pager indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 18.dp)
                ) {
                    repeat(pages.size) { idx ->
                        val active = pagerState.currentPage == idx
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 26.dp else 6.dp,
                            animationSpec = if (reducedMotion) tween(0) else FoodLensMotion.islandNavSpring(),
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
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                val isLastPage = pagerState.currentPage >= pages.lastIndex
                AnimatedContent(
                    targetState = isLastPage,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            (fadeIn(tween(260, easing = FoodLensMotion.SpatialEasing)) +
                                slideInVertically { it / 6 }) togetherWith
                                (fadeOut(tween(140)) + slideOutVertically { -it / 8 })
                        }
                    },
                    label = "onboardingCtaSwap"
                ) { lastPage ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (!lastPage) {
                            IslandPrimaryButton(
                                label = stringResource(R.string.action_next),
                                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_next_button")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = onFinished,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.onboarding_continue_guest),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = semantic.mutedText
                                )
                            }
                        } else {
                            val guestInteraction = remember { MutableInteractionSource() }
                            IslandPrimaryButton(
                                label = stringResource(R.string.onboarding_continue_google),
                                trailingIcon = Icons.Rounded.Check,
                                loading = isSigningIn,
                                enabled = !isSigningIn,
                                onClick = {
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_google_signin_button")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    FoodLensHaptics.tick(haptic)
                                    onFinished()
                                },
                                interactionSource = guestInteraction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .pressScale(guestInteraction, pressedScale = 0.97f)
                                    .testTag("onboarding_guest_button"),
                                shape = CircleShape,
                                border = BorderStroke(0.75.dp, semantic.subtleBorder),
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
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.auth_google_signin_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
