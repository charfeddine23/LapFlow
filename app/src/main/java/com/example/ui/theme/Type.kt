package com.example.ui.theme

import androidx.annotation.DimenRes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

val TabularTimeStyle = TextStyle(
    fontFamily = JetBrainsMonoFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum"
)

@Immutable
data class AdaptiveDimens(
    val spaceXs: Dp = 4.dp,
    val spaceSm: Dp = 8.dp,
    val spaceMd: Dp = 12.dp,
    val spaceLg: Dp = 16.dp,
    val spaceXl: Dp = 20.dp,
    val screenPadding: Dp = 14.dp,
    val cardPadding: Dp = 12.dp,
    val cardRadius: Dp = 14.dp,
    val heroRadius: Dp = 18.dp,
    val laneBadgeSize: Dp = 34.dp,
    val metricIconBox: Dp = 38.dp,
    val keypadButtonHeight: Dp = 44.dp,
    val metricValueSp: TextUnit = 19.sp,
    val timePillSp: TextUnit = 14.sp,
    val timeReadoutSp: TextUnit = 22.sp
) {
    val isTablet: Boolean get() = screenPadding >= 20.dp
}

val LocalAdaptiveDimens = compositionLocalOf { AdaptiveDimens() }

/**
 * Resolves an sp dimen resource into a font-scale-aware Compose TextUnit (sp)
 * without double-scaling when system fontScale != 1f.
 */
@Composable
fun scaledSp(@DimenRes id: Int): TextUnit {
    val context = LocalContext.current
    val density = LocalDensity.current
    val px = context.resources.getDimension(id)
    val divisor = (density.density * density.fontScale).coerceAtLeast(0.5f)
    return (px / divisor).sp
}

@Composable
fun rememberAdaptiveDimens(): AdaptiveDimens {
    val spaceXs = dimensionResource(R.dimen.space_xs)
    val spaceSm = dimensionResource(R.dimen.space_sm)
    val spaceMd = dimensionResource(R.dimen.space_md)
    val spaceLg = dimensionResource(R.dimen.space_lg)
    val spaceXl = dimensionResource(R.dimen.space_xl)
    val screenPadding = dimensionResource(R.dimen.screen_padding)
    val cardPadding = dimensionResource(R.dimen.card_padding)
    val cardRadius = dimensionResource(R.dimen.card_radius)
    val heroRadius = dimensionResource(R.dimen.hero_radius)
    val laneBadgeSize = dimensionResource(R.dimen.lane_badge_size)
    val metricIconBox = dimensionResource(R.dimen.metric_icon_box)
    val keypadButtonHeight = dimensionResource(R.dimen.keypad_button_height)
    val metricValueSp = scaledSp(R.dimen.text_metric_value)
    val timePillSp = scaledSp(R.dimen.text_time_pill)
    val timeReadoutSp = scaledSp(R.dimen.text_time_readout)

    return remember(
        spaceXs, spaceSm, spaceMd, spaceLg, spaceXl,
        screenPadding, cardPadding, cardRadius, heroRadius,
        laneBadgeSize, metricIconBox, keypadButtonHeight,
        metricValueSp, timePillSp, timeReadoutSp
    ) {
        AdaptiveDimens(
            spaceXs = spaceXs,
            spaceSm = spaceSm,
            spaceMd = spaceMd,
            spaceLg = spaceLg,
            spaceXl = spaceXl,
            screenPadding = screenPadding,
            cardPadding = cardPadding,
            cardRadius = cardRadius,
            heroRadius = heroRadius,
            laneBadgeSize = laneBadgeSize,
            metricIconBox = metricIconBox,
            keypadButtonHeight = keypadButtonHeight,
            metricValueSp = metricValueSp,
            timePillSp = timePillSp,
            timeReadoutSp = timeReadoutSp
        )
    }
}

@Composable
fun rememberAquaTypography(): Typography {
    val displaySm = scaledSp(R.dimen.text_display_sm)
    val headlineMd = scaledSp(R.dimen.text_headline_md)
    val headlineSm = scaledSp(R.dimen.text_headline_sm)
    val titleLg = scaledSp(R.dimen.text_title_lg)
    val titleMd = scaledSp(R.dimen.text_title_md)
    val titleSm = scaledSp(R.dimen.text_title_sm)
    val bodyLg = scaledSp(R.dimen.text_body_lg)
    val bodyMd = scaledSp(R.dimen.text_body_md)
    val bodySm = scaledSp(R.dimen.text_body_sm)
    val labelLg = scaledSp(R.dimen.text_label_lg)
    val labelMd = scaledSp(R.dimen.text_label_md)
    val labelSm = scaledSp(R.dimen.text_label_sm)

    return remember(
        displaySm, headlineMd, headlineSm, titleLg, titleMd, titleSm,
        bodyLg, bodyMd, bodySm, labelLg, labelMd, labelSm
    ) {
        Typography(
            displaySmall = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = displaySm,
                lineHeight = displaySm * 1.2f,
                letterSpacing = (-0.5).sp
            ),
            headlineMedium = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = headlineMd,
                lineHeight = headlineMd * 1.25f,
                letterSpacing = (-0.25).sp
            ),
            headlineSmall = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = headlineSm,
                lineHeight = headlineSm * 1.28f
            ),
            titleLarge = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = titleLg,
                lineHeight = titleLg * 1.28f
            ),
            titleMedium = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = titleMd,
                lineHeight = titleMd * 1.32f
            ),
            titleSmall = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = titleSm,
                lineHeight = titleSm * 1.32f
            ),
            bodyLarge = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = bodyLg,
                lineHeight = bodyLg * 1.38f
            ),
            bodyMedium = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = bodyMd,
                lineHeight = bodyMd * 1.38f
            ),
            bodySmall = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = bodySm,
                lineHeight = bodySm * 1.35f
            ),
            labelLarge = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = labelLg,
                lineHeight = labelLg * 1.32f,
                letterSpacing = 0.2.sp
            ),
            labelMedium = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelMd,
                lineHeight = labelMd * 1.32f,
                letterSpacing = 0.35.sp
            ),
            labelSmall = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelSm,
                lineHeight = labelSm * 1.32f,
                letterSpacing = 0.35.sp
            )
        )
    }
}
