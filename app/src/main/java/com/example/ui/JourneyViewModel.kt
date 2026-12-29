package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.CertificationEntity
import com.example.data.entity.DailyLogEntity
import com.example.data.entity.DayEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.ProjectMilestoneEntity
import com.example.data.entity.RoadmapItemEntity
import com.example.data.entity.RoadmapTrack
import com.example.data.entity.TopicEntity
import com.example.data.entity.WeekEntity
import com.example.data.preferences.UserSettings
import com.example.data.repository.JourneyRepository
import com.example.util.CalendarDateUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JourneyViewModel(
    private val repository: JourneyRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(JourneyTab.DASHBOARD)
    private val roadmapFilter = MutableStateFlow(RoadmapFilter.ALL)
    private val isCustomizationOpen = MutableStateFlow(false)
    private val snackbarMessage = MutableStateFlow<String?>(null)
    private val isInitialized = MutableStateFlow(false)
    private val selectedCalendarEpochDay = MutableStateFlow(CalendarDateUtil.todayEpochDay())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.recordDailyLogin()
            isInitialized.value = true
        }
    }

    fun recordDailyLogin() {
        viewModelScope.launch { repository.recordDailyLogin() }
    }

    private val baseDataFlow = combine(
        repository.weeksFlow,
        repository.daysFlow,
        repository.topicsFlow,
        repository.projectsFlow,
        repository.milestonesFlow
    ) { weeks, days, topics, projects, milestones ->
        RawJourneyData(weeks, days, topics, projects, milestones, emptyList(), emptyList(), emptyList())
    }

    private val dataFlow = combine(
        baseDataFlow,
        repository.roadmapItemsFlow,
        repository.dailyLogsFlow,
        repository.certificationsFlow
    ) { raw, roadmapItems, dailyLogs, certifications ->
        raw.copy(
            roadmapItems = roadmapItems,
            dailyLogs = dailyLogs,
            certifications = certifications
        )
    }

    private val uiControlsFlow = combine(
        selectedTab,
        roadmapFilter,
        isCustomizationOpen,
        snackbarMessage,
        isInitialized
    ) { tab, filter, customizeOpen, snackbar, initialized ->
        UiControls(tab, filter, customizeOpen, snackbar, initialized, CalendarDateUtil.todayEpochDay())
    }

    private val uiControlsWithCalendarFlow = combine(
        uiControlsFlow,
        selectedCalendarEpochDay
    ) { controls, calDay ->
        controls.copy(selectedCalendarEpochDay = calDay)
    }

    val uiState: StateFlow<JourneyUiState> = combine(
        dataFlow,
        repository.settingsFlow,
        uiControlsWithCalendarFlow
    ) { raw, settings, controls ->
        buildUiState(raw, settings, controls)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JourneyUiState()
    )

    private data class RawJourneyData(
        val weeks: List<WeekEntity>,
        val days: List<DayEntity>,
        val topics: List<TopicEntity>,
        val projects: List<ProjectEntity>,
        val milestones: List<ProjectMilestoneEntity>,
        val roadmapItems: List<RoadmapItemEntity>,
        val dailyLogs: List<DailyLogEntity>,
        val certifications: List<CertificationEntity>
    )

    private data class UiControls(
        val tab: JourneyTab,
        val filter: RoadmapFilter,
        val customizeOpen: Boolean,
        val snackbar: String?,
        val initialized: Boolean,
        val selectedCalendarEpochDay: Long
    )

    private fun buildUiState(
        raw: RawJourneyData,
        settings: UserSettings,
        controls: UiControls
    ): JourneyUiState {
        val topicsByDay = raw.topics.groupBy { it.dayId }
        val weekById = raw.weeks.associateBy { it.id }

        val sortedDays = raw.days.sortedWith(compareBy({ it.dayNumber }, { it.sortOrder }, { it.id }))
        val firstIncompleteDay = sortedDays.firstOrNull { day ->
            val dayTopics = topicsByDay[day.id].orEmpty()
            dayTopics.isNotEmpty() && dayTopics.any { !it.isCompleted }
        }
        val currentDayEntity = firstIncompleteDay ?: sortedDays.lastOrNull()
        val currentDayNumber = currentDayEntity?.dayNumber ?: 1
        val currentWeekNumber = currentDayEntity?.let { weekById[it.weekId]?.weekNumber } ?: 1

        val dayWithTopicsList = sortedDays.map { day ->
            val dayTopics = topicsByDay[day.id].orEmpty()
                .sortedWith(compareBy({ it.sortOrder }, { it.id }))
            val allDone = dayTopics.isNotEmpty() && dayTopics.all { it.isCompleted }
            val status = when {
                allDone -> DayStatus.COMPLETED
                day.dayNumber == currentDayNumber -> DayStatus.CURRENT
                else -> DayStatus.UPCOMING
            }
            val week = weekById[day.weekId]
            DayWithTopics(
                day = day,
                weekNumber = week?.weekNumber ?: 1,
                weekTitle = week?.title ?: "",
                topics = dayTopics,
                status = status
            )
        }

        val daysByWeek = dayWithTopicsList.groupBy { it.day.weekId }
        val weekWithDaysList = raw.weeks
            .sortedWith(compareBy({ it.sortOrder }, { it.weekNumber }, { it.id }))
            .map { week ->
                val weekDays = daysByWeek[week.id].orEmpty()
                val completed = weekDays.sumOf { it.completedCount }
                val total = weekDays.sumOf { it.totalCount }
                WeekWithDays(
                    week = week,
                    days = weekDays,
                    completedTopics = completed,
                    totalTopics = total
                )
            }

        val milestonesByProject = raw.milestones.groupBy { it.projectId }
        val projectModels = raw.projects
            .sortedWith(compareBy({ it.projectNumber }, { it.id }))
            .map { project ->
                ProjectWithMilestones(
                    project = project,
                    milestones = milestonesByProject[project.id].orEmpty()
                        .sortedWith(compareBy({ it.sortOrder }, { it.id }))
                )
            }

        val totalTopics = raw.topics.size
        val completedTopics = raw.topics.count { it.isCompleted }
        val pendingTopics = (totalTopics - completedTopics).coerceAtLeast(0)
        val overallProgress = if (totalTopics == 0) 0f else completedTopics.toFloat() / totalTopics

        val currentDayModel = dayWithTopicsList.firstOrNull { it.day.dayNumber == currentDayNumber }
        val selectedDailyModel = dayWithTopicsList.firstOrNull { it.day.dayNumber == settings.selectedDayNumber }
            ?: currentDayModel
            ?: dayWithTopicsList.firstOrNull()

        val nextIncompleteDay = dayWithTopicsList.firstOrNull { d -> d.topics.any { !it.isCompleted } }
        val nextIncompleteTopic = nextIncompleteDay?.topics?.firstOrNull { !it.isCompleted }

        val selectedTrack = RoadmapTrack.fromKey(settings.selectedRoadmapTrackKey)
        val roadmapProgressMap = RoadmapTrack.entries.associateWith { track ->
            val trackItems = raw.roadmapItems.filter { it.trackKey == track.key }
            trackItems.count { it.isCompleted } to trackItems.size
        }
        val activeTrackItems = raw.roadmapItems
            .filter { it.trackKey == selectedTrack.key }
            .sortedWith(compareBy({ it.sectionNumber }, { it.sortOrder }, { it.id }))
        val roadmapSections = activeTrackItems
            .groupBy { it.sectionNumber }
            .toSortedMap()
            .map { (sectionNum, items) ->
                RoadmapSectionGroup(
                    sectionNumber = sectionNum,
                    sectionTitle = items.firstOrNull()?.sectionTitle ?: "Stage $sectionNum",
                    items = items
                )
            }
        val roadmapCompletedCount = activeTrackItems.count { it.isCompleted }
        val roadmapTotalCount = activeTrackItems.size
        val roadmapTotalCompletedCount = raw.roadmapItems.count { it.isCompleted }
        val roadmapTotalItemCount = raw.roadmapItems.size

        val todayEpoch = CalendarDateUtil.todayEpochDay()
        val dailyLogsByDay = raw.dailyLogs.associateBy { it.epochDay }
        val activeDays = raw.dailyLogs.filter { it.isActiveDay }.map { it.epochDay }.toSet()
        val autoStreak = CalendarDateUtil.computeStreak(activeDays, todayEpoch)
        val isTodayActive = todayEpoch in activeDays

        return JourneyUiState(
            isLoading = !controls.initialized && raw.weeks.isEmpty(),
            settings = settings,
            selectedTab = controls.tab,
            roadmapFilter = controls.filter,
            selectedRoadmapTrack = selectedTrack,
            roadmapSections = roadmapSections,
            roadmapTrackCompletedCount = roadmapCompletedCount,
            roadmapTrackTotalCount = roadmapTotalCount,
            roadmapTotalCompletedCount = roadmapTotalCompletedCount,
            roadmapTotalItemCount = roadmapTotalItemCount,
            roadmapTrackProgressMap = roadmapProgressMap,
            todayEpochDay = todayEpoch,
            selectedCalendarEpochDay = controls.selectedCalendarEpochDay,
            dailyLogsByEpochDay = dailyLogsByDay,
            activeCalendarDays = activeDays,
            autoStreakCount = autoStreak,
            isTodayActiveForStreak = isTodayActive,
            weeks = weekWithDaysList,
            allDays = dayWithTopicsList,
            projects = projectModels,
            certifications = raw.certifications,
            totalTopics = totalTopics,
            completedTopics = completedTopics,
            pendingTopics = pendingTopics,
            overallProgress = overallProgress,
            currentWeekNumber = currentWeekNumber,
            currentDayNumber = currentDayNumber,
            currentDay = currentDayModel,
            selectedDailyDay = selectedDailyModel,
            nextIncompleteTopic = nextIncompleteTopic,
            nextIncompleteDayNumber = nextIncompleteDay?.day?.dayNumber,
            isCustomizationOpen = controls.customizeOpen,
            snackbarMessage = controls.snackbar
        )
    }

    fun selectTab(tab: JourneyTab) {
        selectedTab.value = tab
    }

    fun selectCalendarDate(epochDay: Long) {
        selectedCalendarEpochDay.value = epochDay
    }

    fun jumpCalendarToToday() {
        selectedCalendarEpochDay.value = CalendarDateUtil.todayEpochDay()
    }

    fun saveDailyLogNote(epochDay: Long, notes: String) {
        viewModelScope.launch {
            repository.saveDailyLogNote(epochDay, notes)
            val msg = if (notes.isNotBlank()) "Note saved • day marked active!" else "Note cleared"
            showMessage(msg)
        }
    }

    fun openDayInDaily(dayNumber: Int) {
        viewModelScope.launch {
            repository.setSelectedDayNumber(dayNumber)
            selectedTab.value = JourneyTab.ROADMAP
        }
    }

    fun navigateDailyDay(offset: Int) {
        val days = uiState.value.allDays
        if (days.isEmpty()) return
        val current = uiState.value.selectedDailyDay?.day?.dayNumber ?: days.first().day.dayNumber
        val currentIndex = days.indexOfFirst { it.day.dayNumber == current }.coerceAtLeast(0)
        val nextIndex = (currentIndex + offset).coerceIn(0, days.lastIndex)
        viewModelScope.launch {
            repository.setSelectedDayNumber(days[nextIndex].day.dayNumber)
        }
    }

    fun jumpToNextIncomplete() {
        val targetDay = uiState.value.nextIncompleteDayNumber
        if (targetDay != null) {
            openDayInDaily(targetDay)
        } else {
            showMessage("All topics are complete!")
        }
    }

    fun setRoadmapFilter(filter: RoadmapFilter) {
        roadmapFilter.value = filter
    }

    fun setCustomizationOpen(open: Boolean) {
        isCustomizationOpen.value = open
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }

    fun notify(msg: String) {
        snackbarMessage.update { msg }
    }

    private fun showMessage(msg: String) {
        notify(msg)
    }

    fun toggleWeekExpanded(weekId: Long, expanded: Boolean) {
        viewModelScope.launch { repository.toggleWeekExpanded(weekId, expanded) }
    }

    fun toggleTopicCompleted(topicId: Long, completed: Boolean) {
        viewModelScope.launch { repository.setTopicCompleted(topicId, completed) }
    }

    fun toggleSubtopicCompleted(topic: TopicEntity, subtopic: String) {
        viewModelScope.launch { repository.toggleSubtopicCompleted(topic, subtopic) }
    }

    fun selectRoadmapTrack(track: RoadmapTrack) {
        viewModelScope.launch { repository.setSelectedRoadmapTrack(track.key) }
    }

    fun toggleRoadmapItemCompleted(itemId: Long, completed: Boolean) {
        viewModelScope.launch { repository.setRoadmapItemCompleted(itemId, completed) }
    }

    fun toggleRoadmapSubtopicCompleted(item: RoadmapItemEntity, subtopic: String) {
        viewModelScope.launch { repository.toggleRoadmapSubtopicCompleted(item, subtopic) }
    }

    fun addRoadmapItem(
        sectionNumber: Int,
        sectionTitle: String,
        title: String,
        subtopics: String,
        resourceNote: String
    ) {
        val trackKey = uiState.value.selectedRoadmapTrack.key
        viewModelScope.launch {
            repository.addRoadmapItem(trackKey, sectionNumber, sectionTitle, title, subtopics, resourceNote)
            showMessage("Roadmap item added")
        }
    }

    fun updateRoadmapItem(item: RoadmapItemEntity) {
        viewModelScope.launch {
            repository.updateRoadmapItem(item)
            showMessage("Roadmap item updated")
        }
    }

    fun deleteRoadmapItem(item: RoadmapItemEntity) {
        viewModelScope.launch {
            repository.deleteRoadmapItem(item)
            showMessage("Roadmap item deleted")
        }
    }

    fun addWeek(
        weekNumber: Int,
        title: String,
        subtitle: String,
        miniProjectTitle: String,
        miniProjectDescription: String
    ) {
        viewModelScope.launch {
            repository.addWeek(weekNumber, title, subtitle, miniProjectTitle, miniProjectDescription)
            showMessage("Week added")
        }
    }

    fun updateWeek(week: WeekEntity) {
        viewModelScope.launch {
            repository.updateWeek(week)
            showMessage("Week updated")
        }
    }

    fun deleteWeek(week: WeekEntity) {
        viewModelScope.launch {
            repository.deleteWeek(week)
            showMessage("Week deleted")
        }
    }

    fun addDay(
        weekId: Long,
        dayNumber: Int,
        title: String,
        summary: String,
        objectives: String,
        estimatedMinutes: Int
    ) {
        viewModelScope.launch {
            repository.addDay(weekId, dayNumber, title, summary, objectives, estimatedMinutes)
            showMessage("Day added")
        }
    }

    fun updateDay(day: DayEntity) {
        viewModelScope.launch {
            repository.updateDay(day)
            showMessage("Day updated")
        }
    }

    fun deleteDay(day: DayEntity) {
        viewModelScope.launch {
            repository.deleteDay(day)
            showMessage("Day deleted")
        }
    }

    fun savePersonalNotes(dayId: Long, notes: String) {
        viewModelScope.launch {
            repository.savePersonalNotes(dayId, notes)
            showMessage("Personal notes saved")
        }
    }

    fun addTopic(dayId: Long, weekId: Long, title: String, subtopics: String, taskType: String) {
        viewModelScope.launch {
            repository.addTopic(dayId, weekId, title, subtopics, taskType)
            showMessage("Topic added")
        }
    }

    fun updateTopic(topic: TopicEntity) {
        viewModelScope.launch {
            repository.updateTopic(topic)
            showMessage("Topic updated")
        }
    }

    fun deleteTopic(topic: TopicEntity) {
        viewModelScope.launch {
            repository.deleteTopic(topic)
            showMessage("Topic deleted")
        }
    }

    fun moveTopic(topic: TopicEntity, moveUp: Boolean) {
        viewModelScope.launch { repository.moveTopic(topic, moveUp) }
    }

    fun addProject(
        title: String,
        description: String,
        techStack: String,
        weekNumber: Int
    ) {
        viewModelScope.launch {
            repository.addProject(title, description, techStack, weekNumber)
            showMessage("Project added")
        }
    }

    fun updateProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.updateProject(project)
            showMessage("Project updated")
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
            showMessage("Project deleted")
        }
    }

    fun toggleMilestoneCompleted(milestoneId: Long, completed: Boolean) {
        viewModelScope.launch { repository.setMilestoneCompleted(milestoneId, completed) }
    }

    fun addMilestone(projectId: Long, title: String) {
        viewModelScope.launch {
            repository.addMilestone(projectId, title)
            showMessage("Milestone added")
        }
    }

    fun updateMilestone(milestone: ProjectMilestoneEntity) {
        viewModelScope.launch {
            repository.updateMilestone(milestone)
            showMessage("Milestone updated")
        }
    }

    fun deleteMilestone(milestone: ProjectMilestoneEntity) {
        viewModelScope.launch {
            repository.deleteMilestone(milestone)
            showMessage("Milestone deleted")
        }
    }

    fun toggleCertificationCompleted(certId: Long, completed: Boolean) {
        viewModelScope.launch { repository.setCertificationCompleted(certId, completed) }
    }

    fun addCertification(
        trackKey: String,
        providerAndCourse: String,
        credentialAndCost: String,
        timeNeeded: String,
        bestFor: String
    ) {
        viewModelScope.launch {
            repository.addCertification(trackKey, providerAndCourse, credentialAndCost, timeNeeded, bestFor)
            showMessage("Certification added")
        }
    }

    fun deleteCertification(cert: CertificationEntity) {
        viewModelScope.launch {
            repository.deleteCertification(cert)
            showMessage("Certification removed")
        }
    }

    fun updateJourneyTitle(title: String) {
        viewModelScope.launch {
            repository.updateJourneyTitle(title)
            showMessage("App title updated")
        }
    }

    fun updateMotiveText(motive: String) {
        viewModelScope.launch {
            repository.updateMotiveText(motive)
        }
    }

    fun updateTotalDurationDays(days: Int) {
        viewModelScope.launch {
            repository.updateTotalDurationDays(days)
            showMessage("Duration updated to $days days")
        }
    }

    fun updateDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.updateDailyGoalMinutes(minutes)
            showMessage("Daily goal updated")
        }
    }

    fun toggleTheme() {
        val next = !uiState.value.settings.isDarkTheme
        viewModelScope.launch { repository.setDarkTheme(next) }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(isDark) }
    }

    fun resetProgressOnly() {
        viewModelScope.launch {
            repository.resetProgressOnly()
            showMessage("Progress reset. Syllabus kept intact.")
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            repository.exportBackup(uri)
                .onSuccess { showMessage("Backup exported successfully") }
                .onFailure { showMessage("Export failed: ${it.localizedMessage ?: "unknown error"}") }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            repository.importBackup(uri)
                .onSuccess { showMessage("Backup restored successfully") }
                .onFailure { showMessage("Restore failed: ${it.localizedMessage ?: "invalid file"}") }
        }
    }
}

class JourneyViewModelFactory(
    private val repository: JourneyRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JourneyViewModel::class.java)) {
            return JourneyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
