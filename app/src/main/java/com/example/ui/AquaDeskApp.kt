package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.engine.AppUpdateChecker
import com.example.engine.AppUpdateStatus
import com.example.model.EventStatus
import com.example.ui.components.AuroraGlassBackdrop
import com.example.ui.components.CreateMeetSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.luxSpringPress
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LanguagePrefs
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.AppSection
import com.example.viewmodel.MeetUiState
import com.example.viewmodel.MeetViewModel

private data class NavDestinationItem(
    val section: AppSection,
    val titleSelector: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavDestinationItem(AppSection.DASHBOARD, { it.navFeed }, Icons.Filled.Article, Icons.Outlined.Article),
    NavDestinationItem(AppSection.SEEDING, { it.navSeeding }, Icons.Filled.Pool, Icons.Outlined.Pool),
    NavDestinationItem(AppSection.TIMING, { it.navTiming }, Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavDestinationItem(AppSection.STANDINGS, { it.navAwards }, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    NavDestinationItem(AppSection.LIVE_EXPORTS, { it.navLive }, Icons.Filled.Tv, Icons.Outlined.Tv)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AquaDeskApp(
    viewModel: MeetViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentLanguage by remember { mutableStateOf(LanguagePrefs.load(context)) }
    val strings = remember(currentLanguage) { stringsForLanguage(currentLanguage) }
    val layoutDirection = if (currentLanguage == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    var showOnboarding by rememberSaveable { mutableStateOf(true) }
    var currentSection by remember { mutableStateOf(AppSection.DASHBOARD) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showQuickCreateDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val changeLanguage: (AppLanguage) -> Unit = { lang ->
        currentLanguage = lang
        LanguagePrefs.save(context, lang)
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppStrings provides strings
    ) {
        Crossfade(targetState = showOnboarding, label = "entry_transition") { isEntry ->
            if (isEntry) {
                OnboardingScreen(
                    onEnterApp = { showOnboarding = false },
                    onToggleLanguage = changeLanguage
                )
            } else {
                if (currentSection != AppSection.DASHBOARD) {
                    BackHandler {
                        currentSection = AppSection.DASHBOARD
                    }
                }

                val currentNav = navItems.first { it.section == currentSection }
                val updateAvailable = uiState.appUpdateStatus is AppUpdateStatus.UpdateAvailable
                val liveCount = uiState.workspace.events.count { it.status == EventStatus.IN_PROGRESS }
                val badgeNumber = if (updateAvailable) 1 else liveCount

                AuroraGlassBackdrop(modifier = Modifier.fillMaxSize()) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp

                        Scaffold(
                            containerColor = Color.Transparent,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                CenterAlignedTopAppBar(
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                        containerColor = GlassNavFill,
                                        titleContentColor = AquaTextPrimary
                                    ),
                                    navigationIcon = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { showQuickCreateDialog = true },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("top_quick_create_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.AddCircle,
                                                    contentDescription = strings.newMeetAction,
                                                    tint = AquaTextPrimary
                                                )
                                            }
                                            IconButton(
                                                onClick = { showSearchDialog = true },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("top_search_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Search,
                                                    contentDescription = strings.searchTitle,
                                                    tint = AquaTextPrimary
                                                )
                                            }
                                        }
                                    },
                                    title = {
                                        Text(
                                            text = currentNav.titleSelector(strings),
                                            color = AquaTextPrimary,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = { showUpdateDialog = true },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("app_update_button")
                                        ) {
                                            BadgedBox(
                                                badge = {
                                                    if (badgeNumber > 0) {
                                                        Badge(
                                                            containerColor = if (updateAvailable) AquaGold else AquaCyanDim,
                                                            contentColor = Color.White
                                                        ) {
                                                            Text(badgeNumber.toString(), fontSize = 10.sp)
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Notifications,
                                                    contentDescription = strings.updatesTitle,
                                                    tint = AquaTextPrimary
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { showSettingsDialog = true },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("top_settings_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Settings,
                                                contentDescription = strings.settingsLabel,
                                                tint = AquaTextPrimary
                                            )
                                        }
                                    }
                                )
                            },
                            bottomBar = {
                                if (!useRail) {
                                    LapFlowBlueBottomBar(
                                        currentSection = currentSection,
                                        onSelectSection = { currentSection = it }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = NavBarGradientEnd
                                    ) {
                                        Spacer(Modifier.height(12.dp))
                                        navItems.forEach { item ->
                                            val selected = currentSection == item.section
                                            val title = item.titleSelector(strings)
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { currentSection = item.section },
                                                modifier = Modifier.testTag("nav_${item.section.route}"),
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                        contentDescription = title
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = title,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        maxLines = 1
                                                    )
                                                },
                                                colors = NavigationRailItemDefaults.colors(
                                                    selectedIconColor = AquaCyan,
                                                    selectedTextColor = Color.White,
                                                    indicatorColor = Color.White,
                                                    unselectedIconColor = Color.White.copy(alpha = 0.85f),
                                                    unselectedTextColor = Color.White.copy(alpha = 0.85f)
                                                )
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    val contentModifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 1280.dp)

                                    AnimatedContent(
                                        targetState = currentSection,
                                        transitionSpec = {
                                            val forward = targetState.ordinal >= initialState.ordinal
                                            val enterSlide = slideInHorizontally(
                                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                                            ) { fullWidth -> if (forward) fullWidth / 10 else -fullWidth / 10 }
                                            val exitSlide = slideOutHorizontally(
                                                animationSpec = tween(200, easing = FastOutSlowInEasing)
                                            ) { fullWidth -> if (forward) -fullWidth / 12 else fullWidth / 12 }
                                            (fadeIn(tween(240)) + enterSlide) togetherWith (fadeOut(tween(180)) + exitSlide)
                                        },
                                        modifier = contentModifier,
                                        label = "section_transition"
                                    ) { section ->
                                        when (section) {
                                            AppSection.DASHBOARD -> MeetDashboardScreen(
                                                uiState = uiState,
                                                viewModel = viewModel,
                                                onOpenEventInSeeding = { eventId ->
                                                    viewModel.selectEvent(eventId)
                                                    currentSection = AppSection.SEEDING
                                                },
                                                onOpenEventInTiming = { eventId ->
                                                    viewModel.selectEvent(eventId)
                                                    currentSection = AppSection.TIMING
                                                },
                                                modifier = Modifier.fillMaxSize()
                                            )

                                            AppSection.SEEDING -> EventsSeedingScreen(
                                                uiState = uiState,
                                                viewModel = viewModel,
                                                onGoToTiming = { eventId ->
                                                    viewModel.selectEvent(eventId)
                                                    currentSection = AppSection.TIMING
                                                },
                                                modifier = Modifier.fillMaxSize()
                                            )

                                            AppSection.TIMING -> TimingConsoleScreen(
                                                uiState = uiState,
                                                viewModel = viewModel,
                                                modifier = Modifier.fillMaxSize()
                                            )

                                            AppSection.STANDINGS -> RecordsStandingsScreen(
                                                uiState = uiState,
                                                viewModel = viewModel,
                                                modifier = Modifier.fillMaxSize()
                                            )

                                            AppSection.LIVE_EXPORTS -> LiveBoardExportsScreen(
                                                uiState = uiState,
                                                viewModel = viewModel,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showUpdateDialog) {
                    AppUpdateDialog(
                        status = uiState.appUpdateStatus,
                        onCheckNow = { viewModel.checkForAppUpdates(silent = false) },
                        onOpenDownload = { url -> AppUpdateChecker.openReleasePage(context, url) },
                        onDismiss = { showUpdateDialog = false }
                    )
                }

                if (showSearchDialog) {
                    QuickMeetSearchDialog(
                        uiState = uiState,
                        onSelectEvent = { evId ->
                            viewModel.selectEvent(evId)
                            currentSection = AppSection.TIMING
                            showSearchDialog = false
                        },
                        onDismiss = { showSearchDialog = false }
                    )
                }

                if (showQuickCreateDialog) {
                    CreateMeetSheet(
                        onDismiss = { showQuickCreateDialog = false },
                        onCreate = { name, venue, city, course, lanes, ruleset, startDateIso, strategy, sessionCount ->
                            viewModel.createNewMeet(
                                name = name,
                                venue = venue,
                                city = city,
                                course = course,
                                laneCount = lanes,
                                ruleset = ruleset,
                                startDateIso = startDateIso,
                                seedingStrategy = strategy,
                                sessionCount = sessionCount
                            )
                            currentSection = AppSection.DASHBOARD
                            showQuickCreateDialog = false
                        }
                    )
                }

                if (showSettingsDialog) {
                    LanguageAndSettingsDialog(
                        currentLanguage = currentLanguage,
                        onSelectLanguage = changeLanguage,
                        onOpenEntryScreen = {
                            showSettingsDialog = false
                            showOnboarding = true
                        },
                        onOpenUpdates = {
                            showSettingsDialog = false
                            showUpdateDialog = true
                        },
                        onDismiss = { showSettingsDialog = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun LapFlowBlueBottomBar(
    currentSection: AppSection,
    onSelectSection: (AppSection) -> Unit
) {
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    Surface(
        color = Color.Transparent,
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(NavBarGradientStart, NavBarGradientEnd)
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    val selected = currentSection == item.section
                    val title = item.titleSelector(strings)
                    val interactionSource = remember { MutableInteractionSource() }
                    val itemScale by animateFloatAsState(
                        targetValue = if (selected) 1.0f else 0.94f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "nav_scale_${item.section.route}"
                    )
                    val cardModifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .graphicsLayer {
                            scaleX = itemScale
                            scaleY = itemScale
                        }
                        .luxSpringPress(interactionSource, pressedScale = 0.92f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            if (!selected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelectSection(item.section)
                        }
                        .testTag("nav_${item.section.route}")

                    if (selected) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = 4.dp,
                            modifier = cardModifier
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = item.selectedIcon,
                                    contentDescription = title,
                                    tint = AquaCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = title,
                                    color = AquaCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = cardModifier.padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.unselectedIcon,
                                contentDescription = title,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = title,
                                color = Color.White.copy(alpha = 0.94f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageAndSettingsDialog(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenEntryScreen: () -> Unit,
    onOpenUpdates: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val dimens = LocalAdaptiveDimens.current
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            elevated = true,
            accentBorder = AquaCyan,
            shape = RoundedCornerShape(dimens.heroRadius)
        ) {
            Column(
                modifier = Modifier.padding(dimens.cardPadding + 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.settingsLabel,
                        color = AquaTextPrimary,
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.close, tint = AquaTextSecondary)
                    }
                }

                Text(
                    text = strings.languageSectionTitle,
                    color = AquaTextPrimary,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = strings.languageSectionSubtitle,
                    color = AquaTextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = currentLanguage == lang
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.displayLabel, fontWeight = FontWeight.Bold) },
                            leadingIcon = {
                                if (selected) Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("select_language_${lang.code}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AquaCyanContainer,
                                selectedLabelColor = AquaCyan
                            )
                        )
                    }
                }

                HorizontalDivider(color = GlassBorderSubtle)

                OutlinedButton(
                    onClick = onOpenUpdates,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.updatesTitle)
                }

                OutlinedButton(
                    onClick = onOpenEntryScreen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Waves, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (currentLanguage == AppLanguage.ARABIC) "عرض شاشة الترحيب" else "View Welcome Screen"
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickMeetSearchDialog(
    uiState: MeetUiState,
    onSelectEvent: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val dimens = LocalAdaptiveDimens.current
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val matchingEvents = uiState.workspace.events.filter {
        q.isBlank() || it.title.lowercase().contains(q) || strings.eventTitle(it).lowercase().contains(q) || "e${it.eventNumber}".contains(q)
    }
    val matchingSwimmers = uiState.workspace.swimmers.filter {
        q.isNotBlank() && (it.fullName.lowercase().contains(q) || it.licenseId.lowercase().contains(q))
    }.take(6)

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
                modifier = Modifier.padding(dimens.cardPadding + 2.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.searchTitle,
                        color = AquaTextPrimary,
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.close, tint = AquaTextSecondary)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier.heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(matchingEvents, key = { it.id }) { ev ->
                        Surface(
                            onClick = { onSelectEvent(ev.id) },
                            color = AquaSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GlassBorderSubtle)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "E${ev.eventNumber} • ${strings.eventTitle(ev)}",
                                    color = AquaTextPrimary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = AquaCyan)
                            }
                        }
                    }
                    items(matchingSwimmers, key = { it.id }) { sw ->
                        val clubCode = uiState.workspace.clubs.find { it.id == sw.clubId }?.code ?: "---"
                        Surface(
                            color = AquaSurfaceHigh,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(sw.fullName, color = AquaTextPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text(clubCode, color = AquaCyan, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun AppUpdateDialog(
    status: AppUpdateStatus,
    onCheckNow: () -> Unit,
    onOpenDownload: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val dimens = LocalAdaptiveDimens.current
    val strings = LocalAppStrings.current
    val accent = when (status) {
        is AppUpdateStatus.UpdateAvailable -> AquaGold
        is AppUpdateStatus.UpToDate -> AquaEmerald
        is AppUpdateStatus.Error -> AquaCoral
        else -> AquaCyan
    }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            elevated = true,
            accentBorder = accent,
            shape = RoundedCornerShape(dimens.heroRadius),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(dimens.cardPadding + 4.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (status is AppUpdateStatus.UpdateAvailable) Icons.Filled.NewReleases else Icons.Filled.SystemUpdate,
                            contentDescription = null,
                            tint = accent
                        )
                        Column {
                            Text(
                                text = strings.updatesTitle,
                                color = AquaTextPrimary,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "${strings.installedVersionPrefix} v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                color = AquaTextSecondary,
                                style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.close,
                            tint = AquaTextSecondary
                        )
                    }
                }

                Surface(
                    color = AquaSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(dimens.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        when (status) {
                            AppUpdateStatus.Idle, AppUpdateStatus.Checking -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = AquaCyan
                                    )
                                    Text(
                                        text = "${strings.checkingGithubReleases} (${AppUpdateChecker.REPO_OWNER}/${AppUpdateChecker.REPO_NAME})...",
                                        color = AquaTextPrimary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            is AppUpdateStatus.UpToDate -> {
                                Text(
                                    text = strings.upToDateTitle,
                                    color = AquaEmerald,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                val remoteTag = status.latestRelease?.tagName
                                Text(
                                    text = if (remoteTag != null) {
                                        "${strings.upToDateWithTag} $remoteTag"
                                    } else {
                                        strings.upToDateNoRelease
                                    },
                                    color = AquaTextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            is AppUpdateStatus.UpdateAvailable -> {
                                val rel = status.latestRelease
                                Text(
                                    text = "${strings.newVersionAvailable} ${rel.tagName}",
                                    color = AquaGold,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!rel.apkName.isNullOrBlank()) {
                                    val sizeMb = rel.apkSizeBytes?.let { bytes ->
                                        String.format(java.util.Locale.US, " (%.1f MB)", bytes / (1024.0 * 1024.0))
                                    } ?: ""
                                    Text(
                                        text = "${strings.packageLabel} ${rel.apkName}$sizeMb",
                                        color = AquaCyan,
                                        style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize)
                                    )
                                }
                                if (rel.releaseNotes.isNotBlank()) {
                                    Text(
                                        text = rel.releaseNotes.take(400),
                                        color = AquaTextSecondary,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            is AppUpdateStatus.Error -> {
                                Text(
                                    text = strings.updateCheckFailed,
                                    color = AquaCoral,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = status.message,
                                    color = AquaTextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                Text(
                    text = strings.updateInfoFooter,
                    color = AquaTextMuted,
                    style = MaterialTheme.typography.bodySmall
                )

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCheckNow,
                        enabled = status != AppUpdateStatus.Checking,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("check_updates_now_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.checkNow)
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
                            .testTag("download_release_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (status is AppUpdateStatus.UpdateAvailable) AquaGold else AquaCyan,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (status is AppUpdateStatus.UpdateAvailable) {
                                strings.downloadRelease
                            } else {
                                strings.openReleases
                            }
                        )
                    }
                }
            }
        }
    }
}
