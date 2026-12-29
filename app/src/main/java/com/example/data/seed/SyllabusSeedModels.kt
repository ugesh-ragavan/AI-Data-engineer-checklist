package com.example.data.seed

data class SeedTopic(
    val title: String,
    val subtopics: String = "",
    val taskType: String = "TOPIC"
)

data class SeedDay(
    val dayNumber: Int,
    val title: String,
    val summary: String,
    val objectives: List<String>,
    val conceptNotes: String,
    val codeLanguage: String,
    val codeSnippet: String,
    val practiceExercise: String,
    val miniAssignment: String,
    val interviewQuestions: String,
    val knowledgeCheck: String,
    val estimatedMinutes: Int = 120,
    val topics: List<SeedTopic>
)

data class SeedWeek(
    val weekNumber: Int,
    val title: String,
    val subtitle: String,
    val miniProjectTitle: String,
    val miniProjectDescription: String,
    val days: List<SeedDay>
)

data class SeedProject(
    val projectNumber: Int,
    val title: String,
    val description: String,
    val techStack: String,
    val weekNumber: Int,
    val milestones: List<String>
)

object SyllabusSeedData {
    fun getWeeks(): List<SeedWeek> = weeks1To4() + weeks5To8() + listOf(week9InterviewPrep())
    fun getProjects(): List<SeedProject> = seedProjects()
}
