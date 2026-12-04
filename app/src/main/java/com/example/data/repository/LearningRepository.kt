package com.example.data.repository

import com.example.core.assessment.AssessmentStatus
import com.example.core.model.AchievementMilestone
import com.example.core.model.LocalizedText
import com.example.core.sync.SyncManager
import com.example.core.sync.SyncState
import com.example.core.sync.SyncStatusSummary
import com.example.data.local.DownloadPackageDao
import com.example.data.local.DownloadPackageEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PracticeSessionEntity
import com.example.data.local.ProgressDao
import com.example.data.local.SyncQueueDao
import com.example.data.local.SyncQueueEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Calendar

data class LearningProgressSnapshot(
    val completedLessons: List<LessonProgressEntity>,
    val practiceSessions: List<PracticeSessionEntity>,
    val totalPoints: Int,
    val currentStreakDays: Int,
    val unlockedMilestones: List<AchievementMilestone>,
    val allMilestones: List<AchievementMilestone>,
    val pendingSyncCount: Int
)

class LearningRepository(
    private val progressDao: ProgressDao,
    private val downloadPackageDao: DownloadPackageDao,
    private val syncQueueDao: SyncQueueDao
) : SyncManager {

    val allMilestones: List<AchievementMilestone> = listOf(
        AchievementMilestone(
            id = "milestone_first_step",
            title = LocalizedText(
                english = "First Step in Knowledge",
                hausa = "Matakin Farko na Ilimi",
                arabic = "الخطوة الأولى في العلم"
            ),
            description = LocalizedText(
                english = "Complete your first Arabic or Tajweed lesson.",
                hausa = "Kammala darasin Larabci ko Tajwid na farko.",
                arabic = "أكمل درسك الأول في العربية أو التجويد."
            ),
            requiredPoints = 10,
            requiredLessons = 1,
            requiredPractices = 0
        ),
        AchievementMilestone(
            id = "milestone_first_recitation",
            title = LocalizedText(
                english = "Voice of Practice",
                hausa = "Muryar Karatu",
                arabic = "بداية التلاوة"
            ),
            description = LocalizedText(
                english = "Record and review your first recitation practice session.",
                hausa = "Yi rikodin kuma ka saurari gwajin karatunka na farko.",
                arabic = "سجّل وراجع جلسة تدريب التلاوة الأولى."
            ),
            requiredPoints = 15,
            requiredLessons = 0,
            requiredPractices = 1
        ),
        AchievementMilestone(
            id = "milestone_dedicated_learner",
            title = LocalizedText(
                english = "Steady Student",
                hausa = "Dalibi Mai Juriya",
                arabic = "طالب مجتهد"
            ),
            description = LocalizedText(
                english = "Complete 5 lessons and earn at least 60 genuine learning points.",
                hausa = "Kammala darussa 5 kuma ka tara maki akalla 60.",
                arabic = "أكمل 5 دروس واجمع 60 نقطة تعلّم حقيقية."
            ),
            requiredPoints = 60,
            requiredLessons = 5,
            requiredPractices = 0
        ),
        AchievementMilestone(
            id = "milestone_tajweed_seeker",
            title = LocalizedText(
                english = "Guardian of Recitation",
                hausa = "Mai Kula da Karatu",
                arabic = "محب الإتقان"
            ),
            description = LocalizedText(
                english = "Complete 10 lessons and 3 recitation practice sessions.",
                hausa = "Kammala darussa 10 da gwaje-gwajen karatu 3.",
                arabic = "أكمل 10 دروس و3 جلسات تدريب على التلاوة."
            ),
            requiredPoints = 150,
            requiredLessons = 10,
            requiredPractices = 3
        )
    )

    val progressSnapshot: Flow<LearningProgressSnapshot> = combine(
        progressDao.observeLessonProgress(),
        progressDao.observePracticeSessions(),
        progressDao.observeLessonPoints(),
        progressDao.observePracticePoints(),
        syncQueueDao.observePendingCount()
    ) { lessons, practices, lessonPoints, practicePoints, pendingSync ->
        val completed = lessons.filter { it.completed }
        val totalPoints = lessonPoints + practicePoints
        val streak = calculateDailyStreak(
            completed.map { it.completedAtMillis } + practices.map { it.createdAtMillis }
        )
        val unlocked = allMilestones.filter { milestone ->
            totalPoints >= milestone.requiredPoints &&
                completed.size >= milestone.requiredLessons &&
                practices.size >= milestone.requiredPractices
        }
        LearningProgressSnapshot(
            completedLessons = completed,
            practiceSessions = practices,
            totalPoints = totalPoints,
            currentStreakDays = streak,
            unlockedMilestones = unlocked,
            allMilestones = allMilestones,
            pendingSyncCount = pendingSync
        )
    }

    val downloadPackages: Flow<List<DownloadPackageEntity>> =
        downloadPackageDao.observeDownloadPackages()

    suspend fun ensureDownloadCatalogSeeded() {
        if (downloadPackageDao.getPackageCount() > 0) return
        val now = System.currentTimeMillis()
        val initialPackages = listOf(
            DownloadPackageEntity(
                packageId = "pkg_stage1_lessons",
                category = "LESSONS",
                titleEnglish = "Beginner & Tajweed Lesson Packs",
                titleHausa = "Kunshin Darussan Farko da Tajwid",
                titleArabic = "حزم دروس المبتدئين والتجويد",
                descriptionEnglish = "All 28 Arabic letters, letter shapes, Harakat, word exercises, Tajweed rules, and Makharij guides.",
                descriptionHausa = "Duk haruffan Larabci 28, siffofi, wasula, darussan kalmomi, dokokin Tajwid, da Makharij.",
                descriptionArabic = "جميع الحروف الأبجدية، أشكال الحروف، الحركات، تمارين القراءة، أحكام التجويد ومخارج الحروف.",
                estimatedSizeMb = 2.4,
                isBundledInStage1 = true,
                isDownloaded = true,
                availabilityNoteEnglish = "Bundled offline in Stage 1",
                availabilityNoteHausa = "Yana nan a na'ura ba tare da intanet ba (Mataki na 1)",
                availabilityNoteArabic = "متوفر دون اتصال في المرحلة الأولى",
                lastUpdatedMillis = now
            ),
            DownloadPackageEntity(
                packageId = "pkg_stage1_core_surahs",
                category = "QURAN_TEXT",
                titleEnglish = "Verified Core Surahs (Al-Fatihah & 3 Quls)",
                titleHausa = "Tabbatattun Surori (Al-Fatihah da Qul-huwa 3)",
                titleArabic = "السور الأساسية الموثقة (الفاتحة والمعوذات والإخلاص)",
                descriptionEnglish = "Verified Uthmani script (Hafs 'an Asim intended standard) with Sahih International English & Sheikh Gumi Hausa meanings.",
                descriptionHausa = "Rubutun Usmani tabbatacce tare da fassarar Turanci da Hausa ta Sheikh Abubakar Mahmud Gumi.",
                descriptionArabic = "النص العثماني الموثق مع الترجمة الإنجليزية والهوساوية الموثقة.",
                estimatedSizeMb = 0.6,
                isBundledInStage1 = true,
                isDownloaded = true,
                availabilityNoteEnglish = "Bundled offline in Stage 1",
                availabilityNoteHausa = "Yana nan a na'ura a Mataki na 1",
                availabilityNoteArabic = "متوفر دون اتصال في المرحلة الأولى",
                lastUpdatedMillis = now
            ),
            DownloadPackageEntity(
                packageId = "pkg_stage2_full_quran_hafs",
                category = "QURAN_TEXT",
                titleEnglish = "Complete Verified Qur'an Text (Hafs 'an Asim)",
                titleHausa = "Cikakken Rubutun Alkur'ani Tabbattace (Hafs 'an Asim)",
                titleArabic = "النص القرآني الكامل الموثق (برواية حفص عن عاصم)",
                descriptionEnglish = "Full 114 Surahs verified against King Fahd Complex / Tanzil standard and reviewed by qualified teachers.",
                descriptionHausa = "Cikakkun Surori 114 da aka tantance bisa ka'idar Mushaf din Madinah da malamai.",
                descriptionArabic = "المصحف الكامل 114 سورة موثق ومراجع قبل الإتاحة في المرحلة الثانية.",
                estimatedSizeMb = 4.8,
                isBundledInStage1 = false,
                isDownloaded = false,
                availabilityNoteEnglish = "Stage 2 Server Package (Pending Verified Release)",
                availabilityNoteHausa = "Kunshin Mataki na 2 (Ana jiran tabbacin fitarwa)",
                availabilityNoteArabic = "حزمة المرحلة الثانية (بانتظار الإصدار الموثق)",
                lastUpdatedMillis = now
            ),
            DownloadPackageEntity(
                packageId = "pkg_stage2_authorized_audio",
                category = "AUDIO",
                titleEnglish = "Authorized Hafs 'an Asim Recitation Audio",
                titleHausa = "Sautin Karatun Alkur'ani Mai Izini (Hafs 'an Asim)",
                titleArabic = "التلاوات الصوتية المعتمدة (حفص عن عاصم)",
                descriptionEnglish = "Verse-by-verse reference audio recordings licensed for educational offline listening.",
                descriptionHausa = "Sautin aya bayan aya daga makaranta masu lasisi domin sauraro ba tare da intanet ba.",
                descriptionArabic = "تلاوات مرجعية آية بآية مرخصة للاستماع التعليمي دون اتصال.",
                estimatedSizeMb = 145.0,
                isBundledInStage1 = false,
                isDownloaded = false,
                availabilityNoteEnglish = "Stage 2 Server Package (Requires Authorized Audio Feed)",
                availabilityNoteHausa = "Kunshin Mataki na 2 (Yana bukatar sauti mai izini)",
                availabilityNoteArabic = "حزمة المرحلة الثانية (تتطلب مصدراً صوتياً معتمداً)",
                lastUpdatedMillis = now
            ),
            DownloadPackageEntity(
                packageId = "pkg_stage2_hausa_english_tafsir",
                category = "TRANSLATIONS",
                titleEnglish = "Full Hausa & English Verified Translations",
                titleHausa = "Cikakkiyar Fassarar Hausa da Turanci",
                titleArabic = "حزمة الترجمات الكاملة (الهوسا والإنجليزية)",
                descriptionEnglish = "Complete verified translations for all 114 Surahs, stored separately from the Arabic Qur'an text.",
                descriptionHausa = "Cikakkiyar fassarar dukkan Surori 114, a ware daga ainihin rubutun Larabci.",
                descriptionArabic = "ترجمات كاملة موثقة لجميع السور محفوظة بشكل منفصل عن النص القرآني.",
                estimatedSizeMb = 6.2,
                isBundledInStage1 = false,
                isDownloaded = false,
                availabilityNoteEnglish = "Stage 2 Server Package (Pending Verified Release)",
                availabilityNoteHausa = "Kunshin Mataki na 2 (Ana jiran tabbacin fitarwa)",
                availabilityNoteArabic = "حزمة المرحلة الثانية (بانتظار الإصدار الموثق)",
                lastUpdatedMillis = now
            )
        )
        downloadPackageDao.insertAll(initialPackages)
    }

    suspend fun markLessonCompleted(
        lessonId: String,
        trackId: String,
        title: String,
        points: Int = 10
    ) {
        val now = System.currentTimeMillis()
        progressDao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                trackId = trackId,
                title = title,
                completed = true,
                pointsEarned = points,
                completedAtMillis = now,
                syncedToCloud = false
            )
        )
        syncQueueDao.enqueue(
            SyncQueueEntity(
                entityType = "LESSON_PROGRESS",
                entityKey = lessonId,
                createdAtMillis = now,
                status = "PENDING"
            )
        )
    }

    suspend fun recordPracticeSession(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        riwayahId: String,
        durationSeconds: Int,
        audioFilePath: String
    ) {
        val now = System.currentTimeMillis()
        val id = progressDao.insertPracticeSession(
            PracticeSessionEntity(
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                riwayahId = riwayahId,
                durationSeconds = durationSeconds,
                audioFilePath = audioFilePath,
                createdAtMillis = now,
                pointsEarned = 15,
                assessmentStatus = AssessmentStatus.STAGE_1_NOT_IMPLEMENTED.name,
                syncedToCloud = false
            )
        )
        syncQueueDao.enqueue(
            SyncQueueEntity(
                entityType = "PRACTICE_SESSION",
                entityKey = id.toString(),
                createdAtMillis = now,
                status = "PENDING"
            )
        )
    }

    suspend fun deletePracticeSession(sessionId: Long) {
        progressDao.deletePracticeSession(sessionId)
    }

    override suspend fun getSyncSummary(): SyncStatusSummary {
        val pending = syncQueueDao.getPendingCount()
        return SyncStatusSummary(
            pendingOperationsCount = pending,
            lastSyncTimestampMillis = null,
            state = if (pending > 0) SyncState.QUEUED_FOR_ONLINE_SYNC else SyncState.LOCAL_ONLY_STAGE_1,
            description = LocalizedText(
                english = "$pending local learning record(s) saved safely on device and queued for Stage 2 cloud synchronization.",
                hausa = "An adana bayanan koyo guda $pending cikin aminci a na'ura kuma suna jiran daidaitawar intanet a Mataki na 2.",
                arabic = "تم حفظ $pending سجل تعلّم محليًا بأمان وهي جاهزة للمزامنة السحابية في المرحلة الثانية."
            )
        )
    }

    override suspend fun markAllLocalRecordsQueuedForFutureSync() {
        // Stage 1 records are automatically queued in sync_queue upon creation.
    }

    private fun calculateDailyStreak(timestamps: List<Long>): Int {
        if (timestamps.isEmpty()) return 0
        val dayKeys = timestamps.map { ts ->
            val cal = Calendar.getInstance().apply { timeInMillis = ts }
            cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
        }.toSet()

        val todayCal = Calendar.getInstance()
        var streak = 0
        var checkingCal = todayCal.clone() as Calendar
        val todayKey = checkingCal.get(Calendar.YEAR) * 1000 + checkingCal.get(Calendar.DAY_OF_YEAR)

        if (!dayKeys.contains(todayKey)) {
            checkingCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        while (true) {
            val key = checkingCal.get(Calendar.YEAR) * 1000 + checkingCal.get(Calendar.DAY_OF_YEAR)
            if (dayKeys.contains(key)) {
                streak++
                checkingCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }
}
