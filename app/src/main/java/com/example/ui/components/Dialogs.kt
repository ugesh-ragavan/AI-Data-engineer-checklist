package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.entity.CertificationTrack
import com.example.data.entity.DayEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.ProjectMilestoneEntity
import com.example.data.entity.RoadmapItemEntity
import com.example.data.entity.TopicEntity
import com.example.data.entity.TopicType
import com.example.data.entity.WeekEntity

@Composable
fun WeekEditorDialog(
    initialWeekNumber: Int,
    initial: WeekEntity?,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, String) -> Unit
) {
    var weekNumber by remember { mutableStateOf(initialWeekNumber.toString()) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subtitle by remember { mutableStateOf(initial?.subtitle ?: "") }
    var miniProjectTitle by remember { mutableStateOf(initial?.miniProjectTitle ?: "") }
    var miniProjectDescription by remember { mutableStateOf(initial?.miniProjectDescription ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Week" else "Edit Week") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = weekNumber,
                    onValueChange = { weekNumber = it.filter(Char::isDigit) },
                    label = { Text("Week number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Week title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("week_title_input")
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Focus summary") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = miniProjectTitle,
                    onValueChange = { miniProjectTitle = it },
                    label = { Text("Mini project title (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = miniProjectDescription,
                    onValueChange = { miniProjectDescription = it },
                    label = { Text("Mini project description") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val num = weekNumber.toIntOrNull()?.coerceAtLeast(1) ?: initialWeekNumber
                    onSave(num, title.trim(), subtitle.trim(), miniProjectTitle.trim(), miniProjectDescription.trim())
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_week_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun DayEditorDialog(
    initialDayNumber: Int,
    initial: DayEntity?,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, Int) -> Unit
) {
    var dayNumber by remember { mutableStateOf(initialDayNumber.toString()) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var objectives by remember { mutableStateOf(initial?.objectivesText ?: "") }
    var minutes by remember { mutableStateOf((initial?.estimatedMinutes ?: 120).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Day" else "Edit Day") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayNumber,
                        onValueChange = { dayNumber = it.filter(Char::isDigit) },
                        label = { Text("Day #") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minutes,
                        onValueChange = { minutes = it.filter(Char::isDigit) },
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Day title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("day_title_input")
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Summary") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = objectives,
                    onValueChange = { objectives = it },
                    label = { Text("Objectives (one per line)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val num = dayNumber.toIntOrNull()?.coerceAtLeast(1) ?: initialDayNumber
                    val mins = minutes.toIntOrNull()?.coerceIn(15, 720) ?: 120
                    onSave(num, title.trim(), summary.trim(), objectives.trim(), mins)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_day_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun TopicEditorDialog(
    initial: TopicEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subtopics by remember { mutableStateOf(initial?.subtopicsText ?: "") }
    var taskType by remember { mutableStateOf(initial?.taskType ?: TopicType.CUSTOM.name) }

    val types = listOf(
        TopicType.TOPIC.name to "Learn",
        TopicType.CODING.name to "Code",
        TopicType.ASSIGNMENT.name to "Task",
        TopicType.CHECKLIST.name to "Check",
        TopicType.CUSTOM.name to "Custom"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Topic or Task" else "Edit Topic") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth().testTag("topic_title_input")
                )
                OutlinedTextField(
                    value = subtopics,
                    onValueChange = { subtopics = it },
                    label = { Text("Subtopics / details (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Type",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    types.forEach { (value, label) ->
                        FilterChip(
                            selected = taskType == value,
                            onClick = { taskType = value },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title.trim(), subtopics.trim(), taskType) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_topic_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ProjectEditorDialog(
    project: ProjectEntity,
    onDismiss: () -> Unit,
    onSave: (ProjectEntity) -> Unit
) {
    var title by remember { mutableStateOf(project.title) }
    var description by remember { mutableStateOf(project.description) }
    var techStack by remember { mutableStateOf(project.techStack) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Project ${project.projectNumber}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = techStack,
                    onValueChange = { techStack = it },
                    label = { Text("Tech stack") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        project.copy(
                            title = title.trim(),
                            description = description.trim(),
                            techStack = techStack.trim()
                        )
                    )
                },
                enabled = title.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddProjectDialog(
    nextProjectNumber: Int,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var techStack by remember { mutableStateOf("") }
    var weekNumber by remember { mutableStateOf((nextProjectNumber + 6).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Project $nextProjectNumber") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project name") },
                    placeholder = { Text("e.g., Streaming Feature Store") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_project_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Goal / description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = techStack,
                    onValueChange = { techStack = it },
                    label = { Text("Tech stack") },
                    placeholder = { Text("Python, Kafka, Spark, LangGraph") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = weekNumber,
                    onValueChange = { weekNumber = it.filter(Char::isDigit) },
                    label = { Text("Target week #") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val week = weekNumber.toIntOrNull()?.coerceAtLeast(1) ?: (nextProjectNumber + 6)
                    onCreate(title.trim(), description.trim(), techStack.trim(), week)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("create_project_button")
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun MilestoneEditorDialog(
    initial: ProjectMilestoneEntity?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Milestone" else "Edit Milestone") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Milestone task") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(title.trim()) },
                enabled = title.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    confirmLabel: String = "Delete",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_destructive_button")
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RoadmapItemEditorDialog(
    existingSections: List<Pair<Int, String>>,
    initial: RoadmapItemEntity?,
    onDismiss: () -> Unit,
    onSave: (sectionNumber: Int, sectionTitle: String, title: String, subtopics: String, resourceNote: String) -> Unit
) {
    val defaultSection = initial?.let { it.sectionNumber to it.sectionTitle }
        ?: existingSections.firstOrNull()
        ?: (1 to "Core")
    var selectedSectionNumber by remember { mutableStateOf(defaultSection.first) }
    var sectionTitle by remember { mutableStateOf(defaultSection.second) }
    var useCustomSection by remember { mutableStateOf(existingSections.isEmpty()) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subtopics by remember { mutableStateOf(initial?.subtopicsText ?: "") }
    var resourceNote by remember { mutableStateOf(initial?.resourceNote ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Roadmap Item" else "Edit Roadmap Item") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Stage",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (existingSections.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        existingSections.forEach { (num, name) ->
                            FilterChip(
                                selected = !useCustomSection && selectedSectionNumber == num,
                                onClick = {
                                    useCustomSection = false
                                    selectedSectionNumber = num
                                    sectionTitle = name
                                },
                                label = { Text("$num. $name") }
                            )
                        }
                        FilterChip(
                            selected = useCustomSection,
                            onClick = {
                                useCustomSection = true
                                selectedSectionNumber = (existingSections.maxOfOrNull { it.first } ?: 0) + 1
                                sectionTitle = ""
                            },
                            label = { Text("+ New") }
                        )
                    }
                }
                if (useCustomSection) {
                    OutlinedTextField(
                        value = sectionTitle,
                        onValueChange = { sectionTitle = it },
                        label = { Text("New stage name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("roadmap_section_input")
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Topic") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().testTag("roadmap_item_title_input")
                )
                OutlinedTextField(
                    value = subtopics,
                    onValueChange = { subtopics = it },
                    label = { Text("Subtopics (one per line)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("roadmap_item_subtopics_input")
                )
                OutlinedTextField(
                    value = resourceNote,
                    onValueChange = { resourceNote = it },
                    label = { Text("Resource / cue (optional)") },
                    placeholder = { Text("e.g., Anthropic tutorial, Databricks SQL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("roadmap_item_resource_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalSectionTitle = sectionTitle.trim().ifBlank { "Stage $selectedSectionNumber" }
                    onSave(
                        selectedSectionNumber,
                        finalSectionTitle,
                        title.trim(),
                        subtopics.trim(),
                        resourceNote.trim()
                    )
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_roadmap_item_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddCertificationDialog(
    initialTrack: CertificationTrack = CertificationTrack.AI,
    onDismiss: () -> Unit,
    onCreate: (trackKey: String, providerAndCourse: String, credentialAndCost: String, timeNeeded: String, bestFor: String) -> Unit
) {
    var selectedTrack by remember { mutableStateOf(initialTrack) }
    var providerAndCourse by remember { mutableStateOf("") }
    var credentialAndCost by remember { mutableStateOf("Free • ") }
    var timeNeeded by remember { mutableStateOf("") }
    var bestFor by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Certification") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CertificationTrack.entries.forEach { track ->
                        FilterChip(
                            selected = selectedTrack == track,
                            onClick = { selectedTrack = track },
                            label = { Text(if (track == CertificationTrack.AI) "AI" else "Data") }
                        )
                    }
                }
                OutlinedTextField(
                    value = providerAndCourse,
                    onValueChange = { providerAndCourse = it },
                    label = { Text("Provider & Course") },
                    modifier = Modifier.fillMaxWidth().testTag("new_cert_title_input")
                )
                OutlinedTextField(
                    value = credentialAndCost,
                    onValueChange = { credentialAndCost = it },
                    label = { Text("Cost & Credential") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = timeNeeded,
                    onValueChange = { timeNeeded = it },
                    label = { Text("Time needed") },
                    placeholder = { Text("e.g., 4–6 hrs") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bestFor,
                    onValueChange = { bestFor = it },
                    label = { Text("Best for / role") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        selectedTrack.key,
                        providerAndCourse.trim(),
                        credentialAndCost.trim(),
                        timeNeeded.trim(),
                        bestFor.trim()
                    )
                },
                enabled = providerAndCourse.isNotBlank(),
                modifier = Modifier.testTag("create_cert_button")
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}


