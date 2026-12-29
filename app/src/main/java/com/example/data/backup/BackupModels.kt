package com.example.data.backup

import com.example.data.preferences.UserSettings
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val version: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val settings: BackupSettings,
    val weeks: List<BackupWeek>,
    val days: List<BackupDay>,
    val topics: List<BackupTopic>,
    val projects: List<BackupProject>,
    val milestones: List<BackupMilestone>,
    val roadmapItems: List<BackupRoadmapItem> = emptyList(),
    val dailyLogs: List<BackupDailyLog> = emptyList(),
    val certifications: List<BackupCertification> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BackupSettings(
    val journeyTitle: String,
    val motiveText: String = "Become a better Data Engineer + AI Engineer",
    val totalDurationDays: Int,
    val dailyGoalMinutes: Int,
    val isDarkTheme: Boolean,
    val selectedDayNumber: Int,
    val streakCount: Int = 1,
    val lastActiveEpochDay: Long = -1L
) {
    fun toUserSettings() = UserSettings(
        journeyTitle = journeyTitle,
        motiveText = motiveText,
        totalDurationDays = totalDurationDays,
        dailyGoalMinutes = dailyGoalMinutes,
        isDarkTheme = isDarkTheme,
        selectedDayNumber = selectedDayNumber,
        streakCount = streakCount,
        lastActiveEpochDay = lastActiveEpochDay
    )

    companion object {
        fun from(settings: UserSettings) = BackupSettings(
            journeyTitle = settings.journeyTitle,
            motiveText = settings.motiveText,
            totalDurationDays = settings.totalDurationDays,
            dailyGoalMinutes = settings.dailyGoalMinutes,
            isDarkTheme = settings.isDarkTheme,
            selectedDayNumber = settings.selectedDayNumber,
            streakCount = settings.streakCount,
            lastActiveEpochDay = settings.lastActiveEpochDay
        )
    }
}

@JsonClass(generateAdapter = true)
data class BackupWeek(
    val originalId: Long,
    val weekNumber: Int,
    val title: String,
    val subtitle: String,
    val miniProjectTitle: String,
    val miniProjectDescription: String,
    val isExpanded: Boolean,
    val sortOrder: Int
)

@JsonClass(generateAdapter = true)
data class BackupDay(
    val originalId: Long,
    val weekOriginalId: Long,
    val dayNumber: Int,
    val title: String,
    val summary: String,
    val objectivesText: String,
    val conceptNotes: String,
    val codeSnippet: String,
    val codeLanguage: String,
    val practiceExercise: String,
    val miniAssignment: String,
    val interviewQuestions: String,
    val knowledgeCheck: String,
    val personalNotes: String,
    val estimatedMinutes: Int,
    val sortOrder: Int
)

@JsonClass(generateAdapter = true)
data class BackupTopic(
    val dayOriginalId: Long,
    val weekOriginalId: Long,
    val title: String,
    val subtopicsText: String,
    val completedSubtopicsText: String = "",
    val taskType: String,
    val isCompleted: Boolean,
    val sortOrder: Int
)

@JsonClass(generateAdapter = true)
data class BackupProject(
    val originalId: Long,
    val projectNumber: Int,
    val title: String,
    val description: String,
    val techStack: String,
    val weekNumber: Int
)

@JsonClass(generateAdapter = true)
data class BackupMilestone(
    val projectOriginalId: Long,
    val title: String,
    val isCompleted: Boolean,
    val sortOrder: Int
)

@JsonClass(generateAdapter = true)
data class BackupRoadmapItem(
    val trackKey: String,
    val sectionNumber: Int,
    val sectionTitle: String,
    val title: String,
    val subtopicsText: String = "",
    val completedSubtopicsText: String = "",
    val resourceNote: String = "",
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

@JsonClass(generateAdapter = true)
data class BackupDailyLog(
    val epochDay: Long,
    val notes: String = "",
    val hasActivity: Boolean = false,
    val activityCount: Int = 0,
    val updatedAtMillis: Long = 0L
)

@JsonClass(generateAdapter = true)
data class BackupCertification(
    val trackKey: String,
    val providerAndCourse: String,
    val credentialAndCost: String,
    val timeNeeded: String,
    val bestFor: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

