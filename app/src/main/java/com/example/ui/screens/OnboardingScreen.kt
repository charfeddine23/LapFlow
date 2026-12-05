package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.OnboardingSkyDot
import kotlinx.coroutines.launch

private data class OnboardingSlide(
    val icon: ImageVector,
    val title: String,
    val subtitle: String
)

private val onboardingSlides = listOf(
    OnboardingSlide(
        icon = Icons.Outlined.Timer,
        title = "Organize",
        subtitle = "Run heats, seeding, and poolside timing across SCM 25m, LCM 50m, and SCY courses with instant official results."
    ),
    OnboardingSlide(
        icon = Icons.Outlined.EmojiEvents,
        title = "Track",
        subtitle = "Monitor split times, club standings, and broken meet or national records live from deck to control room."
    ),
    OnboardingSlide(
        icon = Icons.Outlined.Flag,
        title = "Conquer",
        subtitle = "Manage every swim meet, start list, and electronic timing feed smoothly so every race hits its best."
    )
)

@Composable
fun OnboardingScreen(
    onEnterApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    val pagerState = rememberPagerState(initialPage = 2, pageCount = { onboardingSlides.size })
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed poolside swimmer action photo
        Image(
            painter = painterResource(id = R.drawable.img_onboarding_swimmer_1796483033495),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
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
                        1.0f to Color(0xF0030B14)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(if (dimens.isTablet) 42.dp else 28.dp))

            // Sporty slanted white brand logo matching reference placement
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(4.dp)
                        .background(Color.White, RoundedCornerShape(2.dp))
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
                    val slide = onboardingSlides[page]
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = slide.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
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

                // Pure white full-width pill CTA button matching reference screenshot
                Button(
                    onClick = onEnterApp,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0F172A)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_enter_button")
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_enter_cta),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // 3 interactive pagination dots matching reference screenshot
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(onboardingSlides.size) { index ->
                        val selected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (selected) 9.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) OnboardingSkyDot else Color.White.copy(alpha = 0.65f)
                                )
                                .clickable {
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
