package com.example.ui

import com.example.data.entity.CertificationEntity
import com.example.data.entity.CertificationTrack
import com.example.data.entity.DailyLogEntity
import com.example.data.entity.DayEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.ProjectMilestoneEntity
import com.example.data.entity.RoadmapItemEntity
import com.example.data.entity.RoadmapTrack
import com.example.data.entity.TopicEntity
import com.example.data.entity.WeekEntity
import com.example.data.preferences.UserSettings
import com.example.util.CalendarDateUtil

enum class JourneyTab {
    DASHBOARD,
    ROADMAP
}

enum class RoadmapFilter {
    ALL,
    PENDING,
    COMPLETED
}

enum class DayStatus {
    COMPLETED,
    CURRENT,
    UPCOMING
}

data class RoadmapSectionGroup(
    val sectionNumber: Int,
    val sectionTitle: String,
    val items: List<RoadmapItemEntity>
) {
    val completedCount: Int get() = items.count { it.isCompleted }
    val totalCount: Int get() = items.size
    val progress: Float get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
}

data class DayWithTopics(
    val day: DayEntity,
    val weekNumber: Int,
    val weekTitle: String,
    val topics: List<TopicEntity>,
    val status: DayStatus
) {
    val completedCount: Int get() = topics.count { it.isCompleted }
    val totalCount: Int get() = topics.size
    val progress: Float get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
}

data class WeekWithDays(
    val week: WeekEntity,
    val days: List<DayWithTopics>,
    val completedTopics: Int,
    val totalTopics: Int
) {
    val progress: Float get() = if (totalTopics == 0) 0f else completedTopics.toFloat() / totalTopics
    val percent: Int get() = (progress * 100f).toInt()
}

data class ProjectWithMilestones(
    val project: ProjectEntity,
    val milestones: List<ProjectMilestoneEntity>
) {
    val completedCount: Int get() = milestones.count { it.isCompleted }
    val totalCount: Int get() = milestones.size
    val progress: Float get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
    val percent: Int get() = (progress * 100f).toInt()
}

data class JourneyUiState(
    val isLoading: Boolean = true,
    val settings: UserSettings = UserSettings(),
    val selectedTab: JourneyTab = JourneyTab.DASHBOARD,
    val roadmapFilter: RoadmapFilter = RoadmapFilter.ALL,
    val selectedRoadmapTrack: RoadmapTrack = RoadmapTrack.DATA_ENGINEER,
    val roadmapSections: List<RoadmapSectionGroup> = emptyList(),
    val roadmapTrackCompletedCount: Int = 0,
    val roadmapTrackTotalCount: Int = 0,
    val roadmapTotalCompletedCount: Int = 0,
    val roadmapTotalItemCount: Int = 0,
    val roadmapTrackProgressMap: Map<RoadmapTrack, Pair<Int, Int>> = emptyMap(),
    val todayEpochDay: Long = CalendarDateUtil.todayEpochDay(),
    val selectedCalendarEpochDay: Long = CalendarDateUtil.todayEpochDay(),
    val dailyLogsByEpochDay: Map<Long, DailyLogEntity> = emptyMap(),
    val activeCalendarDays: Set<Long> = emptySet(),
    val autoStreakCount: Int = 0,
    val isTodayActiveForStreak: Boolean = false,
    val weeks: List<WeekWithDays> = emptyList(),
    val allDays: List<DayWithTopics> = emptyList(),
    val projects: List<ProjectWithMilestones> = emptyList(),
    val certifications: List<CertificationEntity> = emptyList(),
    val totalTopics: Int = 0,
    val completedTopics: Int = 0,
    val pendingTopics: Int = 0,
    val overallProgress: Float = 0f,
    val currentWeekNumber: Int = 1,
    val currentDayNumber: Int = 1,
    val currentDay: DayWithTopics? = null,
    val selectedDailyDay: DayWithTopics? = null,
    val nextIncompleteTopic: TopicEntity? = null,
    val nextIncompleteDayNumber: Int? = null,
    val isCustomizationOpen: Boolean = false,
    val snackbarMessage: String? = null
) {
    val overallPercent: Int get() = (overallProgress * 100f).toInt()
    val roadmapTrackProgress: Float
        get() = if (roadmapTrackTotalCount == 0) 0f else roadmapTrackCompletedCount.toFloat() / roadmapTrackTotalCount
    val roadmapTrackPercent: Int
        get() = (roadmapTrackProgress * 100f).toInt()
    val roadmapCombinedProgress: Float
        get() = if (roadmapTotalItemCount == 0) 0f else roadmapTotalCompletedCount.toFloat() / roadmapTotalItemCount
    val roadmapCombinedPercent: Int
        get() = (roadmapCombinedProgress * 100f).toInt()
    val roadmapPendingCount: Int
        get() = (roadmapTotalItemCount - roadmapTotalCompletedCount).coerceAtLeast(0)
    val dataTrackCompletedCount: Int
        get() = roadmapTrackProgressMap[RoadmapTrack.DATA_ENGINEER]?.first ?: 0
    val dataTrackTotalCount: Int
        get() = roadmapTrackProgressMap[RoadmapTrack.DATA_ENGINEER]?.second ?: 0
    val dataTrackPendingCount: Int
        get() = (dataTrackTotalCount - dataTrackCompletedCount).coerceAtLeast(0)
    val aiTrackCompletedCount: Int
        get() = roadmapTrackProgressMap[RoadmapTrack.AI_PRODUCT]?.first ?: 0
    val aiTrackTotalCount: Int
        get() = roadmapTrackProgressMap[RoadmapTrack.AI_PRODUCT]?.second ?: 0
    val aiTrackPendingCount: Int
        get() = (aiTrackTotalCount - aiTrackCompletedCount).coerceAtLeast(0)
    val dataTrackCombinedShare: Float
        get() = if (roadmapTotalItemCount == 0) 0f else dataTrackCompletedCount.toFloat() / roadmapTotalItemCount
    val aiTrackCombinedShare: Float
        get() = if (roadmapTotalItemCount == 0) 0f else aiTrackCompletedCount.toFloat() / roadmapTotalItemCount
    val deProTrackCompletedCount: Int
        get() = roadmapTrackProgressMap[RoadmapTrack.DE_JOB_SWITCH_PRO]?.first ?: 0
    val deProTrackTotalCount: Int
        get() = roadmapTrackProgressMap[RoadmapTrack.DE_JOB_SWITCH_PRO]?.second ?: 0
    val deProTrackPendingCount: Int
        get() = (deProTrackTotalCount - deProTrackCompletedCount).coerceAtLeast(0)
    val deProTrackCombinedShare: Float
        get() = if (roadmapTotalItemCount == 0) 0f else deProTrackCompletedCount.toFloat() / roadmapTotalItemCount
    val selectedCalendarLog: DailyLogEntity?
        get() = dailyLogsByEpochDay[selectedCalendarEpochDay]
    val aiCertifications: List<CertificationEntity>
        get() = certifications.filter { it.trackKey == CertificationTrack.AI.key }
    val dataCertifications: List<CertificationEntity>
        get() = certifications.filter { it.trackKey == CertificationTrack.DATA.key }
}


