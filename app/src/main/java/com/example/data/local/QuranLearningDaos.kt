package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM lesson_progress ORDER BY completedAtMillis DESC")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT COALESCE(SUM(pointsEarned), 0) FROM lesson_progress WHERE completed = 1")
    fun observeLessonPoints(): Flow<Int>

    @Query("SELECT * FROM practice_sessions ORDER BY createdAtMillis DESC")
    fun observePracticeSessions(): Flow<List<PracticeSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPracticeSession(session: PracticeSessionEntity): Long

    @Query("SELECT COALESCE(SUM(pointsEarned), 0) FROM practice_sessions")
    fun observePracticePoints(): Flow<Int>

    @Query("DELETE FROM practice_sessions WHERE id = :sessionId")
    suspend fun deletePracticeSession(sessionId: Long)
}

@Dao
interface DownloadPackageDao {
    @Query("SELECT * FROM download_packages ORDER BY isBundledInStage1 DESC, packageId ASC")
    fun observeDownloadPackages(): Flow<List<DownloadPackageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(packages: List<DownloadPackageEntity>)

    @Query("SELECT COUNT(*) FROM download_packages")
    suspend fun getPackageCount(): Int
}

@Dao
interface SyncQueueDao {
    @Query("SELECT COUNT(*) FROM sync_queue WHERE status = 'PENDING'")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM sync_queue WHERE status = 'PENDING'")
    suspend fun getPendingCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(item: SyncQueueEntity)
}
