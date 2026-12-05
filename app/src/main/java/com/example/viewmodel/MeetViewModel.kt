package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AquaDeskDatabase
import com.example.data.MeetRepository
import com.example.engine.*
import com.example.model.*
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguagePrefs
import com.example.util.TimeFormatters
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class AppSection(val route: String, val label: String) {
    DASHBOARD("dashboard", "Meet"),
    SEEDING("seeding", "Seeding"),
    TIMING("timing", "Timing"),
    STANDINGS("standings", "Standings"),
    LIVE_EXPORTS("live", "Live & Export")
}

data class MeetUiState(
    val isLoading: Boolean = true,
    val allMeets: List<MeetWorkspace> = emptyList(),
    val workspace: MeetWorkspace = MeetWorkspace.empty(),
    val selectedSessionId: String? = null,
    val selectedEventId: String? = null,
    val selectedRoundType: FinalRoundType? = null,
    val selectedHeatId: String? = null,
    val clubStandings: List<ClubStanding> = emptyList(),
    val highPoints: List<SwimmerHighPoint> = emptyList(),
    val appUpdateStatus: AppUpdateStatus = AppUpdateStatus.Idle,
    val snackbarMessage: String? = null
) {
    val hasActiveMeet: Boolean
        get() = allMeets.isNotEmpty() && workspace.meet.id.isNotBlank()

    val selectedEvent: SwimEvent?
        get() = workspace.events.find { it.id == selectedEventId } ?: workspace.events.firstOrNull()
}

class MeetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MeetRepository = MeetRepository(
        AquaDeskDatabase.getInstance(application).meetWorkspaceDao()
    )

    private val _uiState = MutableStateFlow(MeetUiState())
    val uiState: StateFlow<MeetUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.allMeets.collect { meets ->
                if (meets.isNotEmpty()) {
                    _uiState.update { current ->
                        val active = meets.find { it.meet.id == current.workspace.meet.id } ?: meets.first()
                        val defaultEvId = current.selectedEventId?.takeIf { id -> active.events.any { it.id == id } }
                            ?: active.events.find { it.status == EventStatus.IN_PROGRESS }?.id
                            ?: active.events.firstOrNull()?.id
                        val ev = active.events.find { it.id == defaultEvId }
                        val defaultHeatId = current.selectedHeatId?.takeIf { hId -> ev?.heats?.any { it.id == hId } == true }
                            ?: ev?.heats?.firstOrNull()?.id
                        val (standings, highPts) = ScoringEngine.computeStandings(active)
                        current.copy(
                            isLoading = false,
                            allMeets = meets,
                            workspace = active,
                            selectedEventId = defaultEvId,
                            selectedHeatId = defaultHeatId,
                            clubStandings = standings,
                            highPoints = highPts
                        )
                    }
                } else {
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            allMeets = emptyList(),
                            workspace = MeetWorkspace.empty(),
                            selectedSessionId = null,
                            selectedEventId = null,
                            selectedRoundType = null,
                            selectedHeatId = null,
                            clubStandings = emptyList(),
                            highPoints = emptyList()
                        )
                    }
                }
            }
        }
        checkForAppUpdates(silent = true)
    }

    private fun msg(ar: String, en: String): String =
        if (LanguagePrefs.load(getApplication()) == AppLanguage.ARABIC) ar else en

    fun checkForAppUpdates(silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(appUpdateStatus = AppUpdateStatus.Checking) }
            val result = AppUpdateChecker.checkLatestRelease()
            _uiState.update { state ->
                val msgText = when {
                    silent -> state.snackbarMessage
                    result is AppUpdateStatus.UpdateAvailable -> msg(
                        "يتوفر تحديث جديد (${result.latestRelease.tagName}) على GitHub",
                        "Update ${result.latestRelease.tagName} available on GitHub"
                    )
                    result is AppUpdateStatus.UpToDate -> msg(
                        "التطبيق محدّث بالفعل (v${result.currentVersion})",
                        "Lap Flow is up to date (v${result.currentVersion})"
                    )
                    result is AppUpdateStatus.Error -> msg(
                        "فشل فحص التحديثات: ${result.message}",
                        "Update check failed: ${result.message}"
                    )
                    else -> state.snackbarMessage
                }
                state.copy(appUpdateStatus = result, snackbarMessage = msgText)
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun selectMeet(meetId: String) {
        val found = _uiState.value.allMeets.find { it.meet.id == meetId } ?: return
        val (standings, highPts) = ScoringEngine.computeStandings(found)
        val firstEv = found.events.firstOrNull()
        _uiState.update {
            it.copy(
                workspace = found,
                selectedSessionId = null,
                selectedEventId = firstEv?.id,
                selectedHeatId = firstEv?.heats?.firstOrNull()?.id,
                clubStandings = standings,
                highPoints = highPts
            )
        }
    }

    fun selectSessionFilter(sessionId: String?) {
        _uiState.update { it.copy(selectedSessionId = sessionId) }
    }

    fun selectEvent(eventId: String) {
        val ev = _uiState.value.workspace.events.find { it.id == eventId }
        _uiState.update {
            it.copy(
                selectedEventId = eventId,
                selectedHeatId = ev?.heats?.firstOrNull()?.id,
                selectedRoundType = ev?.heats?.firstOrNull()?.roundType
            )
        }
    }

    fun selectHeat(heatId: String) {
        _uiState.update { it.copy(selectedHeatId = heatId) }
    }

    private fun updateWorkspace(message: String? = null, transform: (MeetWorkspace) -> MeetWorkspace) {
        val currentWs = _uiState.value.workspace
        if (currentWs.meet.id.isBlank()) {
            showMessage(msg("أنشئ بطولة أولاً قبل إضافة البيانات", "Create a meet first before adding data"))
            return
        }
        val next = transform(currentWs)
        val (standings, highPts) = ScoringEngine.computeStandings(next)
        _uiState.update { state ->
            val currentEv = next.events.find { it.id == state.selectedEventId } ?: next.events.firstOrNull()
            val validHeatId = state.selectedHeatId?.takeIf { hId -> currentEv?.heats?.any { it.id == hId } == true }
                ?: currentEv?.heats?.firstOrNull()?.id
            state.copy(
                workspace = next,
                selectedEventId = currentEv?.id,
                selectedHeatId = validHeatId,
                clubStandings = standings,
                highPoints = highPts,
                snackbarMessage = message ?: state.snackbarMessage
            )
        }
        viewModelScope.launch {
            repository.saveWorkspace(next)
        }
    }

    // --- Meet & Session Management ---

    fun updateMeetDetails(
        name: String,
        venue: String,
        city: String,
        startDateIso: String,
        ageCutoffDateIso: String,
        course: CourseType,
        ruleset: MeetRuleset,
        laneCount: Int,
        seedingStrategy: SeedingStrategy
    ) {
        updateWorkspace(msg("تم حفظ إعدادات البطولة", "Meet settings saved")) { ws ->
            ws.copy(
                meet = ws.meet.copy(
                    name = name.ifBlank { ws.meet.name },
                    venue = venue.ifBlank { ws.meet.venue },
                    city = city.ifBlank { ws.meet.city },
                    startDateIso = startDateIso.ifBlank { ws.meet.startDateIso },
                    ageCutoffDateIso = ageCutoffDateIso.ifBlank { ws.meet.ageCutoffDateIso },
                    course = course,
                    ruleset = ruleset,
                    laneCount = laneCount.coerceIn(4, 10),
                    seedingStrategy = seedingStrategy
                )
            )
        }
    }

    fun createNewMeet(
        name: String,
        venue: String,
        city: String,
        course: CourseType,
        laneCount: Int,
        ruleset: MeetRuleset,
        startDateIso: String = "",
        endDateIso: String = "",
        seedingStrategy: SeedingStrategy = SeedingStrategy.CIRCLE_SEED_FINALS,
        sessionCount: Int = 1
    ) {
        val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val resolvedStart = startDateIso.trim().ifBlank { todayIso }
        val resolvedEnd = endDateIso.trim().ifBlank { resolvedStart }
        val yearStr = resolvedStart.take(4).takeIf { it.length == 4 } ?: todayIso.take(4)
        val id = "meet_${UUID.randomUUID().toString().take(8)}"
        val newMeet = Meet(
            id = id,
            name = name.trim().ifBlank { msg("بطولة سباحة جديدة", "New Swimming Meet") },
            venue = venue.trim(),
            city = city.trim(),
            startDateIso = resolvedStart,
            endDateIso = resolvedEnd,
            ageCutoffDateIso = "$yearStr-12-31",
            course = course,
            ruleset = ruleset,
            laneCount = laneCount.coerceIn(4, 10),
            seedingStrategy = seedingStrategy
        )
        val count = sessionCount.coerceIn(1, 3)
        val initialSessions = (1..count).map { idx ->
            val (sName, warm, start) = when (idx) {
                1 -> Triple(msg("الجلسة 1", "Session 1"), "07:30", "08:30")
                2 -> Triple(msg("الجلسة 2", "Session 2"), "15:30", "16:30")
                else -> Triple(msg("الجلسة $idx", "Session $idx"), "08:00", "09:00")
            }
            Session("sess_$idx", idx, sName, resolvedStart, warm, start)
        }
        val ws = MeetWorkspace(
            meet = newMeet,
            sessions = initialSessions,
            events = emptyList(),
            clubs = emptyList(),
            swimmers = emptyList(),
            entries = emptyList(),
            records = emptyList(),
            scoringConfig = ScoringConfig(),
            lastTimingFeedLog = emptyList()
        )
        viewModelScope.launch {
            repository.saveWorkspace(ws)
            _uiState.update {
                it.copy(
                    workspace = ws,
                    selectedSessionId = null,
                    selectedEventId = null,
                    selectedHeatId = null,
                    clubStandings = emptyList(),
                    highPoints = emptyList(),
                    snackbarMessage = msg("تم إنشاء البطولة: ${newMeet.name}", "Created meet: ${newMeet.name}")
                )
            }
        }
    }

    fun addSession(name: String, dateIso: String, warmUp: String, start: String) {
        updateWorkspace(msg("تمت إضافة الجلسة: $name", "Added session: $name")) { ws ->
            val nextNum = (ws.sessions.maxOfOrNull { it.sessionNumber } ?: 0) + 1
            val s = Session("sess_${UUID.randomUUID().toString().take(6)}", nextNum, name, dateIso, warmUp, start)
            ws.copy(sessions = ws.sessions + s)
        }
    }

    fun addEvent(
        sessionId: String,
        distanceMeters: Int,
        stroke: Stroke,
        gender: Gender,
        ageGroupCode: String,
        multiAgeGroups: List<String>,
        heatFormat: HeatFormat,
        finalCount: Int
    ) {
        val evId = "ev_${UUID.randomUUID().toString().take(6)}"
        updateWorkspace(msg("تمت إضافة السباق", "Added Event")) { ws ->
            val nextNum = (ws.events.maxOfOrNull { it.eventNumber } ?: 0) + 1
            val ev = SwimEvent(
                id = evId,
                eventNumber = nextNum,
                sessionId = sessionId,
                distanceMeters = distanceMeters,
                stroke = stroke,
                gender = gender,
                ageGroupCode = ageGroupCode,
                multiAgeGroups = multiAgeGroups,
                heatFormat = heatFormat,
                finalCount = finalCount.coerceIn(1, 3)
            )
            ws.copy(events = ws.events + ev)
        }
        _uiState.update { it.copy(selectedEventId = evId) }
    }

    // --- Clubs, Swimmers & Entries ---

    fun addClub(code: String, name: String, region: String, country: String) {
        val cleanCode = code.trim().uppercase().take(6)
        if (cleanCode.isBlank() || name.isBlank()) return
        updateWorkspace(msg("تمت إضافة النادي $cleanCode", "Club $cleanCode added")) { ws ->
            val club = Club("club_${UUID.randomUUID().toString().take(6)}", cleanCode, name.trim(), region.trim(), country.trim().uppercase().ifBlank { "INT" })
            ws.copy(clubs = ws.clubs + club)
        }
    }

    fun addSwimmer(
        clubId: String,
        firstName: String,
        lastName: String,
        birthDateIso: String,
        gender: Gender,
        licenseId: String
    ) {
        if (firstName.isBlank() || lastName.isBlank()) return
        updateWorkspace(msg("تم تسجيل السباح $firstName $lastName", "Swimmer $firstName $lastName registered")) { ws ->
            val swimmer = Swimmer(
                id = "sw_${UUID.randomUUID().toString().take(6)}",
                clubId = clubId,
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                birthDateIso = birthDateIso.trim(),
                gender = gender,
                licenseId = licenseId.trim()
            )
            ws.copy(swimmers = ws.swimmers + swimmer)
        }
    }

    fun addIndividualEntry(
        eventId: String,
        swimmerId: String,
        entryTimeRaw: String,
        isExhibition: Boolean,
        isTimeTrial: Boolean
    ) {
        val parsedMs = TimeFormatters.parseSwimTimeMs(entryTimeRaw)
        updateWorkspace(msg("تمت إضافة المشاركة", "Entry added")) { ws ->
            val swimmer = ws.swimmers.find { it.id == swimmerId } ?: return@updateWorkspace ws
            val entry = SwimEntry(
                id = "ent_${UUID.randomUUID().toString().take(6)}",
                eventId = eventId,
                clubId = swimmer.clubId,
                swimmerId = swimmer.id,
                entryTimeMs = parsedMs,
                isExhibition = isExhibition,
                isTimeTrial = isTimeTrial
            )
            ws.copy(entries = ws.entries + entry)
        }
    }

    fun addRelayEntry(
        eventId: String,
        clubId: String,
        relayName: String,
        legSwimmerIds: List<String>,
        entryTimeRaw: String,
        isExhibition: Boolean
    ) {
        val parsedMs = TimeFormatters.parseSwimTimeMs(entryTimeRaw)
        updateWorkspace(msg("تمت إضافة فريق التتابع", "Relay entry added")) { ws ->
            val entry = SwimEntry(
                id = "rel_${UUID.randomUUID().toString().take(6)}",
                eventId = eventId,
                clubId = clubId,
                relayName = relayName.ifBlank { "Relay A" },
                relayLegSwimmerIds = legSwimmerIds,
                entryTimeMs = parsedMs,
                isExhibition = isExhibition
            )
            ws.copy(entries = ws.entries + entry)
        }
    }

    fun updateRelayLineup(entryId: String, legSwimmerIds: List<String>) {
        updateWorkspace(msg("تم تحديث تشكيلة التتابع", "Relay lineup updated")) { ws ->
            ws.copy(
                entries = ws.entries.map { e ->
                    if (e.id == entryId) e.copy(relayLegSwimmerIds = legSwimmerIds) else e
                }
            )
        }
    }

    fun updateEntrySeedAndFlags(
        entryId: String,
        seedTimeRaw: String,
        isExhibition: Boolean,
        isTimeTrial: Boolean
    ) {
        val parsedMs = TimeFormatters.parseSwimTimeMs(seedTimeRaw)
        updateWorkspace(msg("تم تحديث المشاركة", "Entry updated")) { ws ->
            ws.copy(
                entries = ws.entries.map { e ->
                    if (e.id == entryId) {
                        e.copy(
                            seedTimeMs = parsedMs,
                            entryTimeMs = parsedMs,
                            isExhibition = isExhibition,
                            isTimeTrial = isTimeTrial
                        )
                    } else e
                }
            )
        }
    }

    fun setEntryStatus(entryId: String, status: EntryStatus, dqCode: String? = null, dqReason: String? = null) {
        updateWorkspace(msg("تم تحديث حالة المشاركة (${status.shortCode})", "Entry marked ${status.shortCode}")) { ws ->
            val updatedEntries = ws.entries.map { e ->
                if (e.id == entryId) e.copy(status = status, dqCode = dqCode, dqReason = dqReason) else e
            }
            val updatedEvents = ws.events.map { ev ->
                ev.copy(
                    heats = ev.heats.map { heat ->
                        heat.copy(
                            lanes = heat.lanes.map { lane ->
                                if (lane.entryId == entryId) {
                                    lane.copy(status = status, dqCode = dqCode, dqReason = dqReason)
                                } else lane
                            }
                        )
                    }
                )
            }
            ws.copy(entries = updatedEntries, events = updatedEvents)
        }
    }

    // --- Seeding & Lane Assignment ---

    fun seedEvent(eventId: String, strategyOverride: SeedingStrategy? = null) {
        updateWorkspace(msg("تم تصنيف التصفيات وتوليد قائمة البدء", "Heats seeded & Start List generated")) { ws ->
            val strategy = strategyOverride ?: ws.meet.seedingStrategy
            val updatedEvents = ws.events.map { ev ->
                if (ev.id == eventId) {
                    SeedingEngine.seedEvent(ev, ws.entries, ws.meet.laneCount, strategy)
                } else ev
            }
            ws.copy(events = updatedEvents)
        }
    }

    fun swapLanes(eventId: String, heatIdA: String, laneA: Int, heatIdB: String, laneB: Int) {
        updateWorkspace(msg("تم تبديل الحارة $laneA والحارة $laneB", "Swapped Lane $laneA & Lane $laneB")) { ws ->
            ws.copy(
                events = ws.events.map { ev ->
                    if (ev.id == eventId) SeedingEngine.swapLanes(ev, heatIdA, laneA, heatIdB, laneB) else ev
                }
            )
        }
    }

    fun generateFinalsFromPrelims(eventId: String) {
        updateWorkspace(msg("تم توليد النهائيات A/B/C من التصفيات", "A/B/C Finals generated from Prelims")) { ws ->
            val entriesById = ws.entries.associateBy { it.id }
            ws.copy(
                events = ws.events.map { ev ->
                    if (ev.id == eventId) SeedingEngine.generateFinalsFromPrelims(ev, entriesById, ws.meet.laneCount) else ev
                }
            )
        }
    }

    // --- Timing Console & Results ---

    fun updateLaneResult(
        eventId: String,
        heatId: String,
        laneNumber: Int,
        resultTimeRaw: String,
        splitsRaw: String,
        reactionRaw: String,
        status: EntryStatus,
        dqCode: String?,
        dqReason: String?
    ) {
        val timeMs = if (status == EntryStatus.ACTIVE) TimeFormatters.parseSwimTimeMs(resultTimeRaw) else null
        val splitsMs = splitsRaw.split(",", ";", "/")
            .mapNotNull { TimeFormatters.parseSwimTimeMs(it.trim()) }
        val reactionMs = reactionRaw.trim().toDoubleOrNull()?.let { Math.round(it * 1000.0) }

        updateWorkspace(msg("تم حفظ نتيجة الحارة $laneNumber", "Saved Lane $laneNumber result")) { ws ->
            val entriesById = ws.entries.associateBy { it.id }
            val targetHeat = ws.events.find { it.id == eventId }?.heats?.find { it.id == heatId }
            val roundType = targetHeat?.roundType ?: FinalRoundType.TIMED_FINAL

            val modifiedEvents = ws.events.map { ev ->
                if (ev.id != eventId) ev else {
                    val withLaneEdit = ev.copy(
                        heats = ev.heats.map { heat ->
                            if (heat.id != heatId) heat else {
                                heat.copy(
                                    lanes = heat.lanes.map { lane ->
                                        if (lane.laneNumber != laneNumber) lane else {
                                            lane.copy(
                                                resultTimeMs = timeMs,
                                                splitsMs = splitsMs,
                                                reactionTimeMs = reactionMs,
                                                status = status,
                                                dqCode = if (status == EntryStatus.DQ) dqCode else null,
                                                dqReason = if (status == EntryStatus.DQ) dqReason else null
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    )
                    ResultsAndTimingEngine.recalculateRoundPlacesAndRecords(
                        event = withLaneEdit,
                        roundType = roundType,
                        course = ws.meet.course,
                        entriesById = entriesById,
                        records = ws.records
                    )
                }
            }
            ws.copy(events = modifiedEvents)
        }
    }

    fun simulateElectronicTimingForHeat(eventId: String, heatId: String, vendorTag: String = "OMEGA_ARES21") {
        val ws = _uiState.value.workspace
        val ev = ws.events.find { it.id == eventId } ?: return
        val heat = ev.heats.find { it.id == heatId } ?: return
        val entriesById = ws.entries.associateBy { it.id }
        val packet = ResultsAndTimingEngine.generateSimulatedTimingPacket(ev, heat, entriesById, vendorTag)
        applyTimingPayload(packet)
    }

    fun applyTimingPayload(payload: String) {
        val parsed = ResultsAndTimingEngine.parseTimingPayload(payload)
        parsed.onFailure { err ->
            showMessage(msg("خطأ في حزمة التوقيت: ${err.message}", "Timing feed error: ${err.message}"))
            return
        }

        val feeds = parsed.getOrThrow()
        if (feeds.isEmpty()) {
            showMessage(msg("لم يتم العثور على صفوف توقيت صالحة", "No valid timing rows parsed"))
            return
        }

        val count = feeds.sumOf { it.laneResults.size }
        updateWorkspace(
            msg("تم تطبيق $count نتيجة من حزمة التوقيت الإلكتروني", "Applied $count lane touches from electronic timing feed")
        ) { ws ->
            val entriesById = ws.entries.associateBy { it.id }
            var currentEvents = ws.events
            val logLines = ws.lastTimingFeedLog.toMutableList()

            feeds.forEach { feed ->
                val targetEvent = currentEvents.find { it.eventNumber == feed.eventNumber }
                    ?: currentEvents.find { it.id == _uiState.value.selectedEventId }
                    ?: return@forEach

                val targetHeat = targetEvent.heats.find { h ->
                    val heatMatch = feed.heatNumber == null || h.heatNumber == feed.heatNumber
                    val roundMatch = feed.roundShortCode == null || h.roundType.shortCode.equals(feed.roundShortCode, ignoreCase = true)
                    heatMatch && roundMatch
                } ?: targetEvent.heats.find { it.id == _uiState.value.selectedHeatId } ?: targetEvent.heats.firstOrNull() ?: return@forEach

                val laneMap = feed.laneResults.associateBy { it.laneNumber }

                currentEvents = currentEvents.map { ev ->
                    if (ev.id != targetEvent.id) ev else {
                        val edited = ev.copy(
                            heats = ev.heats.map { h ->
                                if (h.id != targetHeat.id) h else {
                                    h.copy(
                                        lanes = h.lanes.map { l ->
                                            val incoming = laneMap[l.laneNumber] ?: return@map l
                                            l.copy(
                                                resultTimeMs = incoming.resultTimeMs,
                                                splitsMs = if (incoming.splitsMs.isNotEmpty()) incoming.splitsMs else l.splitsMs,
                                                reactionTimeMs = incoming.reactionTimeMs ?: l.reactionTimeMs,
                                                status = incoming.status,
                                                dqCode = incoming.dqCode
                                            )
                                        }
                                    )
                                }
                            }
                        )
                        ResultsAndTimingEngine.recalculateRoundPlacesAndRecords(
                            event = edited,
                            roundType = targetHeat.roundType,
                            course = ws.meet.course,
                            entriesById = entriesById,
                            records = ws.records
                        )
                    }
                }
                logLines.add(0, "[${feed.source}] Event ${targetEvent.eventNumber} Heat ${targetHeat.heatNumber} (${feed.laneResults.size} lanes)")
            }

            ws.copy(events = currentEvents, lastTimingFeedLog = logLines.take(25))
        }
    }

    fun markEventOfficial(eventId: String) {
        updateWorkspace(msg("تم اعتماد السباق رسمياً وتحديث الترتيب والأرقام", "Event marked OFFICIAL — Standings & Records updated")) { ws ->
            val entriesById = ws.entries.associateBy { it.id }
            val updatedEvents = ws.events.map { ev ->
                if (ev.id != eventId) ev else {
                    var finalized = ev
                    ev.heats.map { it.roundType }.distinct().forEach { round ->
                        finalized = ResultsAndTimingEngine.recalculateRoundPlacesAndRecords(
                            finalized, round, ws.meet.course, entriesById, ws.records
                        )
                    }
                    finalized.copy(
                        status = EventStatus.OFFICIAL,
                        heats = finalized.heats.map { h ->
                            h.copy(
                                isOfficial = true,
                                isCompleted = true,
                                lanes = h.lanes.map { it.copy(isOfficial = true) }
                            )
                        }
                    )
                }
            }
            val ev = updatedEvents.find { it.id == eventId }
            val newLog = if (ev != null) {
                listOf("[OFFICIAL] Event ${ev.eventNumber}: ${ev.title}") + ws.lastTimingFeedLog
            } else ws.lastTimingFeedLog
            ws.copy(events = updatedEvents, lastTimingFeedLog = newLog.take(25))
        }
    }

    // --- Records & Scoring ---

    fun addOrUpdateRecord(
        level: RecordLevel,
        course: CourseType,
        distanceMeters: Int,
        stroke: Stroke,
        gender: Gender,
        ageGroupCode: String,
        timeRaw: String,
        holderName: String,
        holderClub: String,
        dateSetIso: String,
        location: String
    ) {
        val timeMs = TimeFormatters.parseSwimTimeMs(timeRaw) ?: return
        updateWorkspace(msg("تم حفظ الرقم القياسي (${level.shortCode})", "Record saved (${level.shortCode})")) { ws ->
            val rec = SwimRecord(
                id = "rec_${UUID.randomUUID().toString().take(6)}",
                level = level,
                course = course,
                distanceMeters = distanceMeters,
                stroke = stroke,
                gender = gender,
                ageGroupCode = ageGroupCode,
                timeMs = timeMs,
                holderName = holderName.ifBlank { "Record Holder" },
                holderClubOrNation = holderClub.ifBlank { "---" },
                dateSetIso = dateSetIso.ifBlank { ws.meet.startDateIso },
                location = location.ifBlank { ws.meet.city }
            )
            ws.copy(records = ws.records + rec)
        }
    }

    fun updateScoringConfig(
        name: String,
        pointsCsv: String,
        relayMultiplier: Double,
        maxIndivPerClub: Int,
        maxRelayPerClub: Int,
        splitTies: Boolean
    ) {
        val pts = pointsCsv.split(",").mapNotNull { it.trim().toDoubleOrNull() }.ifEmpty {
            listOf(9.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0)
        }
        updateWorkspace(msg("تم تحديث نظام احتساب النقاط", "Scoring system updated")) { ws ->
            ws.copy(
                scoringConfig = ScoringConfig(
                    name = name.ifBlank { ws.scoringConfig.name },
                    individualPoints = pts,
                    relayMultiplier = relayMultiplier.coerceIn(1.0, 4.0),
                    maxIndividualScorersPerClub = maxIndivPerClub.coerceIn(1, 8),
                    maxRelayScorersPerClub = maxRelayPerClub.coerceIn(1, 4),
                    splitPointsOnTie = splitTies
                )
            )
        }
    }

    // --- Import / Export & Reset ---

    fun importWorkspaceJson(json: String) {
        val result = ReportGenerator.importWorkspaceJson(json)
        result.onFailure {
            showMessage(msg("فشل استيراد JSON: ${it.message}", "JSON import failed: ${it.message}"))
        }.onSuccess { imported ->
            viewModelScope.launch {
                repository.saveWorkspace(imported)
                selectMeet(imported.meet.id)
                showMessage(msg("تم استيراد البطولة: ${imported.meet.name}", "Imported meet: ${imported.meet.name}"))
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllMeets()
            showMessage(msg("تم مسح جميع البيانات", "All data cleared"))
        }
    }
}
