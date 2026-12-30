package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.entity.CertificationEntity
import com.example.data.entity.CertificationTrack
import com.example.data.entity.ProjectEntity
import com.example.data.entity.RoadmapTrack
import com.example.ui.JourneyUiState
import com.example.ui.ProjectWithMilestones
import com.example.ui.components.AddCertificationDialog
import com.example.ui.components.AddProjectDialog
import com.example.ui.components.AnimatedCountText
import com.example.ui.components.AnimatedFireIcon
import com.example.ui.components.AnimatedPercentText
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.ComicActionButton
import com.example.ui.components.ComicSparkleDoodle
import com.example.ui.components.ComicSquiggleAccent
import com.example.ui.components.CompletionCheckControl
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.JourneyCard
import com.example.ui.components.JourneyLinearBar
import com.example.ui.components.MilestoneEditorDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.JourneyTheme
import com.example.util.CalendarDateUtil

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    state: JourneyUiState,
    onOpenRoadmap: () -> Unit,
    onOpenRoadmapTrack: (RoadmapTrack) -> Unit,
    onSelectCalendarDate: (Long) -> Unit,
    onJumpCalendarToToday: () -> Unit,
    onSaveDailyLogNote: (Long, String) -> Unit,
    onToggleMilestone: (Long, Boolean) -> Unit,
    onAddProject: (String, String, String, Int) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onAddMilestone: (Long, String) -> Unit,
    onToggleCertification: (Long, Boolean) -> Unit,
    onAddCertification: (String, String, String, String, String) -> Unit,
    onDeleteCertification: (CertificationEntity) -> Unit,
    onOpenCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = JourneyTheme.extraColors

    var showAddProjectDialog by remember { mutableStateOf(false) }
    var deletingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var addingMilestoneForProjectId by remember { mutableStateOf<Long?>(null) }
    var showNoteDialogForDay by remember { mutableStateOf<Long?>(null) }
    var addCertInitialTrack by remember { mutableStateOf<CertificationTrack?>(null) }
    var deletingCert by remember { mutableStateOf<CertificationEntity?>(null) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Comic Card: Motive + Auto Fire Streak + Combined Roadmap Ring + Open Roadmap CTA
            item {
                JourneyCard(
                    borderColor = extra.cardBorder,
                    shadowColor = extra.hardShadow,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentPadding = 18.dp,
                    shadowOffset = 4.dp,
                    borderWidth = 2.dp,
                    cornerRadius = 22.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                label = CalendarDateUtil.formatFullDate(state.todayEpochDay).uppercase(),
                                containerColor = extra.badgeCyan,
                                contentColor = extra.contrastInkOn(extra.badgeCyan),
                                borderColor = extra.inkStroke
                            )
                            ComicSparkleDoodle(
                                color = extra.highlightYellow,
                                outlineColor = extra.inkStroke,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Real-calendar automatic streak badge
                        Surface(
                            modifier = Modifier.testTag("streak_fire_badge"),
                            shape = RoundedCornerShape(50),
                            color = if (state.autoStreakCount > 0) extra.warningContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.5.dp, extra.inkStroke)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                AnimatedFireIcon(
                                    streakCount = state.autoStreakCount,
                                    isActiveToday = state.isTodayActiveForStreak,
                                    tint = if (state.autoStreakCount > 0) extra.streakIcon else extra.textMuted,
                                    size = 16.dp,
                                    contentDescription = "Daily activity streak"
                                )
                                AnimatedCountText(
                                    count = state.autoStreakCount,
                                    formatter = { "${it}d" },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (state.autoStreakCount > 0) MaterialTheme.colorScheme.onSurface else extra.textMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        color = extra.highlightYellow,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.6.dp, extra.inkStroke)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "MY MOTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ComicInkBlack.copy(alpha = 0.72f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = state.settings.motiveText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ComicInkBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            ComicSquiggleAccent(
                                color = ComicInkBlack.copy(alpha = 0.16f),
                                modifier = Modifier.size(width = 36.dp, height = 16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ALL CAREER TRACKS",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            AnimatedCountText(
                                count = state.roadmapTotalCompletedCount,
                                formatter = { "$it/${state.roadmapTotalItemCount} checked off" },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SharedTrackMiniPill(
                                    label = "DE",
                                    completed = state.dataTrackCompletedCount,
                                    total = state.dataTrackTotalCount,
                                    dotColor = extra.badgeCyan
                                )
                                SharedTrackMiniPill(
                                    label = "AI",
                                    completed = state.aiTrackCompletedCount,
                                    total = state.aiTrackTotalCount,
                                    dotColor = extra.highlightYellow
                                )
                                SharedTrackMiniPill(
                                    label = "Pro",
                                    completed = state.deProTrackCompletedCount,
                                    total = state.deProTrackTotalCount,
                                    dotColor = extra.badgeBlush
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            val streakNote = when {
                                state.isTodayActiveForStreak -> "Today logged across all tracks! Streak: ${state.autoStreakCount}d."
                                state.autoStreakCount > 0 -> "Log any track, project, cert, or note today for ${state.autoStreakCount + 1}d!"
                                else -> "Tick any item or save a note to start your streak."
                            }
                            Text(
                                text = streakNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.isTodayActiveForStreak) extra.success else extra.textMuted,
                                fontWeight = if (state.isTodayActiveForStreak) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        AnimatedProgressRing(
                            progress = state.dataTrackCombinedShare,
                            secondaryProgress = state.aiTrackCombinedShare,
                            tertiaryProgress = state.deProTrackCombinedShare,
                            size = 98.dp,
                            strokeWidth = 11.dp,
                            indicatorColor = extra.badgeCyan,
                            secondaryIndicatorColor = extra.highlightYellow,
                            tertiaryIndicatorColor = extra.badgeBlush,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AnimatedPercentText(
                                    percent = state.roadmapCombinedPercent,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "COMBINED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.textMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ComicActionButton(
                        onClick = onOpenRoadmap,
                        containerColor = extra.highlightYellow,
                        contentColor = ComicInkBlack,
                        cornerRadius = 50.dp,
                        height = 50.dp,
                        fillWidth = true,
                        testTag = "open_roadmap_cta_button"
                    ) {
                        Text(
                            text = "Open Roadmap Checklist",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open roadmap",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Real Calendar Card (directly inspired by user's comic calendar card!)
            item {
                RealCalendarStreakCard(
                    todayEpochDay = state.todayEpochDay,
                    selectedEpochDay = state.selectedCalendarEpochDay,
                    activeDays = state.activeCalendarDays,
                    selectedLog = state.selectedCalendarLog,
                    onSelectDate = onSelectCalendarDate,
                    onJumpToToday = onJumpCalendarToToday,
                    onEditNote = { showNoteDialogForDay = state.selectedCalendarEpochDay }
                )
            }

            // Crisp comic counter tiles
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(
                        title = "STRUCK OUT",
                        value = state.roadmapTotalCompletedCount,
                        caption = "DE ${state.dataTrackCompletedCount} • AI ${state.aiTrackCompletedCount} • Pro ${state.deProTrackCompletedCount}",
                        accent = extra.success,
                        icon = Icons.Rounded.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        title = "ON DECK",
                        value = state.roadmapPendingCount,
                        caption = "DE ${state.dataTrackPendingCount} • AI ${state.aiTrackPendingCount} • Pro ${state.deProTrackPendingCount}",
                        accent = MaterialTheme.colorScheme.secondary,
                        icon = Icons.Rounded.TaskAlt,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // All Roadmap Tracks snapshot cards
            item {
                SectionHeader(
                    title = "Roadmap Tracks",
                    subtitle = "Tap a track to check off items",
                    accentColor = extra.badgeCyan
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RoadmapTrack.entries.forEach { track ->
                        val (done, total) = state.roadmapTrackProgressMap[track] ?: (0 to 0)
                        val progress = if (total == 0) 0f else done.toFloat() / total
                        val percent = (progress * 100f).toInt()
                        val accent = when (track) {
                            RoadmapTrack.DATA_ENGINEER -> extra.badgeCyan
                            RoadmapTrack.AI_PRODUCT -> extra.highlightYellow
                            RoadmapTrack.DE_JOB_SWITCH_PRO -> extra.badgeBlush
                        }
                        JourneyCard(
                            onClick = { onOpenRoadmapTrack(track) },
                            borderColor = extra.cardBorder,
                            shadowColor = extra.hardShadow,
                            contentPadding = 16.dp,
                            modifier = Modifier.testTag("home_track_card_${track.key}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.shortLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$done / $total items completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extra.textMuted
                                    )
                                }
                                AnimatedPercentPill(
                                    percent = percent,
                                    containerColor = accent,
                                    contentColor = extra.contrastInkOn(accent),
                                    borderColor = extra.inkStroke
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            JourneyLinearBar(
                                progress = progress,
                                indicatorColor = if (progress >= 1f && total > 0) extra.success else accent
                            )
                        }
                    }
                }
            }

            // Capstone Projects section
            item {
                SectionHeader(
                    title = "Projects",
                    subtitle = "Add Project 3, 4+ anytime",
                    accentColor = extra.badgeBlush,
                    trailing = {
                        ComicActionButton(
                            onClick = { showAddProjectDialog = true },
                            containerColor = extra.highlightYellow,
                            contentColor = ComicInkBlack,
                            cornerRadius = 50.dp,
                            height = 42.dp,
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            testTag = "home_add_project_button"
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add project",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Project", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (state.projects.isEmpty()) {
                        JourneyCard(contentPadding = 18.dp) {
                            Text(
                                text = "No projects yet. Tap + Project to add one!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extra.textMuted
                            )
                        }
                    } else {
                        state.projects.forEach { projectWithMilestones ->
                            ProjectProgressCard(
                                item = projectWithMilestones,
                                onToggleMilestone = onToggleMilestone,
                                onAddMilestone = { addingMilestoneForProjectId = projectWithMilestones.project.id },
                                onDeleteProject = { deletingProject = projectWithMilestones.project }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = onOpenCustomize,
                    modifier = Modifier.testTag("edit_projects_shortcut")
                ) {
                    Text(
                        "Manage projects & settings →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Certifications section (same expandable card style as Projects)
            item {
                SectionHeader(
                    title = "Certifications",
                    subtitle = "Free AI & Data credentials",
                    accentColor = extra.highlightYellow,
                    trailing = {
                        ComicActionButton(
                            onClick = { addCertInitialTrack = CertificationTrack.AI },
                            containerColor = extra.highlightYellow,
                            contentColor = ComicInkBlack,
                            cornerRadius = 50.dp,
                            height = 42.dp,
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            testTag = "home_add_cert_button"
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add certification",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Cert", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    CertificationGroupCard(
                        track = CertificationTrack.AI,
                        subtitle = "Anthropic, HF, Google, AWS, IBM, MSFT, NVIDIA, Harvard",
                        items = state.aiCertifications,
                        accent = extra.highlightYellow,
                        onToggleCert = onToggleCertification,
                        onAddCert = { addCertInitialTrack = CertificationTrack.AI },
                        onDeleteCert = { deletingCert = it }
                    )
                    CertificationGroupCard(
                        track = CertificationTrack.DATA,
                        subtitle = "Zoomcamp, Databricks, MSFT, Kaggle, IBM, DataExpert",
                        items = state.dataCertifications,
                        accent = extra.badgeCyan,
                        onToggleCert = onToggleCertification,
                        onAddCert = { addCertInitialTrack = CertificationTrack.DATA },
                        onDeleteCert = { deletingCert = it }
                    )
                }
            }
        }
    }

    addCertInitialTrack?.let { initialTrack ->
        AddCertificationDialog(
            initialTrack = initialTrack,
            onDismiss = { addCertInitialTrack = null },
            onCreate = { trackKey, course, cred, time, best ->
                onAddCertification(trackKey, course, cred, time, best)
                addCertInitialTrack = null
            }
        )
    }

    deletingCert?.let { cert ->
        ConfirmDeleteDialog(
            title = "Remove certification?",
            message = "Delete \"${cert.providerAndCourse}\"?",
            onDismiss = { deletingCert = null },
            onConfirm = {
                onDeleteCertification(cert)
                deletingCert = null
            }
        )
    }

    showNoteDialogForDay?.let { epochDay ->
        val existingNote = state.dailyLogsByEpochDay[epochDay]?.notes ?: ""
        DailyCalendarNoteDialog(
            epochDay = epochDay,
            isToday = epochDay == state.todayEpochDay,
            initialNote = existingNote,
            onDismiss = { showNoteDialogForDay = null },
            onSave = { note ->
                onSaveDailyLogNote(epochDay, note)
                showNoteDialogForDay = null
            }
        )
    }

    if (showAddProjectDialog) {
        val nextNum = (state.projects.maxOfOrNull { it.project.projectNumber } ?: 0) + 1
        AddProjectDialog(
            nextProjectNumber = nextNum,
            onDismiss = { showAddProjectDialog = false },
            onCreate = { title, desc, stack, week ->
                onAddProject(title, desc, stack, week)
                showAddProjectDialog = false
            }
        )
    }

    addingMilestoneForProjectId?.let { projectId ->
        MilestoneEditorDialog(
            initial = null,
            onDismiss = { addingMilestoneForProjectId = null },
            onSave = { title ->
                onAddMilestone(projectId, title)
                addingMilestoneForProjectId = null
            }
        )
    }

    deletingProject?.let { project ->
        ConfirmDeleteDialog(
            title = "Delete Project ${project.projectNumber}?",
            message = "Remove \"${project.title}\" and all its milestones?",
            onDismiss = { deletingProject = null },
            onConfirm = {
                onDeleteProject(project)
                deletingProject = null
            }
        )
    }
}

/**
 * Real-calendar 5-day strip card inspired by the user's attached comic card design.
 * Automatically highlights active dates with green dots and tracks streak from actual actions/notes.
 */
@Composable
private fun RealCalendarStreakCard(
    todayEpochDay: Long,
    selectedEpochDay: Long,
    activeDays: Set<Long>,
    selectedLog: com.example.data.entity.DailyLogEntity?,
    onSelectDate: (Long) -> Unit,
    onJumpToToday: () -> Unit,
    onEditNote: () -> Unit
) {
    val extra = JourneyTheme.extraColors
    var windowOffsetDays by rememberSaveable { mutableIntStateOf(0) }

    // Window of 5 real calendar dates centered around (today + offset - 2 .. today + offset + 2)
    val visibleDays = remember(todayEpochDay, windowOffsetDays) {
        val center = todayEpochDay + windowOffsetDays
        (-2L..2L).map { center + it }
    }
    val activeCountInWindow = remember(visibleDays, activeDays) {
        visibleDays.count { it in activeDays }
    }
    val rangeTitle = remember(visibleDays) {
        CalendarDateUtil.formatWindowRangeLabel(visibleDays)
    }
    val isViewingToday = selectedEpochDay == todayEpochDay
    val selectedNote = selectedLog?.notes.orEmpty()
    val selectedActive = selectedEpochDay in activeDays

    JourneyCard(
        borderColor = extra.cardBorder,
        shadowColor = extra.hardShadow,
        containerColor = MaterialTheme.colorScheme.surface,
        contentPadding = 16.dp,
        shadowOffset = 4.dp,
        borderWidth = 2.dp,
        cornerRadius = 22.dp
    ) {
        // Header row: < MONTH YEAR / subtitle >
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { windowOffsetDays -= 5 },
                modifier = Modifier.testTag("calendar_prev_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous days",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = rangeTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${CalendarDateUtil.formatFullDate(selectedEpochDay)} • $activeCountInWindow/5 active • All tracks",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { windowOffsetDays += 5 },
                modifier = Modifier.testTag("calendar_next_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Next days",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 5-day real calendar strip with >=48dp touch target per day
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            visibleDays.forEach { day ->
                val isSelected = day == selectedEpochDay
                val isToday = day == todayEpochDay
                val isActive = day in activeDays
                val weekday = CalendarDateUtil.formatWeekdayShort(day)
                val dayNum = CalendarDateUtil.dayOfMonth(day)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("calendar_day_$day")
                        .clickable { onSelectDate(day) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = weekday,
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.secondary
                            isToday -> MaterialTheme.colorScheme.onSurface
                            else -> extra.textMuted
                        },
                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium
                    )
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = CircleShape,
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.secondary
                            isToday -> extra.warningContainer
                            else -> Color.Transparent
                        },
                        border = when {
                            isSelected -> BorderStroke(1.8.dp, extra.inkStroke)
                            isToday -> BorderStroke(1.5.dp, extra.highlightYellow)
                            else -> null
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = dayNum.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.onSecondary
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    // Tiny green dot showing days with recorded activity / notes
                    Surface(
                        modifier = Modifier.size(6.dp),
                        shape = CircleShape,
                        color = if (isActive) extra.success else Color.Transparent
                    ) {}
                }
            }
        }

        // Compact activity & note snippet for selected real date
        if (selectedNote.isNotBlank() || selectedActive) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onEditNote),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                border = BorderStroke(1.2.dp, extra.cardBorder.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(8.dp),
                        shape = CircleShape,
                        color = if (selectedActive) extra.success else extra.textMuted
                    ) {}
                    Text(
                        text = if (selectedNote.isNotBlank()) {
                            selectedNote
                        } else {
                            "${selectedLog?.activityCount ?: 1} action(s) logged • tap to add note"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Crisp sunshine-yellow comic pill button (just like user's reference screenshot!)
        if (!isViewingToday) {
            ComicActionButton(
                onClick = {
                    windowOffsetDays = 0
                    onJumpToToday()
                },
                containerColor = extra.highlightYellow,
                contentColor = ComicInkBlack,
                cornerRadius = 50.dp,
                height = 48.dp,
                fillWidth = true,
                testTag = "calendar_jump_today_button"
            ) {
                Icon(
                    imageVector = Icons.Rounded.FastForward,
                    contentDescription = "Jump to today",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Jump to Today (${CalendarDateUtil.formatMonthDay(todayEpochDay)})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            ComicActionButton(
                onClick = onEditNote,
                containerColor = extra.highlightYellow,
                contentColor = ComicInkBlack,
                cornerRadius = 50.dp,
                height = 48.dp,
                fillWidth = true,
                testTag = "calendar_log_note_button"
            ) {
                Icon(
                    imageVector = Icons.Rounded.EditNote,
                    contentDescription = "Log daily note",
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (selectedNote.isNotBlank()) {
                        "Edit Today's Note (${CalendarDateUtil.formatMonthDay(todayEpochDay)})"
                    } else {
                        "Add Today's Note (+1 Streak)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DailyCalendarNoteDialog(
    epochDay: Long,
    isToday: Boolean,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var noteDraft by remember { mutableStateOf(initialNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isToday) {
                    "Today's Note (${CalendarDateUtil.formatMonthDay(epochDay)})"
                } else {
                    "Note for ${CalendarDateUtil.formatFullDate(epochDay)}"
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isToday) {
                        "Saving a note automatically counts as activity for today's streak."
                    } else {
                        "Write what you learned, built, or revised on this day."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("What did you learn?") },
                    minLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calendar_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(noteDraft) },
                modifier = Modifier.testTag("save_calendar_note_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun MetricTile(
    title: String,
    value: Int,
    caption: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val extra = JourneyTheme.extraColors
    JourneyCard(
        modifier = modifier,
        borderColor = extra.cardBorder,
        shadowColor = extra.hardShadow,
        contentPadding = 14.dp,
        cornerRadius = 18.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = accent,
                border = BorderStroke(1.6.dp, extra.inkStroke)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = extra.contrastInkOn(accent),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        AnimatedCountText(
            count = value,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = extra.textMuted
        )
    }
}

@Composable
private fun ProjectProgressCard(
    item: ProjectWithMilestones,
    onToggleMilestone: (Long, Boolean) -> Unit,
    onAddMilestone: () -> Unit,
    onDeleteProject: () -> Unit
) {
    var expanded by rememberSaveable(item.project.id) { mutableStateOf(false) }
    val extra = JourneyTheme.extraColors
    val accent = extra.popPalette[(item.project.projectNumber + 1).mod(extra.popPalette.size)]

    JourneyCard(
        borderColor = extra.cardBorder,
        shadowColor = extra.hardShadow,
        contentPadding = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = accent,
                border = BorderStroke(1.7.dp, extra.inkStroke)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.RocketLaunch,
                        contentDescription = "Project ${item.project.projectNumber}",
                        tint = extra.contrastInkOn(accent),
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PROJECT ${item.project.projectNumber} • WK ${item.project.weekNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textMuted
                )
                Text(
                    text = item.project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            AnimatedPercentPill(
                percent = item.percent,
                containerColor = accent,
                contentColor = extra.contrastInkOn(accent),
                borderColor = extra.inkStroke
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = "Expand milestones",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        if (item.project.techStack.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.project.techStack,
                style = MaterialTheme.typography.labelSmall,
                color = extra.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        JourneyLinearBar(
            progress = item.progress,
            indicatorColor = if (item.progress >= 1f) extra.success else accent
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = "${item.completedCount}/${item.totalCount} milestones done",
            style = MaterialTheme.typography.bodySmall,
            color = extra.textMuted
        )

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.5.dp)
                item.milestones.forEach { milestone ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleMilestone(milestone.id, !milestone.isCompleted) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompletionCheckControl(
                            checked = milestone.isCompleted,
                            onToggle = { onToggleMilestone(milestone.id, !milestone.isCompleted) },
                            contentDescription = "Toggle ${milestone.title}",
                            testTag = "milestone_check_${milestone.id}",
                            accentColor = accent
                        )
                        Text(
                            text = milestone.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (milestone.isCompleted) extra.textMuted else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (milestone.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onAddMilestone) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add milestone",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Milestone", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                    }
                    IconButton(onClick = onDeleteProject) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete project ${item.project.projectNumber}",
                            tint = extra.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CertificationGroupCard(
    track: CertificationTrack,
    subtitle: String,
    items: List<CertificationEntity>,
    accent: Color,
    onToggleCert: (Long, Boolean) -> Unit,
    onAddCert: () -> Unit,
    onDeleteCert: (CertificationEntity) -> Unit
) {
    var expanded by rememberSaveable(track.key) { mutableStateOf(false) }
    val extra = JourneyTheme.extraColors
    val doneCount = items.count { it.isCompleted }
    val totalCount = items.size
    val progress = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount
    val percent = (progress * 100f).toInt()

    JourneyCard(
        borderColor = extra.cardBorder,
        shadowColor = extra.hardShadow,
        contentPadding = 16.dp,
        modifier = Modifier.testTag("cert_group_${track.key}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = accent,
                border = BorderStroke(1.7.dp, extra.inkStroke)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = track.label,
                        tint = extra.contrastInkOn(accent),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (track == CertificationTrack.AI) "FREE AI CREDENTIALS" else "FREE DATA CREDENTIALS",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textMuted
                )
                Text(
                    text = track.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            AnimatedPercentPill(
                percent = percent,
                containerColor = accent,
                contentColor = extra.contrastInkOn(accent),
                borderColor = extra.inkStroke
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = "Expand ${track.label}",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = extra.textMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        JourneyLinearBar(
            progress = progress,
            indicatorColor = if (progress >= 1f && totalCount > 0) extra.success else accent
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = "$doneCount/$totalCount certificates earned",
            style = MaterialTheme.typography.bodySmall,
            color = extra.textMuted
        )

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                items.forEach { cert ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.5.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleCert(cert.id, !cert.isCompleted) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CompletionCheckControl(
                            checked = cert.isCompleted,
                            onToggle = { onToggleCert(cert.id, !cert.isCompleted) },
                            contentDescription = "Toggle ${cert.providerAndCourse}",
                            testTag = "cert_check_${cert.id}",
                            accentColor = if (cert.isCompleted) extra.success else accent
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 8.dp)
                        ) {
                            Text(
                                text = cert.providerAndCourse,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (cert.isCompleted) extra.textMuted else MaterialTheme.colorScheme.onSurface,
                                textDecoration = if (cert.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            )
                            if (cert.credentialAndCost.isNotBlank()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = cert.credentialAndCost,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (cert.isCompleted) extra.textMuted.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (cert.timeNeeded.isNotBlank() || cert.bestFor.isNotBlank()) {
                                Spacer(modifier = Modifier.height(5.dp))
                                if (cert.timeNeeded.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = accent.copy(alpha = if (extra.isDark) 0.22f else 0.30f),
                                        border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = 0.55f))
                                    ) {
                                        Text(
                                            text = cert.timeNeeded,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (cert.bestFor.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Best for: ${cert.bestFor}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.textMuted
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDeleteCert(cert) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete certification",
                                tint = extra.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                TextButton(
                    onClick = onAddCert,
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add certification to ${track.label}",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add ${if (track == CertificationTrack.AI) "AI" else "Data"} Cert",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedPercentPill(
    percent: Int,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        AnimatedPercentText(
            percent = percent,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SharedTrackMiniPill(
    label: String,
    completed: Int,
    total: Int,
    dotColor: Color
) {
    val extra = JourneyTheme.extraColors
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.2.dp, extra.inkStroke.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                modifier = Modifier.size(8.dp),
                shape = CircleShape,
                color = dotColor,
                border = BorderStroke(1.dp, extra.inkStroke)
            ) {}
            AnimatedCountText(
                count = completed,
                formatter = { "$label $it/$total" },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

