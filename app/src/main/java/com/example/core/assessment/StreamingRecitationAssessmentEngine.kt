package com.example.core.assessment

import com.example.core.model.LocalizedText
import com.example.core.model.RiwayahStandard
import kotlin.math.sqrt

/**
 * Stage 2 Streaming Recitation Assessment Engine.
 *
 * Architecture & Integrity:
 * - Processes live streaming PCM chunks for ambient noise / voice activity estimation.
 * - Supports real-time Arabic ASR partial transcript alignment via [QuranicWordAligner]
 *   when device speech recognition is enabled and available.
 * - Exposes [CloudPhoneticAssessmentBackend] and [OfflinePhoneticModelProvider] hooks
 *   for teacher-validated Tajweed/Makharij models without simulating unimplemented detections.
 */
class Stage2StreamingAssessmentEngine(
    private val cloudBackend: CloudPhoneticAssessmentBackend = UnprovisionedCloudPhoneticBackend(),
    private val offlineModelProvider: OfflinePhoneticModelProvider = UnbundledOfflinePhoneticModelProvider()
) : RecitationAssessmentEngine {

    private var activeConfig: LiveAssessmentSessionConfig? = null
    private val recordedFindings = mutableListOf<AssessmentFinding>()
    private var lastTranscript: String = ""

    override fun getCategoryCapabilities(): List<AssessmentCategoryCapability> = listOf(
        AssessmentCategoryCapability(
            category = TajweedErrorCategory.MISSING_OR_EXTRA_WORD,
            supportStatus = ModelSupportStatus.SUPPORTED_WITH_ASR_ALIGNMENT,
            explanation = LocalizedText(
                english = "Supported during live listening when device Arabic speech recognition is enabled.",
                hausa = "Yana aiki yayin sauraron kai tsaye idan an kunna gane maganar Larabci a na'ura.",
                arabic = "مدعوم أثناء الاستماع المباشر عند تفعيل التعرّف الصوتي العربي على الجهاز."
            )
        ),
        AssessmentCategoryCapability(
            category = TajweedErrorCategory.MISSING_OR_CHANGED_LETTER,
            supportStatus = ModelSupportStatus.SUPPORTED_WITH_ASR_ALIGNMENT,
            explanation = LocalizedText(
                english = "Detects clear consonant-skeleton differences via ASR word alignment (not subtle Makharij).",
                hausa = "Yana gano sauyin haruffa a fili ta hanyar daidaita kalmomi (banda zurfin Makharij).",
                arabic = "يكتشف الاختلافات الواضحة في بنية الكلمة عبر مطابقة النص (دون دقة المخارج)."
            )
        ),
        AssessmentCategoryCapability(
            category = TajweedErrorCategory.INCORRECT_LETTER_PRONUNCIATION,
            supportStatus = ModelSupportStatus.REQUIRES_TEACHER_VALIDATED_MODEL,
            explanation = LocalizedText(
                english = "Requires a teacher-validated Qur'anic acoustic/phonetic model (not bundled in Stage 2).",
                hausa = "Yana buƙatar tsarin sauti na Alkur'ani da malamai suka tantance.",
                arabic = "يتطلب نموذجًا صوتيًا قرآنيًا معتمدًا من معلمي القرآن."
            )
        ),
        AssessmentCategoryCapability(
            category = TajweedErrorCategory.MAKHRAJ_ARTICULATION,
            supportStatus = ModelSupportStatus.REQUIRES_TEACHER_VALIDATED_MODEL,
            explanation = LocalizedText(
                english = "Requires dedicated Makharij phoneme scoring validated by Qur'an teachers.",
                hausa = "Yana buƙatar na'urar auna Makharij da malamai suka tabbatar.",
                arabic = "يتطلب نموذج مخارج حروف متخصص ومعتمد من معلمي القرآن."
            )
        ),
        AssessmentCategoryCapability(
            category = TajweedErrorCategory.HARAKAT_VOWEL_LENGTH,
            supportStatus = ModelSupportStatus.REQUIRES_TEACHER_VALIDATED_MODEL,
            explanation = LocalizedText(
                english = "Requires diacritic-level acoustic vowel classification validated by Qur'an teachers.",
                hausa = "Yana buƙatar tsarin tantance wasula (Harakat) mai zurfi.",
                arabic = "يتطلب تصنيفًا صوتيًا دقيقًا للحركات معتمدًا من معلمي القرآن."
            )
        ),
        AssessmentCategoryCapability(
            category = TajweedErrorCategory.TAJWEED_RULE_MISTAKE,
            supportStatus = ModelSupportStatus.REQUIRES_TEACHER_VALIDATED_MODEL,
            explanation = LocalizedText(
                english = "Requires dedicated Tajweed rule verification (Ghunnah, Idgham, Ikhfa, Qalqalah).",
                hausa = "Yana buƙatar tsarin binciken dokokin Tajwid na musamman.",
                arabic = "يتطلب نموذجًا مخصصًا للتحقق من أحكام التجويد كالغنة والإدغام والإخفاء."
            )
        ),
        AssessmentCategoryCapability(
            category = TajweedErrorCategory.MADD_ELONGATION,
            supportStatus = ModelSupportStatus.REQUIRES_TEACHER_VALIDATED_MODEL,
            explanation = LocalizedText(
                english = "Requires precise harakah duration measurement validated by Qur'an teachers.",
                hausa = "Yana buƙatar auna tsawon haraka da malamai suka tabbatar.",
                arabic = "يتطلب قياسًا دقيقًا لزمن المدود معتمدًا من معلمي القرآن."
            )
        )
    )

    override fun startLiveSession(config: LiveAssessmentSessionConfig) {
        activeConfig = config
        recordedFindings.clear()
        lastTranscript = ""
    }

    override suspend fun analyzeAudioChunk(chunk: AudioStreamChunk): LiveAssessmentUpdate {
        val config = activeConfig ?: return LiveAssessmentUpdate(
            currentWordIndex = null,
            recognizedTranscript = lastTranscript,
            noiseTooHigh = false,
            finding = null,
            statusMessage = null
        )

        // Check signal-to-noise ratio on live PCM frames so noisy rooms never trigger false chimes
        val noiseTooHigh = chunk.ambientNoiseFloor > 0.12f &&
            chunk.rmsNormalized > 0.02f &&
            (chunk.rmsNormalized / chunk.ambientNoiseFloor.coerceAtLeast(0.001f)) < 1.6f

        if (noiseTooHigh) {
            return LiveAssessmentUpdate(
                currentWordIndex = null,
                recognizedTranscript = lastTranscript,
                noiseTooHigh = true,
                finding = AssessmentFinding(
                    wordIndex = 0,
                    expectedWord = QuranicWordAligner.tokenizeVerifiedWords(config.expectedArabicText).firstOrNull().orEmpty(),
                    observedText = null,
                    category = TajweedErrorCategory.UNCERTAIN_PLEASE_REPEAT,
                    certainty = DetectionCertainty.UNCERTAIN_LOW_CONFIDENCE,
                    confidence = 0.25f,
                    timestampMillis = chunk.timestampMillis,
                    shouldPlayWarningTone = false,
                    isTeacherValidatedRule = false,
                    suggestedCorrection = LocalizedText(
                        english = "Background noise is high — move to a quieter spot or repeat clearly.",
                        hausa = "Akwai hayaniya a kewaye — ka matsa wuri mai shiru ko ka maimaita a fili.",
                        arabic = "الضوضاء المحيطة مرتفعة — يُرجى التلاوة في مكان أهدأ أو الإعادة بوضوح."
                    )
                ),
                statusMessage = null
            )
        }

        if (offlineModelProvider.isModelDownloadedAndVerified) {
            return offlineModelProvider.assessOfflinePcm(
                pcmSamples = chunk.pcmSamples,
                sampleRateHz = chunk.sampleRateHz,
                expectedArabicAyah = config.expectedArabicText,
                riwayah = config.riwayah
            )
        }

        return LiveAssessmentUpdate(
            currentWordIndex = null,
            recognizedTranscript = lastTranscript,
            noiseTooHigh = false,
            finding = null,
            statusMessage = null
        )
    }

    override suspend fun analyzePartialTranscript(
        transcript: String,
        recognizerConfidence: Float,
        timestampMillis: Long
    ): LiveAssessmentUpdate {
        val config = activeConfig ?: return LiveAssessmentUpdate(
            currentWordIndex = null,
            recognizedTranscript = transcript,
            noiseTooHigh = false,
            finding = null,
            statusMessage = null
        )
        lastTranscript = transcript
        val update = QuranicWordAligner.alignPartialTranscript(
            expectedAyahText = config.expectedArabicText,
            recognizedTranscript = transcript,
            recognizerConfidence = recognizerConfidence,
            confidenceThreshold = config.confidenceThreshold,
            timestampMillis = timestampMillis
        )
        update.finding?.let { finding ->
            val duplicate = recordedFindings.any {
                it.wordIndex == finding.wordIndex &&
                    it.category == finding.category &&
                    it.certainty == finding.certainty
            }
            if (!duplicate) {
                recordedFindings.add(finding)
            }
        }
        return update
    }

    override suspend fun finishSession(
        request: RecitationAssessmentRequest
    ): RecitationAssessmentResult {
        val expectedWords = QuranicWordAligner.tokenizeVerifiedWords(request.expectedArabicText)
        val findingsSnapshot = recordedFindings.toList()
        val hasAsrFindings = findingsSnapshot.isNotEmpty() || lastTranscript.isNotBlank()

        val wordAssessments = expectedWords.mapIndexed { idx, word ->
            val issuesForWord = findingsSnapshot
                .filter { it.wordIndex == idx && it.certainty == DetectionCertainty.CONFIRMED_HIGH_CONFIDENCE }
                .map {
                    TajweedIssue(
                        category = it.category,
                        warningToneCueId = "gentle_chime",
                        confidence = it.confidence,
                        timestampMillis = it.timestampMillis,
                        explanation = it.suggestedCorrection
                    )
                }
            WordAssessment(
                wordIndex = idx,
                expectedWord = word,
                recognizedWord = findingsSnapshot.firstOrNull { it.wordIndex == idx }?.observedText,
                isCorrect = issuesForWord.isEmpty(),
                highlightForRetry = issuesForWord.isNotEmpty(),
                tajweedIssues = issuesForWord
            )
        }

        val status = when {
            hasAsrFindings -> AssessmentStatus.LIVE_WORD_ALIGNMENT_ACTIVE
            !cloudBackend.isConfigured && !offlineModelProvider.isModelDownloadedAndVerified ->
                AssessmentStatus.LIVE_MONITORING_LIMITED_NO_PHONETIC_MODEL
            else -> AssessmentStatus.COMPLETED
        }

        return RecitationAssessmentResult(
            status = status,
            riwayahStandard = request.riwayah,
            wordAssessments = wordAssessments,
            findings = findingsSnapshot,
            gentleWarningAudioRecommended = findingsSnapshot.any { it.shouldPlayWarningTone },
            allowRetry = true,
            teacherValidatedModel = false,
            statusMessage = LocalizedText(
                english = if (hasAsrFindings) {
                    "Recording saved locally. Live word-alignment feedback is assistive only; Tajweed & Makharij rules still require qualified teacher validation."
                } else {
                    "Recording saved locally. Live audio monitoring ran without a bundled phonetic/Tajweed model, so no recitation errors were guessed or fabricated."
                },
                hausa = if (hasAsrFindings) {
                    "An adana rikodin a na'ura. Binciken kalmomi na taimako ne kaɗai; malaman Alkur'ani ne za su tantance Tajwid da Makharij."
                } else {
                    "An adana rikodin a na'ura. Ba a ƙirƙirar kuskuren karatu ba domin babu tsarin binciken Tajwid a na'urar."
                },
                arabic = if (hasAsrFindings) {
                    "تم حفظ التسجيل محليًا. تنبيهات مطابقة الكلمات استرشادية فقط؛ ولا يزال التحقق من التجويد والمخارج يحتاج لاعتماد المعلمين."
                } else {
                    "تم حفظ التسجيل محليًا. تم الاستماع دون تخمين أي أخطاء لعدم توفر نموذج تجويد صوتي معتمد."
                }
            )
        )
    }

    companion object {
        fun computeRmsNormalized(samples: ShortArray, count: Int = samples.size): Float {
            if (count <= 0) return 0f
            var sumSq = 0.0
            for (i in 0 until count) {
                val norm = samples[i] / 32768.0
                sumSq += norm * norm
            }
            return sqrt(sumSq / count).toFloat().coerceIn(0f, 1f)
        }
    }
}
