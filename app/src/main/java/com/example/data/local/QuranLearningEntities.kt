package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val trackId: String,
    val title: String,
    val completed: Boolean,
    val pointsEarned: Int,
    val completedAtMillis: Long,
    val syncedToCloud: Boolean = false
)

@Entity(tableName = "practice_sessions")
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val riwayahId: String,
    val durationSeconds: Int,
    val audioFilePath: String,
    val createdAtMillis: Long,
    val pointsEarned: Int,
    val assessmentStatus: String,
    val syncedToCloud: Boolean = false
)

@Entity(tableName = "download_packages")
data class DownloadPackageEntity(
    @PrimaryKey val packageId: String,
    val category: String,
    val titleEnglish: String,
    val titleHausa: String,
    val titleArabic: String,
    val descriptionEnglish: String,
    val descriptionHausa: String,
    val descriptionArabic: String,
    val estimatedSizeMb: Double,
    val isBundledInStage1: Boolean,
    val isDownloaded: Boolean,
    val availabilityNoteEnglish: String,
    val availabilityNoteHausa: String,
    val availabilityNoteArabic: String,
    val lastUpdatedMillis: Long
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String,
    val entityKey: String,
    val createdAtMillis: Long,
    val status: String
)
