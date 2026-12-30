package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.TimeZone

private val Context.journeyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ai_engineer_journey_settings"
)

data class UserSettings(
    val journeyTitle: String = "Engineer Checklist",
    val motiveText: String = "Become a better Data Engineer + AI Engineer",
    val totalDurationDays: Int = 60,
    val dailyGoalMinutes: Int = 120,
    val isDarkTheme: Boolean = false,
    val selectedDayNumber: Int = 1,
    val streakCount: Int = 0,
    val lastActiveEpochDay: Long = -1L,
    val selectedRoadmapTrackKey: String = "DATA_ENGINEER"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val JOURNEY_TITLE = stringPreferencesKey("journey_title")
        val MOTIVE_TEXT = stringPreferencesKey("motive_text")
        val TOTAL_DURATION_DAYS = intPreferencesKey("total_duration_days")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val SELECTED_DAY_NUMBER = intPreferencesKey("selected_day_number")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val LAST_ACTIVE_EPOCH_DAY = longPreferencesKey("last_active_epoch_day")
        val WEEK_9_SEEDED = booleanPreferencesKey("week_9_seeded")
        val SELECTED_ROADMAP_TRACK = stringPreferencesKey("selected_roadmap_track")
        val ROADMAP_TRACKS_SEEDED = booleanPreferencesKey("roadmap_tracks_seeded")
        val AI_ROADMAP_SEED_VERSION = intPreferencesKey("ai_roadmap_seed_version")
        val APP_NAME_MIGRATED_CHECKLIST = booleanPreferencesKey("app_name_migrated_checklist")
        val CERTIFICATIONS_SEEDED = booleanPreferencesKey("certifications_seeded")
        val DE_JOB_SWITCH_PRO_SEEDED = booleanPreferencesKey("de_job_switch_pro_seeded")
    }

    val settingsFlow: Flow<UserSettings> = context.journeyDataStore.data.map { prefs ->
        UserSettings(
            journeyTitle = prefs[Keys.JOURNEY_TITLE] ?: "Engineer Checklist",
            motiveText = prefs[Keys.MOTIVE_TEXT] ?: "Become a better Data Engineer + AI Engineer",
            totalDurationDays = (prefs[Keys.TOTAL_DURATION_DAYS] ?: 60).coerceIn(1, 365),
            dailyGoalMinutes = (prefs[Keys.DAILY_GOAL_MINUTES] ?: 120).coerceIn(15, 720),
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: false,
            selectedDayNumber = (prefs[Keys.SELECTED_DAY_NUMBER] ?: 1).coerceAtLeast(1),
            streakCount = (prefs[Keys.STREAK_COUNT] ?: 0).coerceAtLeast(0),
            lastActiveEpochDay = prefs[Keys.LAST_ACTIVE_EPOCH_DAY] ?: -1L,
            selectedRoadmapTrackKey = prefs[Keys.SELECTED_ROADMAP_TRACK] ?: "DATA_ENGINEER"
        )
    }

    /**
     * Records a daily login using local calendar day:
     * - First ever open -> streak = 1
     * - Same day -> unchanged
     * - Next consecutive day -> streak + 1
     * - Skipped 1+ days -> reset to 0
     */
    suspend fun recordDailyLogin() {
        val today = currentLocalEpochDay()
        context.journeyDataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_ACTIVE_EPOCH_DAY] ?: -1L
            val currentStreak = (prefs[Keys.STREAK_COUNT] ?: 0).coerceAtLeast(0)
            val newStreak = when {
                lastDay == -1L -> 1
                today == lastDay -> currentStreak
                today == lastDay + 1L -> currentStreak + 1
                today > lastDay + 1L -> 0
                else -> currentStreak
            }
            prefs[Keys.STREAK_COUNT] = newStreak
            if (today > lastDay || lastDay == -1L) {
                prefs[Keys.LAST_ACTIVE_EPOCH_DAY] = today
            }
        }
    }

    private fun currentLocalEpochDay(): Long {
        val cal = Calendar.getInstance()
        val millis = cal.timeInMillis
        val offset = TimeZone.getDefault().getOffset(millis)
        return (millis + offset) / 86_400_000L
    }

    suspend fun updateJourneyTitle(title: String) {
        val clean = title.trim().ifEmpty { "Engineer Checklist" }
        context.journeyDataStore.edit { it[Keys.JOURNEY_TITLE] = clean }
    }

    suspend fun migrateAppNameToChecklistIfNeeded() {
        context.journeyDataStore.edit { prefs ->
            val migrated = prefs[Keys.APP_NAME_MIGRATED_CHECKLIST] ?: false
            if (!migrated) {
                val existing = prefs[Keys.JOURNEY_TITLE]
                if (existing.isNullOrBlank() || existing.equals("AI Engineer Journey", ignoreCase = true)) {
                    prefs[Keys.JOURNEY_TITLE] = "Engineer Checklist"
                }
                prefs[Keys.APP_NAME_MIGRATED_CHECKLIST] = true
            }
        }
    }

    suspend fun updateMotiveText(motive: String) {
        val clean = motive.trim().ifEmpty { "Become a better Data Engineer + AI Engineer" }
        context.journeyDataStore.edit { it[Keys.MOTIVE_TEXT] = clean }
    }

    suspend fun updateTotalDurationDays(days: Int) {
        context.journeyDataStore.edit { it[Keys.TOTAL_DURATION_DAYS] = days.coerceIn(1, 365) }
    }

    suspend fun updateDailyGoalMinutes(minutes: Int) {
        context.journeyDataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(15, 720) }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.journeyDataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setSelectedDayNumber(dayNumber: Int) {
        context.journeyDataStore.edit { it[Keys.SELECTED_DAY_NUMBER] = dayNumber.coerceAtLeast(1) }
    }

    suspend fun restoreSettings(settings: UserSettings) {
        context.journeyDataStore.edit { prefs ->
            prefs[Keys.JOURNEY_TITLE] = settings.journeyTitle.trim().ifEmpty { "Engineer Checklist" }
            prefs[Keys.MOTIVE_TEXT] = settings.motiveText.trim().ifEmpty { "Become a better Data Engineer + AI Engineer" }
            prefs[Keys.TOTAL_DURATION_DAYS] = settings.totalDurationDays.coerceIn(1, 365)
            prefs[Keys.DAILY_GOAL_MINUTES] = settings.dailyGoalMinutes.coerceIn(15, 720)
            prefs[Keys.IS_DARK_THEME] = settings.isDarkTheme
            prefs[Keys.SELECTED_DAY_NUMBER] = settings.selectedDayNumber.coerceAtLeast(1)
            prefs[Keys.STREAK_COUNT] = settings.streakCount.coerceAtLeast(0)
            prefs[Keys.LAST_ACTIVE_EPOCH_DAY] = settings.lastActiveEpochDay
        }
    }

    suspend fun hasSeededWeek9(): Boolean =
        context.journeyDataStore.data.map { it[Keys.WEEK_9_SEEDED] ?: false }.first()

    suspend fun markWeek9Seeded() {
        context.journeyDataStore.edit { it[Keys.WEEK_9_SEEDED] = true }
    }

    suspend fun setSelectedRoadmapTrack(trackKey: String) {
        context.journeyDataStore.edit { it[Keys.SELECTED_ROADMAP_TRACK] = trackKey }
    }

    suspend fun hasSeededRoadmapTracks(): Boolean =
        context.journeyDataStore.data.map { it[Keys.ROADMAP_TRACKS_SEEDED] ?: false }.first()

    suspend fun markRoadmapTracksSeeded() {
        context.journeyDataStore.edit { it[Keys.ROADMAP_TRACKS_SEEDED] = true }
    }

    suspend fun getAiRoadmapSeedVersion(): Int =
        context.journeyDataStore.data.map { it[Keys.AI_ROADMAP_SEED_VERSION] ?: 0 }.first()

    suspend fun setAiRoadmapSeedVersion(version: Int) {
        context.journeyDataStore.edit { it[Keys.AI_ROADMAP_SEED_VERSION] = version }
    }

    suspend fun hasSeededCertifications(): Boolean =
        context.journeyDataStore.data.map { it[Keys.CERTIFICATIONS_SEEDED] ?: false }.first()

    suspend fun markCertificationsSeeded() {
        context.journeyDataStore.edit { it[Keys.CERTIFICATIONS_SEEDED] = true }
    }

    suspend fun hasSeededDeJobSwitchPro(): Boolean =
        context.journeyDataStore.data.map { it[Keys.DE_JOB_SWITCH_PRO_SEEDED] ?: false }.first()

    suspend fun markDeJobSwitchProSeeded() {
        context.journeyDataStore.edit { it[Keys.DE_JOB_SWITCH_PRO_SEEDED] = true }
    }
}

