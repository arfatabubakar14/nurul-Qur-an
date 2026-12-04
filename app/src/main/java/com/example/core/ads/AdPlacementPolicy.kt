package com.example.core.ads

/**
 * Architectural policy for future Google AdMob integration.
 *
 * Stage 1 strictly prohibits integrating ad SDKs or displaying advertisements.
 * In future stages, ads must NEVER interrupt Qur'an recitation, reference audio
 * listening, assessments/tests, recording, AI feedback, or core learning exercises.
 */
enum class AdPlacement(val isProtectedLearningMoment: Boolean) {
    QURAN_RECITATION(true),
    REFERENCE_AUDIO_LISTENING(true),
    ASSESSMENT_TEST(true),
    VOICE_RECORDING(true),
    AI_FEEDBACK_REVIEW(true),
    ACTIVE_LEARNING_EXERCISE(true),
    HOME_DASHBOARD_PASSIVE_BANNER(false),
    POST_SESSION_SUMMARY_OPTIONAL(false)
}

interface AdSlotProvider {
    fun isSdkInitialized(): Boolean
    fun canShowAd(placement: AdPlacement): Boolean
}

class Stage1NoOpAdSlotProvider : AdSlotProvider {
    override fun isSdkInitialized(): Boolean = false

    override fun canShowAd(placement: AdPlacement): Boolean {
        if (placement.isProtectedLearningMoment) return false
        // Stage 1: advertisements are intentionally disabled across all surfaces.
        return false
    }
}
