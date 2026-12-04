package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.core.ads.AdPlacement
import com.example.core.ads.Stage1NoOpAdSlotProvider
import com.example.core.assessment.AssessmentStatus
import com.example.core.assessment.RecitationAssessmentRequest
import com.example.core.assessment.Stage2StreamingAssessmentEngine
import com.example.core.i18n.AppStrings
import com.example.core.model.AppLanguage
import com.example.core.model.ContentVerificationStatus
import com.example.core.model.LearnerLevel
import com.example.data.content.BeginnerCurriculumCatalog
import com.example.data.content.VerifiedQuranCatalog
import com.example.data.local.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ExampleUnitTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun onboardingFlow_savesLanguageAndLevelAndMarksOnboardingComplete() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(tempFolder.root, "onboarding_test.preferences_pb") }
        )
        val repository = UserPreferencesRepository(dataStore)

        val initial = repository.userPreferences.first()
        assertFalse(initial.hasCompletedOnboarding)
        assertEquals(AppLanguage.ENGLISH, initial.language)
        assertEquals(LearnerLevel.COMPLETE_BEGINNER, initial.learnerLevel)

        // User previews Hausa on onboarding screen
        repository.setLanguage(AppLanguage.HAUSA)
        assertEquals(AppLanguage.HAUSA, repository.userPreferences.first().language)
        assertFalse(repository.userPreferences.first().hasCompletedOnboarding)

        // User picks Arabic + Advanced Tajweed and taps Continue
        repository.completeOnboarding(AppLanguage.ARABIC, LearnerLevel.ADVANCED_TAJWEED)
        val completed = repository.userPreferences.first()
        assertTrue(completed.hasCompletedOnboarding)
        assertEquals(AppLanguage.ARABIC, completed.language)
        assertEquals(LearnerLevel.ADVANCED_TAJWEED, completed.learnerLevel)

        // Revisiting onboarding resets completion flag while retaining chosen preferences
        repository.resetOnboarding()
        val revisited = repository.userPreferences.first()
        assertFalse(revisited.hasCompletedOnboarding)
        assertEquals(AppLanguage.ARABIC, revisited.language)
        assertEquals(LearnerLevel.ADVANCED_TAJWEED, revisited.learnerLevel)
    }

    @Test
    fun onboardingContinueLabels_existInAllThreeLanguages() {
        assertEquals("Continue", AppStrings.getStarted.forLanguage(AppLanguage.ENGLISH))
        assertEquals("Ci Gaba", AppStrings.getStarted.forLanguage(AppLanguage.HAUSA))
        assertEquals("متابعة", AppStrings.getStarted.forLanguage(AppLanguage.ARABIC))
    }

    @Test
    fun stage1AdPolicy_blocksAllProtectedAndStage1Placements() {
        val provider = Stage1NoOpAdSlotProvider()
        assertFalse(provider.isSdkInitialized())
        AdPlacement.entries.forEach { placement ->
            assertFalse(provider.canShowAd(placement))
        }
        assertTrue(AdPlacement.QURAN_RECITATION.isProtectedLearningMoment)
        assertTrue(AdPlacement.REFERENCE_AUDIO_LISTENING.isProtectedLearningMoment)
        assertTrue(AdPlacement.ASSESSMENT_TEST.isProtectedLearningMoment)
        assertTrue(AdPlacement.VOICE_RECORDING.isProtectedLearningMoment)
        assertTrue(AdPlacement.AI_FEEDBACK_REVIEW.isProtectedLearningMoment)
        assertTrue(AdPlacement.ACTIVE_LEARNING_EXERCISE.isProtectedLearningMoment)
    }

    @Test
    fun assessmentEngine_returnsHonestNoPhoneticModelStatusWhenNoModelBundled() = runTest {
        val engine = Stage2StreamingAssessmentEngine()
        val result = engine.finishSession(
            RecitationAssessmentRequest(
                audioFilePath = "/tmp/sample.wav",
                surahNumber = 1,
                ayahNumber = 1,
                expectedArabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
            )
        )
        assertEquals(AssessmentStatus.LIVE_MONITORING_LIMITED_NO_PHONETIC_MODEL, result.status)
        assertTrue(result.findings.isEmpty())
        assertFalse(result.teacherValidatedModel)
    }

    @Test
    fun verifiedCatalog_containsCompleteFatihahAnd28Letters() {
        assertEquals(28, BeginnerCurriculumCatalog.alphabetLessons.size)
        val fatihah = VerifiedQuranCatalog.surahs.first { it.number == 1 }
        assertEquals(ContentVerificationStatus.VERIFIED_TEXT, fatihah.verificationStatus)
        assertEquals(7, fatihah.ayahs.size)
        val baqarah = VerifiedQuranCatalog.surahs.first { it.number == 2 }
        assertEquals(ContentVerificationStatus.DEMONSTRATION_PLACEHOLDER, baqarah.verificationStatus)
        assertTrue(baqarah.ayahs.isEmpty())
    }
}
