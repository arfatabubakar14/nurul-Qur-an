package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.ads.AdPlacement
import com.example.core.ads.Stage1NoOpAdSlotProvider
import com.example.core.assessment.AssessmentStatus
import com.example.core.assessment.RecitationAssessmentRequest
import com.example.core.assessment.Stage2StreamingAssessmentEngine
import com.example.core.model.ContentVerificationStatus
import com.example.data.content.BeginnerCurriculumCatalog
import com.example.data.content.VerifiedQuranCatalog
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Nurul Quran", appName)
    }

    @Test
    fun `stage 1 ad policy never allows ads during learning or recitation`() {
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
    }

    @Test
    fun `assessment engine never fabricates fake tajweed mistakes`() = runTest {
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
    fun `curriculum and verified surah catalog are populated accurately`() {
        assertEquals(28, BeginnerCurriculumCatalog.alphabetLessons.size)
        val fatihah = VerifiedQuranCatalog.surahs.first { it.number == 1 }
        assertEquals(ContentVerificationStatus.VERIFIED_TEXT, fatihah.verificationStatus)
        assertEquals(7, fatihah.ayahs.size)
    }
}
