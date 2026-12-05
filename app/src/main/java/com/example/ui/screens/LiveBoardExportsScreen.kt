package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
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

private enum class LiveExportsTab {
    LIVE_BOARD,
    REPORTS,
    IMPORT_EXPORT;

    fun label(strings: AppStrings): String = when (this) {
        LIVE_BOARD -> strings.tabLiveScoreboard
        REPORTS -> strings.tabPrintReports
        IMPORT_EXPORT -> strings.tabImportExport
    }
}

private enum class ReportKind {
    HEAT_SHEET,
    RESULTS,
    STANDINGS;

    fun label(strings: AppStrings): String = strings.reportKindLabel(name)
}

private enum class DataFormatKind {
    CSV,
    LENEX,
    JSON;

    fun label(strings: AppStrings): String = strings.dataFormatLabel(name)
}

@Composable
fun LiveBoardExportsScreen(
    uiState: MeetUiState,
    viewModel: MeetViewModel,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    val strings = LocalAppStrings.current
    val isAr = strings.language == AppLanguage.ARABIC
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val ws = uiState.workspace
    val clubsById = remember(ws.clubs) { ws.clubs.associateBy { it.id } }
    val swimmersById = remember(ws.swimmers) { ws.swimmers.associateBy { it.id } }
    val entriesById = remember(ws.entries) { ws.entries.associateBy { it.id } }

    var activeTab by remember { mutableStateOf(LiveExportsTab.LIVE_BOARD) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedReportKind by remember { mutableStateOf(ReportKind.RESULTS) }
    var selectedReportEventId by remember(ws.events) { mutableStateOf(ws.events.firstOrNull()?.id ?: "") }
    var selectedDataFormat by remember { mutableStateOf(DataFormatKind.CSV) }
    var showImportJsonDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 640.dp) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
                    items(LiveExportsTab.entries) { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label(strings)) },
                            modifier = Modifier.testTag("live_tab_${tab.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AquaCyanContainer,
                                selectedLabelColor = AquaCyan
                            )
                        )
                    }
                }
            }

            when (activeTab) {
                LiveExportsTab.LIVE_BOARD -> {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = strings.close)
                                    }
                                }
                            },
                            placeholder = { Text(strings.liveSearchPlaceholder) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("live_board_search")
                        )
                    }

                    val q = searchQuery.trim().lowercase()
                    val matchingEvents = ws.events.sortedBy { it.eventNumber }.filter { ev ->
                        if (q.isEmpty()) true
                        else {
                            ev.title.lowercase().contains(q) ||
                                "e${ev.eventNumber}".contains(q) ||
                                ev.heats.any { h ->
                                    h.lanes.any { l ->
                                        val entry = entriesById[l.entryId]
                                        val clubCode = entry?.let { clubsById[it.clubId]?.code?.lowercase() } ?: ""
                                        val name = if (ev.isRelay) entry?.relayName?.lowercase() ?: ""
                                        else entry?.swimmerId?.let { swimmersById[it]?.fullName?.lowercase() } ?: ""
                                        clubCode.contains(q) || name.contains(q)
                                    }
                                }
                        }
                    }

                    val liveEvent = matchingEvents.find { it.status == EventStatus.IN_PROGRESS }
                    if (liveEvent != null) {
                        item {
                            GlassCard(
                                elevated = true,
                                accentBorder = AquaCyan,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Sensors, contentDescription = null, tint = AquaCyan)
                                            Text(
                                                text = "${strings.inPoolBannerPrefix} ${if (isAr) "س${liveEvent.eventNumber}" else "E${liveEvent.eventNumber}"} ${strings.eventTitle(liveEvent)}",
                                                color = AquaCyan,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        EventStatusBadge(liveEvent.status)
                                    }
                                    liveEvent.heats.firstOrNull()?.let { heat ->
                                        AdaptiveRowPairs(
                                            itemsList = heat.lanes.sortedBy { it.laneNumber },
                                            columns = columns
                                        ) { lane, cellModifier ->
                                            val entry = entriesById[lane.entryId]
                                            val clubCode = entry?.let { clubsById[it.clubId]?.code } ?: "---"
                                            val name = if (liveEvent.isRelay) entry?.relayName ?: clubCode
                                            else entry?.swimmerId?.let { swimmersById[it]?.fullName } ?: "---"
                                            Row(
                                                modifier = cellModifier,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${if (isAr) "ح" else "L"}${lane.laneNumber}  $name ($clubCode)",
                                                    color = AquaTextPrimary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = if (lane.resultTimeMs != null) TimeFormatters.formatSwimTime(lane.resultTimeMs)
                                                    else "${strings.seedShortLabel} ${TimeFormatters.formatSwimTime(entry?.effectiveSeedTimeMs)}",
                                                    color = if (lane.resultTimeMs != null) AquaCyan else AquaTextSecondary,
                                                    style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize, fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val boardEvents = matchingEvents.filter { it.id != liveEvent?.id }.chunked(columns)
                    if (matchingEvents.isEmpty()) {
                        item {
                            EmptyOperationalState(Icons.Filled.Tv, strings.noLiveEventsYet)
                        }
                    } else {
                        items(boardEvents, key = { row -> row.joinToString("_") { it.id } }) { rowEvents ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                            ) {
                                rowEvents.forEach { ev ->
                                    GlassCard(modifier = Modifier.weight(1f)) {
                                        Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${if (isAr) "س${ev.eventNumber}" else "E${ev.eventNumber}"}: ${strings.eventTitle(ev)}",
                                                    color = AquaTextPrimary,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                EventStatusBadge(ev.status)
                                            }
                                            if (ev.heats.isEmpty()) {
                                                Text(strings.scheduledNotSeeded, color = AquaTextMuted, style = MaterialTheme.typography.bodySmall)
                                            } else {
                                                val topRows = ev.heats.flatMap { it.lanes }
                                                    .filter { lane ->
                                                        if (q.isEmpty()) true else {
                                                            val entry = entriesById[lane.entryId]
                                                            val clubCode = entry?.let { clubsById[it.clubId]?.code?.lowercase() } ?: ""
                                                            val name = if (ev.isRelay) entry?.relayName?.lowercase() ?: ""
                                                            else entry?.swimmerId?.let { swimmersById[it]?.fullName?.lowercase() } ?: ""
                                                            clubCode.contains(q) || name.contains(q) || ev.title.lowercase().contains(q)
                                                        }
                                                    }
                                                    .sortedWith(compareBy({ it.place == null }, { it.place ?: Int.MAX_VALUE }, { it.laneNumber }))
                                                    .take(4)

                                                topRows.forEach { lane ->
                                                    val entry = entriesById[lane.entryId]
                                                    val clubCode = entry?.let { clubsById[it.clubId]?.code } ?: "---"
                                                    val name = if (ev.isRelay) entry?.relayName ?: clubCode
                                                    else entry?.swimmerId?.let { swimmersById[it]?.fullName } ?: "---"
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            PlaceBadge(place = lane.place, status = lane.status)
                                                            Text(
                                                                text = "$name ($clubCode)",
                                                                color = AquaTextPrimary,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            )
                                                            lane.brokenRecords.forEach { RecordFlagBadge(it) }
                                                        }
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(
                                                            text = if (lane.resultTimeMs != null) TimeFormatters.formatSwimTime(lane.resultTimeMs)
                                                            else "H${lane.heatNumber} L${lane.laneNumber}",
                                                            color = if (lane.resultTimeMs != null) AquaCyan else AquaTextSecondary,
                                                            style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize, fontWeight = FontWeight.Bold)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                repeat(columns - rowEvents.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                LiveExportsTab.REPORTS -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(strings.printableReportsTitle, color = AquaTextPrimary, style = MaterialTheme.typography.titleMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(ReportKind.entries) { rk ->
                                        FilterChip(
                                            selected = selectedReportKind == rk,
                                            onClick = { selectedReportKind = rk },
                                            label = { Text(rk.label(strings)) }
                                        )
                                    }
                                }
                                if (selectedReportKind != ReportKind.STANDINGS) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(ws.events.sortedBy { it.eventNumber }, key = { it.id }) { ev ->
                                            FilterChip(
                                                selected = selectedReportEventId == ev.id,
                                                onClick = { selectedReportEventId = ev.id },
                                                label = { Text("${if (isAr) "س${ev.eventNumber}" else "E${ev.eventNumber}"} ${strings.strokeShort(ev.stroke)}") }
                                            )
                                        }
                                    }
                                }

                                val targetEv = ws.events.find { it.id == selectedReportEventId } ?: ws.events.firstOrNull()
                                val reportText = remember(ws, selectedReportKind, targetEv, uiState.clubStandings) {
                                    when (selectedReportKind) {
                                        ReportKind.HEAT_SHEET -> targetEv?.let { ReportGenerator.generateHeatSheetText(ws, it) } ?: ""
                                        ReportKind.RESULTS -> targetEv?.let { ReportGenerator.generateEventResultsText(ws, it) } ?: ""
                                        ReportKind.STANDINGS -> ReportGenerator.generateStandingsText(ws, uiState.clubStandings)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            ReportGenerator.printReportHtml(context, selectedReportKind.label(strings), reportText)
                                        },
                                        modifier = Modifier.weight(1f).testTag("print_pdf_button")
                                    ) {
                                        Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.printHtmlPdfBtn)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            ReportGenerator.shareTextReport(context, selectedReportKind.label(strings), reportText)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.share)
                                    }
                                }

                                Surface(
                                    color = AquaSurfaceElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, GlassBorderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = reportText,
                                        color = AquaTextPrimary,
                                        style = TabularTimeStyle.copy(
                                            fontSize = MaterialTheme.typography.labelSmall.fontSize,
                                            lineHeight = MaterialTheme.typography.labelSmall.fontSize * 1.45f
                                        ),
                                        modifier = Modifier
                                            .horizontalScroll(rememberScrollState())
                                            .padding(dimens.cardPadding)
                                    )
                                }
                            }
                        }
                    }
                }

                LiveExportsTab.IMPORT_EXPORT -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(strings.dataExchangeTitle, color = AquaTextPrimary, style = MaterialTheme.typography.titleMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(DataFormatKind.entries) { fmt ->
                                        FilterChip(
                                            selected = selectedDataFormat == fmt,
                                            onClick = { selectedDataFormat = fmt },
                                            label = { Text(fmt.label(strings)) }
                                        )
                                    }
                                }

                                val payload = remember(ws, selectedDataFormat) {
                                    when (selectedDataFormat) {
                                        DataFormatKind.CSV -> ReportGenerator.generateResultsCsv(ws)
                                        DataFormatKind.LENEX -> ReportGenerator.generateLenexLikeXml(ws)
                                        DataFormatKind.JSON -> ReportGenerator.exportWorkspaceJson(ws)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(payload))
                                            val toast = if (isAr) "تم نسخ ${selectedDataFormat.label(strings)} إلى الحافظة" else "Copied ${selectedDataFormat.label(strings)} to clipboard"
                                            viewModel.showMessage(toast)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(strings.copy)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            ReportGenerator.shareTextReport(context, "${ws.meet.name} (${selectedDataFormat.label(strings)})", payload)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(strings.exportLabel)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { showImportJsonDialog = true },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(strings.importJsonBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.clearAllData() },
                                        enabled = uiState.hasActiveMeet,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(strings.clearAllDataBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }

                                Surface(
                                    color = AquaSurfaceElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, GlassBorderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = payload.take(3500) + if (payload.length > 3500) "\n... (${payload.length})" else "",
                                        color = AquaTextSecondary,
                                        style = TabularTimeStyle.copy(
                                            fontSize = MaterialTheme.typography.labelSmall.fontSize,
                                            lineHeight = MaterialTheme.typography.labelSmall.fontSize * 1.4f
                                        ),
                                        modifier = Modifier
                                            .horizontalScroll(rememberScrollState())
                                            .padding(dimens.cardPadding)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showImportJsonDialog) {
        var jsonInput by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showImportJsonDialog = false }) {
            GlassCard(elevated = true, accentBorder = AquaCyan) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.importJsonDialogTitle, color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = jsonInput,
                        onValueChange = { jsonInput = it },
                        minLines = 5,
                        maxLines = 10,
                        placeholder = { Text(strings.importJsonSubtitle) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showImportJsonDialog = false }) { Text(strings.cancel) }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {
                            viewModel.importWorkspaceJson(jsonInput)
                            showImportJsonDialog = false
                        }) { Text(strings.importMeetBtn) }
                    }
                }
            }
        }
    }
}
