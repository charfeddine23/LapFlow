package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.engine.AppUpdateChecker
import com.example.engine.AppUpdateStatus
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.TimeFormatters
import com.example.viewmodel.MeetUiState
import com.example.viewmodel.MeetViewModel

private enum class DashboardTab(val label: String) {
    SESSIONS_EVENTS("Sessions & Events"),
    CLUBS("Clubs"),
    SWIMMERS("Swimmers"),
    MEET_SETUP("Meet Setup")
}

@Composable
fun MeetDashboardScreen(
    uiState: MeetUiState,
    viewModel: MeetViewModel,
    onOpenEventInSeeding: (String) -> Unit,
    onOpenEventInTiming: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(DashboardTab.SESSIONS_EVENTS) }
    var showNewMeetDialog by remember { mutableStateOf(false) }
    var showAddSessionDialog by remember { mutableStateOf(false) }
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showAddClubDialog by remember { mutableStateOf(false) }
    var showAddSwimmerDialog by remember { mutableStateOf(false) }

    val ws = uiState.workspace
    val officialCount = ws.events.count { it.status == EventStatus.OFFICIAL || it.status == EventStatus.COMPLETED }
    val inProgressCount = ws.events.count { it.status == EventStatus.IN_PROGRESS }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availableWidth = maxWidth
        val cardColumns = when {
            availableWidth >= 900.dp -> 2
            availableWidth >= 600.dp -> 2
            else -> 1
        }
        val metricColumns = when {
            availableWidth >= 840.dp -> 4
            availableWidth >= 420.dp -> 2
            else -> 1
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)
        ) {
            // Hero Meet Control Banner (Glassmorphic)
            item {
                GlassCard(
                    elevated = true,
                    accentBorder = AquaCyan,
                    shape = RoundedCornerShape(dimens.heroRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(dimens.cardPadding + 2.dp),
                        verticalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        color = AquaCyanContainer.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = ws.meet.course.label,
                                            color = AquaCyan,
                                            style = TabularTimeStyle.copy(
                                                fontSize = MaterialTheme.typography.labelSmall.fontSize,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        color = AquaSurfaceHigh.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "${ws.meet.laneCount} LANES",
                                            color = AquaTextSecondary,
                                            style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        color = AquaBlueContainer.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = ws.meet.ruleset.label,
                                            color = AquaElectricBlue,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = ws.meet.name,
                                    color = AquaTextPrimary,
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    text = "${ws.meet.venue}, ${ws.meet.city} • ${ws.meet.startDateIso} to ${ws.meet.endDateIso}",
                                    color = AquaTextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Age Cutoff: ${ws.meet.ageCutoffDateIso}",
                                    color = AquaTextMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { showNewMeetDialog = true },
                                modifier = Modifier.testTag("create_meet_button")
                            ) {
                                Icon(Icons.Filled.AddCircleOutline, contentDescription = "Create New Meet", tint = AquaCyan)
                            }
                        }

                        if (uiState.allMeets.size > 1) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(uiState.allMeets, key = { it.meet.id }) { m ->
                                    val selected = m.meet.id == ws.meet.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.selectMeet(m.meet.id) },
                                        label = { Text(m.meet.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Update Available Alert Banner
            val availableUpdate = uiState.appUpdateStatus as? AppUpdateStatus.UpdateAvailable
            if (availableUpdate != null) {
                item {
                    GlassCard(
                        elevated = true,
                        accentBorder = AquaGold,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimens.cardPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NewReleases,
                                contentDescription = "Update Available",
                                tint = AquaGold
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Update ${availableUpdate.latestRelease.tagName} Available",
                                    color = AquaGold,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Current v${availableUpdate.currentVersion} • Download signed APK from GitHub Releases",
                                    color = AquaTextSecondary,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = {
                                    val url = availableUpdate.latestRelease.apkDownloadUrl
                                        ?: availableUpdate.latestRelease.releasePageUrl
                                    AppUpdateChecker.openReleasePage(context, url)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_download_update_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AquaGold,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Update")
                            }
                        }
                    }
                }
            }

            // Responsive KPI Metrics Grid (1 col on tiny screens, 2 cols on phones, 4 cols on tablets)
            item {
                val metricItems = listOf(
                    Triple("Events", "${ws.events.size}", "$officialCount official • $inProgressCount live") to (Icons.Filled.Pool to AquaCyan),
                    Triple("Swimmers", "${ws.swimmers.size}", "${ws.clubs.size} clubs competing") to (Icons.Filled.Groups to AquaEmerald),
                    Triple("Entries", "${ws.entries.size}", "${ws.entries.count { it.swimmerId == null }} relays") to (Icons.Filled.FormatListNumbered to AquaElectricBlue),
                    Triple("Records", "${ws.records.size}", "${ws.sessions.size} meet sessions") to (Icons.Filled.EmojiEvents to AquaGold)
                )
                AdaptiveRowPairs(
                    itemsList = metricItems,
                    columns = metricColumns,
                    horizontalSpacing = dimens.spaceSm,
                    verticalSpacing = dimens.spaceSm
                ) { (triple, iconAccent), cellModifier ->
                    OperationalMetricCard(
                        title = triple.first,
                        value = triple.second,
                        subtitle = triple.third,
                        icon = iconAccent.first,
                        accent = iconAccent.second,
                        modifier = cellModifier
                    )
                }
            }

            // Sub-navigation Tabs
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
                    items(DashboardTab.entries) { tab ->
                        val selected = activeTab == tab
                        FilterChip(
                            selected = selected,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("dashboard_tab_${tab.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AquaCyanContainer,
                                selectedLabelColor = AquaCyan
                            )
                        )
                    }
                }
            }

            when (activeTab) {
                DashboardTab.SESSIONS_EVENTS -> {
                    item {
                        SectionHeaderRow(
                            title = "Sessions (${ws.sessions.size})",
                            subtitle = "Tap a session to filter events below",
                            actionLabel = "Session",
                            actionTestTag = "add_session_button",
                            onAction = { showAddSessionDialog = true }
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
                            item {
                                FilterChip(
                                    selected = uiState.selectedSessionId == null,
                                    onClick = { viewModel.selectSessionFilter(null) },
                                    label = { Text("All Sessions") }
                                )
                            }
                            items(ws.sessions.sortedBy { it.sessionNumber }, key = { it.id }) { session ->
                                FilterChip(
                                    selected = uiState.selectedSessionId == session.id,
                                    onClick = { viewModel.selectSessionFilter(session.id) },
                                    label = { Text("S${session.sessionNumber}: ${session.name} (${session.startTime})") }
                                )
                            }
                        }
                    }
                    item {
                        SectionHeaderRow(
                            title = "Events Schedule",
                            subtitle = "Manage formats, seeding readiness, and poolside execution",
                            actionLabel = "Event",
                            actionTestTag = "add_event_button",
                            onAction = { showAddEventDialog = true }
                        )
                    }
                    val filteredEvents = ws.events
                        .filter { uiState.selectedSessionId == null || it.sessionId == uiState.selectedSessionId }
                        .sortedBy { it.eventNumber }
                    if (filteredEvents.isEmpty()) {
                        item {
                            EmptyOperationalState(
                                icon = Icons.Filled.EventNote,
                                message = "No events in this session yet. Tap + Event to add one."
                            )
                        }
                    } else {
                        val eventRows = filteredEvents.chunked(cardColumns)
                        items(eventRows, key = { row -> row.joinToString("_") { it.id } }) { rowEvents ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                            ) {
                                rowEvents.forEach { event ->
                                    val eventEntries = ws.entries.filter { it.eventId == event.id && it.status == EntryStatus.ACTIVE }
                                    val sess = ws.sessions.find { it.id == event.sessionId }
                                    EventScheduleGlassCard(
                                        event = event,
                                        meet = ws.meet,
                                        session = sess,
                                        eventEntries = eventEntries,
                                        clubs = ws.clubs,
                                        onOpenSeeding = { onOpenEventInSeeding(event.id) },
                                        onOpenTiming = { onOpenEventInTiming(event.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(cardColumns - rowEvents.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                DashboardTab.CLUBS -> {
                    item {
                        SectionHeaderRow(
                            title = "Participating Clubs (${ws.clubs.size})",
                            subtitle = "Team codes, regions, and registered athletes",
                            actionLabel = "Club",
                            actionTestTag = "add_club_button",
                            onAction = { showAddClubDialog = true }
                        )
                    }
                    val clubRows = ws.clubs.chunked(cardColumns)
                    items(clubRows, key = { row -> row.joinToString("_") { it.id } }) { rowClubs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                        ) {
                            rowClubs.forEach { club ->
                                val athleteCount = ws.swimmers.count { it.clubId == club.id }
                                val entryCount = ws.entries.count { it.clubId == club.id }
                                GlassCard(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.padding(dimens.cardPadding),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)
                                    ) {
                                        Surface(
                                            color = AquaCyanContainer.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = club.code,
                                                color = AquaCyan,
                                                style = TabularTimeStyle.copy(
                                                    fontSize = dimens.timePillSp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(club.name, color = AquaTextPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                "${club.region} • ${club.country} • $athleteCount swimmers • $entryCount entries",
                                                color = AquaTextSecondary,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            repeat(cardColumns - rowClubs.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                DashboardTab.SWIMMERS -> {
                    item {
                        SectionHeaderRow(
                            title = "Swimmer Roster (${ws.swimmers.size})",
                            subtitle = "Ages auto-calculated as of ${ws.meet.ageCutoffDateIso}",
                            actionLabel = "Swimmer",
                            actionTestTag = "add_swimmer_button",
                            onAction = { showAddSwimmerDialog = true }
                        )
                    }
                    val clubsById = ws.clubs.associateBy { it.id }
                    val swimmerRows = ws.swimmers.chunked(cardColumns)
                    items(swimmerRows, key = { row -> row.joinToString("_") { it.id } }) { rowSwimmers ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                        ) {
                            rowSwimmers.forEach { swimmer ->
                                val club = clubsById[swimmer.clubId]
                                val age = TimeFormatters.calculateAgeOnDate(swimmer.birthDateIso, ws.meet.ageCutoffDateIso)
                                val ageGroup = TimeFormatters.ageGroupCodeForAge(age)
                                GlassCard(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.padding(dimens.cardPadding),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm)
                                    ) {
                                        Surface(
                                            color = AquaSurfaceHigh.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = club?.code ?: "---",
                                                color = AquaElectricBlue,
                                                style = TabularTimeStyle.copy(
                                                    fontSize = MaterialTheme.typography.labelMedium.fontSize,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${swimmer.fullName} (${swimmer.gender.shortCode})",
                                                color = AquaTextPrimary,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "DOB: ${swimmer.birthDateIso} • Age $age ($ageGroup) • ${swimmer.licenseId}",
                                                color = AquaTextSecondary,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            repeat(cardColumns - rowSwimmers.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                DashboardTab.MEET_SETUP -> {
                    item {
                        MeetSetupEditorCard(ws.meet, onSave = { name, venue, city, start, cutoff, course, ruleset, lanes, strat ->
                            viewModel.updateMeetDetails(name, venue, city, start, cutoff, course, ruleset, lanes, strat)
                        })
                    }
                    item {
                        AppUpdatesSetupCard(
                            status = uiState.appUpdateStatus,
                            onCheckNow = { viewModel.checkForAppUpdates(silent = false) },
                            onOpenDownload = { url -> AppUpdateChecker.openReleasePage(context, url) }
                        )
                    }
                }
            }
        }
    }

    if (showNewMeetDialog) {
        NewMeetDialog(
            onDismiss = { showNewMeetDialog = false },
            onCreate = { name, venue, city, course, lanes, ruleset ->
                viewModel.createNewMeet(name, venue, city, course, lanes, ruleset)
                showNewMeetDialog = false
            }
        )
    }

    if (showAddSessionDialog) {
        AddSessionDialog(
            defaultDate = ws.meet.startDateIso,
            onDismiss = { showAddSessionDialog = false },
            onAdd = { name, date, warmup, start ->
                viewModel.addSession(name, date, warmup, start)
                showAddSessionDialog = false
            }
        )
    }

    if (showAddEventDialog) {
        AddEventDialog(
            sessions = ws.sessions,
            defaultSessionId = uiState.selectedSessionId ?: ws.sessions.firstOrNull()?.id ?: "",
            onDismiss = { showAddEventDialog = false },
            onAdd = { sId, dist, stroke, gender, ageGroup, multiAges, format, finalsCount ->
                viewModel.addEvent(sId, dist, stroke, gender, ageGroup, multiAges, format, finalsCount)
                showAddEventDialog = false
            }
        )
    }

    if (showAddClubDialog) {
        AddClubDialog(
            onDismiss = { showAddClubDialog = false },
            onAdd = { code, name, region, country ->
                viewModel.addClub(code, name, region, country)
                showAddClubDialog = false
            }
        )
    }

    if (showAddSwimmerDialog) {
        AddSwimmerDialog(
            clubs = ws.clubs,
            onDismiss = { showAddSwimmerDialog = false },
            onAdd = { clubId, first, last, dob, gender, license ->
                viewModel.addSwimmer(clubId, first, last, dob, gender, license)
                showAddSwimmerDialog = false
            }
        )
    }
}

@Composable
private fun EventScheduleGlassCard(
    event: SwimEvent,
    meet: Meet,
    session: Session?,
    eventEntries: List<SwimEntry>,
    clubs: List<Club>,
    onOpenSeeding: () -> Unit,
    onOpenTiming: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimens = LocalAdaptiveDimens.current
    val allLanes = event.heats.flatMap { it.lanes }
    val resultTimes = allLanes.mapNotNull { it.resultTimeMs }.sorted()
    val seedTimes = eventEntries.mapNotNull { it.effectiveSeedTimeMs }.sorted()
    val displayTimes = if (resultTimes.size >= 2) resultTimes else seedTimes
    val leadTimeMs = resultTimes.firstOrNull() ?: seedTimes.firstOrNull()
    val brokenRecordCount = allLanes.sumOf { it.brokenRecords.size }
    val clubBadges = eventEntries
        .mapNotNull { ent -> clubs.find { it.id == ent.clubId }?.code?.firstOrNull()?.uppercaseChar() }
        .distinct()
        .ifEmpty { listOf('L', 'F') }
        .take(4)

    val sparkValues = if (displayTimes.size >= 2) {
        displayTimes.take(16).map { it.toFloat() }
    } else {
        listOf(51.4f, 49.8f, 50.3f, 48.9f, 49.2f, 47.8f)
    }
    val minLabel = displayTimes.firstOrNull()?.let { TimeFormatters.formatSwimTime(it) } ?: "47.2"
    val maxLabel = displayTimes.lastOrNull()?.let { TimeFormatters.formatSwimTime(it) } ?: "54.0"

    GlassCard(
        modifier = modifier,
        elevated = true,
        accentBorder = if (event.status == EventStatus.IN_PROGRESS) AquaCyan else null
    ) {
        Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceSm)
        ) {
            // Card Header: Circular Avatar Crest + Title + Timestamp & Location Pin
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(NavBarGradientStart, NavBarGradientEnd)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "E${event.eventNumber}",
                            color = androidx.compose.ui.graphics.Color.White,
                            style = TabularTimeStyle.copy(
                                fontSize = MaterialTheme.typography.labelLarge.fontSize,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Session ${session?.sessionNumber ?: 1} • ${meet.course.label}",
                            color = AquaTextPrimary,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${session?.dateIso ?: meet.startDateIso} at ${session?.startTime ?: "09:00"}",
                            color = AquaTextMuted,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = AquaTextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = meet.venue,
                                color = AquaTextMuted,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                EventStatusBadge(status = event.status)
            }

            // Bold Event Title matching Feed activity title
            Text(
                text = "${event.title} (${event.heatFormat.label})",
                color = AquaTextPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // 3-Column Metric Row matching Distance / Duration / Pace
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1.2f)) {
                    Text("Lead Time", color = AquaTextMuted, style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = TimeFormatters.formatSwimTime(leadTimeMs),
                        color = AquaTextPrimary,
                        style = TabularTimeStyle.copy(fontSize = dimens.metricValueSp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
                Column(modifier = Modifier.weight(0.9f)) {
                    Text("Distance", color = AquaTextMuted, style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "${event.distanceMeters}m",
                        color = AquaTextPrimary,
                        style = TabularTimeStyle.copy(fontSize = dimens.timePillSp, fontWeight = FontWeight.SemiBold),
                        maxLines = 1
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("Pool Format", color = AquaTextMuted, style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = "${event.heats.size} Heats • ${meet.laneCount}L",
                        color = AquaTextPrimary,
                        style = TabularTimeStyle.copy(fontSize = dimens.timePillSp, fontWeight = FontWeight.SemiBold),
                        maxLines = 1
                    )
                }
            }

            // Clean area sparkline chart inside card
            LapFlowFeedSparkline(
                values = sparkValues,
                minLabel = minLabel,
                maxLabel = maxLabel
            )

            // Club avatar stack & summary row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val badgeColors = listOf(AquaCyan, AquaEmerald, AquaGold, AquaCoral)
                    Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                        clubBadges.forEachIndexed { idx, letter ->
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(badgeColors[idx % badgeColors.size]),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter.toString(),
                                    color = androidx.compose.ui.graphics.Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(
                        text = "${eventEntries.size} swimmers competing",
                        color = AquaTextSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Text(
                    text = if (brokenRecordCount > 0) "$brokenRecordCount records" else "${event.heats.size} heats",
                    color = if (brokenRecordCount > 0) AquaGold else AquaTextMuted,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (brokenRecordCount > 0) FontWeight.Bold else FontWeight.Normal
                )
            }

            HorizontalDivider(color = GlassBorderSubtle)

            // 2-Button clean footer matching High Five / Comment bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onOpenSeeding,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Filled.FormatListNumbered,
                        contentDescription = null,
                        tint = AquaCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Seed & Start List", color = AquaCyan, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                TextButton(
                    onClick = onOpenTiming,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Filled.Timer,
                        contentDescription = null,
                        tint = if (event.status == EventStatus.IN_PROGRESS) AquaCyan else AquaTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Results & Timing",
                        color = if (event.status == EventStatus.IN_PROGRESS) AquaCyan else AquaTextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyOperationalState(icon: androidx.compose.ui.graphics.vector.ImageVector, message: String) {
    val dimens = LocalAdaptiveDimens.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.spaceXl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = AquaTextMuted, modifier = Modifier.size(34.dp))
            Text(message, color = AquaTextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MeetSetupEditorCard(
    meet: Meet,
    onSave: (String, String, String, String, String, CourseType, MeetRuleset, Int, SeedingStrategy) -> Unit
) {
    val dimens = LocalAdaptiveDimens.current
    var name by remember(meet.id) { mutableStateOf(meet.name) }
    var venue by remember(meet.id) { mutableStateOf(meet.venue) }
    var city by remember(meet.id) { mutableStateOf(meet.city) }
    var startDate by remember(meet.id) { mutableStateOf(meet.startDateIso) }
    var cutoffDate by remember(meet.id) { mutableStateOf(meet.ageCutoffDateIso) }
    var course by remember(meet.id) { mutableStateOf(meet.course) }
    var ruleset by remember(meet.id) { mutableStateOf(meet.ruleset) }
    var laneCount by remember(meet.id) { mutableStateOf(meet.laneCount) }
    var strategy by remember(meet.id) { mutableStateOf(meet.seedingStrategy) }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(dimens.cardPadding + 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Meet Configuration", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Meet Title") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = venue, onValueChange = { venue = it }, label = { Text("Venue") }, modifier = Modifier.weight(1.3f))
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start Date") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = cutoffDate, onValueChange = { cutoffDate = it }, label = { Text("Age Cutoff") }, modifier = Modifier.weight(1f))
            }

            Text("Course Type", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CourseType.entries.forEach { c ->
                    FilterChip(selected = course == c, onClick = { course = c }, label = { Text(c.label) })
                }
            }

            Text("Lanes", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(6, 8, 10).forEach { lc ->
                    FilterChip(selected = laneCount == lc, onClick = { laneCount = lc }, label = { Text("$lc Lanes") })
                }
            }

            Text("Ruleset", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MeetRuleset.entries) { r ->
                    FilterChip(selected = ruleset == r, onClick = { ruleset = r }, label = { Text(r.label) })
                }
            }

            Text("Default Seeding Rule", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SeedingStrategy.entries.forEach { s ->
                    FilterChip(selected = strategy == s, onClick = { strategy = s }, label = { Text(s.label) })
                }
            }

            Button(
                onClick = { onSave(name, venue, city, startDate, cutoffDate, course, ruleset, laneCount, strategy) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_meet_setup_button")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save Meet Settings")
            }
        }
    }
}

@Composable
private fun NewMeetDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, CourseType, Int, MeetRuleset) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var course by remember { mutableStateOf(CourseType.LCM_50) }
    var lanes by remember { mutableStateOf(8) }
    var ruleset by remember { mutableStateOf(MeetRuleset.FINA_AQUATICS) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Create New Swimming Meet", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Meet Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = venue, onValueChange = { venue = it }, label = { Text("Pool / Venue") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CourseType.entries.forEach { c ->
                        FilterChip(selected = course == c, onClick = { course = c }, label = { Text(c.code) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(6, 8, 10).forEach { lc ->
                        FilterChip(selected = lanes == lc, onClick = { lanes = lc }, label = { Text("${lc}L") })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onCreate(name, venue, city, course, lanes, ruleset) }) { Text("Create") }
                }
            }
        }
    }
}

@Composable
private fun AddSessionDialog(
    defaultDate: String,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("Finals Session") }
    var date by remember { mutableStateOf(defaultDate) }
    var warmup by remember { mutableStateOf("16:30") }
    var start by remember { mutableStateOf("17:30") }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Add Meet Session", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Session Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (yyyy-MM-dd)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = warmup, onValueChange = { warmup = it }, label = { Text("Warm-up") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onAdd(name, date, warmup, start) }) { Text("Add Session") }
                }
            }
        }
    }
}

@Composable
private fun AddEventDialog(
    sessions: List<Session>,
    defaultSessionId: String,
    onDismiss: () -> Unit,
    onAdd: (String, Int, Stroke, Gender, String, List<String>, HeatFormat, Int) -> Unit
) {
    var sessionId by remember { mutableStateOf(defaultSessionId) }
    var distance by remember { mutableStateOf(100) }
    var stroke by remember { mutableStateOf(Stroke.FREESTYLE) }
    var gender by remember { mutableStateOf(Gender.MEN) }
    var ageGroup by remember { mutableStateOf("SENIOR") }
    var format by remember { mutableStateOf(HeatFormat.TIMED_FINALS) }
    var finalsCount by remember { mutableStateOf(2) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Add Swimming Event", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)

                Text("Session", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(sessions, key = { it.id }) { s ->
                        FilterChip(selected = sessionId == s.id, onClick = { sessionId = s.id }, label = { Text("S${s.sessionNumber}") })
                    }
                }

                Text("Distance", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(50, 100, 200, 400, 800, 1500)) { d ->
                        FilterChip(selected = distance == d, onClick = { distance = d }, label = { Text("${d}m") })
                    }
                }

                Text("Stroke / Relay", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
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

                Text("Age Group", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("10&U", "11-12", "13-14", "15-17", "SENIOR", "MULTI")) { ag ->
                        FilterChip(selected = ageGroup == ag, onClick = { ageGroup = ag }, label = { Text(ag) })
                    }
                }

                Text("Heat Format", color = AquaTextSecondary, style = MaterialTheme.typography.labelMedium)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    HeatFormat.entries.forEach { hf ->
                        FilterChip(selected = format == hf, onClick = { format = hf }, label = { Text(hf.label) })
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val multi = if (ageGroup == "MULTI") listOf("13-14", "15-17", "SENIOR") else emptyList()
                            onAdd(sessionId, distance, stroke, gender, ageGroup, multi, format, finalsCount)
                        }
                    ) { Text("Add Event") }
                }
            }
        }
    }
}

@Composable
private fun AddClubDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("Metro") }
    var country by remember { mutableStateOf("GBR") }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Register Club / Team", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Club Code (e.g. SHRK)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Club Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Region") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onAdd(code, name, region, country) }) { Text("Save Club") }
                }
            }
        }
    }
}

@Composable
private fun AddSwimmerDialog(
    clubs: List<Club>,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, Gender, String) -> Unit
) {
    var clubId by remember { mutableStateOf(clubs.firstOrNull()?.id ?: "") }
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("2010-05-15") }
    var gender by remember { mutableStateOf(Gender.WOMEN) }
    var license by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Register Swimmer", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(clubs, key = { it.id }) { club ->
                        FilterChip(selected = clubId == club.id, onClick = { clubId = club.id }, label = { Text(club.code) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text("First Name") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text("Last Name") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Birthdate (yyyy-MM-dd)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Gender.WOMEN, Gender.MEN).forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g.label) })
                    }
                }
                OutlinedTextField(value = license, onValueChange = { license = it }, label = { Text("License / Federation ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onAdd(clubId, first, last, dob, gender, license) }) { Text("Register") }
                }
            }
        }
    }
}

@Composable
private fun AppUpdatesSetupCard(
    status: AppUpdateStatus,
    onCheckNow: () -> Unit,
    onOpenDownload: (String) -> Unit
) {
    val dimens = LocalAdaptiveDimens.current
    val accent = when (status) {
        is AppUpdateStatus.UpdateAvailable -> AquaGold
        is AppUpdateStatus.UpToDate -> AquaEmerald
        is AppUpdateStatus.Error -> AquaCoral
        else -> AquaCyan
    }

    GlassCard(
        elevated = true,
        accentBorder = accent.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceSm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = accent)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Lap Flow App Updates",
                        color = AquaTextPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Installed v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE}) • ${AppUpdateChecker.REPO_OWNER}/${AppUpdateChecker.REPO_NAME}",
                        color = AquaTextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            val summaryText = when (status) {
                AppUpdateStatus.Idle -> "Tap Check Now to verify GitHub Releases for newer builds."
                AppUpdateStatus.Checking -> "Checking GitHub Releases..."
                is AppUpdateStatus.UpToDate -> status.latestRelease?.let {
                    "Up to date with ${it.tagName}."
                } ?: "Up to date. No published releases found yet."
                is AppUpdateStatus.UpdateAvailable ->
                    "New release ${status.latestRelease.tagName} is ready (${status.latestRelease.apkName ?: "APK"})."
                is AppUpdateStatus.Error -> "Check failed: ${status.message}"
            }
            Text(
                text = summaryText,
                color = if (status is AppUpdateStatus.UpdateAvailable) AquaGold else AquaTextSecondary,
                style = MaterialTheme.typography.bodySmall
            )

            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCheckNow,
                    enabled = status != AppUpdateStatus.Checking,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("setup_check_updates_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Check for Updates")
                }

                val targetUrl = when (status) {
                    is AppUpdateStatus.UpdateAvailable ->
                        status.latestRelease.apkDownloadUrl ?: status.latestRelease.releasePageUrl
                    is AppUpdateStatus.UpToDate ->
                        status.latestRelease?.releasePageUrl ?: AppUpdateChecker.RELEASES_PAGE_URL
                    else -> AppUpdateChecker.RELEASES_PAGE_URL
                }

                Button(
                    onClick = { onOpenDownload(targetUrl) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("setup_open_releases_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status is AppUpdateStatus.UpdateAvailable) AquaGold else AquaCyanContainer,
                        contentColor = if (status is AppUpdateStatus.UpdateAvailable) androidx.compose.ui.graphics.Color.White else AquaCyan
                    )
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (status is AppUpdateStatus.UpdateAvailable) "Download Update" else "GitHub Releases")
                }
            }
        }
    }
}
