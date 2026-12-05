package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.luxSpringPress
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.OnboardingSkyDot
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingSlide(
    val icon: ImageVector,
    val title: String,
    val subtitle: String
)

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

@Composable
fun OnboardingScreen(
    onEnterApp: () -> Unit,
    onToggleLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    val slides = listOf(
        OnboardingSlide(
            icon = Icons.Outlined.Timer,
            title = strings.slide1Title,
            subtitle = strings.slide1Subtitle
        ),
        OnboardingSlide(
            icon = Icons.Outlined.EmojiEvents,
            title = strings.slide2Title,
            subtitle = strings.slide2Subtitle
        ),
        OnboardingSlide(
            icon = Icons.Outlined.Flag,
            title = strings.slide3Title,
            subtitle = strings.slide3Subtitle
        )
    )
    val pagerState = rememberPagerState(initialPage = 2, pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    val shimmerTransition = rememberInfiniteTransition(label = "onboarding_shimmer")
    val barWidthFrac by shimmerTransition.animateFloat(
        initialValue = 16f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "brand_accent_bar"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed poolside swimmer action photo with subtle page zoom breath
        val bgScale = 1.0f + (1f - (pagerState.currentPageOffsetFraction.absoluteValue * 0.025f)) * 0.015f
        Image(
            painter = painterResource(id = R.drawable.img_onboarding_swimmer_1796483033495),
            contentDescription = "Lap Flow",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgScale
                    scaleY = bgScale
                }
        )

        // Top subtle readability scrim + bottom deep atmospheric gradient scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x66041426),
                        0.28f to Color.Transparent,
                        0.52f to Color(0x5506182B),
                        0.76f to Color(0xCC04101D),
                        1.0f to Color(0xF2030B14)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtle top-end language switcher pill (Arabic / English)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                val langInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val next = if (strings.language == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
                        onToggleLanguage(next)
                    },
                    interactionSource = langInteraction,
                    color = Color(0x6606182B),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .luxSpringPress(langInteraction, pressedScale = 0.94f)
                        .testTag("onboarding_language_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = strings.languageSectionTitle,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.switchLanguageLabel,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (dimens.isTablet) 24.dp else 14.dp))

            // Sporty slanted white brand logo with living accent dash
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(barWidthFrac.dp)
                        .height(4.dp)
                        .background(OnboardingSkyDot, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "LapFlow",
                    color = Color.White,
                    fontSize = if (dimens.isTablet) 38.sp else 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = (-0.8).sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val slide = slides[page]
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                        .absoluteValue
                        .coerceIn(0f, 1f)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .graphicsLayer {
                                val s = lerpFloat(1f, 0.90f, pageOffset)
                                scaleX = s
                                scaleY = s
                                alpha = lerpFloat(1f, 0.30f, pageOffset)
                                translationY = lerpFloat(0f, 14f, pageOffset)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                            ) {
                                Icon(
                                    imageVector = slide.icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(7.dp)
                                        .size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = slide.title,
                                color = Color.White,
                                fontSize = if (dimens.isTablet) 26.sp else 23.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = slide.subtitle,
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = if (dimens.isTablet) 16.sp else 14.sp,
                            lineHeight = if (dimens.isTablet) 23.sp else 20.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 340.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Pure white full-width pill CTA button with tactile spring bounce
                val ctaInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onEnterApp()
                    },
                    interactionSource = ctaInteraction,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0F172A)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .luxSpringPress(ctaInteraction, pressedScale = 0.965f)
                        .testTag("onboarding_enter_button")
                ) {
                    Text(
                        text = strings.enterCta,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Morphing expanding pagination pill indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(slides.size) { index ->
                        val selected = pagerState.currentPage == index
                        val pillWidth by animateDpAsState(
                            targetValue = if (selected) 26.dp else 8.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "dot_width_$index"
                        )
                        val pillColor by animateColorAsState(
                            targetValue = if (selected) OnboardingSkyDot else Color.White.copy(alpha = 0.55f),
                            animationSpec = tween(250),
                            label = "dot_color_$index"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(pillWidth)
                                .clip(RoundedCornerShape(50))
                                .background(pillColor)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
