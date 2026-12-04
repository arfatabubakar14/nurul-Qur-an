package com.example.core.assessment

import com.example.core.model.LocalizedText
import com.example.core.model.RiwayahStandard

/**
 * Architectural contract for Stage 2+ Live & Post-Session Qur'anic Recitation Assessment.
 *
 * Design principles:
 * - Evaluates recitation against verified Qur'anic text (initially Hafs 'an Asim),
 *   never against a specific reciter's voice timbre or accent.
 * - Qualified Qur'an teachers must review and validate assessment rules and thresholds
 *   before any Tajweed/Makharij feedback is presented as authoritative.
 * - Never fabricates simulated mistakes or modifies Qur'anic verses.
 */
interface RecitationAssessmentEngine {
    fun getCategoryCapabilities(): List<AssessmentCategoryCapability>
    fun startLiveSession(config: LiveAssessmentSessionConfig)
    suspend fun analyzeAudioChunk(chunk: AudioStreamChunk): LiveAssessmentUpdate
    suspend fun analyzePartialTranscript(
        transcript: String,
        recognizerConfidence: Float,
        timestampMillis: Long
    ): LiveAssessmentUpdate
    suspend fun finishSession(request: RecitationAssessmentRequest): RecitationAssessmentResult
}

/**
 * Explicit contract for a future remote/cloud teacher-validated phonetic assessment service
 * (e.g., Firebase AI Logic or a dedicated Qur'anic ASR/Tajweed endpoint).
 */
interface CloudPhoneticAssessmentBackend {
    val backendName: String
    val isConfigured: Boolean
    suspend fun assessStreamingSegment(
        pcmWavBytes: ByteArray,
        expectedArabicAyah: String,
        riwayah: RiwayahStandard
    ): LiveAssessmentUpdate
}

/**
 * Explicit contract for a future on-device phonetic/Tajweed neural model (e.g., LiteRT/TFLite).
 */
interface OfflinePhoneticModelProvider {
    val modelName: String
    val isModelDownloadedAndVerified: Boolean
    suspend fun assessOfflinePcm(
        pcmSamples: ShortArray,
        sampleRateHz: Int,
        expectedArabicAyah: String,
        riwayah: RiwayahStandard
    ): LiveAssessmentUpdate
}

data class LiveAssessmentSessionConfig(
    val surahNumber: Int,
    val ayahNumber: Int,
    val expectedArabicText: String,
    val riwayah: RiwayahStandard = RiwayahStandard.HAFS_AN_ASIM,
    val confidenceThreshold: Float = 0.80f,
    val allowOnlineSpeechProcessing: Boolean = false
)

data class AudioStreamChunk(
    val pcmSamples: ShortArray,
    val sampleRateHz: Int,
    val timestampMillis: Long,
    val rmsNormalized: Float,
    val ambientNoiseFloor: Float
)

data class RecitationAssessmentRequest(
    val audioFilePath: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val expectedArabicText: String,
    val riwayah: RiwayahStandard = RiwayahStandard.HAFS_AN_ASIM
)

enum class AssessmentStatus {
    STAGE_1_NOT_IMPLEMENTED,
    LIVE_MONITORING_LIMITED_NO_PHONETIC_MODEL,
    LIVE_WORD_ALIGNMENT_ACTIVE,
    PENDING_TEACHER_VALIDATION,
    COMPLETED
}

enum class TajweedErrorCategory {
    INCORRECT_LETTER_PRONUNCIATION,
    MAKHRAJ_ARTICULATION,
    HARAKAT_VOWEL_LENGTH,
    MISSING_OR_CHANGED_LETTER,
    TAJWEED_RULE_MISTAKE,
    MADD_ELONGATION,
    MISSING_OR_EXTRA_WORD,
    UNCERTAIN_PLEASE_REPEAT,
    TEACHER_VALIDATED_OTHER
}

enum class DetectionCertainty {
    CONFIRMED_HIGH_CONFIDENCE,
    UNCERTAIN_LOW_CONFIDENCE
}

enum class ModelSupportStatus {
    SUPPORTED_WITH_ASR_ALIGNMENT,
    REQUIRES_TEACHER_VALIDATED_MODEL
}

data class AssessmentCategoryCapability(
    val category: TajweedErrorCategory,
    val supportStatus: ModelSupportStatus,
    val explanation: LocalizedText
)

data class AssessmentFinding(
    val wordIndex: Int,
    val expectedWord: String,
    val observedText: String?,
    val category: TajweedErrorCategory,
    val certainty: DetectionCertainty,
    val confidence: Float,
    val timestampMillis: Long,
    val shouldPlayWarningTone: Boolean,
    val isTeacherValidatedRule: Boolean,
    val suggestedCorrection: LocalizedText
)

data class LiveAssessmentUpdate(
    val currentWordIndex: Int?,
    val recognizedTranscript: String,
    val noiseTooHigh: Boolean,
    val finding: AssessmentFinding?,
    val statusMessage: LocalizedText?
)

data class WordAssessment(
    val wordIndex: Int,
    val expectedWord: String,
    val recognizedWord: String?,
    val isCorrect: Boolean,
    val highlightForRetry: Boolean,
    val tajweedIssues: List<TajweedIssue>
)

data class TajweedIssue(
    val category: TajweedErrorCategory,
    val warningToneCueId: String,
    val confidence: Float,
    val timestampMillis: Long,
    val explanation: LocalizedText
)

data class RecitationAssessmentResult(
    val status: AssessmentStatus,
    val riwayahStandard: RiwayahStandard,
    val wordAssessments: List<WordAssessment> = emptyList(),
    val findings: List<AssessmentFinding> = emptyList(),
    val gentleWarningAudioRecommended: Boolean = false,
    val allowRetry: Boolean = true,
    val teacherValidatedModel: Boolean = false,
    val statusMessage: LocalizedText
)

/**
 * Unconfigured cloud backend stub reflecting that Firebase AI Logic / external cloud ASR
 * is not provisioned (e.g. user declined Firebase setup or offline mode is selected).
 */
class UnprovisionedCloudPhoneticBackend : CloudPhoneticAssessmentBackend {
    override val backendName: String = "Cloud Phonetic Backend (Not Provisioned)"
    override val isConfigured: Boolean = false

    override suspend fun assessStreamingSegment(
        pcmWavBytes: ByteArray,
        expectedArabicAyah: String,
        riwayah: RiwayahStandard
    ): LiveAssessmentUpdate {
        return LiveAssessmentUpdate(
            currentWordIndex = null,
            recognizedTranscript = "",
            noiseTooHigh = false,
            finding = null,
            statusMessage = LocalizedText(
                english = "Cloud phonetic analysis is not provisioned. Recording locally without simulated errors.",
                hausa = "Ba a haɗa tsarin binciken sauti na intanet ba. Ana rikodin a na'ura ba tare da ƙirƙirar kurakurai ba.",
                arabic = "خدمة التحليل الصوتي السحابي غير مفعّلة. يتم التسجيل محليًا دون أي أخطاء مصطنعة."
            )
        )
    }
}

/**
 * Unbundled on-device phonetic model stub documenting that no offline TFLite/LiteRT
 * Qur'anic Tajweed/Makharij model is packaged in the APK.
 */
class UnbundledOfflinePhoneticModelProvider : OfflinePhoneticModelProvider {
    override val modelName: String = "On-Device Qur'anic Phonetic Model (Not Bundled)"
    override val isModelDownloadedAndVerified: Boolean = false

    override suspend fun assessOfflinePcm(
        pcmSamples: ShortArray,
        sampleRateHz: Int,
        expectedArabicAyah: String,
        riwayah: RiwayahStandard
    ): LiveAssessmentUpdate {
        return LiveAssessmentUpdate(
            currentWordIndex = null,
            recognizedTranscript = "",
            noiseTooHigh = false,
            finding = null,
            statusMessage = null
        )
    }
}
