package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LessonProgressEntity::class,
        PracticeSessionEntity::class,
        DownloadPackageEntity::class,
        SyncQueueEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class QuranLearningDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
    abstract fun downloadPackageDao(): DownloadPackageDao
    abstract fun syncQueueDao(): SyncQueueDao

    companion object {
        @Volatile
        private var INSTANCE: QuranLearningDatabase? = null

        fun getInstance(context: Context): QuranLearningDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuranLearningDatabase::class.java,
                    "nurul_quran_stage1.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
