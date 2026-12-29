package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.entity.ProjectEntity
import com.example.data.entity.ProjectMilestoneEntity
import com.example.ui.JourneyUiState
import com.example.ui.theme.JourneyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationSheet(
    state: JourneyUiState,
    onDismiss: () -> Unit,
    onSaveTitle: (String) -> Unit,
    onSaveMotive: (String) -> Unit,
    onSaveDuration: (Int) -> Unit,
    onSaveDailyGoal: (Int) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onAddProject: (String, String, String, Int) -> Unit,
    onUpdateProject: (ProjectEntity) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onAddMilestone: (Long, String) -> Unit,
    onUpdateMilestone: (ProjectMilestoneEntity) -> Unit,
    onDeleteMilestone: (ProjectMilestoneEntity) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onResetProgress: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extra = JourneyTheme.extraColors

    var titleDraft by remember(state.settings.journeyTitle) { mutableStateOf(state.settings.journeyTitle) }
    var motiveDraft by remember(state.settings.motiveText) { mutableStateOf(state.settings.motiveText) }
    var durationDraft by remember(state.settings.totalDurationDays) { mutableStateOf(state.settings.totalDurationDays.toString()) }
    var dailyGoalDraft by remember(state.settings.dailyGoalMinutes) { mutableStateOf(state.settings.dailyGoalMinutes.toString()) }

    var showAddProjectDialog by remember { mutableStateOf(false) }
    var editingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var deletingProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var addingMilestoneForProjectId by remember { mutableStateOf<Long?>(null) }
    var editingMilestone by remember { mutableStateOf<ProjectMilestoneEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Customize Checklist",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Appearance
            JourneyCard(
                containerColor = MaterialTheme.colorScheme.background,
                contentPadding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.settings.isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = "Theme mode",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Dark Theme",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (state.settings.isDarkTheme) "Developer dark mode active" else "Clean light mode active",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.textMuted
                            )
                        }
                    }
                    Switch(
                        checked = state.settings.isDarkTheme,
                        onCheckedChange = onSetDarkTheme,
                        modifier = Modifier.testTag("theme_switch")
                    )
                }
            }

            // Journey name & goals
            JourneyCard(
                containerColor = MaterialTheme.colorScheme.background,
                contentPadding = 14.dp
            ) {
                Text(
                    text = "Workspace Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = titleDraft,
                    onValueChange = { titleDraft = it },
                    label = { Text("App display name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_title_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = motiveDraft,
                    onValueChange = { motiveDraft = it },
                    label = { Text("My motive") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_motive_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = durationDraft,
                        onValueChange = { durationDraft = it.filter(Char::isDigit) },
                        label = { Text("Total days") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_duration_input")
                    )
                    OutlinedTextField(
                        value = dailyGoalDraft,
                        onValueChange = { dailyGoalDraft = it.filter(Char::isDigit) },
                        label = { Text("Daily goal (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_daily_goal_input")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSaveTitle(titleDraft)
                        onSaveMotive(motiveDraft)
                        durationDraft.toIntOrNull()?.let { onSaveDuration(it) }
                        dailyGoalDraft.toIntOrNull()?.let { onSaveDailyGoal(it) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_workspace_settings_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Apply Settings")
                }
            }

            // Customize Projects & Milestones
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Capstone Projects",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedButton(
                    onClick = { showAddProjectDialog = true },
                    modifier = Modifier.testTag("sheet_add_project_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add project",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Project")
                }
            }
            state.projects.forEach { projItem ->
                JourneyCard(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentPadding = 14.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PROJECT ${projItem.project.projectNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = projItem.project.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = { editingProject = projItem.project }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit project",
                                tint = extra.textMuted
                            )
                        }
                        IconButton(onClick = { deletingProject = projItem.project }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete project",
                                tint = extra.textMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    projItem.milestones.forEach { milestone ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = milestone.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 8.dp)
                            )
                            IconButton(onClick = { editingMilestone = milestone }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit milestone",
                                    tint = extra.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteMilestone(milestone) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete milestone",
                                    tint = extra.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = { addingMilestoneForProjectId = projItem.project.id },
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add milestone",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Milestone")
                    }
                }
            }

            // Backup & Restore
            Text(
                text = "Backup & Restore",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onExportBackup,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("export_backup_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Upload,
                        contentDescription = "Export backup",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export JSON")
                }
                OutlinedButton(
                    onClick = onImportBackup,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("import_backup_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "Restore backup",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restore JSON")
                }
            }

            // Reset progress
            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_progress_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = "Reset progress",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset Progress (Keep Syllabus)")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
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

    editingProject?.let { proj ->
        ProjectEditorDialog(
            project = proj,
            onDismiss = { editingProject = null },
            onSave = { updated ->
                onUpdateProject(updated)
                editingProject = null
            }
        )
    }

    deletingProject?.let { proj ->
        ConfirmDeleteDialog(
            title = "Delete Project ${proj.projectNumber}?",
            message = "Remove \"${proj.title}\" and all its milestones?",
            onDismiss = { deletingProject = null },
            onConfirm = {
                onDeleteProject(proj)
                deletingProject = null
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

    editingMilestone?.let { milestone ->
        MilestoneEditorDialog(
            initial = milestone,
            onDismiss = { editingMilestone = null },
            onSave = { title ->
                onUpdateMilestone(milestone.copy(title = title))
                editingMilestone = null
            }
        )
    }

    if (showResetConfirm) {
        ConfirmDeleteDialog(
            title = "Reset Progress?",
            message = "Uncheck all completed topics and milestones and clear personal notes. Your custom syllabus structure will remain intact.",
            confirmLabel = "Reset",
            onDismiss = { showResetConfirm = false },
            onConfirm = {
                onResetProgress()
                showResetConfirm = false
            }
        )
    }
}
