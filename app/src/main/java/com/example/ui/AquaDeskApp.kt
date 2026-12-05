package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.R
import com.example.engine.AppUpdateChecker
import com.example.engine.AppUpdateStatus
import com.example.model.EventStatus
import com.example.ui.components.AuroraGlassBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.AppSection
import com.example.viewmodel.MeetUiState
import com.example.viewmodel.MeetViewModel

private data class NavDestinationItem(
    val section: AppSection,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavDestinationItem(AppSection.DASHBOARD, "Feed", Icons.Filled.Article, Icons.Outlined.Article),
    NavDestinationItem(AppSection.SEEDING, "Seeding", Icons.Filled.Pool, Icons.Outlined.Pool),
    NavDestinationItem(AppSection.TIMING, "Timing", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavDestinationItem(AppSection.STANDINGS, "Awards", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    NavDestinationItem(AppSection.LIVE_EXPORTS, "Live", Icons.Filled.Tv, Icons.Outlined.Tv)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AquaDeskApp(
    viewModel: MeetViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showOnboarding by rememberSaveable { mutableStateOf(true) }
    var currentSection by remember { mutableStateOf(AppSection.DASHBOARD) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showQuickCreateDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Crossfade(targetState = showOnboarding, label = "entry_transition") { isEntry ->
        if (isEntry) {
            OnboardingScreen(
                onEnterApp = { showOnboarding = false }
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
                                                contentDescription = "New Meet",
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
                                                contentDescription = stringResource(R.string.search_meet),
                                                tint = AquaTextPrimary
                                            )
                                        }
                                    }
                                },
                                title = {
                                    Text(
                                        text = currentNav.title,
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
                                                contentDescription = stringResource(R.string.app_updates_title),
                                                tint = AquaTextPrimary
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { showOnboarding = true },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("top_settings_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Settings,
                                            contentDescription = "Entry & Settings",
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
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { currentSection = item.section },
                                            modifier = Modifier.testTag("nav_${item.section.route}"),
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.title
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = item.title,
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

                                when (currentSection) {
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
                                        modifier = contentModifier
                                    )

                                    AppSection.SEEDING -> EventsSeedingScreen(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        onGoToTiming = { eventId ->
                                            viewModel.selectEvent(eventId)
                                            currentSection = AppSection.TIMING
                                        },
                                        modifier = contentModifier
                                    )

                                    AppSection.TIMING -> TimingConsoleScreen(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        modifier = contentModifier
                                    )

                                    AppSection.STANDINGS -> RecordsStandingsScreen(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        modifier = contentModifier
                                    )

                                    AppSection.LIVE_EXPORTS -> LiveBoardExportsScreen(
                                        uiState = uiState,
                                        viewModel = viewModel,
                                        modifier = contentModifier
                                    )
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
                QuickCreateMeetDialog(
                    onCreate = { name, venue, city ->
                        viewModel.createNewMeet(
                            name = name,
                            venue = venue,
                            city = city,
                            course = com.example.model.CourseType.LCM_50,
                            laneCount = 8,
                            ruleset = com.example.model.MeetRuleset.FINA_AQUATICS
                        )
                        currentSection = AppSection.DASHBOARD
                        showQuickCreateDialog = false
                    },
                    onDismiss = { showQuickCreateDialog = false }
                )
            }
        }
    }
}

@Composable
private fun LapFlowBlueBottomBar(
    currentSection: AppSection,
    onSelectSection: (AppSection) -> Unit
) {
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
                    val cardModifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectSection(item.section) }
                        .testTag("nav_${item.section.route}")

                    if (selected) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = 3.dp,
                            modifier = cardModifier
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = item.selectedIcon,
                                    contentDescription = item.title,
                                    tint = AquaCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.title,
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
                                contentDescription = item.title,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.title,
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
private fun QuickMeetSearchDialog(
    uiState: MeetUiState,
    onSelectEvent: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val dimens = LocalAdaptiveDimens.current
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val matchingEvents = uiState.workspace.events.filter {
        q.isBlank() || it.title.lowercase().contains(q) || "e${it.eventNumber}".contains(q)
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
                        text = stringResource(R.string.search_meet),
                        color = AquaTextPrimary,
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close_label), tint = AquaTextSecondary)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search event, swimmer, or license...") },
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
                                    text = "E${ev.eventNumber} • ${ev.title}",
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
private fun QuickCreateMeetDialog(
    onCreate: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(elevated = true, accentBorder = AquaCyan) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Create New Swim Meet", color = AquaTextPrimary, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Meet Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Pool Venue") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onCreate(name, venue, city) },
                        colors = ButtonDefaults.buttonColors(containerColor = AquaCyan, contentColor = Color.White)
                    ) {
                        Text("Create Meet")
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
                                text = stringResource(R.string.app_updates_title),
                                color = AquaTextPrimary,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Installed v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                                color = AquaTextSecondary,
                                style = TabularTimeStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.close_label),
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
                                        text = "Checking GitHub Releases (${AppUpdateChecker.REPO_OWNER}/${AppUpdateChecker.REPO_NAME})...",
                                        color = AquaTextPrimary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            is AppUpdateStatus.UpToDate -> {
                                Text(
                                    text = "Up to Date",
                                    color = AquaEmerald,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                val remoteTag = status.latestRelease?.tagName
                                Text(
                                    text = if (remoteTag != null) {
                                        "Latest GitHub release $remoteTag matches your installed version."
                                    } else {
                                        "No newer release published yet on GitHub Releases."
                                    },
                                    color = AquaTextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            is AppUpdateStatus.UpdateAvailable -> {
                                val rel = status.latestRelease
                                Text(
                                    text = "New Version Available: ${rel.tagName}",
                                    color = AquaGold,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!rel.apkName.isNullOrBlank()) {
                                    val sizeMb = rel.apkSizeBytes?.let { bytes ->
                                        String.format(java.util.Locale.US, " (%.1f MB)", bytes / (1024.0 * 1024.0))
                                    } ?: ""
                                    Text(
                                        text = "Package: ${rel.apkName}$sizeMb",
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
                                    text = "Update Check Failed",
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
                    text = "Updates are fetched from github.com/${AppUpdateChecker.REPO_OWNER}/${AppUpdateChecker.REPO_NAME}/releases and downloaded via your device browser using the same signing key for seamless in-place updates.",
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
                        Text(stringResource(R.string.check_for_updates))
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
                                stringResource(R.string.download_release)
                            } else {
                                stringResource(R.string.open_github_releases)
                            }
                        )
                    }
                }
            }
        }
    }
}
