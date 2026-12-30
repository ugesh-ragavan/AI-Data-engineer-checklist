package com.example.data.repository

import android.net.Uri
import androidx.room.withTransaction
import com.example.data.AppDatabase
import com.example.data.backup.BackupCertification
import com.example.data.backup.BackupDailyLog
import com.example.data.backup.BackupDay
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupMilestone
import com.example.data.backup.BackupPayload
import com.example.data.backup.BackupProject
import com.example.data.backup.BackupRoadmapItem
import com.example.data.backup.BackupSettings
import com.example.data.backup.BackupTopic
import com.example.data.backup.BackupWeek
import com.example.data.entity.CertificationEntity
import com.example.data.entity.DailyLogEntity
import com.example.data.entity.DayEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.ProjectMilestoneEntity
import com.example.data.entity.RoadmapItemEntity
import com.example.data.entity.RoadmapTrack
import com.example.data.entity.TopicEntity
import com.example.data.entity.WeekEntity
import com.example.data.entity.parsedCompletedSubtopics
import com.example.data.entity.parsedSubtopics
import com.example.data.preferences.SettingsRepository
import com.example.data.preferences.UserSettings
import com.example.data.seed.SyllabusSeedData
import com.example.data.seed.seedAiProductRoadmap
import com.example.data.seed.seedCertifications
import com.example.data.seed.seedDeJobSwitchProRoadmap
import com.example.data.seed.seedRoadmapItems
import com.example.util.CalendarDateUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class JourneyRepository(
    private val database: AppDatabase,
    private val settingsRepository: SettingsRepository,
    private val backupManager: BackupManager
) {
    private val dao = database.journeyDao()

    val weeksFlow: Flow<List<WeekEntity>> = dao.observeWeeks()
    val daysFlow: Flow<List<DayEntity>> = dao.observeDays()
    val topicsFlow: Flow<List<TopicEntity>> = dao.observeTopics()
    val projectsFlow: Flow<List<ProjectEntity>> = dao.observeProjects()
    val milestonesFlow: Flow<List<ProjectMilestoneEntity>> = dao.observeMilestones()
    val roadmapItemsFlow: Flow<List<RoadmapItemEntity>> = dao.observeRoadmapItems()
    val dailyLogsFlow: Flow<List<DailyLogEntity>> = dao.observeDailyLogs()
    val certificationsFlow: Flow<List<CertificationEntity>> = dao.observeCertifications()
    val settingsFlow: Flow<UserSettings> = settingsRepository.settingsFlow

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        settingsRepository.migrateAppNameToChecklistIfNeeded()
        if (dao.getWeekCount() > 0) {
            ensureWeek9SeededIfNeeded()
            ensureRoadmapTracksSeededIfNeeded()
            ensureCertificationsSeededIfNeeded()
            return@withContext
        }

        database.withTransaction {
            val seedWeeks = SyllabusSeedData.getWeeks()
            seedWeeks.forEachIndexed { weekIndex, seedWeek ->
                insertSeedWeek(seedWeek, sortOrder = weekIndex, isExpanded = weekIndex == 0)
            }

            SyllabusSeedData.getProjects().forEach { seedProject ->
                val projectId = dao.insertProject(
                    ProjectEntity(
                        projectNumber = seedProject.projectNumber,
                        title = seedProject.title,
                        description = seedProject.description,
                        techStack = seedProject.techStack,
                        weekNumber = seedProject.weekNumber
                    )
                )
                val milestones = seedProject.milestones.mapIndexed { index, title ->
                    ProjectMilestoneEntity(
                        projectId = projectId,
                        title = title,
                        isCompleted = false,
                        sortOrder = index
                    )
                }
                dao.insertMilestones(milestones)
            }
            if (dao.getRoadmapItemCount() == 0) {
                dao.insertRoadmapItems(seedRoadmapItems())
            }
            if (dao.getCertificationCount() == 0) {
                dao.insertCertifications(seedCertifications())
            }
        }
        settingsRepository.markWeek9Seeded()
        settingsRepository.markRoadmapTracksSeeded()
        settingsRepository.setAiRoadmapSeedVersion(CURRENT_AI_ROADMAP_SEED_VERSION)
        settingsRepository.markDeJobSwitchProSeeded()
        settingsRepository.markCertificationsSeeded()
    }

    private suspend fun ensureCertificationsSeededIfNeeded() {
        if (settingsRepository.hasSeededCertifications() && dao.getCertificationCount() > 0) return
        if (dao.getCertificationCount() == 0) {
            dao.insertCertifications(seedCertifications())
        }
        settingsRepository.markCertificationsSeeded()
    }

    private suspend fun ensureRoadmapTracksSeededIfNeeded() {
        if (!settingsRepository.hasSeededRoadmapTracks() || dao.getRoadmapItemCount() == 0) {
            if (dao.getRoadmapItemCount() == 0) {
                dao.insertRoadmapItems(seedRoadmapItems())
            }
            settingsRepository.markRoadmapTracksSeeded()
            settingsRepository.setAiRoadmapSeedVersion(CURRENT_AI_ROADMAP_SEED_VERSION)
            settingsRepository.markDeJobSwitchProSeeded()
            return
        }
        if (settingsRepository.getAiRoadmapSeedVersion() < CURRENT_AI_ROADMAP_SEED_VERSION) {
            database.withTransaction {
                dao.deleteRoadmapItemsByTrack(RoadmapTrack.AI_PRODUCT.key)
                dao.insertRoadmapItems(seedAiProductRoadmap())
            }
            settingsRepository.setAiRoadmapSeedVersion(CURRENT_AI_ROADMAP_SEED_VERSION)
        }
        ensureDeJobSwitchProSeededIfNeeded()
    }

    private suspend fun ensureDeJobSwitchProSeededIfNeeded() {
        val count = dao.getRoadmapItemCountByTrack(RoadmapTrack.DE_JOB_SWITCH_PRO.key)
        if (settingsRepository.hasSeededDeJobSwitchPro() && count > 0) return
        if (count == 0) {
            dao.insertRoadmapItems(seedDeJobSwitchProRoadmap())
        }
        settingsRepository.markDeJobSwitchProSeeded()
    }

    private companion object {
        const val CURRENT_AI_ROADMAP_SEED_VERSION = 2
    }

    private suspend fun ensureWeek9SeededIfNeeded() {
        if (settingsRepository.hasSeededWeek9()) return
        val existingWeeks = dao.getAllWeeks()
        if (existingWeeks.none { it.weekNumber == 9 }) {
            val nextSortOrder = (existingWeeks.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val week9 = com.example.data.seed.week9InterviewPrep()
            database.withTransaction {
                insertSeedWeek(week9, sortOrder = nextSortOrder, isExpanded = true)
            }
        }
        settingsRepository.markWeek9Seeded()
    }

    private suspend fun insertSeedWeek(
        seedWeek: com.example.data.seed.SeedWeek,
        sortOrder: Int,
        isExpanded: Boolean
    ) {
        val weekId = dao.insertWeek(
            WeekEntity(
                weekNumber = seedWeek.weekNumber,
                title = seedWeek.title,
                subtitle = seedWeek.subtitle,
                miniProjectTitle = seedWeek.miniProjectTitle,
                miniProjectDescription = seedWeek.miniProjectDescription,
                isExpanded = isExpanded,
                sortOrder = sortOrder
            )
        )
        seedWeek.days.forEachIndexed { dayIndex, seedDay ->
            val dayId = dao.insertDay(
                DayEntity(
                    weekId = weekId,
                    dayNumber = seedDay.dayNumber,
                    title = seedDay.title,
                    summary = seedDay.summary,
                    objectivesText = seedDay.objectives.joinToString("\n"),
                    conceptNotes = seedDay.conceptNotes,
                    codeSnippet = seedDay.codeSnippet,
                    codeLanguage = seedDay.codeLanguage,
                    practiceExercise = seedDay.practiceExercise,
                    miniAssignment = seedDay.miniAssignment,
                    interviewQuestions = seedDay.interviewQuestions,
                    knowledgeCheck = seedDay.knowledgeCheck,
                    personalNotes = "",
                    estimatedMinutes = seedDay.estimatedMinutes,
                    sortOrder = dayIndex
                )
            )
            val topics = seedDay.topics.mapIndexed { topicIndex, seedTopic ->
                TopicEntity(
                    dayId = dayId,
                    weekId = weekId,
                    title = seedTopic.title,
                    subtopicsText = seedTopic.subtopics,
                    taskType = seedTopic.taskType,
                    isCompleted = false,
                    sortOrder = topicIndex
                )
            }
            dao.insertTopics(topics)
        }
    }

    suspend fun toggleWeekExpanded(weekId: Long, expanded: Boolean) =
        dao.setWeekExpanded(weekId, expanded)

    suspend fun addWeek(
        weekNumber: Int,
        title: String,
        subtitle: String,
        miniProjectTitle: String,
        miniProjectDescription: String
    ): Long {
        val existing = dao.getAllWeeks()
        val sortOrder = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
        return dao.insertWeek(
            WeekEntity(
                weekNumber = weekNumber,
                title = title.trim(),
                subtitle = subtitle.trim(),
                miniProjectTitle = miniProjectTitle.trim(),
                miniProjectDescription = miniProjectDescription.trim(),
                isExpanded = true,
                sortOrder = sortOrder
            )
        )
    }

    suspend fun updateWeek(week: WeekEntity) = dao.updateWeek(week)
    suspend fun deleteWeek(week: WeekEntity) = dao.deleteWeek(week)

    suspend fun addDay(
        weekId: Long,
        dayNumber: Int,
        title: String,
        summary: String,
        objectives: String,
        estimatedMinutes: Int
    ): Long {
        val existing = dao.getAllDays().filter { it.weekId == weekId }
        val sortOrder = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
        return dao.insertDay(
            DayEntity(
                weekId = weekId,
                dayNumber = dayNumber,
                title = title.trim(),
                summary = summary.trim(),
                objectivesText = objectives.trim(),
                conceptNotes = "",
                codeSnippet = "",
                codeLanguage = "python",
                practiceExercise = "",
                miniAssignment = "",
                interviewQuestions = "",
                knowledgeCheck = "",
                personalNotes = "",
                estimatedMinutes = estimatedMinutes.coerceIn(15, 720),
                sortOrder = sortOrder
            )
        )
    }

    suspend fun updateDay(day: DayEntity) = dao.updateDay(day)
    suspend fun deleteDay(day: DayEntity) = dao.deleteDay(day)
    suspend fun savePersonalNotes(dayId: Long, notes: String) = withContext(Dispatchers.IO) {
        dao.updatePersonalNotes(dayId, notes)
        if (notes.isNotBlank()) recordActivityToday()
    }

    suspend fun saveDailyLogNote(epochDay: Long, notes: String) = withContext(Dispatchers.IO) {
        val clean = notes.trim()
        val existing = dao.getDailyLog(epochDay)
        val wasBlank = existing?.notes.isNullOrBlank()
        val count = when {
            clean.isNotEmpty() && wasBlank -> (existing?.activityCount ?: 0) + 1
            else -> existing?.activityCount ?: 0
        }
        val active = (existing?.hasActivity ?: false) || clean.isNotEmpty()
        dao.upsertDailyLog(
            DailyLogEntity(
                epochDay = epochDay,
                notes = clean,
                hasActivity = active,
                activityCount = count,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    private suspend fun recordActivityToday() {
        val today = CalendarDateUtil.todayEpochDay()
        val existing = dao.getDailyLog(today)
        dao.upsertDailyLog(
            DailyLogEntity(
                epochDay = today,
                notes = existing?.notes ?: "",
                hasActivity = true,
                activityCount = (existing?.activityCount ?: 0) + 1,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setTopicCompleted(topicId: Long, completed: Boolean) = withContext(Dispatchers.IO) {
        val topic = dao.getAllTopics().firstOrNull { it.id == topicId }
        if (topic == null) {
            dao.setTopicCompleted(topicId, completed)
            if (completed) recordActivityToday()
            return@withContext
        }
        val allSubs = topic.parsedSubtopics()
        val newCompletedSubs = if (completed) allSubs.joinToString("\n") else ""
        dao.updateTopicSubtopicState(
            topicId = topicId,
            completedSubtopics = newCompletedSubs,
            isCompleted = completed
        )
        if (completed) recordActivityToday()
    }

    suspend fun setRoadmapItemCompleted(itemId: Long, completed: Boolean) =
        withContext(Dispatchers.IO) {
            val item = dao.getAllRoadmapItems().firstOrNull { it.id == itemId } ?: return@withContext
            val allSubs = item.parsedSubtopics()
            val newCompletedSubs = if (completed) allSubs.joinToString("\n") else ""
            dao.updateRoadmapItemState(
                itemId = itemId,
                completedSubtopics = newCompletedSubs,
                isCompleted = completed
            )
            if (completed) recordActivityToday()
        }

    suspend fun toggleRoadmapSubtopicCompleted(item: RoadmapItemEntity, subtopic: String) =
        withContext(Dispatchers.IO) {
            val allSubs = item.parsedSubtopics()
            val done = item.parsedCompletedSubtopics().toMutableSet()
            val clean = subtopic.trim()
            val added = if (clean in done) {
                done.remove(clean)
                false
            } else {
                done.add(clean)
                true
            }
            val normalizedDone = allSubs.filter { it in done }
            val parentDone = if (allSubs.isNotEmpty()) {
                normalizedDone.size == allSubs.size
            } else {
                item.isCompleted
            }
            dao.updateRoadmapItemState(
                itemId = item.id,
                completedSubtopics = normalizedDone.joinToString("\n"),
                isCompleted = parentDone
            )
            if (added) recordActivityToday()
        }

    suspend fun addRoadmapItem(
        trackKey: String,
        sectionNumber: Int,
        sectionTitle: String,
        title: String,
        subtopics: String,
        resourceNote: String
    ): Long = withContext(Dispatchers.IO) {
        val siblings = dao.getAllRoadmapItems()
            .filter { it.trackKey == trackKey && it.sectionNumber == sectionNumber }
        val sortOrder = (siblings.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val createdId = dao.insertRoadmapItem(
            RoadmapItemEntity(
                trackKey = trackKey,
                sectionNumber = sectionNumber,
                sectionTitle = sectionTitle.trim(),
                title = title.trim(),
                subtopicsText = subtopics.trim(),
                resourceNote = resourceNote.trim(),
                isCompleted = false,
                sortOrder = sortOrder
            )
        )
        recordActivityToday()
        createdId
    }

    suspend fun updateRoadmapItem(item: RoadmapItemEntity) = dao.updateRoadmapItem(item)
    suspend fun deleteRoadmapItem(item: RoadmapItemEntity) = dao.deleteRoadmapItem(item)
    suspend fun setSelectedRoadmapTrack(trackKey: String) = settingsRepository.setSelectedRoadmapTrack(trackKey)

    suspend fun toggleSubtopicCompleted(topic: TopicEntity, subtopic: String) =
        withContext(Dispatchers.IO) {
            val allSubs = topic.parsedSubtopics()
            val done = topic.parsedCompletedSubtopics().toMutableSet()
            val clean = subtopic.trim()
            val added = if (clean in done) {
                done.remove(clean)
                false
            } else {
                done.add(clean)
                true
            }
            val normalizedDone = allSubs.filter { it in done }
            val parentDone = if (allSubs.isNotEmpty()) {
                normalizedDone.size == allSubs.size
            } else {
                topic.isCompleted
            }
            dao.updateTopicSubtopicState(
                topicId = topic.id,
                completedSubtopics = normalizedDone.joinToString("\n"),
                isCompleted = parentDone
            )
            if (added) recordActivityToday()
        }

    suspend fun addTopic(
        dayId: Long,
        weekId: Long,
        title: String,
        subtopics: String,
        taskType: String
    ): Long {
        val existing = dao.getAllTopics().filter { it.dayId == dayId }
        val sortOrder = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
        return dao.insertTopic(
            TopicEntity(
                dayId = dayId,
                weekId = weekId,
                title = title.trim(),
                subtopicsText = subtopics.trim(),
                taskType = taskType,
                isCompleted = false,
                sortOrder = sortOrder
            )
        )
    }

    suspend fun updateTopic(topic: TopicEntity) = dao.updateTopic(topic)
    suspend fun deleteTopic(topic: TopicEntity) = dao.deleteTopic(topic)

    suspend fun moveTopic(topic: TopicEntity, moveUp: Boolean) = withContext(Dispatchers.IO) {
        val siblings = dao.getAllTopics()
            .filter { it.dayId == topic.dayId }
            .sortedWith(compareBy({ it.sortOrder }, { it.id }))
            .toMutableList()
        val index = siblings.indexOfFirst { it.id == topic.id }
        if (index == -1) return@withContext
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in siblings.indices) return@withContext

        val item = siblings.removeAt(index)
        siblings.add(targetIndex, item)
        val updated = siblings.mapIndexed { newIndex, t -> t.copy(sortOrder = newIndex) }
        dao.updateTopics(updated)
    }

    suspend fun addProject(
        title: String,
        description: String,
        techStack: String,
        weekNumber: Int
    ): Long = withContext(Dispatchers.IO) {
        val existing = dao.getAllProjects()
        val nextNum = (existing.maxOfOrNull { it.projectNumber } ?: 0) + 1
        dao.insertProject(
            ProjectEntity(
                projectNumber = nextNum,
                title = title.trim(),
                description = description.trim(),
                techStack = techStack.trim(),
                weekNumber = weekNumber.coerceAtLeast(1)
            )
        )
    }

    suspend fun updateProject(project: ProjectEntity) = dao.updateProject(project)
    suspend fun deleteProject(project: ProjectEntity) = dao.deleteProject(project)

    suspend fun setMilestoneCompleted(milestoneId: Long, completed: Boolean) = withContext(Dispatchers.IO) {
        dao.setMilestoneCompleted(milestoneId, completed)
        if (completed) recordActivityToday()
    }

    suspend fun addMilestone(projectId: Long, title: String): Long {
        val existing = dao.getAllMilestones().filter { it.projectId == projectId }
        val sortOrder = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
        return dao.insertMilestone(
            ProjectMilestoneEntity(
                projectId = projectId,
                title = title.trim(),
                isCompleted = false,
                sortOrder = sortOrder
            )
        )
    }

    suspend fun updateMilestone(milestone: ProjectMilestoneEntity) = dao.updateMilestone(milestone)
    suspend fun deleteMilestone(milestone: ProjectMilestoneEntity) = dao.deleteMilestone(milestone)

    suspend fun setCertificationCompleted(certId: Long, completed: Boolean) = withContext(Dispatchers.IO) {
        dao.setCertificationCompleted(certId, completed)
        if (completed) recordActivityToday()
    }

    suspend fun addCertification(
        trackKey: String,
        providerAndCourse: String,
        credentialAndCost: String,
        timeNeeded: String,
        bestFor: String
    ): Long = withContext(Dispatchers.IO) {
        val siblings = dao.getAllCertifications().filter { it.trackKey == trackKey }
        val sortOrder = (siblings.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val createdId = dao.insertCertification(
            CertificationEntity(
                trackKey = trackKey,
                providerAndCourse = providerAndCourse.trim(),
                credentialAndCost = credentialAndCost.trim(),
                timeNeeded = timeNeeded.trim(),
                bestFor = bestFor.trim(),
                isCompleted = false,
                sortOrder = sortOrder
            )
        )
        recordActivityToday()
        createdId
    }

    suspend fun deleteCertification(cert: CertificationEntity) = dao.deleteCertification(cert)

    suspend fun resetProgressOnly() = withContext(Dispatchers.IO) {
        dao.resetProgressOnly()
        settingsRepository.setSelectedDayNumber(1)
    }

    suspend fun recordDailyLogin() = settingsRepository.recordDailyLogin()
    suspend fun updateJourneyTitle(title: String) = settingsRepository.updateJourneyTitle(title)
    suspend fun updateMotiveText(motive: String) = settingsRepository.updateMotiveText(motive)
    suspend fun updateTotalDurationDays(days: Int) = settingsRepository.updateTotalDurationDays(days)
    suspend fun updateDailyGoalMinutes(minutes: Int) = settingsRepository.updateDailyGoalMinutes(minutes)
    suspend fun setDarkTheme(isDark: Boolean) = settingsRepository.setDarkTheme(isDark)
    suspend fun setSelectedDayNumber(dayNumber: Int) = settingsRepository.setSelectedDayNumber(dayNumber)

    suspend fun exportBackup(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        val settings = settingsRepository.settingsFlow.first()
        val weeks = dao.getAllWeeks()
        val days = dao.getAllDays()
        val topics = dao.getAllTopics()
        val projects = dao.getAllProjects()
        val milestones = dao.getAllMilestones()
        val roadmapItems = dao.getAllRoadmapItems()
        val dailyLogs = dao.getAllDailyLogs()
        val certifications = dao.getAllCertifications()

        val payload = BackupPayload(
            version = 4,
            exportedAtMillis = System.currentTimeMillis(),
            settings = BackupSettings.from(settings),
            weeks = weeks.map {
                BackupWeek(
                    originalId = it.id,
                    weekNumber = it.weekNumber,
                    title = it.title,
                    subtitle = it.subtitle,
                    miniProjectTitle = it.miniProjectTitle,
                    miniProjectDescription = it.miniProjectDescription,
                    isExpanded = it.isExpanded,
                    sortOrder = it.sortOrder
                )
            },
            days = days.map {
                BackupDay(
                    originalId = it.id,
                    weekOriginalId = it.weekId,
                    dayNumber = it.dayNumber,
                    title = it.title,
                    summary = it.summary,
                    objectivesText = it.objectivesText,
                    conceptNotes = it.conceptNotes,
                    codeSnippet = it.codeSnippet,
                    codeLanguage = it.codeLanguage,
                    practiceExercise = it.practiceExercise,
                    miniAssignment = it.miniAssignment,
                    interviewQuestions = it.interviewQuestions,
                    knowledgeCheck = it.knowledgeCheck,
                    personalNotes = it.personalNotes,
                    estimatedMinutes = it.estimatedMinutes,
                    sortOrder = it.sortOrder
                )
            },
            topics = topics.map {
                BackupTopic(
                    dayOriginalId = it.dayId,
                    weekOriginalId = it.weekId,
                    title = it.title,
                    subtopicsText = it.subtopicsText,
                    completedSubtopicsText = it.completedSubtopicsText,
                    taskType = it.taskType,
                    isCompleted = it.isCompleted,
                    sortOrder = it.sortOrder
                )
            },
            projects = projects.map {
                BackupProject(
                    originalId = it.id,
                    projectNumber = it.projectNumber,
                    title = it.title,
                    description = it.description,
                    techStack = it.techStack,
                    weekNumber = it.weekNumber
                )
            },
            milestones = milestones.map {
                BackupMilestone(
                    projectOriginalId = it.projectId,
                    title = it.title,
                    isCompleted = it.isCompleted,
                    sortOrder = it.sortOrder
                )
            },
            roadmapItems = roadmapItems.map {
                BackupRoadmapItem(
                    trackKey = it.trackKey,
                    sectionNumber = it.sectionNumber,
                    sectionTitle = it.sectionTitle,
                    title = it.title,
                    subtopicsText = it.subtopicsText,
                    completedSubtopicsText = it.completedSubtopicsText,
                    resourceNote = it.resourceNote,
                    isCompleted = it.isCompleted,
                    sortOrder = it.sortOrder
                )
            },
            dailyLogs = dailyLogs.map {
                BackupDailyLog(
                    epochDay = it.epochDay,
                    notes = it.notes,
                    hasActivity = it.hasActivity,
                    activityCount = it.activityCount,
                    updatedAtMillis = it.updatedAtMillis
                )
            },
            certifications = certifications.map {
                BackupCertification(
                    trackKey = it.trackKey,
                    providerAndCourse = it.providerAndCourse,
                    credentialAndCost = it.credentialAndCost,
                    timeNeeded = it.timeNeeded,
                    bestFor = it.bestFor,
                    isCompleted = it.isCompleted,
                    sortOrder = it.sortOrder
                )
            }
        )
        backupManager.writeToUri(uri, payload)
    }

    suspend fun importBackup(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        val result = backupManager.readFromUri(uri)
        if (result.isFailure) return@withContext Result.failure(result.exceptionOrNull()!!)
        val payload = result.getOrThrow()

        runCatching {
            database.withTransaction {
                dao.clearAllData()

                val weekIdMap = mutableMapOf<Long, Long>()
                payload.weeks.forEach { w ->
                    val newId = dao.insertWeek(
                        WeekEntity(
                            weekNumber = w.weekNumber,
                            title = w.title,
                            subtitle = w.subtitle,
                            miniProjectTitle = w.miniProjectTitle,
                            miniProjectDescription = w.miniProjectDescription,
                            isExpanded = w.isExpanded,
                            sortOrder = w.sortOrder
                        )
                    )
                    weekIdMap[w.originalId] = newId
                }

                val dayIdMap = mutableMapOf<Long, Long>()
                payload.days.forEach { d ->
                    val mappedWeekId = weekIdMap[d.weekOriginalId] ?: return@forEach
                    val newId = dao.insertDay(
                        DayEntity(
                            weekId = mappedWeekId,
                            dayNumber = d.dayNumber,
                            title = d.title,
                            summary = d.summary,
                            objectivesText = d.objectivesText,
                            conceptNotes = d.conceptNotes,
                            codeSnippet = d.codeSnippet,
                            codeLanguage = d.codeLanguage,
                            practiceExercise = d.practiceExercise,
                            miniAssignment = d.miniAssignment,
                            interviewQuestions = d.interviewQuestions,
                            knowledgeCheck = d.knowledgeCheck,
                            personalNotes = d.personalNotes,
                            estimatedMinutes = d.estimatedMinutes,
                            sortOrder = d.sortOrder
                        )
                    )
                    dayIdMap[d.originalId] = newId
                }

                val mappedTopics = payload.topics.mapNotNull { t ->
                    val mappedDayId = dayIdMap[t.dayOriginalId] ?: return@mapNotNull null
                    val mappedWeekId = weekIdMap[t.weekOriginalId] ?: return@mapNotNull null
                    TopicEntity(
                        dayId = mappedDayId,
                        weekId = mappedWeekId,
                        title = t.title,
                        subtopicsText = t.subtopicsText,
                        completedSubtopicsText = t.completedSubtopicsText,
                        taskType = t.taskType,
                        isCompleted = t.isCompleted,
                        sortOrder = t.sortOrder
                    )
                }
                if (mappedTopics.isNotEmpty()) {
                    dao.insertTopics(mappedTopics)
                }

                val projectIdMap = mutableMapOf<Long, Long>()
                payload.projects.forEach { p ->
                    val newId = dao.insertProject(
                        ProjectEntity(
                            projectNumber = p.projectNumber,
                            title = p.title,
                            description = p.description,
                            techStack = p.techStack,
                            weekNumber = p.weekNumber
                        )
                    )
                    projectIdMap[p.originalId] = newId
                }

                val mappedMilestones = payload.milestones.mapNotNull { m ->
                    val mappedProjectId = projectIdMap[m.projectOriginalId] ?: return@mapNotNull null
                    ProjectMilestoneEntity(
                        projectId = mappedProjectId,
                        title = m.title,
                        isCompleted = m.isCompleted,
                        sortOrder = m.sortOrder
                    )
                }
                if (mappedMilestones.isNotEmpty()) {
                    dao.insertMilestones(mappedMilestones)
                }
                val restoredRoadmap = if (payload.roadmapItems.isNotEmpty()) {
                    payload.roadmapItems.map {
                        RoadmapItemEntity(
                            trackKey = it.trackKey,
                            sectionNumber = it.sectionNumber,
                            sectionTitle = it.sectionTitle,
                            title = it.title,
                            subtopicsText = it.subtopicsText,
                            completedSubtopicsText = it.completedSubtopicsText,
                            resourceNote = it.resourceNote,
                            isCompleted = it.isCompleted,
                            sortOrder = it.sortOrder
                        )
                    }
                } else {
                    seedRoadmapItems()
                }
                dao.insertRoadmapItems(restoredRoadmap)
                if (payload.dailyLogs.isNotEmpty()) {
                    dao.insertDailyLogs(
                        payload.dailyLogs.map {
                            DailyLogEntity(
                                epochDay = it.epochDay,
                                notes = it.notes,
                                hasActivity = it.hasActivity,
                                activityCount = it.activityCount,
                                updatedAtMillis = it.updatedAtMillis
                            )
                        }
                    )
                }
                val restoredCerts = if (payload.certifications.isNotEmpty()) {
                    payload.certifications.map {
                        CertificationEntity(
                            trackKey = it.trackKey,
                            providerAndCourse = it.providerAndCourse,
                            credentialAndCost = it.credentialAndCost,
                            timeNeeded = it.timeNeeded,
                            bestFor = it.bestFor,
                            isCompleted = it.isCompleted,
                            sortOrder = it.sortOrder
                        )
                    }
                } else {
                    seedCertifications()
                }
                dao.insertCertifications(restoredCerts)
            }
            settingsRepository.restoreSettings(payload.settings.toUserSettings())
        }
    }
}
