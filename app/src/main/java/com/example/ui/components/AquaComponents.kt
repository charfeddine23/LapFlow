package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.*
import com.example.ui.theme.*
import com.example.util.TimeFormatters
import kotlin.math.max

/**
 * Full-bleed responsive Aurora gradient backdrop using DrawScope dimensions
 * so the aurora glow proportions remain balanced across phones, foldables, and tablets.
 */
@Composable
fun AuroraGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(AquaMidnight)
            .drawBehind {
                val w = size.width
                val h = size.height
                val baseRadius = max(w, h)

                // Top-left cyan-teal poolside aurora
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraCyanGlow.copy(alpha = 0.17f),
                            AuroraTealGlow.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.14f, h * 0.08f),
                        radius = baseRadius * 0.65f
                    )
                )

                // Mid-right electric blue & indigo aurora ribbon
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraBlueGlow.copy(alpha = 0.18f),
                            AuroraIndigoGlow.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.88f, h * 0.34f),
                        radius = baseRadius * 0.70f
                    )
                )

                // Lower-left subtle emerald-cyan ambient glow
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraTealGlow.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.22f, h * 0.88f),
                        radius = baseRadius * 0.58f
                    )
                )
            },
        content = content
    )
}

/**
 * Frosted glassmorphism container with translucent backdrop, subtle inner highlight,
 * and gradient specular border that scales cleanly across all screen resolutions.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorder: Color? = null,
    shape: Shape = RoundedCornerShape(LocalAdaptiveDimens.current.cardRadius),
    content: @Composable ColumnScope.() -> Unit
) {
    val fill = if (elevated) GlassSurfaceElevatedFill else GlassSurfaceFill
    val borderBrush = if (accentBorder != null) {
        Brush.linearGradient(
            listOf(
                accentBorder.copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.14f),
                accentBorder.copy(alpha = 0.35f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                GlassBorderHighlight,
                GlassBorderSubtle,
                AuroraBlueGlow.copy(alpha = 0.22f)
            )
        )
    }

    Surface(
        modifier = modifier,
        color = fill,
        shape = shape,
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Column(content = content)
    }
}

@Composable
fun EventStatusBadge(status: EventStatus, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when (status) {
        EventStatus.SCHEDULED -> Triple(AquaSurfaceHigh.copy(alpha = 0.85f), AquaTextSecondary, "SCHEDULED")
        EventStatus.SEEDING_READY -> Triple(AquaBlueContainer.copy(alpha = 0.85f), AquaElectricBlue, "SEEDED")
        EventStatus.IN_PROGRESS -> Triple(AquaCyanContainer.copy(alpha = 0.90f), AquaCyan, "IN POOL")
        EventStatus.OFFICIAL -> Triple(AquaEmeraldContainer.copy(alpha = 0.90f), AquaEmerald, "OFFICIAL")
        EventStatus.COMPLETED -> Triple(AquaEmeraldContainer.copy(alpha = 0.90f), AquaEmerald, "DONE")
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun RecordFlagBadge(level: RecordLevel, isTied: Boolean = false, modifier: Modifier = Modifier) {
    val prefix = if (isTied) "=" else "NEW "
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
    val bg = if (isHighlighted) AquaCyan else AquaSurfaceHigh.copy(alpha = 0.85f)
    val fg = if (isHighlighted) AquaMidnight else AquaTextPrimary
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
        1 -> AquaGoldContainer.copy(alpha = 0.88f) to AquaGold
        2 -> AquaSurfaceHigh.copy(alpha = 0.88f) to AquaSilver
        3 -> Color(0xCC451A03) to AquaBronze
        else -> AquaSurface.copy(alpha = 0.85f) to AquaTextSecondary
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = if (place <= 3) 0.7f else 0.35f))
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
        color = AquaMidnight.copy(alpha = 0.78f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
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
                Text(
                    text = value,
                    color = AquaTextPrimary,
                    style = TabularTimeStyle.copy(fontSize = dimens.metricValueSp, fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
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
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onAction,
                modifier = Modifier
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
            lane.reactionTimeMs?.let { String.format(java.util.Locale.US, "%.2f", it / 1000.0) } ?: "0.65"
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
                            text = "Seed: ${TimeFormatters.formatSwimTime(seedTimeMs)}",
                            color = AquaTextSecondary,
                            style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = AquaTextSecondary)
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
                            label = { Text(st.shortCode, style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (st == EntryStatus.ACTIVE) AquaCyanContainer else AquaCoralContainer,
                                selectedLabelColor = if (st == EntryStatus.ACTIVE) AquaCyan else AquaCoral
                            )
                        )
                    }
                }

                if (selectedStatus == EntryStatus.ACTIVE) {
                    Surface(
                        color = AquaMidnight.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AquaCyan.copy(alpha = 0.6f)),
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
                                Text("FINAL TIME", color = AquaTextMuted, style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = timeText.ifBlank { "mm:ss.cc or digits" },
                                    color = if (timeText.isBlank()) AquaTextMuted else AquaCyan,
                                    style = TabularTimeStyle.copy(fontSize = dimens.timeReadoutSp, fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                                val parsedPreview = TimeFormatters.parseSwimTimeMs(timeText)
                                if (parsedPreview != null) {
                                    Text(
                                        text = "Parsed -> ${TimeFormatters.formatSwimTime(parsedPreview)}",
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
                            label = { Text("Splits (e.g. 26.10, 54.32)") },
                            singleLine = true,
                            modifier = Modifier.weight(1.7f)
                        )
                        OutlinedTextField(
                            value = reactionText,
                            onValueChange = { reactionText = it },
                            label = { Text("RT (s)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (selectedStatus == EntryStatus.DQ) {
                    Text("Select DQ Code (FINA / World Aquatics):", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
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
                                    text = code.description,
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
                        label = { Text("Referee Note (optional)") },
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
                        Text("Cancel")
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
                                if (selectedStatus == EntryStatus.DQ) customReason.ifBlank { selectedDq.description } else null
                            )
                        },
                        modifier = Modifier.testTag("save_lane_result_button")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Result")
                    }
                }
            }
        }
    }
}
