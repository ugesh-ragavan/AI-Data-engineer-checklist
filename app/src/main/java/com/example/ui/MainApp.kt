package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AnimatedCountText
import com.example.ui.components.AnimatedFireIcon
import com.example.ui.components.CelebrationBannerOverlay
import com.example.ui.components.CelebrationEvent
import com.example.ui.components.ComicCircleIconButton
import com.example.ui.components.ComicHalftoneBackground
import com.example.ui.components.CustomizationSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.theme.AiEngineerJourneyTheme
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.JourneyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: JourneyViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current

    var celebration by remember { mutableStateOf<CelebrationEvent?>(null) }
    var hydrated by remember { mutableStateOf(false) }
    var lastStreak by remember { mutableIntStateOf(0) }
    var lastRoadmapPct by remember { mutableIntStateOf(0) }
    var lastCertPct by remember { mutableIntStateOf(0) }

    val certPercent = remember(state.certifications) {
        val total = state.certifications.size
        if (total == 0) 0 else (state.certifications.count { it.isCompleted } * 100) / total
    }

    LaunchedEffect(state.isLoading, state.autoStreakCount, state.roadmapCombinedPercent, certPercent) {
        if (state.isLoading) return@LaunchedEffect
        if (!hydrated) {
            hydrated = true
            lastStreak = state.autoStreakCount
            lastRoadmapPct = state.roadmapCombinedPercent
            lastCertPct = certPercent
            return@LaunchedEffect
        }
        when {
            state.autoStreakCount > lastStreak -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                celebration = CelebrationEvent.StreakUp(
                    fromStreak = lastStreak,
                    toStreak = state.autoStreakCount
                )
            }
            state.roadmapCombinedPercent > lastRoadmapPct -> {
                celebration = CelebrationEvent.ProgressUp(
                    label = "Roadmap",
                    fromPercent = lastRoadmapPct,
                    toPercent = state.roadmapCombinedPercent
                )
            }
            certPercent > lastCertPct -> {
                celebration = CelebrationEvent.ProgressUp(
                    label = "Certificates",
                    fromPercent = lastCertPct,
                    toPercent = certPercent
                )
            }
        }
        lastStreak = state.autoStreakCount
        lastRoadmapPct = state.roadmapCombinedPercent
        lastCertPct = certPercent
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackup(uri)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importBackup(uri)
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BackHandler(enabled = state.selectedTab != JourneyTab.DASHBOARD && !state.isCustomizationOpen) {
        viewModel.selectTab(JourneyTab.DASHBOARD)
    }

    AiEngineerJourneyTheme(darkTheme = state.settings.isDarkTheme) {
        val extra = JourneyTheme.extraColors
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 840.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Minimal AI Engineer Journey logo badge
                                Surface(
                                    modifier = Modifier.size(38.dp),
                                    shape = CircleShape,
                                    color = Color(0xFF151724),
                                    border = BorderStroke(1.6.dp, extra.cardBorder)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ai_journey_logo),
                                        contentDescription = "Engineer Checklist logo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .scale(1.24f)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = state.settings.journeyTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        actions = {
                            // Top auto-computed real-calendar streak pill
                            Surface(
                                modifier = Modifier
                                    .padding(end = 2.dp)
                                    .testTag("top_streak_pill"),
                                shape = RoundedCornerShape(50),
                                color = if (state.autoStreakCount > 0) extra.badgeCyan else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.5.dp, extra.inkStroke)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    AnimatedFireIcon(
                                        streakCount = state.autoStreakCount,
                                        isActiveToday = state.isTodayActiveForStreak,
                                        tint = if (state.autoStreakCount > 0) extra.streakIcon else extra.textMuted,
                                        size = 15.dp,
                                        contentDescription = "Daily activity streak"
                                    )
                                    AnimatedCountText(
                                        count = state.autoStreakCount,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (state.autoStreakCount > 0) extra.contrastInkOn(extra.badgeCyan) else extra.textMuted
                                    )
                                }
                            }
                            ComicCircleIconButton(
                                onClick = { viewModel.toggleTheme() },
                                icon = if (state.settings.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle dark or light theme",
                                iconTint = if (state.settings.isDarkTheme) extra.highlightYellow else ComicInkBlack,
                                testTag = "header_theme_toggle"
                            )
                            ComicCircleIconButton(
                                onClick = { viewModel.setCustomizationOpen(true) },
                                icon = Icons.Rounded.Tune,
                                contentDescription = "Customize and settings",
                                iconTint = MaterialTheme.colorScheme.onSurface,
                                testTag = "header_customize_button"
                            )
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        ComicBottomNavBar(
                            selectedTab = state.selectedTab,
                            onSelectTab = { viewModel.selectTab(it) }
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
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            NavItemSpec.entries.forEach { item ->
                                NavigationRailItem(
                                    selected = state.selectedTab == item.tab,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        ComicHalftoneBackground()
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center)
                            )
                        } else {
                            Crossfade(
                                targetState = state.selectedTab,
                                label = "main_tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    JourneyTab.DASHBOARD -> DashboardScreen(
                                        state = state,
                                        onOpenRoadmap = { viewModel.selectTab(JourneyTab.ROADMAP) },
                                        onOpenRoadmapTrack = { track ->
                                            viewModel.selectRoadmapTrack(track)
                                            viewModel.selectTab(JourneyTab.ROADMAP)
                                        },
                                        onSelectCalendarDate = { viewModel.selectCalendarDate(it) },
                                        onJumpCalendarToToday = { viewModel.jumpCalendarToToday() },
                                        onSaveDailyLogNote = { day, notes -> viewModel.saveDailyLogNote(day, notes) },
                                        onToggleMilestone = { id, done -> viewModel.toggleMilestoneCompleted(id, done) },
                                        onAddProject = { title, desc, stack, week -> viewModel.addProject(title, desc, stack, week) },
                                        onDeleteProject = { proj -> viewModel.deleteProject(proj) },
                                        onAddMilestone = { pid, title -> viewModel.addMilestone(pid, title) },
                                        onToggleCertification = { id, done -> viewModel.toggleCertificationCompleted(id, done) },
                                        onAddCertification = { track, course, cred, time, best ->
                                            viewModel.addCertification(track, course, cred, time, best)
                                        },
                                        onDeleteCertification = { cert -> viewModel.deleteCertification(cert) },
                                        onOpenCustomize = { viewModel.setCustomizationOpen(true) }
                                    )

                                    JourneyTab.ROADMAP -> RoadmapScreen(
                                        state = state,
                                        onSelectTrack = { viewModel.selectRoadmapTrack(it) },
                                        onToggleItem = { id, done -> viewModel.toggleRoadmapItemCompleted(id, done) },
                                        onToggleSubtopic = { item, sub -> viewModel.toggleRoadmapSubtopicCompleted(item, sub) },
                                        onAddItem = { secNum, secTitle, title, subtopics, resource ->
                                            viewModel.addRoadmapItem(secNum, secTitle, title, subtopics, resource)
                                        },
                                        onUpdateItem = { viewModel.updateRoadmapItem(it) },
                                        onDeleteItem = { viewModel.deleteRoadmapItem(it) }
                                    )
                                }
                            }
                        }

                        CelebrationBannerOverlay(
                            event = celebration,
                            onDismiss = { celebration = null },
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }
                }
            }

            if (state.isCustomizationOpen) {
                CustomizationSheet(
                    state = state,
                    onDismiss = { viewModel.setCustomizationOpen(false) },
                    onSaveTitle = { viewModel.updateJourneyTitle(it) },
                    onSaveMotive = { viewModel.updateMotiveText(it) },
                    onSaveDuration = { viewModel.updateTotalDurationDays(it) },
                    onSaveDailyGoal = { viewModel.updateDailyGoalMinutes(it) },
                    onSetDarkTheme = { viewModel.setDarkTheme(it) },
                    onAddProject = { title, desc, stack, week -> viewModel.addProject(title, desc, stack, week) },
                    onUpdateProject = { viewModel.updateProject(it) },
                    onDeleteProject = { viewModel.deleteProject(it) },
                    onAddMilestone = { pid, title -> viewModel.addMilestone(pid, title) },
                    onUpdateMilestone = { viewModel.updateMilestone(it) },
                    onDeleteMilestone = { viewModel.deleteMilestone(it) },
                    onExportBackup = {
                        exportLauncher.launch("engineer_checklist_backup.json")
                    },
                    onImportBackup = {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                    onResetProgress = { viewModel.resetProgressOnly() }
                )
            }
        }
    }
}

/**
 * Floating rounded comic pill bottom bar with Daily centered and a hand-drawn yellow highlighter smear
 * behind the active tab (directly inspired by references 2 & 3).
 */
@Composable
private fun ComicBottomNavBar(
    selectedTab: JourneyTab,
    onSelectTab: (JourneyTab) -> Unit
) {
    val extra = JourneyTheme.extraColors
    val barShape = RoundedCornerShape(30.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .padding(end = 3.dp, bottom = 3.dp)
    ) {
        Surface(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp),
            shape = barShape,
            color = extra.hardShadow
        ) {}
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = barShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.8.dp, extra.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NavItemSpec.entries.forEach { item ->
                    val selected = selectedTab == item.tab
                    val interactionSource = remember { MutableInteractionSource() }
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.04f else 1f,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
                        label = "nav_tab_scale"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) {
                            ComicInkBlack
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        label = "nav_label_color"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .testTag("nav_${item.tab.name.lowercase()}")
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelectTab(item.tab) }
                            )
                            .scale(scale),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Canvas(
                                modifier = Modifier
                                    .width(128.dp)
                                    .height(40.dp)
                            ) {
                                val w = size.width
                                val h = size.height
                                val brushPath = Path().apply {
                                    moveTo(w * 0.06f, h * 0.20f)
                                    lineTo(w * 0.92f, h * 0.12f)
                                    quadraticTo(w * 0.98f, h * 0.50f, w * 0.93f, h * 0.84f)
                                    lineTo(w * 0.05f, h * 0.90f)
                                    quadraticTo(w * 0.01f, h * 0.55f, w * 0.06f, h * 0.20f)
                                    close()
                                }
                                drawPath(
                                    path = brushPath,
                                    color = extra.highlightYellow.copy(alpha = if (extra.isDark) 0.94f else 0.96f)
                                )
                                drawLine(
                                    color = ComicInkBlack.copy(alpha = if (extra.isDark) 0.35f else 0.14f),
                                    start = Offset(w * 0.12f, h * 0.85f),
                                    end = Offset(w * 0.88f, h * 0.80f),
                                    strokeWidth = 2f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (selected) ComicInkBlack else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = labelColor,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class NavItemSpec(
    val tab: JourneyTab,
    val label: String,
    val icon: ImageVector
) {
    DASHBOARD(JourneyTab.DASHBOARD, "Home", Icons.Rounded.Home),
    ROADMAP(JourneyTab.ROADMAP, "Roadmap", Icons.Rounded.Checklist)
}
