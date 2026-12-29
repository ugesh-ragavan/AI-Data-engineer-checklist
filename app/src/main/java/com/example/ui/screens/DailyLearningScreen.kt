package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.entity.TopicEntity
import com.example.data.entity.parsedCompletedSubtopics
import com.example.data.entity.parsedSubtopics
import com.example.ui.DayStatus
import com.example.ui.JourneyUiState
import com.example.ui.components.ComicActionButton
import com.example.ui.components.ComicSparkleDoodle
import com.example.ui.components.CompletionCheckControl
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.JourneyCard
import com.example.ui.components.JourneyLinearBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StrikeableSubtopicItem
import com.example.ui.components.TopicEditorDialog
import com.example.ui.components.TopicTypeBadge
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.JourneyTheme

@Composable
fun DailyLearningScreen(
    state: JourneyUiState,
    onNavigateDay: (Int) -> Unit,
    onSelectDay: (Int) -> Unit = { dayNum ->
        val current = state.selectedDailyDay?.day?.dayNumber ?: dayNum
        onNavigateDay(dayNum - current)
    },
    onJumpToNextIncomplete: () -> Unit,
    onToggleTopic: (Long, Boolean) -> Unit,
    onToggleSubtopic: (TopicEntity, String) -> Unit,
    onSavePersonalNotes: (Long, String) -> Unit,
    onAddTopic: (Long, Long, String, String, String) -> Unit,
    onUpdateTopic: (TopicEntity) -> Unit,
    onDeleteTopic: (TopicEntity) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selected = state.selectedDailyDay
    if (selected == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No learning days yet. Add a week and day in Roadmap.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val day = selected.day
    val extra = JourneyTheme.extraColors
    val dayAccent = extra.weekAccent(selected.weekNumber)
    val context = LocalContext.current

    val currentIndex = state.allDays.indexOfFirst { it.day.dayNumber == day.dayNumber }.coerceAtLeast(0)
    val canGoPrev = currentIndex > 0
    val canGoNext = currentIndex < state.allDays.lastIndex

    // Build a 5-day comic strip window centered around the selected day (inspired by reference 2)
    val windowSize = 5.coerceAtMost(state.allDays.size)
    val stripStart = (currentIndex - windowSize / 2).coerceIn(0, (state.allDays.size - windowSize).coerceAtLeast(0))
    val dayStrip = state.allDays.subList(stripStart, stripStart + windowSize)

    var notesDraft by remember(day.id, day.personalNotes) { mutableStateOf(day.personalNotes) }
    var showNotesExpanded by rememberSaveable(day.id) { mutableStateOf(true) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var editingTopic by remember { mutableStateOf<TopicEntity?>(null) }
    var deletingTopic by remember { mutableStateOf<TopicEntity?>(null) }

    LaunchedEffect(day.id, day.personalNotes) {
        notesDraft = day.personalNotes
    }

    val statusBadge = when (selected.status) {
        DayStatus.COMPLETED -> Triple("DONE", extra.success, extra.contrastInkOn(extra.success))
        DayStatus.CURRENT -> Triple("ACTIVE", extra.highlightYellow, ComicInkBlack)
        DayStatus.UPCOMING -> Triple("NEXT", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurface)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Comic calendar day strip (inspired by reference 2's horizontal date bar with coral active circle!)
            item {
                JourneyCard(
                    borderColor = extra.cardBorder,
                    shadowColor = extra.hardShadow,
                    contentPadding = 12.dp,
                    cornerRadius = 20.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { onNavigateDay(-1) },
                            enabled = canGoPrev,
                            modifier = Modifier.testTag("prev_day_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                                contentDescription = "Previous day"
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "DAY ${day.dayNumber} OF ${state.settings.totalDurationDays}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Week ${selected.weekNumber} • ${selected.weekTitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textMuted
                            )
                        }
                        IconButton(
                            onClick = { onNavigateDay(1) },
                            enabled = canGoNext,
                            modifier = Modifier.testTag("next_day_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                                contentDescription = "Next day"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dayStrip.forEach { stripItem ->
                            val isCurrent = stripItem.day.dayNumber == day.dayNumber
                            val isDone = stripItem.status == DayStatus.COMPLETED
                            Column(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectDay(stripItem.day.dayNumber) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "DAY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrent) MaterialTheme.colorScheme.secondary else extra.textMuted
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Surface(
                                    modifier = Modifier.size(32.dp),
                                    shape = CircleShape,
                                    color = when {
                                        isCurrent -> MaterialTheme.colorScheme.secondary
                                        isDone -> extra.successContainer
                                        else -> Color.Transparent
                                    },
                                    border = if (isCurrent || isDone) {
                                        BorderStroke(1.5.dp, extra.inkStroke)
                                    } else {
                                        null
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${stripItem.day.dayNumber}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = when {
                                                isCurrent -> MaterialTheme.colorScheme.onSecondary
                                                isDone -> if (extra.isDark) extra.success else ComicInkBlack
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    ComicActionButton(
                        onClick = onJumpToNextIncomplete,
                        containerColor = extra.highlightYellow,
                        contentColor = ComicInkBlack,
                        cornerRadius = 50.dp,
                        height = 46.dp,
                        shadowOffset = 2.dp,
                        fillWidth = true,
                        testTag = "jump_next_incomplete_button"
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "Jump to next incomplete topic",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = state.nextIncompleteDayNumber?.let {
                                "Jump to next open (Day $it)"
                            } ?: "All topics crushed!",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Day hero card
            item {
                JourneyCard(
                    borderColor = extra.cardBorder,
                    shadowColor = extra.hardShadow,
                    contentPadding = 18.dp,
                    borderWidth = 2.dp,
                    shadowOffset = 4.dp,
                    cornerRadius = 22.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(
                                label = statusBadge.first,
                                containerColor = statusBadge.second,
                                contentColor = statusBadge.third,
                                borderColor = extra.inkStroke
                            )
                            StatusPill(
                                label = "WK ${selected.weekNumber}",
                                containerColor = dayAccent,
                                contentColor = extra.contrastInkOn(dayAccent),
                                borderColor = extra.inkStroke
                            )
                            StatusPill(
                                label = "${day.estimatedMinutes} min",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                borderColor = extra.cardBorder
                            )
                        }
                        ComicSparkleDoodle(
                            color = dayAccent,
                            outlineColor = extra.inkStroke,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Day ${day.dayNumber}: ${day.title}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = day.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CHECKLIST PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.textMuted
                        )
                        Text(
                            text = "${selected.completedCount}/${selected.totalCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    JourneyLinearBar(
                        progress = selected.progress,
                        indicatorColor = if (selected.progress >= 1f) extra.success else dayAccent
                    )
                }
            }

            // Objectives
            val objectives = day.objectivesText.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (objectives.isNotEmpty()) {
                item {
                    ComicInfoCard(
                        title = "Mission Objectives",
                        icon = Icons.Rounded.Lightbulb,
                        accent = dayAccent
                    ) {
                        objectives.forEach { obj ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "▸",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (extra.isDark) dayAccent else ComicInkBlack,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = obj,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Topics & Strikeable Subtopics checklist
            item {
                JourneyCard(
                    borderColor = extra.cardBorder,
                    shadowColor = extra.hardShadow,
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Topics & Subtopics",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ComicActionButton(
                            onClick = { showAddTaskDialog = true },
                            containerColor = extra.highlightYellow,
                            contentColor = ComicInkBlack,
                            cornerRadius = 50.dp,
                            height = 38.dp,
                            shadowOffset = 2.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            testTag = "daily_add_task_button"
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add task",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Task", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Text(
                        text = "Tap any topic or subtopic to strike it out",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.textMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (selected.topics.isEmpty()) {
                        Text(
                            text = "No tasks yet. Tap + Task to add your learning items.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textMuted
                        )
                    } else {
                        selected.topics.forEachIndexed { idx, topic ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    thickness = 1.5.dp,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            val subtopics = topic.parsedSubtopics()
                            val completedSubs = topic.parsedCompletedSubtopics()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onToggleTopic(topic.id, !topic.isCompleted) },
                                verticalAlignment = Alignment.Top
                            ) {
                                CompletionCheckControl(
                                    checked = topic.isCompleted,
                                    onToggle = { onToggleTopic(topic.id, !topic.isCompleted) },
                                    contentDescription = "Toggle ${topic.title}",
                                    testTag = "daily_topic_check_${topic.id}",
                                    accentColor = if (topic.isCompleted) extra.success else dayAccent
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 8.dp)
                                ) {
                                    TopicTypeBadge(topic.taskType)
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = topic.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (topic.isCompleted) extra.textMuted else MaterialTheme.colorScheme.onSurface,
                                        textDecoration = if (topic.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                }
                                IconButton(onClick = { editingTopic = topic }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit task",
                                        tint = extra.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { deletingTopic = topic }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete task",
                                        tint = extra.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (subtopics.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(
                                    modifier = Modifier.padding(start = 48.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    subtopics.forEachIndexed { subIdx, sub ->
                                        val isStruck = topic.isCompleted || sub in completedSubs
                                        StrikeableSubtopicItem(
                                            text = sub,
                                            isStruck = isStruck,
                                            accentColor = dayAccent,
                                            onToggle = { onToggleSubtopic(topic, sub) },
                                            testTag = "daily_subtopic_${topic.id}_$subIdx"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Concept notes
            if (day.conceptNotes.isNotBlank()) {
                item {
                    JourneyCard(
                        borderColor = extra.cardBorder,
                        shadowColor = extra.hardShadow,
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showNotesExpanded = !showNotesExpanded },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(34.dp),
                                shape = CircleShape,
                                color = extra.badgePeriwinkle,
                                border = BorderStroke(1.5.dp, extra.inkStroke)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoStories,
                                        contentDescription = "Concept notes",
                                        tint = extra.contrastInkOn(extra.badgePeriwinkle),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Concept Notes",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (showNotesExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle concept notes",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        AnimatedVisibility(visible = showNotesExpanded) {
                            Text(
                                text = day.conceptNotes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            }

            // Code practice block
            if (day.codeSnippet.isNotBlank()) {
                item {
                    JourneyCard(
                        borderColor = extra.cardBorder,
                        shadowColor = extra.hardShadow,
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(34.dp),
                                    shape = CircleShape,
                                    color = extra.badgeCyan,
                                    border = BorderStroke(1.5.dp, extra.inkStroke)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Code,
                                            contentDescription = "Coding practice",
                                            tint = extra.contrastInkOn(extra.badgeCyan),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Code Lab",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(
                                    label = day.codeLanguage.uppercase(),
                                    containerColor = extra.badgeCyan,
                                    contentColor = extra.contrastInkOn(extra.badgeCyan),
                                    borderColor = extra.inkStroke
                                )
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("code", day.codeSnippet))
                                        onNotify("Code copied to clipboard")
                                    },
                                    modifier = Modifier.testTag("copy_code_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy code snippet",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = extra.codeBackground,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.6.dp, extra.inkStroke),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = day.codeSnippet,
                                    style = CodeTextStyle,
                                    color = extra.codeText
                                )
                            }
                        }
                    }
                }
            }

            // Practice & Assignment
            if (day.practiceExercise.isNotBlank() || day.miniAssignment.isNotBlank()) {
                item {
                    ComicInfoCard(
                        title = "Build & Assignment",
                        icon = Icons.Rounded.Assignment,
                        accent = extra.highlightYellow
                    ) {
                        if (day.practiceExercise.isNotBlank()) {
                            StatusPill(
                                label = "HANDS-ON",
                                containerColor = extra.highlightYellow,
                                contentColor = ComicInkBlack,
                                borderColor = extra.inkStroke
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = day.practiceExercise,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (day.practiceExercise.isNotBlank() && day.miniAssignment.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        if (day.miniAssignment.isNotBlank()) {
                            StatusPill(
                                label = "MINI ASSIGNMENT",
                                containerColor = extra.badgeBlush,
                                contentColor = ComicInkBlack,
                                borderColor = extra.inkStroke
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = day.miniAssignment,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Interview prep & check
            if (day.interviewQuestions.isNotBlank() || day.knowledgeCheck.isNotBlank()) {
                item {
                    ComicInfoCard(
                        title = "Interview Prep",
                        icon = Icons.Rounded.Quiz,
                        accent = extra.badgePeriwinkle
                    ) {
                        if (day.interviewQuestions.isNotBlank()) {
                            StatusPill(
                                label = "QUESTIONS",
                                containerColor = extra.badgePeriwinkle,
                                contentColor = extra.contrastInkOn(extra.badgePeriwinkle),
                                borderColor = extra.inkStroke
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = day.interviewQuestions,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (day.interviewQuestions.isNotBlank() && day.knowledgeCheck.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        if (day.knowledgeCheck.isNotBlank()) {
                            StatusPill(
                                label = "SELF CHECK",
                                containerColor = extra.success,
                                contentColor = extra.contrastInkOn(extra.success),
                                borderColor = extra.inkStroke
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = day.knowledgeCheck,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Personal notes
            item {
                JourneyCard(
                    borderColor = extra.cardBorder,
                    shadowColor = extra.hardShadow,
                    contentPadding = 16.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(34.dp),
                            shape = CircleShape,
                            color = extra.highlightYellow,
                            border = BorderStroke(1.5.dp, extra.inkStroke)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = "Personal notes",
                                    tint = ComicInkBlack,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "My Notes",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notesDraft,
                        onValueChange = { notesDraft = it },
                        placeholder = { Text("Drop takeaways, commands, or links...") },
                        minLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("personal_notes_input"),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (notesDraft != day.personalNotes) {
                            OutlinedButton(
                                onClick = { notesDraft = day.personalNotes },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.padding(end = 8.dp)
                            ) { Text("Revert") }
                        }
                        ComicActionButton(
                            onClick = { onSavePersonalNotes(day.id, notesDraft) },
                            containerColor = extra.highlightYellow,
                            contentColor = ComicInkBlack,
                            cornerRadius = 50.dp,
                            height = 44.dp,
                            shadowOffset = 2.dp,
                            testTag = "save_notes_button"
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = "Save notes",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Notes", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    if (showAddTaskDialog) {
        TopicEditorDialog(
            initial = null,
            onDismiss = { showAddTaskDialog = false },
            onSave = { title, subtopics, taskType ->
                onAddTopic(day.id, day.weekId, title, subtopics, taskType)
                showAddTaskDialog = false
            }
        )
    }

    editingTopic?.let { topic ->
        TopicEditorDialog(
            initial = topic,
            onDismiss = { editingTopic = null },
            onSave = { title, subtopics, taskType ->
                onUpdateTopic(
                    topic.copy(
                        title = title,
                        subtopicsText = subtopics,
                        taskType = taskType
                    )
                )
                editingTopic = null
            }
        )
    }

    deletingTopic?.let { topic ->
        ConfirmDeleteDialog(
            title = "Delete task?",
            message = "Remove \"${topic.title}\" from Day ${day.dayNumber}?",
            onDismiss = { deletingTopic = null },
            onConfirm = {
                onDeleteTopic(topic)
                deletingTopic = null
            }
        )
    }
}

@Composable
private fun ComicInfoCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    content: @Composable () -> Unit
) {
    val extra = JourneyTheme.extraColors
    JourneyCard(
        borderColor = extra.cardBorder,
        shadowColor = extra.hardShadow,
        contentPadding = 16.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = CircleShape,
                color = accent,
                border = BorderStroke(1.5.dp, extra.inkStroke)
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
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}
