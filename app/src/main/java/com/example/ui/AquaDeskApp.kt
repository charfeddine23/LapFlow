package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AuroraGlassBackdrop
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.AppSection
import com.example.viewmodel.MeetViewModel

private data class NavDestinationItem(
    val section: AppSection,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavDestinationItem(AppSection.DASHBOARD, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavDestinationItem(AppSection.SEEDING, Icons.Filled.FormatListNumbered, Icons.Outlined.FormatListNumbered),
    NavDestinationItem(AppSection.TIMING, Icons.Filled.Timer, Icons.Outlined.Timer),
    NavDestinationItem(AppSection.STANDINGS, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    NavDestinationItem(AppSection.LIVE_EXPORTS, Icons.Filled.Tv, Icons.Outlined.Tv)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AquaDeskApp(
    viewModel: MeetViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentSection by remember { mutableStateOf(AppSection.DASHBOARD) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (currentSection != AppSection.DASHBOARD) {
        BackHandler {
            currentSection = AppSection.DASHBOARD
        }
    }

    AuroraGlassBackdrop(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = GlassNavFill,
                            titleContentColor = AquaTextPrimary
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Waves,
                                    contentDescription = null,
                                    tint = AquaCyan,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = "Lap Flow",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${uiState.workspace.meet.course.label} • ${uiState.workspace.meet.name}",
                                        color = AquaTextSecondary,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = GlassNavFill,
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = currentSection == item.section
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentSection = item.section },
                                    modifier = Modifier.testTag("nav_${item.section.route}"),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.section.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.section.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AquaCyan,
                                        selectedTextColor = AquaCyan,
                                        indicatorColor = AquaCyanContainer,
                                        unselectedIconColor = AquaTextSecondary,
                                        unselectedTextColor = AquaTextSecondary
                                    )
                                )
                            }
                        }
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
                            containerColor = GlassNavFill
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
                                            contentDescription = item.section.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.section.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = AquaCyan,
                                        selectedTextColor = AquaCyan,
                                        indicatorColor = AquaCyanContainer,
                                        unselectedIconColor = AquaTextSecondary,
                                        unselectedTextColor = AquaTextSecondary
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
}
