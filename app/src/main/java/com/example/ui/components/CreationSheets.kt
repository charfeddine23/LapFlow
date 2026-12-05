package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*
import com.example.util.TimeFormatters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun isoDateWithOffset(daysOffset: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysOffset)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

private fun upcomingWeekendIso(): String {
    val cal = Calendar.getInstance()
    val day = cal.get(Calendar.DAY_OF_WEEK)
    val delta = when {
        day < Calendar.FRIDAY -> Calendar.FRIDAY - day
        day == Calendar.FRIDAY -> 0
        else -> 6
    }
    cal.add(Calendar.DAY_OF_YEAR, delta)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

private fun suggestClubCode(name: String): String {
    val words = name.trim()
        .split(Regex("[\\s\\-_]+"))
        .filter { it.isNotBlank() }
    if (words.isEmpty()) return ""
    val asciiLetters = words.mapNotNull { w ->
        val clean = w.filter { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }
        clean.takeIf { it.isNotBlank() }
    }
    return when {
        asciiLetters.size >= 2 -> asciiLetters.take(4).joinToString("") { it.first().uppercaseChar().toString() }
        asciiLetters.size == 1 -> asciiLetters.first().take(4).uppercase(Locale.US)
        else -> ""
    }
}

@Composable
private fun SheetHeaderBar(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    accent: Color = AquaCyan,
    onClose: () -> Unit
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(NavBarGradientStart, NavBarGradientEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = AquaTextPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = accent,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Filled.Close, contentDescription = strings.close, tint = AquaTextSecondary)
        }
    }
}

@Composable
private fun SheetLabel(text: String) {
    Text(
        text = text,
        color = AquaTextSecondary,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun StickySheetActions(
    primaryLabel: String,
    primaryEnabled: Boolean = true,
    primaryTestTag: String,
    secondaryLabel: String? = null,
    secondaryEnabled: Boolean = true,
    onCancel: () -> Unit,
    onSecondary: (() -> Unit)? = null,
    onPrimary: () -> Unit
) {
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    val primaryInteraction = remember { MutableInteractionSource() }

    HorizontalDivider(color = GlassBorderSubtle)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onSecondary != null && secondaryLabel != null) {
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSecondary()
                },
                enabled = secondaryEnabled,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.PlaylistAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(secondaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        } else {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.height(48.dp)
            ) {
                Text(strings.cancel)
            }
        }

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onPrimary()
            },
            enabled = primaryEnabled,
            interactionSource = primaryInteraction,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AquaCyan,
                contentColor = Color.White
            ),
            modifier = Modifier
                .weight(1.15f)
                .height(48.dp)
                .luxSpringPress(primaryInteraction, pressedScale = 0.965f)
                .testTag(primaryTestTag)
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(primaryLabel, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateMeetSheet(
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        venue: String,
        city: String,
        course: CourseType,
        laneCount: Int,
        ruleset: MeetRuleset,
        startDateIso: String,
        seedingStrategy: SeedingStrategy,
        sessionCount: Int
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val todayIso = remember { isoDateWithOffset(0) }
    val tomorrowIso = remember { isoDateWithOffset(1) }
    val weekendIso = remember { upcomingWeekendIso() }

    var name by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var startDateIso by remember { mutableStateOf(todayIso) }
    var course by remember { mutableStateOf(CourseType.LCM_50) }
    var lanes by remember { mutableIntStateOf(8) }
    var ruleset by remember { mutableStateOf(MeetRuleset.FINA_AQUATICS) }
    var strategy by remember { mutableStateOf(SeedingStrategy.CIRCLE_SEED_FINALS) }
    var sessionCount by remember { mutableIntStateOf(1) }
    var showAdvanced by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AquaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = AquaBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
        ) {
            SheetHeaderBar(
                icon = Icons.Filled.Pool,
                title = strings.createNewMeetTitle,
                subtitle = "${strings.courseLabel(course)} • $lanes ${strings.lanesLabel}",
                onClose = onDismiss
            )

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SheetLabel(strings.quickTemplatesLabel)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        val active = course == CourseType.SCM_25 && lanes == 8
                        FilterChip(
                            selected = active,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                course = CourseType.SCM_25
                                lanes = 8
                                ruleset = MeetRuleset.FINA_AQUATICS
                            },
                            leadingIcon = { Icon(Icons.Filled.FlashOn, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(strings.templateShortCourse) }
                        )
                    }
                    item {
                        val active = course == CourseType.LCM_50 && lanes == 8
                        FilterChip(
                            selected = active,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                course = CourseType.LCM_50
                                lanes = 8
                                ruleset = MeetRuleset.FINA_AQUATICS
                            },
                            leadingIcon = { Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(strings.templateOlympic) }
                        )
                    }
                    item {
                        val active = course == CourseType.SCM_25 && lanes == 6
                        FilterChip(
                            selected = active,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                course = CourseType.SCM_25
                                lanes = 6
                                ruleset = MeetRuleset.FINA_AQUATICS
                            },
                            leadingIcon = { Icon(Icons.Filled.Speed, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(strings.templateSprintDual) }
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.meetNameLabel) },
                    leadingIcon = { Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AquaCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheet_meet_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = venue,
                        onValueChange = { venue = it },
                        label = { Text(strings.venueLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text(strings.cityLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                SheetLabel(strings.quickDatesLabel)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = startDateIso == todayIso,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            startDateIso = todayIso
                        },
                        label = { Text(strings.dateToday) }
                    )
                    FilterChip(
                        selected = startDateIso == tomorrowIso,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            startDateIso = tomorrowIso
                        },
                        label = { Text(strings.dateTomorrow) }
                    )
                    FilterChip(
                        selected = startDateIso == weekendIso,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            startDateIso = weekendIso
                        },
                        label = { Text(strings.dateWeekend) }
                    )
                }

                OutlinedTextField(
                    value = startDateIso,
                    onValueChange = { startDateIso = it },
                    label = { Text(strings.startDateLabel) },
                    leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = AquaCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                SheetLabel(strings.courseLabelTitle)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CourseType.entries.forEach { c ->
                        FilterChip(
                            selected = course == c,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                course = c
                            },
                            label = { Text(strings.courseLabel(c)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AquaCyanContainer,
                                selectedLabelColor = AquaCyan
                            )
                        )
                    }
                }

                SheetLabel(strings.poolLanesTitle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(6, 8, 10).forEach { lc ->
                        val selected = lanes == lc
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                lanes = lc
                            },
                            color = if (selected) AquaCyanContainer else AquaSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (selected) AquaCyan else GlassBorderSubtle),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "$lc ${strings.lanesLabel}",
                                color = if (selected) AquaCyan else AquaTextPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier
                                    .padding(vertical = 10.dp)
                                    .wrapContentWidth(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }

                Surface(
                    onClick = { showAdvanced = !showAdvanced },
                    color = AquaSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GlassBorderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, tint = AquaCyan, modifier = Modifier.size(18.dp))
                            Text(strings.advancedOptionsLabel, color = AquaTextPrimary, style = MaterialTheme.typography.labelLarge)
                        }
                        Icon(
                            imageVector = if (showAdvanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = AquaTextSecondary
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showAdvanced,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SheetLabel(strings.rulesetLabelTitle)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(MeetRuleset.entries) { r ->
                                FilterChip(
                                    selected = ruleset == r,
                                    onClick = { ruleset = r },
                                    label = { Text(strings.rulesetLabel(r)) }
                                )
                            }
                        }

                        SheetLabel(strings.seedingModeTitle)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SeedingStrategy.entries.forEach { s ->
                                FilterChip(
                                    selected = strategy == s,
                                    onClick = { strategy = s },
                                    label = { Text(strings.seedingStrategyLabel(s)) }
                                )
                            }
                        }

                        SheetLabel(strings.initialSessionsLabel)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1, 2, 3).forEach { count ->
                                FilterChip(
                                    selected = sessionCount == count,
                                    onClick = { sessionCount = count },
                                    label = { Text("$count ${strings.sessionsLabel}") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            StickySheetActions(
                primaryLabel = strings.createMeetBtn,
                primaryTestTag = "create_meet_sheet_submit",
                onCancel = onDismiss,
                onPrimary = {
                    onCreate(name, venue, city, course, lanes, ruleset, startDateIso, strategy, sessionCount)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSessionSheet(
    defaultDate: String,
    onDismiss: () -> Unit,
    onAdd: (name: String, date: String, warmup: String, start: String, keepOpen: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    val isAr = strings.language == AppLanguage.ARABIC
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val todayIso = remember { isoDateWithOffset(0) }
    val baseDate = defaultDate.ifBlank { todayIso }

    var name by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(baseDate) }
    var warmup by remember { mutableStateOf("07:30") }
    var start by remember { mutableStateOf("08:30") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AquaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = AquaBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
        ) {
            SheetHeaderBar(
                icon = Icons.Filled.Schedule,
                title = strings.addSessionTitle,
                subtitle = date,
                onClose = onDismiss
            )

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SheetLabel(strings.quickPresetsLabel)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = start == "08:30",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                name = if (isAr) "الفترة الصباحية" else "Morning Prelims"
                                warmup = "07:30"
                                start = "08:30"
                            },
                            label = { Text(strings.sessionMorningPreset) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = start == "16:00",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                name = if (isAr) "الفترة المسائية" else "Afternoon Heats"
                                warmup = "15:00"
                                start = "16:00"
                            },
                            label = { Text(strings.sessionAfternoonPreset) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = start == "17:30",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                name = if (isAr) "جلسة النهائيات" else "Evening Finals"
                                warmup = "16:30"
                                start = "17:30"
                            },
                            label = { Text(strings.sessionFinalsPreset) }
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.sessionNameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text(strings.dateLabel) },
                    leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = AquaCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = warmup,
                        onValueChange = { warmup = it },
                        label = { Text(strings.warmUpLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = start,
                        onValueChange = { start = it },
                        label = { Text(strings.startTimeLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            StickySheetActions(
                primaryLabel = strings.addSessionBtn,
                primaryEnabled = name.isNotBlank(),
                primaryTestTag = "add_session_sheet_submit",
                secondaryLabel = strings.saveAndAddAnotherBtn,
                secondaryEnabled = name.isNotBlank(),
                onCancel = onDismiss,
                onSecondary = {
                    onAdd(name.trim(), date.trim(), warmup.trim(), start.trim(), true)
                    name = ""
                },
                onPrimary = {
                    onAdd(name.trim(), date.trim(), warmup.trim(), start.trim(), false)
                }
            )
        }
    }
}

private data class EventPreset(
    val label: String,
    val distance: Int,
    val stroke: Stroke,
    val format: HeatFormat = HeatFormat.TIMED_FINALS
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventSheet(
    sessions: List<Session>,
    defaultSessionId: String,
    onDismiss: () -> Unit,
    onAdd: (
        sessionId: String,
        distance: Int,
        stroke: Stroke,
        gender: Gender,
        ageGroup: String,
        multiAges: List<String>,
        format: HeatFormat,
        finalsCount: Int,
        keepOpen: Boolean
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    val isAr = strings.language == AppLanguage.ARABIC
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var sessionId by remember(defaultSessionId, sessions) {
        mutableStateOf(
            defaultSessionId.takeIf { id -> sessions.any { it.id == id } }
                ?: sessions.firstOrNull()?.id
                ?: ""
        )
    }
    var distance by remember { mutableIntStateOf(100) }
    var stroke by remember { mutableStateOf(Stroke.FREESTYLE) }
    var gender by remember { mutableStateOf(Gender.MEN) }
    var ageGroup by remember { mutableStateOf("SENIOR") }
    var selectedMultiAges by remember { mutableStateOf(listOf("13-14", "15-17", "SENIOR")) }
    var format by remember { mutableStateOf(HeatFormat.TIMED_FINALS) }

    val presets = remember(isAr) {
        listOf(
            EventPreset(if (isAr) "50م حرة" else "50 FR", 50, Stroke.FREESTYLE),
            EventPreset(if (isAr) "100م حرة" else "100 FR", 100, Stroke.FREESTYLE),
            EventPreset(if (isAr) "200م حرة" else "200 FR", 200, Stroke.FREESTYLE),
            EventPreset(if (isAr) "50م فراشة" else "50 FL", 50, Stroke.BUTTERFLY),
            EventPreset(if (isAr) "100م صدر" else "100 BR", 100, Stroke.BREASTSTROKE),
            EventPreset(if (isAr) "100م ظهر" else "100 BK", 100, Stroke.BACKSTROKE),
            EventPreset(if (isAr) "200م متنوع" else "200 IM", 200, Stroke.INDIVIDUAL_MEDLEY),
            EventPreset(if (isAr) "4×100م حرة" else "4×100 FR-R", 400, Stroke.FREE_RELAY)
        )
    }

    val previewEvent = SwimEvent(
        id = "preview",
        eventNumber = 0,
        sessionId = sessionId,
        distanceMeters = distance,
        stroke = stroke,
        gender = gender,
        ageGroupCode = ageGroup,
        multiAgeGroups = if (ageGroup == "MULTI") selectedMultiAges else emptyList(),
        heatFormat = format
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AquaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = AquaBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
        ) {
            SheetHeaderBar(
                icon = Icons.Filled.Pool,
                title = strings.addEventTitle,
                subtitle = strings.heatFormatLabel(format),
                onClose = onDismiss
            )

            // Live Event Preview Banner
            Surface(
                color = AquaCyanContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AquaCyan.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Waves, contentDescription = null, tint = AquaCyan, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.livePreviewLabel, color = AquaOnCyanContainer, style = MaterialTheme.typography.labelSmall)
                        AnimatedContent(
                            targetState = strings.eventTitle(previewEvent),
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "event_preview_title"
                        ) { titleText ->
                            Text(
                                text = titleText,
                                color = AquaTextPrimary,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SheetLabel(strings.quickPresetsLabel)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets) { preset ->
                        val active = distance == preset.distance && stroke == preset.stroke
                        FilterChip(
                            selected = active,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                distance = preset.distance
                                stroke = preset.stroke
                                format = preset.format
                            },
                            label = { Text(preset.label, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }

                if (sessions.isNotEmpty()) {
                    SheetLabel(strings.sessionLabel)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sessions, key = { it.id }) { s ->
                            FilterChip(
                                selected = sessionId == s.id,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    sessionId = s.id
                                },
                                label = {
                                    val prefix = if (isAr) "ج${s.sessionNumber}" else "S${s.sessionNumber}"
                                    Text("$prefix • ${s.name}")
                                }
                            )
                        }
                    }
                }

                SheetLabel(strings.distanceLabel)
                val distOptions = if (stroke.isRelay) listOf(200, 400, 800) else listOf(50, 100, 200, 400, 800, 1500)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(distOptions) { d ->
                        val label = if (stroke.isRelay) {
                            if (isAr) "4×${d / 4}م" else "4×${d / 4}m"
                        } else {
                            if (isAr) "${d}م" else "${d}m"
                        }
                        FilterChip(
                            selected = distance == d,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                distance = d
                            },
                            label = { Text(label) }
                        )
                    }
                }

                SheetLabel(strings.strokeRelayLabel)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(Stroke.entries) { st ->
                        FilterChip(
                            selected = stroke == st,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                stroke = st
                                if (st.isRelay && distance !in listOf(200, 400, 800)) {
                                    distance = 400
                                } else if (st == Stroke.INDIVIDUAL_MEDLEY && distance < 100) {
                                    distance = 200
                                }
                            },
                            label = { Text(strings.strokeShort(st)) }
                        )
                    }
                }

                SheetLabel(strings.genderLabel)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Gender.entries.forEach { g ->
                        val selected = gender == g
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                gender = g
                            },
                            color = if (selected) AquaCyanContainer else AquaSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) AquaCyan else GlassBorderSubtle),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = strings.genderLabel(g),
                                color = if (selected) AquaCyan else AquaTextPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier
                                    .padding(vertical = 9.dp)
                                    .wrapContentWidth(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }

                SheetLabel(strings.ageGroupLabel)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("10&U", "11-12", "13-14", "15-17", "SENIOR", "MULTI")) { ag ->
                        FilterChip(
                            selected = ageGroup == ag,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                ageGroup = ag
                            },
                            label = { Text(ag) }
                        )
                    }
                }

                AnimatedVisibility(visible = ageGroup == "MULTI") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("10&U", "11-12", "13-14", "15-17", "SENIOR")) { subAg ->
                            val picked = subAg in selectedMultiAges
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    selectedMultiAges = if (picked && selectedMultiAges.size > 1) {
                                        selectedMultiAges - subAg
                                    } else if (!picked) {
                                        selectedMultiAges + subAg
                                    } else selectedMultiAges
                                },
                                label = { Text(subAg) }
                            )
                        }
                    }
                }

                SheetLabel(strings.heatFormatLabelTitle)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    HeatFormat.entries.forEach { hf ->
                        FilterChip(
                            selected = format == hf,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                format = hf
                            },
                            label = { Text(strings.heatFormatLabel(hf)) }
                        )
                    }
                }
            }

            val finalsCount = when (format) {
                HeatFormat.TIMED_FINALS -> 1
                HeatFormat.HEATS_FINALS -> 2
                HeatFormat.PRELIMS_SEMIS_FINALS -> 3
            }

            StickySheetActions(
                primaryLabel = strings.addEventBtn,
                primaryEnabled = sessionId.isNotBlank(),
                primaryTestTag = "add_event_sheet_submit",
                secondaryLabel = strings.saveAndAddAnotherBtn,
                secondaryEnabled = sessionId.isNotBlank(),
                onCancel = onDismiss,
                onSecondary = {
                    val multi = if (ageGroup == "MULTI") selectedMultiAges else emptyList()
                    onAdd(sessionId, distance, stroke, gender, ageGroup, multi, format, finalsCount, true)
                },
                onPrimary = {
                    val multi = if (ageGroup == "MULTI") selectedMultiAges else emptyList()
                    onAdd(sessionId, distance, stroke, gender, ageGroup, multi, format, finalsCount, false)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClubSheet(
    onDismiss: () -> Unit,
    onAdd: (code: String, name: String, region: String, country: String, keepOpen: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var codeManuallyEdited by remember { mutableStateOf(false) }
    var region by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AquaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = AquaBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
        ) {
            SheetHeaderBar(
                icon = Icons.Filled.Groups,
                title = strings.registerClubTitle,
                subtitle = code.takeIf { it.isNotBlank() },
                onClose = onDismiss
            )

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { updated ->
                        name = updated
                        if (!codeManuallyEdited) {
                            val suggested = suggestClubCode(updated)
                            if (suggested.isNotBlank()) code = suggested
                        }
                    },
                    label = { Text(strings.clubNameLabel) },
                    leadingIcon = { Icon(Icons.Filled.Shield, contentDescription = null, tint = AquaCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        codeManuallyEdited = true
                        code = it.uppercase(Locale.US).take(6)
                    },
                    label = { Text(strings.clubCodeLabel) },
                    supportingText = { Text(strings.codeAutoHint, fontSize = 11.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        label = { Text(strings.regionLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = country,
                        onValueChange = { country = it.uppercase(Locale.US) },
                        label = { Text(strings.countryLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            StickySheetActions(
                primaryLabel = strings.saveClubBtn,
                primaryEnabled = code.isNotBlank() && name.isNotBlank(),
                primaryTestTag = "add_club_sheet_submit",
                secondaryLabel = strings.saveAndAddAnotherBtn,
                secondaryEnabled = code.isNotBlank() && name.isNotBlank(),
                onCancel = onDismiss,
                onSecondary = {
                    onAdd(code, name, region, country, true)
                    name = ""
                    code = ""
                    codeManuallyEdited = false
                },
                onPrimary = {
                    onAdd(code, name, region, country, false)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSwimmerSheet(
    clubs: List<Club>,
    ageCutoffDateIso: String,
    onDismiss: () -> Unit,
    onAdd: (
        clubId: String,
        firstName: String,
        lastName: String,
        dob: String,
        gender: Gender,
        licenseId: String,
        keepOpen: Boolean
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    val isAr = strings.language == AppLanguage.ARABIC
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var clubId by remember(clubs) { mutableStateOf(clubs.firstOrNull()?.id ?: "") }
    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf(Gender.WOMEN) }
    var license by remember { mutableStateOf("") }

    val birthYearBadge = remember(dob, ageCutoffDateIso) {
        if (dob.length >= 10 && dob.count { it == '-' } == 2) {
            val age = TimeFormatters.calculateAgeOnDate(dob, ageCutoffDateIso.ifBlank { isoDateWithOffset(0) })
            val ag = TimeFormatters.ageGroupCodeForAge(age)
            if (isAr) "$age سنة • $ag" else "Age $age • $ag"
        } else null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AquaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = AquaBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
        ) {
            SheetHeaderBar(
                icon = Icons.Filled.PersonAdd,
                title = strings.registerSwimmerTitle,
                subtitle = birthYearBadge ?: clubs.find { it.id == clubId }?.name,
                onClose = onDismiss
            )

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (clubs.isEmpty()) {
                    Surface(
                        color = AquaGoldContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = strings.noClubsYet,
                            color = AquaGold,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(clubs, key = { it.id }) { club ->
                            FilterChip(
                                selected = clubId == club.id,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    clubId = club.id
                                },
                                label = { Text("${club.code} • ${club.name}", maxLines = 1) }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = first,
                        onValueChange = { first = it },
                        label = { Text(strings.firstNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = last,
                        onValueChange = { last = it },
                        label = { Text(strings.lastNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                SheetLabel(strings.genderLabel)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(Gender.WOMEN, Gender.MEN).forEach { g ->
                        val selected = gender == g
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                gender = g
                            },
                            color = if (selected) AquaCyanContainer else AquaSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) AquaCyan else GlassBorderSubtle),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = strings.genderLabel(g),
                                color = if (selected) AquaCyan else AquaTextPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier
                                    .padding(vertical = 9.dp)
                                    .wrapContentWidth(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }

                SheetLabel(strings.birthYearQuickLabel)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(2002, 2004, 2006, 2008, 2010, 2012, 2014)) { year ->
                        FilterChip(
                            selected = dob.startsWith("$year-"),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dob = "$year-01-01"
                            },
                            label = { Text(year.toString(), style = TabularTimeStyle) }
                        )
                    }
                }

                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text(strings.birthdateLabel) },
                    trailingIcon = {
                        if (birthYearBadge != null) {
                            Surface(
                                color = AquaEmeraldContainer,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = birthYearBadge,
                                    color = AquaEmerald,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = license,
                    onValueChange = { license = it },
                    label = { Text(strings.licenseIdLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            StickySheetActions(
                primaryLabel = strings.registerBtn,
                primaryEnabled = clubId.isNotBlank() && first.isNotBlank() && last.isNotBlank(),
                primaryTestTag = "add_swimmer_sheet_submit",
                secondaryLabel = strings.saveAndAddAnotherBtn,
                secondaryEnabled = clubId.isNotBlank() && first.isNotBlank() && last.isNotBlank(),
                onCancel = onDismiss,
                onSecondary = {
                    onAdd(clubId, first, last, dob, gender, license, true)
                    first = ""
                    last = ""
                    license = ""
                },
                onPrimary = {
                    onAdd(clubId, first, last, dob, gender, license, false)
                }
            )
        }
    }
}
