package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke as CanvasStroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.*
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*
import com.example.util.TimeFormatters
import kotlin.math.max

/**
 * Tactile spring press scale modifier for luxury responsive interactions.
 */
@Composable
fun Modifier.luxSpringPress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.968f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "lux_spring_press"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Clean light ice-mist backdrop with subtle living sunlit-pool caustic shimmer
 * matching the modern Lap Flow feed UI across phones and tablets.
 */
@Composable
fun AuroraGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pool_caustics")
    val driftX by infiniteTransition.animateFloat(
        initialValue = 0.74f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "caustic_x"
    )
    val driftY by infiniteTransition.animateFloat(
        initialValue = 0.10f,
        targetValue = 0.19f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "caustic_y"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.065f,
        targetValue = 0.125f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "caustic_alpha"
    )

    Box(
        modifier = modifier
            .background(AquaMidnight)
            .drawBehind {
                val w = size.width
                val h = size.height
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to GlassNavFill,
                        0.30f to AquaMidnight,
                        1.0f to AquaMidnight
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraCyanGlow.copy(alpha = glowAlpha),
                            Color.Transparent
                        ),
                        center = Offset(w * driftX, h * driftY),
                        radius = max(w, h) * 0.52f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraTealGlow.copy(alpha = glowAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.14f, h * (1f - driftY * 1.4f)),
                        radius = max(w, h) * 0.42f
                    )
                )
            },
        content = content
    )
}

/**
 * Crisp pure-white elevated feed card with hairline sky-tinted border and subtle top highlight.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorder: Color? = null,
    shape: Shape = RoundedCornerShape(LocalAdaptiveDimens.current.cardRadius),
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = accentBorder?.copy(alpha = 0.55f) ?: GlassBorderSubtle
    Surface(
        modifier = modifier,
        color = AquaSurface,
        shape = shape,
        shadowElevation = if (elevated) 4.dp else 1.5.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.drawBehind {
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.85f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.08f, 1.dp.toPx()),
                    end = Offset(size.width * 0.92f, 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            },
            content = content
        )
    }
}

/**
 * Animated area sparkline chart matching the clean swim pace / split waveform inside feed cards.
 */
@Composable
fun LapFlowFeedSparkline(
    values: List<Float>,
    minLabel: String,
    maxLabel: String,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF6B93B2)
) {
    val safeValues = if (values.size >= 2) values else listOf(0f, 0f)
    val dimens = LocalAdaptiveDimens.current
    var targetReveal by remember(safeValues) { mutableFloatStateOf(0f) }
    LaunchedEffect(safeValues) {
        targetReveal = 1f
    }
    val revealProgress by animateFloatAsState(
        targetValue = targetReveal,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "sparkline_reveal"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(if (dimens.isTablet) 78.dp else 64.dp)
        ) {
            val w = size.width
            val h = size.height
            val minV = safeValues.minOrNull() ?: 0f
            val maxV = safeValues.maxOrNull() ?: 0f
            val span = maxV - minV
            val isFlat = span <= 0.0001f

            // Subtle horizontal guide lines
            listOf(0.15f, 0.5f, 0.85f).forEach { yFrac ->
                drawLine(
                    color = Color(0xFFE7EEF5),
                    start = Offset(0f, h * yFrac),
                    end = Offset(w, h * yFrac),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val points = safeValues.mapIndexed { idx, v ->
                val x = (idx.toFloat() / (safeValues.size - 1).coerceAtLeast(1)) * w
                val norm = if (isFlat) 0.08f else (v - minV) / span
                val y = h * 0.86f - norm * (h * 0.70f)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, h)
                lineTo(points.first().x, h)
                close()
            }

            clipRect(right = w * revealProgress.coerceIn(0f, 1f)) {
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF9AC5E3).copy(alpha = 0.42f),
                            Color(0xFF9AC5E3).copy(alpha = 0.04f)
                        )
                    )
                )

                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = CanvasStroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            if (!isFlat && revealProgress > 0.92f) {
                val endPt = points.last()
                drawCircle(
                    color = lineColor.copy(alpha = 0.25f),
                    radius = 5.dp.toPx(),
                    center = endPt
                )
                drawCircle(
                    color = lineColor,
                    radius = 2.6.dp.toPx(),
                    center = endPt
                )
            }
        }

        Column(
            modifier = Modifier.height(if (dimens.isTablet) 78.dp else 64.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = maxLabel,
                color = AquaTextMuted,
                style = TabularTimeStyle.copy(fontSize = 10.sp)
            )
            Icon(
                imageVector = Icons.Filled.Waves,
                contentDescription = null,
                tint = AquaTextMuted.copy(alpha = 0.55f),
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = minLabel,
                color = AquaTextMuted,
                style = TabularTimeStyle.copy(fontSize = 10.sp)
            )
        }
    }
}

@Composable
fun EventStatusBadge(status: EventStatus, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val (bg, fg) = when (status) {
        EventStatus.SCHEDULED -> AquaSurfaceHigh.copy(alpha = 0.85f) to AquaTextSecondary
        EventStatus.SEEDING_READY -> AquaBlueContainer.copy(alpha = 0.85f) to AquaElectricBlue
        EventStatus.IN_PROGRESS -> AquaCyanContainer.copy(alpha = 0.92f) to AquaCyan
        EventStatus.OFFICIAL -> AquaEmeraldContainer.copy(alpha = 0.90f) to AquaEmerald
        EventStatus.COMPLETED -> AquaEmeraldContainer.copy(alpha = 0.90f) to AquaEmerald
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (status == EventStatus.IN_PROGRESS) {
                val pulseTransition = rememberInfiniteTransition(label = "live_dot")
                val dotAlpha by pulseTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 0.35f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(850, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "live_dot_alpha"
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(AquaCyan.copy(alpha = dotAlpha))
                )
            }
            Text(
                text = strings.eventStatusBadge(status),
                color = fg,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RecordFlagBadge(level: RecordLevel, isTied: Boolean = false, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val prefix = if (isTied) "=" else if (strings.language == AppLanguage.ARABIC) "جديد " else "NEW "
    Surface(
        modifier = modifier,
        color = AquaGoldContainer.copy(alpha = 0.88f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, AquaGold)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = AquaGold,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "$prefix${level.shortCode}",
                color = AquaGold,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LaneBadge(
    laneNumber: Int,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    val bg = if (isHighlighted) AquaCyan else AquaSurfaceHigh
    val fg = if (isHighlighted) Color.White else AquaTextPrimary
    val border = if (isHighlighted) AquaCyan else GlassBorderHighlight
    Box(
        modifier = modifier
            .size(dimens.laneBadgeSize)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "L$laneNumber",
            color = fg,
            style = TabularTimeStyle.copy(fontSize = dimens.timePillSp * 0.92f, fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
fun PlaceBadge(place: Int?, status: EntryStatus, modifier: Modifier = Modifier) {
    val dimens = LocalAdaptiveDimens.current
    if (status != EntryStatus.ACTIVE) {
        Surface(
            modifier = modifier,
            color = AquaCoralContainer.copy(alpha = 0.85f),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, AquaCoral.copy(alpha = 0.6f))
        ) {
            Text(
                text = status.shortCode,
                color = AquaCoral,
                style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
        return
    }
    if (place == null) {
        Text(
            text = "--",
            color = AquaTextMuted,
            style = TabularTimeStyle.copy(fontSize = dimens.timePillSp * 0.9f),
            modifier = modifier
        )
        return
    }
    val (bg, fg) = when (place) {
        1 -> AquaGoldContainer to AquaGold
        2 -> AquaSurfaceHigh to AquaSilver
        3 -> Color(0xFFFFEDD5) to AquaBronze
        else -> AquaSurfaceElevated to AquaTextSecondary
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = if (place <= 3) 0.55f else 0.3f))
    ) {
        Text(
            text = "#$place",
            color = fg,
            style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize, fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun TimeDisplayPill(
    timeMs: Long?,
    label: String? = null,
    accentColor: Color = AquaCyan,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    Surface(
        modifier = modifier,
        color = AquaSurfaceElevated,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = dimens.spaceSm + 2.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.End
        ) {
            if (label != null) {
                Text(
                    text = label,
                    color = AquaTextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp
                )
            }
            Text(
                text = TimeFormatters.formatSwimTime(timeMs),
                color = if (timeMs != null) accentColor else AquaTextMuted,
                style = TabularTimeStyle.copy(fontSize = dimens.timePillSp, fontWeight = FontWeight.Bold),
                maxLines = 1
            )
        }
    }
}

@Composable
fun OperationalMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color = AquaCyan,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    GlassCard(
        modifier = modifier,
        elevated = true,
        accentBorder = accent.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.metricIconBox)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.10f))
                        )
                    )
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = AquaTextSecondary,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                AnimatedContent(
                    targetState = value,
                    transitionSpec = {
                        (fadeIn(tween(240)) + slideInVertically { it / 2 }) togetherWith
                            (fadeOut(tween(180)) + slideOutVertically { -it / 2 })
                    },
                    label = "kpi_value_roll"
                ) { animatedVal ->
                    Text(
                        text = animatedVal,
                        color = AquaTextPrimary,
                        style = TabularTimeStyle.copy(fontSize = dimens.metricValueSp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
                Text(
                    text = subtitle,
                    color = AquaTextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    actionIcon: ImageVector = Icons.Filled.Add,
    actionTestTag: String = "section_action_btn",
    onAction: (() -> Unit)? = null
) {
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = AquaTextPrimary,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = AquaTextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (onAction != null && actionLabel != null) {
            val interactionSource = remember { MutableInteractionSource() }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = {
                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                    onAction()
                },
                interactionSource = interactionSource,
                modifier = Modifier
                    .luxSpringPress(interactionSource, pressedScale = 0.94f)
                    .minimumInteractiveComponentSize()
                    .testTag(actionTestTag),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = AquaCyanContainer.copy(alpha = 0.85f),
                    contentColor = AquaCyan
                )
            ) {
                Icon(actionIcon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(actionLabel, maxLines = 1)
            }
        }
    }
}

/**
 * Adaptive 2-column or 1-column helper inside LazyColumn/Column based on available width.
 */
@Composable
fun <T> AdaptiveRowPairs(
    itemsList: List<T>,
    columns: Int,
    horizontalSpacing: Dp = LocalAdaptiveDimens.current.spaceSm,
    verticalSpacing: Dp = LocalAdaptiveDimens.current.spaceSm,
    itemContent: @Composable (T, Modifier) -> Unit
) {
    val chunked = itemsList.chunked(columns.coerceAtLeast(1))
    Column(verticalArrangement = Arrangement.spacedBy(verticalSpacing)) {
        chunked.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
            ) {
                rowItems.forEach { entry ->
                    itemContent(entry, Modifier.weight(1f))
                }
                repeat(columns - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun FastLaneResultDialog(
    lane: LaneAssignment,
    competitorName: String,
    clubCode: String,
    seedTimeMs: Long?,
    onDismiss: () -> Unit,
    onSave: (
        resultTimeRaw: String,
        splitsRaw: String,
        reactionRaw: String,
        status: EntryStatus,
        dqCode: String?,
        dqReason: String?
    ) -> Unit
) {
    val dimens = LocalAdaptiveDimens.current
    val strings = LocalAppStrings.current
    var timeText by remember {
        mutableStateOf(
            lane.resultTimeMs?.let { TimeFormatters.formatSwimTime(it) } ?: ""
        )
    }
    var splitsText by remember {
        mutableStateOf(
            lane.splitsMs.joinToString(", ") { TimeFormatters.formatSwimTime(it) }
        )
    }
    var reactionText by remember {
        mutableStateOf(
            lane.reactionTimeMs?.let { String.format(java.util.Locale.US, "%.2f", it / 1000.0) } ?: ""
        )
    }
    var selectedStatus by remember { mutableStateOf(lane.status) }
    var selectedDq by remember { mutableStateOf(DqCode.entries.find { it.code == lane.dqCode } ?: DqCode.SW4_4) }
    var customReason by remember { mutableStateOf(lane.dqReason ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            elevated = true,
            accentBorder = AquaCyan,
            shape = RoundedCornerShape(dimens.heroRadius),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier.padding(dimens.cardPadding + 4.dp),
                verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LaneBadge(laneNumber = lane.laneNumber, isHighlighted = true)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$competitorName ($clubCode)",
                            color = AquaTextPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${strings.seedShortLabel} ${TimeFormatters.formatSwimTime(seedTimeMs)}",
                            color = AquaTextSecondary,
                            style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.close, tint = AquaTextSecondary)
                    }
                }

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(EntryStatus.ACTIVE, EntryStatus.DQ, EntryStatus.NO_SHOW, EntryStatus.SCRATCHED).forEach { st ->
                        val active = selectedStatus == st
                        FilterChip(
                            selected = active,
                            onClick = { selectedStatus = st },
                            label = {
                                Text(
                                    strings.entryStatusShort(st),
                                    style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (st == EntryStatus.ACTIVE) AquaCyanContainer else AquaCoralContainer,
                                selectedLabelColor = if (st == EntryStatus.ACTIVE) AquaCyan else AquaCoral
                            )
                        )
                    }
                }

                if (selectedStatus == EntryStatus.ACTIVE) {
                    Surface(
                        color = AquaSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AquaCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.finalTimeHeader, color = AquaTextMuted, style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = timeText.ifBlank { strings.timeInputPlaceholder },
                                    color = if (timeText.isBlank()) AquaTextMuted else AquaCyan,
                                    style = TabularTimeStyle.copy(fontSize = dimens.timeReadoutSp, fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                                val parsedPreview = TimeFormatters.parseSwimTimeMs(timeText)
                                if (parsedPreview != null) {
                                    Text(
                                        text = "${strings.parsedPrefix} ${TimeFormatters.formatSwimTime(parsedPreview)}",
                                        color = AquaEmerald,
                                        style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { if (timeText.isNotEmpty()) timeText = timeText.dropLast(1) }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace", tint = AquaTextSecondary)
                            }
                        }
                    }

                    val rows = listOf(
                        listOf("1", "2", "3", ":"),
                        listOf("4", "5", "6", "."),
                        listOf("7", "8", "9", "CLR"),
                        listOf("0", "00", "SEED", "NT")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        rows.forEach { rowKeys ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowKeys.forEach { key ->
                                    Surface(
                                        onClick = {
                                            when (key) {
                                                "CLR" -> timeText = ""
                                                "NT" -> timeText = "NT"
                                                "SEED" -> timeText = seedTimeMs?.let { TimeFormatters.formatSwimTime(it) } ?: "NT"
                                                else -> {
                                                    if (timeText == "NT") timeText = ""
                                                    timeText += key
                                                }
                                            }
                                        },
                                        color = AquaSurfaceElevated.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, GlassBorderSubtle),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(dimens.keypadButtonHeight)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = key,
                                                color = if (key == "SEED" || key == "CLR") AquaCyan else AquaTextPrimary,
                                                style = TabularTimeStyle.copy(fontSize = dimens.timePillSp, fontWeight = FontWeight.SemiBold)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = splitsText,
                            onValueChange = { splitsText = it },
                            label = { Text(strings.splitsInputLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1.7f)
                        )
                        OutlinedTextField(
                            value = reactionText,
                            onValueChange = { reactionText = it },
                            label = { Text(strings.rtInputLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (selectedStatus == EntryStatus.DQ) {
                    Text(strings.selectDqTitle, color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DqCode.entries.take(6).forEach { code ->
                            val isSelected = selectedDq == code
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) AquaCoralContainer else AquaSurfaceElevated.copy(alpha = 0.85f))
                                    .border(
                                        1.dp,
                                        if (isSelected) AquaCoral else GlassBorderSubtle,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedDq = code }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = code.code,
                                    color = if (isSelected) AquaCoral else AquaCyan,
                                    style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.width(68.dp)
                                )
                                Text(
                                    text = strings.dqDescription(code),
                                    color = AquaTextPrimary,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = customReason,
                        onValueChange = { customReason = it },
                        label = { Text(strings.refereeNoteLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(strings.cancel)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSave(
                                timeText,
                                splitsText,
                                reactionText,
                                selectedStatus,
                                if (selectedStatus == EntryStatus.DQ) selectedDq.code else null,
                                if (selectedStatus == EntryStatus.DQ) customReason.ifBlank { strings.dqDescription(selectedDq) } else null
                            )
                        },
                        modifier = Modifier.testTag("save_lane_result_button")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.saveResultBtn)
                    }
                }
            }
        }
    }
}
