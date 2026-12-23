package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        QuestionEntity::class,
        TestAttemptEntity::class,
        LocalUserEntity::class,
        LectureEntity::class,
        ScienceNoteEntity::class,
        TextbookLinkEntity::class,
        AnnouncementEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun testAttemptDao(): TestAttemptDao
    abstract fun userDao(): UserDao
    abstract fun lectureDao(): LectureDao
    abstract fun scienceNoteDao(): ScienceNoteDao
    abstract fun textbookLinkDao(): TextbookLinkDao
    abstract fun announcementDao(): AnnouncementDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `lectures` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` TEXT NOT NULL,
                        `titleSd` TEXT NOT NULL,
                        `titleEn` TEXT NOT NULL,
                        `teacherName` TEXT NOT NULL,
                        `duration` TEXT NOT NULL,
                        `youtubeUrl` TEXT NOT NULL,
                        `descriptionSd` TEXT NOT NULL,
                        `descriptionEn` TEXT NOT NULL,
                        `isWatched` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `local_users` ADD COLUMN `emailVerified` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `local_users` ADD COLUMN `role` TEXT NOT NULL DEFAULT 'student'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `science_notes` (
                        `id` INTEGER PRIMARY KEY NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `grade` TEXT NOT NULL,
                        `chapterNumber` INTEGER NOT NULL,
                        `titleSd` TEXT NOT NULL,
                        `titleEn` TEXT NOT NULL,
                        `summarySd` TEXT NOT NULL,
                        `summaryEn` TEXT NOT NULL,
                        `coreIdeasSd` TEXT NOT NULL,
                        `coreIdeasEn` TEXT NOT NULL,
                        `labelledModelTitleSd` TEXT NOT NULL,
                        `labelledModelTitleEn` TEXT NOT NULL,
                        `labelledModelLabelsSd` TEXT NOT NULL,
                        `labelledModelLabelsEn` TEXT NOT NULL,
                        `activitySd` TEXT NOT NULL,
                        `activityEn` TEXT NOT NULL,
                        `selfCheckSd` TEXT NOT NULL,
                        `selfCheckEn` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `textbook_links` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` TEXT NOT NULL,
                        `grade` TEXT NOT NULL,
                        `titleSd` TEXT NOT NULL,
                        `titleEn` TEXT NOT NULL,
                        `url` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `announcements` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `titleSd` TEXT NOT NULL,
                        `titleEn` TEXT NOT NULL,
                        `bodySd` TEXT NOT NULL,
                        `bodyEn` TEXT NOT NULL,
                        `badgeText` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sindh_test_tayari.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
