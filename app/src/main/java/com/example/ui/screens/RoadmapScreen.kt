package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.entity.RoadmapItemEntity
import com.example.data.entity.RoadmapTrack
import com.example.data.entity.parsedCompletedSubtopics
import com.example.data.entity.parsedSubtopics
import com.example.ui.JourneyUiState
import com.example.ui.RoadmapSectionGroup
import com.example.ui.components.AnimatedCountText
import com.example.ui.components.AnimatedPercentText
import com.example.ui.components.ComicActionButton
import com.example.ui.components.CompletionCheckControl
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.JourneyCard
import com.example.ui.components.JourneyLinearBar
import com.example.ui.components.ProRoadmapCsvSection
import com.example.ui.components.RoadmapItemEditorDialog
import com.example.ui.components.RoadmapResourcesSection
import com.example.ui.components.isRichResourceNote
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.JourneyTheme

@Composable
fun RoadmapScreen(
    state: JourneyUiState,
    onSelectTrack: (RoadmapTrack) -> Unit,
    onToggleItem: (Long, Boolean) -> Unit,
    onToggleSubtopic: (RoadmapItemEntity, String) -> Unit,
    onAddItem: (sectionNumber: Int, sectionTitle: String, title: String, subtopics: String, resourceNote: String) -> Unit,
    onUpdateItem: (RoadmapItemEntity) -> Unit,
    onDeleteItem: (RoadmapItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = JourneyTheme.extraColors
    val activeTrack = state.selectedRoadmapTrack
    val trackAccent = when (activeTrack) {
        RoadmapTrack.DATA_ENGINEER -> extra.badgeCyan
        RoadmapTrack.AI_PRODUCT -> extra.highlightYellow
        RoadmapTrack.DE_JOB_SWITCH_PRO -> extra.badgeBlush
    }

    var expandedKeys by rememberSaveable { mutableStateOf(setOf<String>()) }
    var lastAutoSectionByTrack by rememberSaveable { mutableStateOf(hashMapOf<String, Int>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<RoadmapItemEntity?>(null) }
    var deletingItem by remember { mutableStateOf<RoadmapItemEntity?>(null) }

    val loadedTrackKey = state.roadmapSections.firstOrNull()?.items?.firstOrNull()?.trackKey
    val currentSectionNumber = remember(state.roadmapSections) {
        state.roadmapSections
            .firstOrNull { it.totalCount > 0 && it.completedCount < it.totalCount }
            ?.sectionNumber
    }

    LaunchedEffect(activeTrack.key, loadedTrackKey, currentSectionNumber) {
        if (state.roadmapSections.isEmpty() || loadedTrackKey != activeTrack.key) return@LaunchedEffect
        val targetSection = currentSectionNumber ?: -1
        val previousAuto = lastAutoSectionByTrack[activeTrack.key]
        if (previousAuto != targetSection) {
            val updatedMap = HashMap(lastAutoSectionByTrack)
            updatedMap[activeTrack.key] = targetSection
            lastAutoSectionByTrack = updatedMap

            val trackPrefix = "${activeTrack.key}_"
            val otherTracksExpanded = expandedKeys.filterNot { it.startsWith(trackPrefix) }.toSet()
            expandedKeys = if (currentSectionNumber != null) {
                otherTracksExpanded + "${trackPrefix}$currentSectionNumber"
            } else {
                otherTracksExpanded
            }
        }
    }

    val existingSections = remember(state.roadmapSections) {
        state.roadmapSections.map { it.sectionNumber to it.sectionTitle }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // Track Switcher Dropdown
            item(key = "track_dropdown") {
                TrackSwitcherDropdown(
                    selectedTrack = activeTrack,
                    progressMap = state.roadmapTrackProgressMap,
                    accentColor = trackAccent,
                    onSelectTrack = onSelectTrack
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Minimal progress bar + Add Item button
            item(key = "progress_strip") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedCountText(
                                count = state.roadmapTrackCompletedCount,
                                formatter = { "$it / ${state.roadmapTrackTotalCount} struck out" },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            AnimatedPercentText(
                                percent = state.roadmapTrackPercent,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (state.roadmapTrackPercent == 100 && state.roadmapTrackTotalCount > 0) {
                                    extra.success
                                } else {
                                    extra.textMuted
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        JourneyLinearBar(
                            progress = state.roadmapTrackProgress,
                            height = 11.dp,
                            indicatorColor = if (state.roadmapTrackPercent == 100 && state.roadmapTrackTotalCount > 0) {
                                extra.success
                            } else {
                                trackAccent
                            }
                        )
                    }
                    ComicActionButton(
                        onClick = { showAddDialog = true },
                        containerColor = trackAccent,
                        contentColor = extra.contrastInkOn(trackAccent),
                        cornerRadius = 50.dp,
                        height = 40.dp,
                        shadowOffset = 2.dp,
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 6.dp),
                        testTag = "roadmap_add_item_button"
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add roadmap item",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Item",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            if (state.roadmapSections.isEmpty()) {
                item(key = "empty_state") {
                    JourneyCard(contentPadding = 24.dp) {
                        Text(
                            text = "No items in this track yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap + Item above to add your first topic.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textMuted
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = state.roadmapSections,
                    key = { _, group -> "${activeTrack.key}_${group.sectionNumber}" }
                ) { index, section ->
                    val stageKey = "${activeTrack.key}_${section.sectionNumber}"
                    val isExpanded = stageKey in expandedKeys
                    RoadmapStageNode(
                        section = section,
                        trackKey = activeTrack.key,
                        accentColor = trackAccent,
                        isFirst = index == 0,
                        isLast = index == state.roadmapSections.lastIndex,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedKeys = if (isExpanded) {
                                expandedKeys - stageKey
                            } else {
                                expandedKeys + stageKey
                            }
                        },
                        onToggleItem = onToggleItem,
                        onToggleSubtopic = onToggleSubtopic,
                        onEditItem = { editingItem = it },
                        onDeleteItem = { deletingItem = it }
                    )
                }
            }

            if (activeTrack == RoadmapTrack.DE_JOB_SWITCH_PRO) {
                item(key = "pro_csv_sheet_viewer") {
                    Spacer(modifier = Modifier.height(14.dp))
                    ProRoadmapCsvSection(assetFileName = "de_roadmap_azure.csv")
                }
            }
        }
    }

    if (showAddDialog) {
        RoadmapItemEditorDialog(
            existingSections = existingSections,
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { secNum, secTitle, title, subtopics, resource ->
                onAddItem(secNum, secTitle, title, subtopics, resource)
                showAddDialog = false
            }
        )
    }

    editingItem?.let { item ->
        RoadmapItemEditorDialog(
            existingSections = existingSections,
            initial = item,
            onDismiss = { editingItem = null },
            onSave = { secNum, secTitle, title, subtopics, resource ->
                val updatedSubs = subtopics
                    .split("\n", ";")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                val retainedDone = item.parsedCompletedSubtopics()
                    .filter { it in updatedSubs }
                val parentDone = if (updatedSubs.isNotEmpty()) {
                    retainedDone.size == updatedSubs.size
                } else {
                    item.isCompleted
                }
                onUpdateItem(
                    item.copy(
                        sectionNumber = secNum,
                        sectionTitle = secTitle,
                        title = title,
                        subtopicsText = updatedSubs.joinToString("\n"),
                        completedSubtopicsText = retainedDone.joinToString("\n"),
                        resourceNote = resource,
                        isCompleted = parentDone
                    )
                )
                editingItem = null
            }
        )
    }

    deletingItem?.let { item ->
        ConfirmDeleteDialog(
            title = "Remove roadmap item?",
            message = "Delete \"${item.title}\" from ${activeTrack.shortLabel}?",
            onDismiss = { deletingItem = null },
            onConfirm = {
                onDeleteItem(item)
                deletingItem = null
            }
        )
    }
}

@Composable
private fun TrackSwitcherDropdown(
    selectedTrack: RoadmapTrack,
    progressMap: Map<RoadmapTrack, Pair<Int, Int>>,
    accentColor: Color,
    onSelectTrack: (RoadmapTrack) -> Unit
) {
    val extra = JourneyTheme.extraColors
    var expanded by remember { mutableStateOf(false) }
    val activeCounts = progressMap[selectedTrack] ?: (0 to 0)

    Box(modifier = Modifier.fillMaxWidth()) {
        JourneyCard(
            borderColor = extra.cardBorder,
            shadowColor = extra.hardShadow,
            containerColor = MaterialTheme.colorScheme.surface,
            borderWidth = 1.8.dp,
            shadowOffset = 3.dp,
            cornerRadius = 18.dp,
            contentPadding = 14.dp,
            onClick = { expanded = true },
            modifier = Modifier.testTag("roadmap_track_dropdown")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ROADMAP TRACK",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = selectedTrack.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor,
                        border = BorderStroke(1.4.dp, extra.inkStroke)
                    ) {
                        AnimatedCountText(
                            count = activeCounts.first,
                            formatter = { "$it/${activeCounts.second}" },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extra.contrastInkOn(accentColor),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Switch roadmap track",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            RoadmapTrack.entries.forEachIndexed { idx, track ->
                val isSelected = track == selectedTrack
                val counts = progressMap[track] ?: (0 to 0)
                val optionAccent = when (track) {
                    RoadmapTrack.DATA_ENGINEER -> extra.badgeCyan
                    RoadmapTrack.AI_PRODUCT -> extra.highlightYellow
                    RoadmapTrack.DE_JOB_SWITCH_PRO -> extra.badgeBlush
                }
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(10.dp),
                                    shape = CircleShape,
                                    color = optionAccent,
                                    border = BorderStroke(1.2.dp, extra.inkStroke)
                                ) {}
                                Text(
                                    text = track.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${counts.first}/${counts.second}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textMuted,
                                fontWeight = FontWeight.Bold
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = extra.success,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelectTrack(track)
                    },
                    modifier = Modifier.testTag("roadmap_track_option_${track.key}")
                )
                if (idx < RoadmapTrack.entries.lastIndex) {
                    HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.25f))
                }
            }
        }
    }
}

@Composable
private fun RoadmapStageNode(
    section: RoadmapSectionGroup,
    trackKey: String,
    accentColor: Color,
    isFirst: Boolean,
    isLast: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleItem: (Long, Boolean) -> Unit,
    onToggleSubtopic: (RoadmapItemEntity, String) -> Unit,
    onEditItem: (RoadmapItemEntity) -> Unit,
    onDeleteItem: (RoadmapItemEntity) -> Unit
) {
    val extra = JourneyTheme.extraColors
    val isStageDone = section.totalCount > 0 && section.completedCount == section.totalCount
    val nodeFill by animateColorAsState(
        targetValue = when {
            isStageDone -> extra.success
            section.completedCount > 0 -> accentColor
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(200),
        label = "roadmap_stage_node_fill"
    )
    val lineColor = extra.cardBorder.copy(alpha = if (extra.isDark) 0.55f else 0.72f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Vertical Roadmap Spine + Numbered Node
        Box(
            modifier = Modifier
                .width(34.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(12.dp)
                        .background(if (isFirst) Color.Transparent else lineColor)
                )
                // Node circle sits vertically centered alongside stage header
                Box(modifier = Modifier.height(26.dp), contentAlignment = Alignment.Center) {
                    Surface(
                        modifier = Modifier.size(26.dp),
                        shape = CircleShape,
                        color = nodeFill,
                        border = BorderStroke(1.8.dp, extra.inkStroke)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isStageDone) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Stage completed",
                                    tint = extra.contrastInkOn(nodeFill),
                                    modifier = Modifier.size(15.dp)
                                )
                            } else {
                                Text(
                                    text = "${section.sectionNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (section.completedCount > 0) {
                                        extra.contrastInkOn(nodeFill)
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(
                            if (isLast && !isExpanded) Color.Transparent else lineColor
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Stage Content Column
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 8.dp else 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleExpand)
                    .testTag("roadmap_section_header_${trackKey}_${section.sectionNumber}")
                    .padding(vertical = 8.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = section.sectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isStageDone) extra.textMuted else MaterialTheme.colorScheme.onBackground,
                    textDecoration = if (isStageDone) TextDecoration.LineThrough else TextDecoration.None,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${section.completedCount}/${section.totalCount}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isStageDone) extra.success else extra.textMuted
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse stage" else "Expand stage",
                    tint = extra.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    section.items.forEach { item ->
                        MinimalRoadmapItemCard(
                            item = item,
                            accentColor = accentColor,
                            onToggleItem = { onToggleItem(item.id, !item.isCompleted) },
                            onToggleSubtopic = { sub -> onToggleSubtopic(item, sub) },
                            onEdit = { onEditItem(item) },
                            onDelete = { onDeleteItem(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalRoadmapItemCard(
    item: RoadmapItemEntity,
    accentColor: Color,
    onToggleItem: () -> Unit,
    onToggleSubtopic: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val extra = JourneyTheme.extraColors
    val subtopics = remember(item.subtopicsText) { item.parsedSubtopics() }
    val completedSubs = remember(item.completedSubtopicsText) { item.parsedCompletedSubtopics() }
    var menuExpanded by remember { mutableStateOf(false) }

    val isBuildMilestone = item.title.trimStart().startsWith("★ BUILD")

    val cardBg by animateColorAsState(
        targetValue = when {
            item.isCompleted -> MaterialTheme.colorScheme.surface.copy(alpha = if (extra.isDark) 0.55f else 0.72f)
            isBuildMilestone -> accentColor.copy(alpha = if (extra.isDark) 0.16f else 0.24f)
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(160),
        label = "roadmap_item_bg"
    )
    val borderColor = when {
        item.isCompleted -> extra.success.copy(alpha = if (extra.isDark) 0.7f else 0.85f)
        isBuildMilestone -> extra.inkStroke
        else -> extra.cardBorder.copy(alpha = if (extra.isDark) 0.7f else 0.88f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(if (isBuildMilestone && !item.isCompleted) 1.8.dp else 1.5.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(top = 4.dp, bottom = if (subtopics.isEmpty()) 4.dp else 10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleItem)
                    .padding(end = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompletionCheckControl(
                    checked = item.isCompleted,
                    onToggle = onToggleItem,
                    contentDescription = "Strike out ${item.title}",
                    testTag = "roadmap_item_check_${item.id}",
                    accentColor = if (item.isCompleted) extra.success else accentColor
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (item.isCompleted) FontWeight.Medium else FontWeight.Bold,
                        color = if (item.isCompleted) extra.textMuted else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                    if (item.resourceNote.isNotBlank() && !isRichResourceNote(item.resourceNote)) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.resourceNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.isCompleted) extra.textMuted.copy(alpha = 0.7f) else extra.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("roadmap_item_menu_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Item options",
                            tint = extra.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit item",
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Delete",
                                    color = MaterialTheme.colorScheme.error
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete item",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            if (subtopics.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(start = 23.dp, end = 12.dp)
                ) {
                    // Subtle vertical branch connecting subtopics under parent check circle
                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .fillMaxHeight()
                            .background(extra.cardBorder.copy(alpha = 0.25f))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        subtopics.forEachIndexed { subIdx, sub ->
                            val isStruck = item.isCompleted || sub in completedSubs
                            MinimalSubtopicRow(
                                text = sub,
                                isStruck = isStruck,
                                accentColor = accentColor,
                                onToggle = { onToggleSubtopic(sub) },
                                testTag = "roadmap_item_subtopic_${item.id}_$subIdx"
                            )
                        }
                    }
                }
            }

            if (item.resourceNote.isNotBlank() && isRichResourceNote(item.resourceNote)) {
                RoadmapResourcesSection(
                    itemKey = item.id,
                    rawNote = item.resourceNote,
                    accentColor = accentColor,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = if (subtopics.isEmpty()) 0.dp else 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MinimalSubtopicRow(
    text: String,
    isStruck: Boolean,
    accentColor: Color,
    onToggle: () -> Unit,
    testTag: String
) {
    val extra = JourneyTheme.extraColors
    val haptic = LocalHapticFeedback.current
    val dotFill by animateColorAsState(
        targetValue = if (isStruck) accentColor else Color.Transparent,
        animationSpec = tween(140),
        label = "roadmap_sub_dot_fill"
    )
    val dotBorder = if (isStruck) extra.inkStroke else extra.cardBorder.copy(alpha = 0.65f)
    val popScale = remember { Animatable(1f) }
    var wasStruck by remember { mutableStateOf(isStruck) }

    LaunchedEffect(isStruck) {
        if (isStruck && !wasStruck) {
            popScale.snapTo(0.75f)
            popScale.animateTo(1.28f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessHigh))
            popScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
        }
        wasStruck = isStruck
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .testTag(testTag)
            .clickable {
                if (!isStruck) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onToggle()
            }
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(16.dp)
                .graphicsLayer {
                    scaleX = popScale.value
                    scaleY = popScale.value
                },
            shape = CircleShape,
            color = dotFill,
            border = BorderStroke(1.5.dp, dotBorder)
        ) {
            if (isStruck) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Subtopic done",
                        tint = extra.contrastInkOn(accentColor),
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isStruck) extra.textMuted else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
            textDecoration = if (isStruck) TextDecoration.LineThrough else TextDecoration.None,
            modifier = Modifier.weight(1f)
        )
    }
}

