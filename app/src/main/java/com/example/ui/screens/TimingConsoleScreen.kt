package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.TimeFormatters
import com.example.viewmodel.MeetUiState
import com.example.viewmodel.MeetViewModel

@Composable
fun TimingConsoleScreen(
    uiState: MeetUiState,
    viewModel: MeetViewModel,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    val ws = uiState.workspace
    val selectedEvent = uiState.selectedEvent
    val clubsById = remember(ws.clubs) { ws.clubs.associateBy { it.id } }
    val swimmersById = remember(ws.swimmers) { ws.swimmers.associateBy { it.id } }
    val entriesById = remember(ws.entries) { ws.entries.associateBy { it.id } }

    var activeLaneEdit by remember { mutableStateOf<Pair<Heat, LaneAssignment>?>(null) }
    var showImportFeedDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTwoPane = maxWidth >= 840.dp
        val laneColumns = if (maxWidth >= 660.dp) 2 else 1

        Row(modifier = Modifier.fillMaxSize()) {
            if (isTwoPane) {
                GlassCard(
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                ) {
                    Text(
                        text = "Timing Events",
                        color = AquaCyan,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(dimens.spaceMd)
                    )
                    HorizontalDivider(color = GlassBorderSubtle)
                    LazyColumn(
                        contentPadding = PaddingValues(dimens.spaceSm),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(ws.events.sortedBy { it.eventNumber }, key = { it.id }) { ev ->
                            val isSelected = ev.id == selectedEvent?.id
                            Surface(
                                onClick = { viewModel.selectEvent(ev.id) },
                                color = if (isSelected) AquaCyanContainer.copy(alpha = 0.85f) else AquaSurface.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isSelected) AquaCyan else GlassBorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "E${ev.eventNumber}",
                                            color = if (isSelected) AquaCyan else AquaTextSecondary,
                                            style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize, fontWeight = FontWeight.Bold)
                                        )
                                        EventStatusBadge(ev.status)
                                    }
                                    Text(
                                        text = ev.title,
                                        color = AquaTextPrimary,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                if (!isTwoPane) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = dimens.screenPadding, vertical = dimens.spaceSm),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GlassNavFill)
                    ) {
                        items(ws.events.sortedBy { it.eventNumber }, key = { it.id }) { ev ->
                            val isSelected = ev.id == selectedEvent?.id
                            Surface(
                                onClick = { viewModel.selectEvent(ev.id) },
                                color = if (isSelected) AquaCyanContainer else AquaSurfaceElevated.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isSelected) AquaCyan else GlassBorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "E${ev.eventNumber}",
                                        color = if (isSelected) AquaCyan else AquaTextSecondary,
                                        style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize, fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${ev.distanceMeters} ${ev.stroke.shortCode}",
                                        color = AquaTextPrimary,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = GlassBorderSubtle)
                }

                if (selectedEvent == null) {
                    Box(modifier = Modifier.fillMaxSize().padding(dimens.screenPadding), contentAlignment = Alignment.Center) {
                        EmptyOperationalState(Icons.Filled.Timer, "Select or create an event to open the timing console.")
                    }
                    return@Column
                }

                val currentHeat = selectedEvent.heats.find { it.id == uiState.selectedHeatId }
                    ?: selectedEvent.heats.firstOrNull()

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(dimens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)
                ) {
                    // Timing Console Header & Actions
                    item {
                        GlassCard(
                            elevated = true,
                            accentBorder = AquaCyan.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "E${selectedEvent.eventNumber}: ${selectedEvent.title}",
                                            color = AquaTextPrimary,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            text = "Tap any lane to enter final time, splits, reaction time or DQ",
                                            color = AquaTextSecondary,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    EventStatusBadge(status = selectedEvent.status)
                                }

                                if (selectedEvent.heats.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(selectedEvent.heats, key = { it.id }) { heat ->
                                            val isCurrent = heat.id == currentHeat?.id
                                            FilterChip(
                                                selected = isCurrent,
                                                onClick = { viewModel.selectHeat(heat.id) },
                                                label = {
                                                    Text("${heat.roundType.shortCode} H${heat.heatNumber}")
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = AquaCyanContainer,
                                                    selectedLabelColor = AquaCyan
                                                )
                                            )
                                        }
                                    }
                                }

                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (currentHeat != null) {
                                        FilledTonalButton(
                                            onClick = {
                                                viewModel.simulateElectronicTimingForHeat(selectedEvent.id, currentHeat.id)
                                            },
                                            modifier = Modifier.testTag("simulate_timing_feed_button"),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = AquaBlueContainer.copy(alpha = 0.88f),
                                                contentColor = AquaElectricBlue
                                            )
                                        ) {
                                            Icon(Icons.Filled.Sensors, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Sim Touchpads", maxLines = 1)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { showImportFeedDialog = true },
                                        modifier = Modifier.testTag("import_timing_payload_button")
                                    ) {
                                        Icon(Icons.Filled.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Feed/CSV", maxLines = 1)
                                    }
                                    Button(
                                        onClick = { viewModel.markEventOfficial(selectedEvent.id) },
                                        enabled = selectedEvent.heats.isNotEmpty(),
                                        modifier = Modifier.testTag("mark_official_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AquaEmerald,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Official", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    if (currentHeat == null) {
                        item {
                            EmptyOperationalState(
                                icon = Icons.Filled.FormatListNumbered,
                                message = "This event has no seeded heats yet. Seed the event in the Seeding tab first."
                            )
                        }
                    } else {
                        val laneRows = currentHeat.lanes.sortedBy { it.laneNumber }.chunked(laneColumns)
                        items(laneRows, key = { row -> row.joinToString("_") { "${currentHeat.id}_${it.laneNumber}" } }) { rowLanes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                            ) {
                                rowLanes.forEach { lane ->
                                    val entry = entriesById[lane.entryId]
                                    val clubCode = entry?.let { clubsById[it.clubId]?.code } ?: "---"
                                    val name = when {
                                        entry == null -> "Empty"
                                        selectedEvent.isRelay -> entry.relayName ?: "$clubCode Relay"
                                        else -> swimmersById[entry.swimmerId]?.fullName ?: "Unknown"
                                    }
                                    val hasRecord = lane.brokenRecords.isNotEmpty() || lane.tiedRecords.isNotEmpty()
                                    val accent = when {
                                        hasRecord -> AquaGold
                                        lane.status != EntryStatus.ACTIVE -> AquaCoral
                                        lane.resultTimeMs != null -> AquaCyan
                                        else -> null
                                    }

                                    GlassCard(
                                        accentBorder = accent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(dimens.cardRadius))
                                            .clickable { activeLaneEdit = currentHeat to lane }
                                            .testTag("timing_lane_${lane.laneNumber}")
                                    ) {
                                        Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                                            ) {
                                                LaneBadge(laneNumber = lane.laneNumber, isHighlighted = lane.place == 1)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = name,
                                                            color = AquaTextPrimary,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        Text(
                                                            text = clubCode,
                                                            color = AquaElectricBlue,
                                                            style = TabularTimeStyle.copy(
                                                                fontSize = MaterialTheme.typography.labelSmall.fontSize,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        )
                                                        if (entry?.isExhibition == true) {
                                                            Text("EXH", color = AquaGold, style = MaterialTheme.typography.labelSmall)
                                                        }
                                                    }
                                                    val seedStr = TimeFormatters.formatSwimTime(entry?.effectiveSeedTimeMs)
                                                    val rtStr = lane.reactionTimeMs?.let {
                                                        String.format(java.util.Locale.US, "RT +%.2fs", it / 1000.0)
                                                    } ?: "RT --"
                                                    Text(
                                                        text = "Seed: $seedStr • $rtStr",
                                                        color = AquaTextMuted,
                                                        style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
                                                        maxLines = 1
                                                    )
                                                }
                                                PlaceBadge(place = lane.place, status = lane.status)
                                                TimeDisplayPill(
                                                    timeMs = if (lane.status == EntryStatus.ACTIVE) lane.resultTimeMs else null,
                                                    label = if (lane.status == EntryStatus.ACTIVE) "FINAL" else lane.status.shortCode,
                                                    accentColor = when {
                                                        hasRecord -> AquaGold
                                                        lane.status != EntryStatus.ACTIVE -> AquaCoral
                                                        lane.resultTimeMs != null -> AquaCyan
                                                        else -> AquaTextMuted
                                                    }
                                                )
                                            }

                                            if (lane.splitsMs.isNotEmpty() || hasRecord || !lane.dqCode.isNullOrBlank()) {
                                                @OptIn(ExperimentalLayoutApi::class)
                                                FlowRow(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    lane.brokenRecords.forEach { recLevel ->
                                                        RecordFlagBadge(level = recLevel, isTied = false)
                                                    }
                                                    lane.tiedRecords.forEach { recLevel ->
                                                        RecordFlagBadge(level = recLevel, isTied = true)
                                                    }
                                                    if (!lane.dqCode.isNullOrBlank()) {
                                                        Text(
                                                            text = "${lane.dqCode}: ${lane.dqReason ?: ""}",
                                                            color = AquaCoral,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    } else if (lane.splitsMs.isNotEmpty()) {
                                                        Text(
                                                            text = "Splits: ${lane.splitsMs.joinToString(" / ") { TimeFormatters.formatSwimTime(it) }}",
                                                            color = AquaTextSecondary,
                                                            style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                repeat(laneColumns - rowLanes.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Electronic Timing Feed Log
                    if (ws.lastTimingFeedLog.isNotEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Timing Feed & Control Log", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
                                    ws.lastTimingFeedLog.take(5).forEach { logLine ->
                                        Text(
                                            text = logLine,
                                            color = AquaTextMuted,
                                            style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeLaneEdit?.let { (heat, lane) ->
        val entry = entriesById[lane.entryId]
        val clubCode = entry?.let { clubsById[it.clubId]?.code } ?: "---"
        val name = when {
            entry == null -> "Lane ${lane.laneNumber}"
            selectedEvent?.isRelay == true -> entry.relayName ?: "$clubCode Relay"
            else -> swimmersById[entry.swimmerId]?.fullName ?: "Swimmer"
        }
        FastLaneResultDialog(
            lane = lane,
            competitorName = name,
            clubCode = clubCode,
            seedTimeMs = entry?.effectiveSeedTimeMs,
            onDismiss = { activeLaneEdit = null },
            onSave = { timeRaw, splitsRaw, reactionRaw, status, dqCode, dqReason ->
                viewModel.updateLaneResult(
                    eventId = selectedEvent!!.id,
                    heatId = heat.id,
                    laneNumber = lane.laneNumber,
                    resultTimeRaw = timeRaw,
                    splitsRaw = splitsRaw,
                    reactionRaw = reactionRaw,
                    status = status,
                    dqCode = dqCode,
                    dqReason = dqReason
                )
                activeLaneEdit = null
            }
        )
    }

    if (showImportFeedDialog && selectedEvent != null) {
        ImportTimingFeedDialog(
            defaultEventNumber = selectedEvent.eventNumber,
            onDismiss = { showImportFeedDialog = false },
            onIngest = { payload ->
                viewModel.applyTimingPayload(payload)
                showImportFeedDialog = false
            }
        )
    }
}

@Composable
private fun ImportTimingFeedDialog(
    defaultEventNumber: Int,
    onDismiss: () -> Unit,
    onIngest: (String) -> Unit
) {
    var payload by remember {
        mutableStateOf(
            "TIMING|SOURCE=ALGE_TIMY|EVENT=$defaultEventNumber|HEAT=1|L4=1:05.42(30.88,1:05.42)|RT4=0.61|L5=1:06.10(31.20,1:06.10)|RT5=0.64"
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ingest Electronic Timing Feed", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Paste Omega/ALGE/Colorado packet or CSV rows (event,heat,lane,time,splits,status,dqCode)",
                    color = AquaTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = payload,
                    onValueChange = { payload = it },
                    minLines = 4,
                    maxLines = 8,
                    textStyle = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onIngest(payload) }) { Text("Parse & Apply") }
                }
            }
        }
    }
}
