package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.engine.ReportGenerator
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.i18n.*
import com.example.ui.theme.*
import com.example.util.TimeFormatters
import com.example.viewmodel.MeetUiState
import com.example.viewmodel.MeetViewModel

private enum class SeedingTab {
    HEAT_SHEET,
    ENTRIES;

    fun label(strings: AppStrings): String = when (this) {
        HEAT_SHEET -> strings.seedingTabHeatSheet
        ENTRIES -> strings.seedingTabEntries
    }
}

@Composable
fun EventsSeedingScreen(
    uiState: MeetUiState,
    viewModel: MeetViewModel,
    onGoToTiming: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    val strings = LocalAppStrings.current
    val isAr = strings.language == AppLanguage.ARABIC
    val context = LocalContext.current
    val ws = uiState.workspace
    val selectedEvent = uiState.selectedEvent
    val clubsById = remember(ws.clubs) { ws.clubs.associateBy { it.id } }
    val swimmersById = remember(ws.swimmers) { ws.swimmers.associateBy { it.id } }
    val entriesById = remember(ws.entries) { ws.entries.associateBy { it.id } }

    var activeTab by remember { mutableStateOf(SeedingTab.HEAT_SHEET) }
    var selectedStrategy by remember(ws.meet.seedingStrategy) { mutableStateOf(ws.meet.seedingStrategy) }
    var swapSource by remember(selectedEvent?.id) { mutableStateOf<Pair<String, Int>?>(null) }

    var showAddEntryDialog by remember { mutableStateOf(false) }
    var editingRelayEntry by remember { mutableStateOf<SwimEntry?>(null) }
    var editingSeedEntry by remember { mutableStateOf<SwimEntry?>(null) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTwoPane = maxWidth >= 840.dp
        val laneColumns = if (maxWidth >= 640.dp) 2 else 1

        Row(modifier = Modifier.fillMaxSize()) {
            // Left Pane Event List on Tablets (Expanded)
            if (isTwoPane) {
                GlassCard(
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier
                        .width(270.dp)
                        .fillMaxHeight()
                ) {
                    Text(
                        text = strings.meetEventsTitle,
                        color = AquaCyan,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = dimens.spaceMd, vertical = dimens.spaceMd)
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
                                            text = if (isAr) "سباق ${ev.eventNumber}" else "Event ${ev.eventNumber}",
                                            color = if (isSelected) AquaCyan else AquaTextSecondary,
                                            style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize, fontWeight = FontWeight.Bold)
                                        )
                                        EventStatusBadge(ev.status)
                                    }
                                    Text(
                                        text = strings.eventTitle(ev),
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
                // Horizontal Event Strip on Compact/Medium screens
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
                                        text = if (isAr) "س${ev.eventNumber}" else "E${ev.eventNumber}",
                                        color = if (isSelected) AquaCyan else AquaTextSecondary,
                                        style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize, fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${ev.distanceMeters} ${strings.strokeShort(ev.stroke)} ${strings.genderLabel(ev.gender)}",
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
                        EmptyOperationalState(Icons.Filled.Pool, strings.noEventsAvailable)
                    }
                    return@Column
                }

                val eventEntries = ws.entries.filter { it.eventId == selectedEvent.id }
                val activeEntryCount = eventEntries.count { it.status == EntryStatus.ACTIVE }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(dimens.screenPadding),
                    verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)
                ) {
                    // Selected Event Summary Header
                    item {
                        GlassCard(
                            elevated = true,
                            accentBorder = AquaCyan.copy(alpha = 0.45f),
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
                                            text = if (isAr) "سباق ${selectedEvent.eventNumber}: ${strings.eventTitle(selectedEvent)}" else "Event ${selectedEvent.eventNumber}: ${selectedEvent.title}",
                                            color = AquaTextPrimary,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        val summary = if (isAr) {
                                            "${strings.heatFormatLabel(selectedEvent.heatFormat)} • $activeEntryCount مشاركة نشطة (${eventEntries.size}) • ${selectedEvent.heats.size} ${strings.heatsWord}"
                                        } else {
                                            "${selectedEvent.heatFormat.label} • $activeEntryCount active entries (${eventEntries.size} total) • ${selectedEvent.heats.size} heats"
                                        }
                                        Text(
                                            text = summary,
                                            color = AquaTextSecondary,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    EventStatusBadge(status = selectedEvent.status)
                                }

                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SeedingTab.entries.forEach { tab ->
                                        FilterChip(
                                            selected = activeTab == tab,
                                            onClick = { activeTab = tab },
                                            label = { Text(tab.label(strings)) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AquaCyanContainer,
                                                selectedLabelColor = AquaCyan
                                            )
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = { onGoToTiming(selectedEvent.id) },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = AquaCyanContainer.copy(alpha = 0.85f),
                                            contentColor = AquaCyan
                                        )
                                    ) {
                                        Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.navTiming)
                                    }
                                }
                            }
                        }
                    }

                    if (activeTab == SeedingTab.HEAT_SHEET) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
                                    Text(strings.seedingEngineTitle, color = AquaTextPrimary, style = MaterialTheme.typography.titleMedium)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(SeedingStrategy.entries) { strat ->
                                            FilterChip(
                                                selected = selectedStrategy == strat,
                                                onClick = { selectedStrategy = strat },
                                                label = { Text(strings.seedingStrategyLabel(strat)) }
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                swapSource = null
                                                viewModel.seedEvent(selectedEvent.id, selectedStrategy)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("auto_seed_button")
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                if (selectedEvent.heats.isEmpty()) strings.autoSeedBtn else strings.reSeedBtn,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val txt = ReportGenerator.generateHeatSheetText(ws, selectedEvent)
                                                ReportGenerator.printReportHtml(context, "Start List E${selectedEvent.eventNumber}", txt)
                                            }
                                        ) {
                                            Icon(Icons.Filled.Print, contentDescription = strings.print, modifier = Modifier.size(18.dp))
                                        }
                                    }

                                    if (selectedEvent.heatFormat != HeatFormat.TIMED_FINALS &&
                                        selectedEvent.heats.any { it.roundType == FinalRoundType.PRELIMS && it.lanes.any { l -> l.resultTimeMs != null } }
                                    ) {
                                        FilledTonalButton(
                                            onClick = { viewModel.generateFinalsFromPrelims(selectedEvent.id) },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = AquaGoldContainer.copy(alpha = 0.85f),
                                                contentColor = AquaGold
                                            )
                                        ) {
                                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(strings.generateFinalsBtn)
                                        }
                                    }

                                    if (swapSource != null) {
                                        Surface(
                                            color = AquaCyanContainer.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${strings.tapOtherLaneSwap} (#${swapSource!!.second})",
                                                    color = AquaCyan,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                TextButton(onClick = { swapSource = null }) {
                                                    Text(strings.cancel)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedEvent.heats.isEmpty()) {
                            item {
                                EmptyOperationalState(
                                    icon = Icons.Filled.FormatListNumbered,
                                    message = strings.notSeededYet
                                )
                            }
                        } else {
                            items(selectedEvent.heats, key = { it.id }) { heat ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isAr) "${strings.roundLabel(heat.roundType)} • تصفية ${heat.heatNumber}" else "${heat.roundType.label} • Heat ${heat.heatNumber}",
                                                color = AquaCyan,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "${heat.lanes.size} ${strings.tapToSwapHint}",
                                                color = AquaTextMuted,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }

                                        AdaptiveRowPairs(
                                            itemsList = heat.lanes.sortedBy { it.laneNumber },
                                            columns = laneColumns
                                        ) { lane, cellModifier ->
                                            val entry = entriesById[lane.entryId]
                                            val clubCode = entry?.let { clubsById[it.clubId]?.code } ?: "---"
                                            val name = when {
                                                entry == null -> strings.emptyLane
                                                selectedEvent.isRelay -> entry.relayName ?: "$clubCode"
                                                else -> swimmersById[entry.swimmerId]?.fullName ?: "---"
                                            }
                                            val isSwapSelected = swapSource?.first == heat.id && swapSource?.second == lane.laneNumber

                                            Row(
                                                modifier = cellModifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        if (isSwapSelected) AquaCyanContainer.copy(alpha = 0.85f)
                                                        else AquaSurfaceElevated.copy(alpha = 0.65f)
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSwapSelected) AquaCyan else GlassBorderSubtle,
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable {
                                                        val current = swapSource
                                                        if (current == null) {
                                                            swapSource = heat.id to lane.laneNumber
                                                        } else {
                                                            viewModel.swapLanes(
                                                                selectedEvent.id,
                                                                current.first,
                                                                current.second,
                                                                heat.id,
                                                                lane.laneNumber
                                                            )
                                                            swapSource = null
                                                        }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                LaneBadge(laneNumber = lane.laneNumber, isHighlighted = isSwapSelected)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                                    if (selectedEvent.isRelay && entry != null && entry.relayLegSwimmerIds.isNotEmpty()) {
                                                        val legText = entry.relayLegSwimmerIds.mapIndexed { idx, sId ->
                                                            "${idx + 1}.${swimmersById[sId]?.lastName ?: "?"}"
                                                        }.joinToString("  ")
                                                        Text(legText, color = AquaTextMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                }
                                                TimeDisplayPill(
                                                    timeMs = entry?.effectiveSeedTimeMs,
                                                    label = strings.seedShortLabel.trimEnd(':'),
                                                    accentColor = AquaTextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Entries & Relay Lineups Tab
                        item {
                            SectionHeaderRow(
                                title = "${strings.eventEntriesTitle} (${eventEntries.size})",
                                subtitle = strings.eventEntriesSubtitle,
                                actionLabel = if (selectedEvent.isRelay) strings.addRelayBtn else strings.addEntryBtn,
                                actionTestTag = "add_entry_button",
                                onAction = { showAddEntryDialog = true }
                            )
                        }
                        if (eventEntries.isEmpty()) {
                            item {
                                EmptyOperationalState(Icons.Filled.PersonAdd, strings.noEntriesYet)
                            }
                        } else {
                            val entryRows = eventEntries.chunked(laneColumns)
                            items(entryRows, key = { row -> row.joinToString("_") { it.id } }) { rowEntries ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                                ) {
                                    rowEntries.forEach { entry ->
                                        val clubCode = clubsById[entry.clubId]?.code ?: "---"
                                        val competitorName = if (selectedEvent.isRelay) {
                                            entry.relayName ?: "$clubCode"
                                        } else {
                                            swimmersById[entry.swimmerId]?.fullName ?: "---"
                                        }
                                        GlassCard(
                                            modifier = Modifier.weight(1f),
                                            accentBorder = if (entry.status != EntryStatus.ACTIVE) AquaCoral.copy(alpha = 0.55f) else null
                                        ) {
                                            Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Text(
                                                                competitorName,
                                                                color = AquaTextPrimary,
                                                                style = MaterialTheme.typography.titleSmall,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                clubCode,
                                                                color = AquaCyan,
                                                                style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize)
                                                            )
                                                            if (entry.isExhibition) Text("EXH", color = AquaGold, style = MaterialTheme.typography.labelSmall)
                                                            if (entry.isTimeTrial) Text("TT", color = AquaElectricBlue, style = MaterialTheme.typography.labelSmall)
                                                            if (entry.status != EntryStatus.ACTIVE) {
                                                                Text(strings.entryStatusShort(entry.status), color = AquaCoral, style = MaterialTheme.typography.labelSmall)
                                                            }
                                                        }
                                                        if (selectedEvent.isRelay && entry.relayLegSwimmerIds.isNotEmpty()) {
                                                            val legs = entry.relayLegSwimmerIds.mapIndexed { i, id ->
                                                                "${i + 1}) ${swimmersById[id]?.lastName ?: "?"}"
                                                            }.joinToString("  ")
                                                            Text(legs, color = AquaTextSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        }
                                                    }
                                                    Spacer(Modifier.width(6.dp))
                                                    TimeDisplayPill(timeMs = entry.effectiveSeedTimeMs, label = strings.seedShortLabel.trimEnd(':'))
                                                }

                                                @OptIn(ExperimentalLayoutApi::class)
                                                FlowRow(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    OutlinedButton(
                                                        onClick = { editingSeedEntry = entry },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                    ) {
                                                        Text(strings.editSeedBtn, style = MaterialTheme.typography.labelMedium)
                                                    }
                                                    if (selectedEvent.isRelay) {
                                                        OutlinedButton(
                                                            onClick = { editingRelayEntry = entry },
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                        ) {
                                                            Text(strings.lineupBtn, style = MaterialTheme.typography.labelMedium)
                                                        }
                                                    }
                                                    if (entry.status == EntryStatus.ACTIVE) {
                                                        TextButton(
                                                            onClick = { viewModel.setEntryStatus(entry.id, EntryStatus.SCRATCHED) }
                                                        ) {
                                                            Text(strings.scratchBtn, color = AquaCoral, style = MaterialTheme.typography.labelMedium)
                                                        }
                                                        TextButton(
                                                            onClick = { viewModel.setEntryStatus(entry.id, EntryStatus.NO_SHOW) }
                                                        ) {
                                                            Text(strings.entryStatusShort(EntryStatus.NO_SHOW), color = AquaAmber, style = MaterialTheme.typography.labelMedium)
                                                        }
                                                    } else {
                                                        TextButton(
                                                            onClick = { viewModel.setEntryStatus(entry.id, EntryStatus.ACTIVE) }
                                                        ) {
                                                            Text(strings.restoreBtn, color = AquaEmerald, style = MaterialTheme.typography.labelMedium)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    repeat(laneColumns - rowEntries.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEntryDialog && selectedEvent != null) {
        if (selectedEvent.isRelay) {
            AddRelayEntryDialog(
                clubs = ws.clubs,
                swimmers = ws.swimmers,
                onDismiss = { showAddEntryDialog = false },
                onAdd = { clubId, relayName, legs, timeRaw, isExh ->
                    viewModel.addRelayEntry(selectedEvent.id, clubId, relayName, legs, timeRaw, isExh)
                    showAddEntryDialog = false
                }
            )
        } else {
            AddIndividualEntryDialog(
                swimmers = ws.swimmers,
                clubsById = clubsById,
                onDismiss = { showAddEntryDialog = false },
                onAdd = { swimmerId, timeRaw, isExh, isTt ->
                    viewModel.addIndividualEntry(selectedEvent.id, swimmerId, timeRaw, isExh, isTt)
                    showAddEntryDialog = false
                }
            )
        }
    }

    editingSeedEntry?.let { entry ->
        EditEntrySeedDialog(
            entry = entry,
            onDismiss = { editingSeedEntry = null },
            onSave = { raw, exh, tt ->
                viewModel.updateEntrySeedAndFlags(entry.id, raw, exh, tt)
                editingSeedEntry = null
            }
        )
    }

    editingRelayEntry?.let { entry ->
        RelayLineupDialog(
            entry = entry,
            clubSwimmers = ws.swimmers.filter { it.clubId == entry.clubId }.ifEmpty { ws.swimmers },
            onDismiss = { editingRelayEntry = null },
            onSave = { legs ->
                viewModel.updateRelayLineup(entry.id, legs)
                editingRelayEntry = null
            }
        )
    }
}

@Composable
private fun AddIndividualEntryDialog(
    swimmers: List<Swimmer>,
    clubsById: Map<String, Club>,
    onDismiss: () -> Unit,
    onAdd: (String, String, Boolean, Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedSwimmerId by remember { mutableStateOf(swimmers.firstOrNull()?.id ?: "") }
    var timeRaw by remember { mutableStateOf("") }
    var isExh by remember { mutableStateOf(false) }
    var isTt by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.addSwimmerEntryTitle, color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                if (swimmers.isEmpty()) {
                    Text(strings.noSwimmersYet, color = AquaTextSecondary, style = MaterialTheme.typography.bodySmall)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(swimmers, key = { it.id }) { sw ->
                            val code = clubsById[sw.clubId]?.code ?: ""
                            FilterChip(
                                selected = selectedSwimmerId == sw.id,
                                onClick = { selectedSwimmerId = sw.id },
                                label = { Text("${sw.lastName} ($code)") }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = timeRaw,
                    onValueChange = { timeRaw = it },
                    label = { Text(strings.entryTimeHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isExh, onClick = { isExh = !isExh }, label = { Text(strings.exhibitionLabel) })
                    FilterChip(selected = isTt, onClick = { isTt = !isTt }, label = { Text(strings.timeTrialLabel) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(strings.cancel) }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = selectedSwimmerId.isNotBlank(),
                        onClick = { onAdd(selectedSwimmerId, timeRaw, isExh, isTt) }
                    ) { Text(strings.addEntryBtn) }
                }
            }
        }
    }
}

@Composable
private fun AddRelayEntryDialog(
    clubs: List<Club>,
    swimmers: List<Swimmer>,
    onDismiss: () -> Unit,
    onAdd: (String, String, List<String>, String, Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    var clubId by remember { mutableStateOf(clubs.firstOrNull()?.id ?: "") }
    var relayName by remember { mutableStateOf(clubs.firstOrNull()?.let { "${it.code} A" } ?: "") }
    var timeRaw by remember { mutableStateOf("") }
    var isExh by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.addRelayEntryTitle, color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                if (clubs.isEmpty()) {
                    Text(strings.noClubsYet, color = AquaTextSecondary, style = MaterialTheme.typography.bodySmall)
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(clubs, key = { it.id }) { c ->
                            FilterChip(
                                selected = clubId == c.id,
                                onClick = {
                                    clubId = c.id
                                    relayName = "${c.code} A"
                                },
                                label = { Text(c.code) }
                            )
                        }
                    }
                }
                OutlinedTextField(value = relayName, onValueChange = { relayName = it }, label = { Text(strings.relayLabelInput) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = timeRaw, onValueChange = { timeRaw = it }, label = { Text(strings.entryTimeHint) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                FilterChip(selected = isExh, onClick = { isExh = !isExh }, label = { Text(strings.exhibitionLabel) })
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(strings.cancel) }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = clubId.isNotBlank(),
                        onClick = {
                            val defaultLegs = swimmers.filter { it.clubId == clubId }.take(4).map { it.id }
                            onAdd(clubId, relayName, defaultLegs, timeRaw, isExh)
                        }
                    ) { Text(strings.addRelayBtn) }
                }
            }
        }
    }
}

@Composable
private fun EditEntrySeedDialog(
    entry: SwimEntry,
    onDismiss: () -> Unit,
    onSave: (String, Boolean, Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    var timeRaw by remember { mutableStateOf(TimeFormatters.formatSwimTime(entry.effectiveSeedTimeMs)) }
    var isExh by remember { mutableStateOf(entry.isExhibition) }
    var isTt by remember { mutableStateOf(entry.isTimeTrial) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.editSeedDialogTitle, color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = timeRaw, onValueChange = { timeRaw = it }, label = { Text(strings.seedTimeInput) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isExh, onClick = { isExh = !isExh }, label = { Text(strings.exhibitionLabel) })
                    FilterChip(selected = isTt, onClick = { isTt = !isTt }, label = { Text(strings.timeTrialLabel) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(strings.cancel) }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onSave(timeRaw, isExh, isTt) }) { Text(strings.save) }
                }
            }
        }
    }
}

@Composable
private fun RelayLineupDialog(
    entry: SwimEntry,
    clubSwimmers: List<Swimmer>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val strings = LocalAppStrings.current
    var leg1 by remember { mutableStateOf(entry.relayLegSwimmerIds.getOrNull(0) ?: clubSwimmers.getOrNull(0)?.id ?: "") }
    var leg2 by remember { mutableStateOf(entry.relayLegSwimmerIds.getOrNull(1) ?: clubSwimmers.getOrNull(1)?.id ?: "") }
    var leg3 by remember { mutableStateOf(entry.relayLegSwimmerIds.getOrNull(2) ?: clubSwimmers.getOrNull(2)?.id ?: "") }
    var leg4 by remember { mutableStateOf(entry.relayLegSwimmerIds.getOrNull(3) ?: clubSwimmers.getOrNull(3)?.id ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${strings.relayLineupTitle} ${entry.relayName ?: strings.addRelayBtn}", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                val legs = listOf(
                    "${strings.legPrefix} 1" to Pair(leg1) { v: String -> leg1 = v },
                    "${strings.legPrefix} 2" to Pair(leg2) { v: String -> leg2 = v },
                    "${strings.legPrefix} 3" to Pair(leg3) { v: String -> leg3 = v },
                    "${strings.legPrefix} 4" to Pair(leg4) { v: String -> leg4 = v }
                )
                legs.forEach { (label, statePair) ->
                    Text(label, color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(clubSwimmers, key = { "${label}_${it.id}" }) { sw ->
                            FilterChip(
                                selected = statePair.first == sw.id,
                                onClick = { statePair.second(sw.id) },
                                label = { Text("${sw.firstName.first()}. ${sw.lastName}") }
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(strings.cancel) }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onSave(listOf(leg1, leg2, leg3, leg4).filter { it.isNotBlank() }) }) {
                        Text(strings.saveLineupBtn)
                    }
                }
            }
        }
    }
}
