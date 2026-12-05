package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.engine.ReportGenerator
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.TimeFormatters
import com.example.viewmodel.MeetUiState
import com.example.viewmodel.MeetViewModel
import java.util.Locale

private enum class StandingsTab(val label: String) {
    TEAM("Team Points"),
    HIGH_POINT("High Point"),
    RECORDS("Records"),
    SCORING("Scoring Config")
}

@Composable
fun RecordsStandingsScreen(
    uiState: MeetUiState,
    viewModel: MeetViewModel,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    val context = LocalContext.current
    val ws = uiState.workspace
    var activeTab by remember { mutableStateOf(StandingsTab.TEAM) }
    var ageFilter by remember { mutableStateOf("ALL") }
    var recordFilter by remember { mutableStateOf<RecordLevel?>(null) }
    var showAddRecordDialog by remember { mutableStateOf(false) }

    val clubsById = remember(ws.clubs) { ws.clubs.associateBy { it.id } }
    val swimmersById = remember(ws.swimmers) { ws.swimmers.associateBy { it.id } }
    val entriesById = remember(ws.entries) { ws.entries.associateBy { it.id } }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 640.dp) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
                    items(StandingsTab.entries) { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("standings_tab_${tab.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AquaCyanContainer,
                                selectedLabelColor = AquaCyan
                            )
                        )
                    }
                }
            }

            when (activeTab) {
                StandingsTab.TEAM -> {
                    item {
                        SectionHeaderRow(
                            title = "Team Points & Medals",
                            subtitle = "${ws.scoringConfig.name} • ${ws.events.count { it.status == EventStatus.OFFICIAL }} official events",
                            actionLabel = "Print",
                            actionIcon = Icons.Filled.Print,
                            onAction = {
                                val txt = ReportGenerator.generateStandingsText(ws, uiState.clubStandings)
                                ReportGenerator.printReportHtml(context, "Team Standings", txt)
                            }
                        )
                    }
                    val standingRows = uiState.clubStandings.chunked(columns)
                    items(standingRows, key = { row -> row.joinToString("_") { it.club.id } }) { rowStandings ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                        ) {
                            rowStandings.forEach { st ->
                                val rankColor = when (st.rank) {
                                    1 -> AquaGold
                                    2 -> AquaSilver
                                    3 -> AquaBronze
                                    else -> AquaTextSecondary
                                }
                                GlassCard(
                                    modifier = Modifier.weight(1f),
                                    elevated = st.rank <= 3,
                                    accentBorder = if (st.rank <= 3) rankColor else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(dimens.cardPadding),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)
                                    ) {
                                        Text(
                                            text = "#${st.rank}",
                                            color = rankColor,
                                            style = TabularTimeStyle.copy(fontSize = dimens.metricValueSp * 0.9f, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.width(36.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    st.club.code,
                                                    color = AquaCyan,
                                                    style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelLarge.fontSize, fontWeight = FontWeight.Bold)
                                                )
                                                Text(
                                                    st.club.name,
                                                    color = AquaTextPrimary,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "G ${st.gold} • S ${st.silver} • B ${st.bronze} | Ind ${String.format(Locale.US, "%.1f", st.individualPoints)} • Rel ${String.format(Locale.US, "%.1f", st.relayPoints)}",
                                                color = AquaTextSecondary,
                                                style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Surface(
                                            color = AquaMidnight.copy(alpha = 0.8f),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, AquaCyan.copy(alpha = 0.4f))
                                        ) {
                                            Text(
                                                text = String.format(Locale.US, "%.1f pts", st.totalPoints),
                                                color = AquaCyan,
                                                style = TabularTimeStyle.copy(fontSize = dimens.timePillSp, fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            repeat(columns - rowStandings.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                StandingsTab.HIGH_POINT -> {
                    item {
                        SectionHeaderRow(
                            title = "Individual High-Point Leaders",
                            subtitle = "Combined individual points from official events"
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("ALL", "11-12", "13-14", "15-17", "SENIOR")) { ag ->
                                FilterChip(selected = ageFilter == ag, onClick = { ageFilter = ag }, label = { Text(ag) })
                            }
                        }
                    }
                    val filtered = uiState.highPoints.filter { ageFilter == "ALL" || it.ageGroupCode == ageFilter }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyOperationalState(Icons.Filled.EmojiEvents, "No official individual points recorded for this age group yet.")
                        }
                    } else {
                        val hpRows = filtered.chunked(columns)
                        items(hpRows, key = { row -> row.joinToString("_") { it.swimmer.id } }) { rowHp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                            ) {
                                rowHp.forEach { hp ->
                                    GlassCard(
                                        modifier = Modifier.weight(1f),
                                        accentBorder = if (hp.rank <= 3) AquaGold.copy(alpha = 0.6f) else null
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(dimens.cardPadding),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = "#${hp.rank}",
                                                color = if (hp.rank <= 3) AquaGold else AquaTextSecondary,
                                                style = TabularTimeStyle.copy(fontSize = dimens.timePillSp, fontWeight = FontWeight.Bold),
                                                modifier = Modifier.width(34.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${hp.swimmer.fullName} (${hp.club?.code ?: "---"})",
                                                    color = AquaTextPrimary,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${hp.ageGroupCode} • Medals: ${hp.gold}G / ${hp.silver}S / ${hp.bronze}B",
                                                    color = AquaTextSecondary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = String.format(Locale.US, "%.1f pts", hp.totalPoints),
                                                color = AquaCyan,
                                                style = TabularTimeStyle.copy(fontSize = dimens.timePillSp, fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                                repeat(columns - rowHp.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                StandingsTab.RECORDS -> {
                    val brokenItems = ws.events.flatMap { ev ->
                        ev.heats.flatMap { h ->
                            h.lanes.filter { it.brokenRecords.isNotEmpty() || it.tiedRecords.isNotEmpty() }.map { lane ->
                                Triple(ev, h, lane)
                            }
                        }
                    }
                    if (brokenItems.isNotEmpty()) {
                        item {
                            GlassCard(
                                elevated = true,
                                accentBorder = AquaGold,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AquaGold)
                                        Text("Records Broken / Tied in Meet", color = AquaGold, style = MaterialTheme.typography.titleMedium)
                                    }
                                    brokenItems.forEach { (ev, _, lane) ->
                                        val entry = entriesById[lane.entryId]
                                        val name = if (ev.isRelay) entry?.relayName ?: "Relay" else entry?.swimmerId?.let { swimmersById[it]?.fullName } ?: "Swimmer"
                                        val club = entry?.let { clubsById[it.clubId]?.code } ?: ""
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "E${ev.eventNumber} ${ev.distanceMeters}${ev.stroke.shortCode}: $name ($club)",
                                                color = AquaTextPrimary,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                lane.brokenRecords.forEach { RecordFlagBadge(it) }
                                                Text(
                                                    text = TimeFormatters.formatSwimTime(lane.resultTimeMs),
                                                    color = AquaGold,
                                                    style = TabularTimeStyle.copy(fontSize = dimens.timePillSp * 0.92f, fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SectionHeaderRow(
                            title = "Record Book (${ws.records.size})",
                            subtitle = "Auto-checked during timing & official results",
                            actionLabel = "Record",
                            actionTestTag = "add_record_button",
                            onAction = { showAddRecordDialog = true }
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(selected = recordFilter == null, onClick = { recordFilter = null }, label = { Text("ALL") })
                            }
                            items(RecordLevel.entries) { lvl ->
                                FilterChip(selected = recordFilter == lvl, onClick = { recordFilter = lvl }, label = { Text(lvl.shortCode) })
                            }
                        }
                    }
                    val recs = ws.records.filter { recordFilter == null || it.level == recordFilter }
                    val recRows = recs.chunked(columns)
                    items(recRows, key = { row -> row.joinToString("_") { it.id } }) { rowRecs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                        ) {
                            rowRecs.forEach { rec ->
                                GlassCard(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.padding(dimens.cardPadding),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        RecordFlagBadge(level = rec.level, isTied = true)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${rec.distanceMeters}m ${rec.stroke.label} • ${rec.gender.label} ${rec.ageGroupCode} (${rec.course.code})",
                                                color = AquaTextPrimary,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${rec.holderName} (${rec.holderClubOrNation}) • ${rec.dateSetIso} • ${rec.location}",
                                                color = AquaTextSecondary,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        TimeDisplayPill(timeMs = rec.timeMs, label = rec.level.shortCode, accentColor = AquaGold)
                                    }
                                }
                            }
                            repeat(columns - rowRecs.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                StandingsTab.SCORING -> {
                    item {
                        ScoringConfigEditorCard(
                            config = ws.scoringConfig,
                            onSave = { name, csv, mult, maxI, maxR, split ->
                                viewModel.updateScoringConfig(name, csv, mult, maxI, maxR, split)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddRecordDialog) {
        AddRecordDialog(
            defaultCourse = ws.meet.course,
            onDismiss = { showAddRecordDialog = false },
            onAdd = { lvl, course, dist, stroke, gender, ag, timeRaw, holder, club, date, loc ->
                viewModel.addOrUpdateRecord(lvl, course, dist, stroke, gender, ag, timeRaw, holder, club, date, loc)
                showAddRecordDialog = false
            }
        )
    }
}

@Composable
private fun ScoringConfigEditorCard(
    config: ScoringConfig,
    onSave: (String, String, Double, Int, Int, Boolean) -> Unit
) {
    val dimens = LocalAdaptiveDimens.current
    var name by remember { mutableStateOf(config.name) }
    var ptsCsv by remember { mutableStateOf(config.individualPoints.joinToString(", ") { it.toInt().toString() }) }
    var relayMult by remember { mutableStateOf(config.relayMultiplier.toString()) }
    var maxIndiv by remember { mutableStateOf(config.maxIndividualScorersPerClub.toString()) }
    var maxRelay by remember { mutableStateOf(config.maxRelayScorersPerClub.toString()) }
    var splitTies by remember { mutableStateOf(config.splitPointsOnTie) }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(dimens.cardPadding + 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Point Scoring System", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Scoring Table Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = ptsCsv, onValueChange = { ptsCsv = it }, label = { Text("Individual Points (1st..Nth CSV)") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = relayMult, onValueChange = { relayMult = it }, label = { Text("Relay Mult") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = maxIndiv, onValueChange = { maxIndiv = it }, label = { Text("Max Ind") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = maxRelay, onValueChange = { maxRelay = it }, label = { Text("Max Rel") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Split Points Equally on Ties", color = AquaTextPrimary, style = MaterialTheme.typography.bodyMedium)
                Switch(checked = splitTies, onCheckedChange = { splitTies = it })
            }
            Button(
                onClick = {
                    onSave(
                        name,
                        ptsCsv,
                        relayMult.toDoubleOrNull() ?: 2.0,
                        maxIndiv.toIntOrNull() ?: 2,
                        maxRelay.toIntOrNull() ?: 1,
                        splitTies
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Apply Scoring Rules")
            }
        }
    }
}

@Composable
private fun AddRecordDialog(
    defaultCourse: CourseType,
    onDismiss: () -> Unit,
    onAdd: (RecordLevel, CourseType, Int, Stroke, Gender, String, String, String, String, String, String) -> Unit
) {
    var level by remember { mutableStateOf(RecordLevel.MEET) }
    var distance by remember { mutableStateOf(100) }
    var stroke by remember { mutableStateOf(Stroke.FREESTYLE) }
    var gender by remember { mutableStateOf(Gender.MEN) }
    var ageGroup by remember { mutableStateOf("SENIOR") }
    var timeRaw by remember { mutableStateOf("47.50") }
    var holder by remember { mutableStateOf("") }
    var club by remember { mutableStateOf("AQUA") }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaGold) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Record Entry", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(RecordLevel.entries) { lvl ->
                        FilterChip(selected = level == lvl, onClick = { level = lvl }, label = { Text(lvl.shortCode) })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(50, 100, 200, 400)) { d ->
                        FilterChip(selected = distance == d, onClick = { distance = d }, label = { Text("${d}m") })
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(Stroke.entries) { st ->
                        FilterChip(selected = stroke == st, onClick = { stroke = st }, label = { Text(st.shortCode) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Gender.entries.forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g.label) })
                    }
                }
                OutlinedTextField(value = ageGroup, onValueChange = { ageGroup = it }, label = { Text("Age Group (e.g. SENIOR, 13-14)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = timeRaw, onValueChange = { timeRaw = it }, label = { Text("Record Time (mm:ss.cc)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = holder, onValueChange = { holder = it }, label = { Text("Holder Name") }, singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = club, onValueChange = { club = it }, label = { Text("Club/Nation") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onAdd(level, defaultCourse, distance, stroke, gender, ageGroup, timeRaw, holder, club, "2026-12-05", "London") }) {
                        Text("Save Record")
                    }
                }
            }
        }
    }
}
