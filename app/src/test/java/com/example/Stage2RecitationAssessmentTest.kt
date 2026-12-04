package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.core.assessment.AssessmentStatus
import com.example.core.assessment.AudioStreamChunk
import com.example.core.assessment.DetectionCertainty
import com.example.core.assessment.LiveAssessmentSessionConfig
import com.example.core.assessment.ModelSupportStatus
import com.example.core.assessment.QuranicWordAligner
import com.example.core.assessment.RecitationAssessmentRequest
import com.example.core.assessment.Stage2StreamingAssessmentEngine
import com.example.core.assessment.TajweedErrorCategory
import com.example.core.assessment.UnbundledOfflinePhoneticModelProvider
import com.example.core.assessment.UnprovisionedCloudPhoneticBackend
import com.example.core.model.RiwayahStandard
import com.example.data.content.VerifiedQuranCatalog
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.WarningTonePlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

class Stage2RecitationAssessmentTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun verifiedAyahText(surahNumber: Int, ayahNumber: Int): String =
        VerifiedQuranCatalog.surahs
            .first { it.number == surahNumber }
            .ayahs
            .first { it.ayahNumber == ayahNumber }
            .arabicUthmaniText

    private fun synthesizeVoicePcm(frequencyHz: Double, amplitude: Double = 0.25): ShortArray {
        val sampleRate = 16_000
        val count = 16_000 // 1 second
        return ShortArray(count) { i ->
            val v = sin(2.0 * PI * frequencyHz * i / sampleRate) * amplitude
            (v * Short.MAX_VALUE).toInt().toShort()
        }
    }

    @Test
    fun correctRecitation_verifiedFatihahIncludingStandardAsrSpelling_producesZeroWarnings() = runTest {
        val engine = Stage2StreamingAssessmentEngine()
        val ayah1 = verifiedAyahText(1, 1) // بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ
        val ayah2 = verifiedAyahText(1, 2) // الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ

        engine.startLiveSession(
            LiveAssessmentSessionConfig(
                surahNumber = 1,
                ayahNumber = 1,
                expectedArabicText = ayah1
            )
        )

        // Standard ASR commonly drops dagger-Alif or spells الرحمن / الرحمان without diacritics
        val update1 = engine.analyzePartialTranscript(
            transcript = "بسم الله الرحمن الرحيم",
            recognizerConfidence = 0.92f,
            timestampMillis = 1_450L
        )
        assertNull(update1.finding)
        assertEquals(3, update1.currentWordIndex)

        engine.startLiveSession(
            LiveAssessmentSessionConfig(
                surahNumber = 1,
                ayahNumber = 2,
                expectedArabicText = ayah2
            )
        )
        val update2 = engine.analyzePartialTranscript(
            transcript = "الحمد لله رب العالمين",
            recognizerConfidence = 0.90f,
            timestampMillis = 2_100L
        )
        assertNull(update2.finding)
        assertEquals(3, update2.currentWordIndex)
    }

    @Test
    fun substitutedArabicLetter_flagsExactWordAndTriggersImmediateWarningTone() = runTest {
        val engine = Stage2StreamingAssessmentEngine()
        val ikhlas1 = verifiedAyahText(112, 1) // قُلْ هُوَ اللَّهُ أَحَدٌ

        engine.startLiveSession(
            LiveAssessmentSessionConfig(
                surahNumber = 112,
                ayahNumber = 1,
                expectedArabicText = ikhlas1
            )
        )

        // Learner says كل (kaf) instead of قل (qaf) at wordIndex 0
        val update = engine.analyzePartialTranscript(
            transcript = "كل هو الله أحد",
            recognizerConfidence = 0.91f,
            timestampMillis = 980L
        )

        val finding = update.finding
        assertNotNull(finding)
        assertEquals(0, finding!!.wordIndex)
        assertEquals("قُلْ", finding.expectedWord)
        assertEquals(TajweedErrorCategory.MISSING_OR_CHANGED_LETTER, finding.category)
        assertEquals(DetectionCertainty.CONFIRMED_HIGH_CONFIDENCE, finding.certainty)
        assertTrue(finding.confidence >= 0.80f)
        assertTrue(finding.shouldPlayWarningTone)
        assertEquals(980L, finding.timestampMillis)
    }

    @Test
    fun skippedWord_detectsMissingWordAndTriggersImmediateWarningTone() = runTest {
        val engine = Stage2StreamingAssessmentEngine()
        val ayah1 = verifiedAyahText(1, 1) // بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ

        engine.startLiveSession(
            LiveAssessmentSessionConfig(
                surahNumber = 1,
                ayahNumber = 1,
                expectedArabicText = ayah1
            )
        )

        // Learner skips اللَّهِ (index 1) and jumps straight to الرحمن
        val update = engine.analyzePartialTranscript(
            transcript = "بسم الرحمن",
            recognizerConfidence = 0.89f,
            timestampMillis = 1_200L
        )

        val finding = update.finding
        assertNotNull(finding)
        assertEquals(1, finding!!.wordIndex)
        assertEquals("اللَّهِ", finding.expectedWord)
        assertEquals(TajweedErrorCategory.MISSING_OR_EXTRA_WORD, finding.category)
        assertEquals(DetectionCertainty.CONFIRMED_HIGH_CONFIDENCE, finding.certainty)
        assertTrue(finding.shouldPlayWarningTone)
    }

    @Test
    fun tajweedMakharijMaddAndHarakat_areHonestlyMarkedAsNotBundledAndNeverFaked() = runTest {
        val engine = Stage2StreamingAssessmentEngine(
            cloudBackend = UnprovisionedCloudPhoneticBackend(),
            offlineModelProvider = UnbundledOfflinePhoneticModelProvider()
        )
        val caps = engine.getCategoryCapabilities().associateBy { it.category }

        assertEquals(
            ModelSupportStatus.SUPPORTED_WITH_ASR_ALIGNMENT,
            caps[TajweedErrorCategory.MISSING_OR_EXTRA_WORD]?.supportStatus
        )
        assertEquals(
            ModelSupportStatus.SUPPORTED_WITH_ASR_ALIGNMENT,
            caps[TajweedErrorCategory.MISSING_OR_CHANGED_LETTER]?.supportStatus
        )

        val unimplementedPhoneticCategories = listOf(
            TajweedErrorCategory.INCORRECT_LETTER_PRONUNCIATION,
            TajweedErrorCategory.MAKHRAJ_ARTICULATION,
            TajweedErrorCategory.HARAKAT_VOWEL_LENGTH,
            TajweedErrorCategory.TAJWEED_RULE_MISTAKE,
            TajweedErrorCategory.MADD_ELONGATION
        )
        unimplementedPhoneticCategories.forEach { cat ->
            assertEquals(ModelSupportStatus.REQUIRES_TEACHER_VALIDATED_MODEL, caps[cat]?.supportStatus)
        }

        val ayah1 = verifiedAyahText(1, 1)
        engine.startLiveSession(
            LiveAssessmentSessionConfig(
                surahNumber = 1,
                ayahNumber = 1,
                expectedArabicText = ayah1
            )
        )
        val result = engine.finishSession(
            RecitationAssessmentRequest(
                audioFilePath = "/tmp/sample.wav",
                surahNumber = 1,
                ayahNumber = 1,
                expectedArabicText = ayah1,
                riwayah = RiwayahStandard.HAFS_AN_ASIM
            )
        )
        assertEquals(AssessmentStatus.LIVE_MONITORING_LIMITED_NO_PHONETIC_MODEL, result.status)
        assertFalse(result.teacherValidatedModel)
        assertTrue(result.findings.isEmpty())
    }

    @Test
    fun noisyEnvironment_lowSnrFlagsUncertainWithoutPlayingWarningTone() = runTest {
        val engine = Stage2StreamingAssessmentEngine()
        val ayah1 = verifiedAyahText(1, 1)
        engine.startLiveSession(
            LiveAssessmentSessionConfig(
                surahNumber = 1,
                ayahNumber = 1,
                expectedArabicText = ayah1
            )
        )

        val noisyPcm = synthesizeVoicePcm(frequencyHz = 180.0, amplitude = 0.20)
        val update = engine.analyzeAudioChunk(
            AudioStreamChunk(
                pcmSamples = noisyPcm,
                sampleRateHz = 16_000,
                timestampMillis = 1_500L,
                rmsNormalized = 0.25f,
                ambientNoiseFloor = 0.22f // SNR = 1.13 < 1.6 -> noisy room
            )
        )

        assertTrue(update.noiseTooHigh)
        val finding = update.finding
        assertNotNull(finding)
        assertEquals(TajweedErrorCategory.UNCERTAIN_PLEASE_REPEAT, finding!!.category)
        assertEquals(DetectionCertainty.UNCERTAIN_LOW_CONFIDENCE, finding.certainty)
        assertFalse(finding.shouldPlayWarningTone)
    }

    @Test
    fun differentNaturalVoices_adultMaleVsChildPitch_doNotTriggerFalseMistakes() = runTest {
        val engine = Stage2StreamingAssessmentEngine()
        val ayah1 = verifiedAyahText(1, 1)
        engine.startLiveSession(
            LiveAssessmentSessionConfig(
                surahNumber = 1,
                ayahNumber = 1,
                expectedArabicText = ayah1
            )
        )

        val adultMalePcm = synthesizeVoicePcm(frequencyHz = 110.0)
        val childOrFemalePcm = synthesizeVoicePcm(frequencyHz = 260.0)

        val maleUpdate = engine.analyzeAudioChunk(
            AudioStreamChunk(
                pcmSamples = adultMalePcm,
                sampleRateHz = 16_000,
                timestampMillis = 1_200L,
                rmsNormalized = Stage2StreamingAssessmentEngine.computeRmsNormalized(adultMalePcm),
                ambientNoiseFloor = 0.02f
            )
        )
        val childUpdate = engine.analyzeAudioChunk(
            AudioStreamChunk(
                pcmSamples = childOrFemalePcm,
                sampleRateHz = 16_000,
                timestampMillis = 2_400L,
                rmsNormalized = Stage2StreamingAssessmentEngine.computeRmsNormalized(childOrFemalePcm),
                ambientNoiseFloor = 0.02f
            )
        )

        assertFalse(maleUpdate.noiseTooHigh)
        assertNull(maleUpdate.finding)
        assertFalse(childUpdate.noiseTooHigh)
        assertNull(childUpdate.finding)
    }

    @Test
    fun uncertainConfidenceAndTrailingPartialWord_neverFireFalseWarningChime() = runTest {
        val ayah1 = verifiedAyahText(1, 1)

        // Low recognizer confidence below 0.80 threshold
        val uncertainUpdate = QuranicWordAligner.alignPartialTranscript(
            expectedAyahText = ayah1,
            recognizedTranscript = "بسم الله",
            recognizerConfidence = 0.55f,
            confidenceThreshold = 0.80f,
            timestampMillis = 900L
        )
        val uncertainFinding = uncertainUpdate.finding
        assertNotNull(uncertainFinding)
        assertEquals(DetectionCertainty.UNCERTAIN_LOW_CONFIDENCE, uncertainFinding!!.certainty)
        assertEquals(TajweedErrorCategory.UNCERTAIN_PLEASE_REPEAT, uncertainFinding.category)
        assertFalse(uncertainFinding.shouldPlayWarningTone)

        // Partial word currently mid-utterance should wait rather than firing premature mistake
        val trailingPartialUpdate = QuranicWordAligner.alignPartialTranscript(
            expectedAyahText = ayah1,
            recognizedTranscript = "بسم الله الرح",
            recognizerConfidence = 0.90f,
            confidenceThreshold = 0.80f,
            timestampMillis = 1_100L
        )
        assertNull(trailingPartialUpdate.finding)
        assertEquals(2, trailingPartialUpdate.currentWordIndex)
    }

    @Test
    fun warningToneWaveformAndLiveContinuation_workDuringActiveSessionBeforeFinish() = runTest {
        // Volume = 0 produces silence; Volume = 0.8 produces soft chime samples
        val silentPcm = WarningTonePlayer.generateSoftTwoToneChime(0.0f)
        val chimePcm = WarningTonePlayer.generateSoftTwoToneChime(0.8f)
        assertTrue(silentPcm.all { it.toInt() == 0 })
        assertTrue(chimePcm.any { it.toInt() != 0 })

        // Verify warning is emitted mid-session before finishSession() and session continues smoothly
        val engine = Stage2StreamingAssessmentEngine()
        val ayah1 = verifiedAyahText(1, 1)
        engine.startLiveSession(
            LiveAssessmentSessionConfig(
                surahNumber = 1,
                ayahNumber = 1,
                expectedArabicText = ayah1
            )
        )

        val liveMistake = engine.analyzePartialTranscript(
            transcript = "بسم الرحمن",
            recognizerConfidence = 0.91f,
            timestampMillis = 1_300L
        )
        assertTrue(liveMistake.finding?.shouldPlayWarningTone == true)
        assertEquals(1_300L, liveMistake.finding?.timestampMillis)

        // Learner repeats and completes ayah without deleting session
        val cleanContinuation = engine.analyzePartialTranscript(
            transcript = "بسم الله الرحمن الرحيم",
            recognizerConfidence = 0.93f,
            timestampMillis = 3_400L
        )
        assertNull(cleanContinuation.finding)

        val finalResult = engine.finishSession(
            RecitationAssessmentRequest(
                audioFilePath = "/tmp/live_practice.wav",
                surahNumber = 1,
                ayahNumber = 1,
                expectedArabicText = ayah1
            )
        )
        assertEquals(AssessmentStatus.LIVE_WORD_ALIGNMENT_ACTIVE, finalResult.status)
        assertEquals(1, finalResult.findings.size)
        assertTrue(finalResult.gentleWarningAudioRecommended)
        assertTrue(finalResult.allowRetry)
    }

    @Test
    fun stage2SettingsPreferences_persistWarningVolumeAutoPauseAndPrivacyToggles() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(tempFolder.root, "stage2_prefs.preferences_pb") }
        )
        val repo = UserPreferencesRepository(dataStore)

        val defaults = repo.userPreferences.first()
        assertTrue(defaults.warningSoundEnabled)
        assertEquals(0.75f, defaults.warningVolume, 0.001f)
        assertFalse(defaults.autoPauseOnMistake)
        assertTrue(defaults.liveWordAlignmentEnabled)
        assertFalse(defaults.allowOnlineSpeechProcessing)

        repo.setWarningSoundEnabled(false)
        repo.setWarningVolume(0.42f)
        repo.setAutoPauseOnMistake(true)
        repo.setLiveWordAlignmentEnabled(false)
        repo.setAllowOnlineSpeechProcessing(true)

        val updated = repo.userPreferences.first()
        assertFalse(updated.warningSoundEnabled)
        assertEquals(0.42f, updated.warningVolume, 0.001f)
        assertTrue(updated.autoPauseOnMistake)
        assertFalse(updated.liveWordAlignmentEnabled)
        assertTrue(updated.allowOnlineSpeechProcessing)
    }
}
