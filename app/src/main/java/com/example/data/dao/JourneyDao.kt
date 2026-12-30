package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.entity.CertificationEntity
import com.example.data.entity.DailyLogEntity
import com.example.data.entity.DayEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.ProjectMilestoneEntity
import com.example.data.entity.RoadmapItemEntity
import com.example.data.entity.TopicEntity
import com.example.data.entity.WeekEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JourneyDao {

    @Query("SELECT * FROM weeks ORDER BY sortOrder ASC, weekNumber ASC")
    fun observeWeeks(): Flow<List<WeekEntity>>

    @Query("SELECT * FROM days ORDER BY dayNumber ASC, sortOrder ASC")
    fun observeDays(): Flow<List<DayEntity>>

    @Query("SELECT * FROM topics ORDER BY sortOrder ASC, id ASC")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM projects ORDER BY projectNumber ASC, id ASC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM project_milestones ORDER BY sortOrder ASC, id ASC")
    fun observeMilestones(): Flow<List<ProjectMilestoneEntity>>

    @Query("SELECT * FROM weeks ORDER BY sortOrder ASC, weekNumber ASC")
    suspend fun getAllWeeks(): List<WeekEntity>

    @Query("SELECT * FROM days ORDER BY dayNumber ASC, sortOrder ASC")
    suspend fun getAllDays(): List<DayEntity>

    @Query("SELECT * FROM topics ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllTopics(): List<TopicEntity>

    @Query("SELECT * FROM projects ORDER BY projectNumber ASC, id ASC")
    suspend fun getAllProjects(): List<ProjectEntity>

    @Query("SELECT * FROM project_milestones ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllMilestones(): List<ProjectMilestoneEntity>

    @Query("SELECT COUNT(*) FROM weeks")
    suspend fun getWeekCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeek(week: WeekEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeks(weeks: List<WeekEntity>): List<Long>

    @Update
    suspend fun updateWeek(week: WeekEntity)

    @Delete
    suspend fun deleteWeek(week: WeekEntity)

    @Query("UPDATE weeks SET isExpanded = :expanded WHERE id = :weekId")
    suspend fun setWeekExpanded(weekId: Long, expanded: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDay(day: DayEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDays(days: List<DayEntity>): List<Long>

    @Update
    suspend fun updateDay(day: DayEntity)

    @Delete
    suspend fun deleteDay(day: DayEntity)

    @Query("UPDATE days SET personalNotes = :notes WHERE id = :dayId")
    suspend fun updatePersonalNotes(dayId: Long, notes: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: TopicEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>)

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Update
    suspend fun updateTopics(topics: List<TopicEntity>)

    @Delete
    suspend fun deleteTopic(topic: TopicEntity)

    @Query("UPDATE topics SET isCompleted = :completed WHERE id = :topicId")
    suspend fun setTopicCompleted(topicId: Long, completed: Boolean)

    @Query("UPDATE topics SET completedSubtopicsText = :completedSubtopics, isCompleted = :isCompleted WHERE id = :topicId")
    suspend fun updateTopicSubtopicState(topicId: Long, completedSubtopics: String, isCompleted: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ProjectEntity>)

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(milestone: ProjectMilestoneEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestones(milestones: List<ProjectMilestoneEntity>)

    @Update
    suspend fun updateMilestone(milestone: ProjectMilestoneEntity)

    @Delete
    suspend fun deleteMilestone(milestone: ProjectMilestoneEntity)

    @Query("UPDATE project_milestones SET isCompleted = :completed WHERE id = :milestoneId")
    suspend fun setMilestoneCompleted(milestoneId: Long, completed: Boolean)

    @Query("UPDATE topics SET isCompleted = 0, completedSubtopicsText = ''")
    suspend fun resetAllTopicsProgress()

    @Query("UPDATE project_milestones SET isCompleted = 0")
    suspend fun resetAllMilestonesProgress()

    @Query("UPDATE days SET personalNotes = ''")
    suspend fun clearAllPersonalNotes()

    @Query("DELETE FROM project_milestones")
    suspend fun deleteAllMilestones()

    @Query("DELETE FROM projects")
    suspend fun deleteAllProjects()

    @Query("DELETE FROM topics")
    suspend fun deleteAllTopics()

    @Query("DELETE FROM days")
    suspend fun deleteAllDays()

    @Query("DELETE FROM weeks")
    suspend fun deleteAllWeeks()

    @Query("SELECT * FROM roadmap_items ORDER BY trackKey ASC, sectionNumber ASC, sortOrder ASC, id ASC")
    fun observeRoadmapItems(): Flow<List<RoadmapItemEntity>>

    @Query("SELECT * FROM roadmap_items ORDER BY trackKey ASC, sectionNumber ASC, sortOrder ASC, id ASC")
    suspend fun getAllRoadmapItems(): List<RoadmapItemEntity>

    @Query("SELECT COUNT(*) FROM roadmap_items")
    suspend fun getRoadmapItemCount(): Int

    @Query("SELECT COUNT(*) FROM roadmap_items WHERE trackKey = :trackKey")
    suspend fun getRoadmapItemCountByTrack(trackKey: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadmapItem(item: RoadmapItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadmapItems(items: List<RoadmapItemEntity>)

    @Update
    suspend fun updateRoadmapItem(item: RoadmapItemEntity)

    @Delete
    suspend fun deleteRoadmapItem(item: RoadmapItemEntity)

    @Query("UPDATE roadmap_items SET completedSubtopicsText = :completedSubtopics, isCompleted = :isCompleted WHERE id = :itemId")
    suspend fun updateRoadmapItemState(itemId: Long, completedSubtopics: String, isCompleted: Boolean)

    @Query("UPDATE roadmap_items SET isCompleted = 0, completedSubtopicsText = ''")
    suspend fun resetAllRoadmapProgress()

    @Query("DELETE FROM roadmap_items WHERE trackKey = :trackKey")
    suspend fun deleteRoadmapItemsByTrack(trackKey: String)

    @Query("DELETE FROM roadmap_items")
    suspend fun deleteAllRoadmapItems()

    @Query("SELECT * FROM daily_logs ORDER BY epochDay ASC")
    fun observeDailyLogs(): Flow<List<DailyLogEntity>>

    @Query("SELECT * FROM daily_logs ORDER BY epochDay ASC")
    suspend fun getAllDailyLogs(): List<DailyLogEntity>

    @Query("SELECT * FROM daily_logs WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getDailyLog(epochDay: Long): DailyLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLogs(logs: List<DailyLogEntity>)

    @Query("DELETE FROM daily_logs")
    suspend fun deleteAllDailyLogs()

    @Query("SELECT * FROM certifications ORDER BY trackKey ASC, sortOrder ASC, id ASC")
    fun observeCertifications(): Flow<List<CertificationEntity>>

    @Query("SELECT * FROM certifications ORDER BY trackKey ASC, sortOrder ASC, id ASC")
    suspend fun getAllCertifications(): List<CertificationEntity>

    @Query("SELECT COUNT(*) FROM certifications")
    suspend fun getCertificationCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertification(certification: CertificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertifications(certifications: List<CertificationEntity>)

    @Delete
    suspend fun deleteCertification(certification: CertificationEntity)

    @Query("UPDATE certifications SET isCompleted = :completed WHERE id = :certId")
    suspend fun setCertificationCompleted(certId: Long, completed: Boolean)

    @Query("UPDATE certifications SET isCompleted = 0")
    suspend fun resetAllCertificationsProgress()

    @Query("DELETE FROM certifications")
    suspend fun deleteAllCertifications()

    @Transaction
    suspend fun resetProgressOnly() {
        resetAllTopicsProgress()
        resetAllMilestonesProgress()
        resetAllRoadmapProgress()
        resetAllCertificationsProgress()
        clearAllPersonalNotes()
        deleteAllDailyLogs()
    }

    @Transaction
    suspend fun clearAllData() {
        deleteAllMilestones()
        deleteAllProjects()
        deleteAllTopics()
        deleteAllDays()
        deleteAllWeeks()
        deleteAllRoadmapItems()
        deleteAllDailyLogs()
        deleteAllCertifications()
    }
}
