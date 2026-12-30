package com.example.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "weeks")
data class WeekEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val weekNumber: Int,
    val title: String,
    val subtitle: String,
    val miniProjectTitle: String,
    val miniProjectDescription: String,
    val isExpanded: Boolean = false,
    val sortOrder: Int
)

@Entity(
    tableName = "days",
    foreignKeys = [
        ForeignKey(
            entity = WeekEntity::class,
            parentColumns = ["id"],
            childColumns = ["weekId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("weekId")]
)
data class DayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val weekId: Long,
    val dayNumber: Int,
    val title: String,
    val summary: String,
    val objectivesText: String,
    val conceptNotes: String,
    val codeSnippet: String,
    val codeLanguage: String = "python",
    val practiceExercise: String,
    val miniAssignment: String,
    val interviewQuestions: String,
    val knowledgeCheck: String,
    val personalNotes: String = "",
    val estimatedMinutes: Int = 120,
    val sortOrder: Int
)

enum class TopicType {
    TOPIC,
    CODING,
    ASSIGNMENT,
    CHECKLIST,
    CUSTOM
}

@Entity(
    tableName = "topics",
    foreignKeys = [
        ForeignKey(
            entity = DayEntity::class,
            parentColumns = ["id"],
            childColumns = ["dayId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WeekEntity::class,
            parentColumns = ["id"],
            childColumns = ["weekId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("dayId"), Index("weekId")]
)
data class TopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dayId: Long,
    val weekId: Long,
    val title: String,
    val subtopicsText: String = "",
    val completedSubtopicsText: String = "",
    val taskType: String = TopicType.TOPIC.name,
    val isCompleted: Boolean = false,
    val sortOrder: Int
)

fun TopicEntity.parsedSubtopics(): List<String> =
    subtopicsText
        .split(",", "\n", ";")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

fun TopicEntity.parsedCompletedSubtopics(): Set<String> =
    completedSubtopicsText
        .split("\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toSet()

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectNumber: Int,
    val title: String,
    val description: String,
    val techStack: String,
    val weekNumber: Int
)

@Entity(
    tableName = "project_milestones",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class ProjectMilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int
)

enum class RoadmapTrack(val key: String, val label: String, val shortLabel: String) {
    DATA_ENGINEER(
        key = "DATA_ENGINEER",
        label = "Better as Data Engineer",
        shortLabel = "Data Engineer"
    ),
    AI_PRODUCT(
        key = "AI_PRODUCT",
        label = "Become AI Engineer",
        shortLabel = "Become AI Engineer"
    ),
    DE_JOB_SWITCH_PRO(
        key = "DE_JOB_SWITCH_PRO",
        label = "DE job switch pro",
        shortLabel = "DE Job Switch Pro"
    );

    companion object {
        fun fromKey(key: String?): RoadmapTrack =
            entries.firstOrNull { it.key == key } ?: DATA_ENGINEER
    }
}

@Entity(
    tableName = "roadmap_items",
    indices = [Index("trackKey")]
)
data class RoadmapItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val trackKey: String,
    val sectionNumber: Int,
    val sectionTitle: String,
    val title: String,
    val subtopicsText: String = "",
    val completedSubtopicsText: String = "",
    val resourceNote: String = "",
    val isCompleted: Boolean = false,
    val sortOrder: Int
)

fun RoadmapItemEntity.parsedSubtopics(): List<String> =
    subtopicsText
        .split("\n", ";")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

fun RoadmapItemEntity.parsedCompletedSubtopics(): Set<String> =
    completedSubtopicsText
        .split("\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toSet()

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val epochDay: Long,
    val notes: String = "",
    val hasActivity: Boolean = false,
    val activityCount: Int = 0,
    val updatedAtMillis: Long = 0L
) {
    val isActiveDay: Boolean get() = hasActivity || notes.isNotBlank()
}

enum class CertificationTrack(val key: String, val label: String) {
    AI("AI", "AI Certificates"),
    DATA("DATA", "Data Certificates");

    companion object {
        fun fromKey(key: String?): CertificationTrack =
            entries.firstOrNull { it.key == key } ?: AI
    }
}

@Entity(
    tableName = "certifications",
    indices = [Index("trackKey")]
)
data class CertificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val trackKey: String,
    val providerAndCourse: String,
    val credentialAndCost: String,
    val timeNeeded: String,
    val bestFor: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

