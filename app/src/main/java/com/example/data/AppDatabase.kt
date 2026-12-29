package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.JourneyDao
import com.example.data.entity.CertificationEntity
import com.example.data.entity.DailyLogEntity
import com.example.data.entity.DayEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.ProjectMilestoneEntity
import com.example.data.entity.RoadmapItemEntity
import com.example.data.entity.TopicEntity
import com.example.data.entity.WeekEntity

@Database(
    entities = [
        WeekEntity::class,
        DayEntity::class,
        TopicEntity::class,
        ProjectEntity::class,
        ProjectMilestoneEntity::class,
        RoadmapItemEntity::class,
        DailyLogEntity::class,
        CertificationEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun journeyDao(): JourneyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE topics ADD COLUMN completedSubtopicsText TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `roadmap_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `trackKey` TEXT NOT NULL,
                        `sectionNumber` INTEGER NOT NULL,
                        `sectionTitle` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtopicsText` TEXT NOT NULL,
                        `completedSubtopicsText` TEXT NOT NULL,
                        `resourceNote` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_roadmap_items_trackKey` ON `roadmap_items` (`trackKey`)"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_logs` (
                        `epochDay` INTEGER PRIMARY KEY NOT NULL,
                        `notes` TEXT NOT NULL,
                        `hasActivity` INTEGER NOT NULL,
                        `activityCount` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `certifications` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `trackKey` TEXT NOT NULL,
                        `providerAndCourse` TEXT NOT NULL,
                        `credentialAndCost` TEXT NOT NULL,
                        `timeNeeded` TEXT NOT NULL,
                        `bestFor` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_certifications_trackKey` ON `certifications` (`trackKey`)"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ai_engineer_journey.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
