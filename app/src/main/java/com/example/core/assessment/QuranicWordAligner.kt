package com.example.core.assessment

import com.example.core.model.LocalizedText

/**
 * Deterministic Arabic text normalizer and word-sequence aligner comparing
 * recognized Arabic transcripts against verified Uthmani Qur'anic Ayah text.
 *
 * Accuracy safeguards:
 * - Never modifies or invents Qur'anic verses; the verified Ayah text is read-only.
 * - Normalizes Uthmani orthography differences (e.g. dagger Alif, Alif Wasla,
 *   Hamza carriers, and optional Tashkeel from general ASR) so legitimate recitation
 *   is NOT flagged as a mistake due to ASR spelling conventions.
 * - Flags word omissions or clear consonant-skeleton (Rasm) substitutions only when
 *   recognizer confidence meets the configured threshold.
 */
object QuranicWordAligner {

    private val arabicDiacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val nonArabicWordCharsRegex = Regex("[^\\u0621-\\u064A\\u0671\\s]")

    /**
     * Normalizes an Arabic word to its canonical consonant skeleton (Rasm) for
     * fair comparison with standard Arabic ASR output that omits Uthmani marks.
     */
    fun normalizeConsonantSkeleton(word: String): String {
        val noDiacritics = word.replace(arabicDiacriticsRegex, "")
        val unified = buildString(noDiacritics.length) {
            for (ch in noDiacritics) {
                when (ch) {
                    '\u0622', '\u0623', '\u0625', '\u0671' -> append('\u0627') // آ أ إ ٱ -> ا
                    '\u0629' -> append('\u0647') // ة -> ه
                    '\u0649' -> append('\u064A') // ى -> ي
                    '\u0624' -> append('\u0648') // ؤ -> و
                    '\u0626' -> append('\u064A') // ئ -> ي
                    else -> append(ch)
                }
            }
        }
        return unified.replace(nonArabicWordCharsRegex, "").trim()
    }

    fun tokenizeVerifiedWords(arabicAyah: String): List<String> =
        arabicAyah.trim().split(Regex("\\s+")).filter { it.isNotBlank() }

    /**
     * Computes Levenshtein edit distance between two normalized consonant skeletons.
     */
    fun editDistance(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)

        for (i in a.indices) {
            curr[0] = i + 1
            for (j in b.indices) {
                val cost = if (a[i] == b[j]) 0 else 1
                curr[j + 1] = minOf(
                    curr[j] + 1,
                    prev[j + 1] + 1,
                    prev[j] + cost
                )
            }
            curr.copyInto(prev)
        }
        return prev[b.length]
    }

    /**
     * Aligns a partial or complete recognized Arabic transcript against the verified Ayah words.
     *
     * Rules:
     * - Tolerates slight ASR orthography variations (e.g., missing Alif Madd in "الرحمن" vs "الرحمان").
     * - If confidence < threshold, returns UNCERTAIN_LOW_CONFIDENCE without triggering warning chime.
     * - Detects skipped words (when speaker jumps ahead by 1+ words) or substituted words
     *   whose consonant skeleton differs significantly.
     */
    fun alignPartialTranscript(
        expectedAyahText: String,
        recognizedTranscript: String,
        recognizerConfidence: Float,
        confidenceThreshold: Float,
        timestampMillis: Long
    ): LiveAssessmentUpdate {
        val expectedWords = tokenizeVerifiedWords(expectedAyahText)
        val spokenWords = tokenizeVerifiedWords(recognizedTranscript)

        if (expectedWords.isEmpty() || spokenWords.isEmpty()) {
            return LiveAssessmentUpdate(
                currentWordIndex = null,
                recognizedTranscript = recognizedTranscript,
                noiseTooHigh = false,
                finding = null,
                statusMessage = null
            )
        }

        // Low-confidence ASR output should never interrupt with a false warning tone
        if (recognizerConfidence < confidenceThreshold) {
            val approxIndex = (spokenWords.size - 1).coerceIn(0, expectedWords.lastIndex)
            return LiveAssessmentUpdate(
                currentWordIndex = approxIndex,
                recognizedTranscript = recognizedTranscript,
                noiseTooHigh = false,
                finding = AssessmentFinding(
                    wordIndex = approxIndex,
                    expectedWord = expectedWords[approxIndex],
                    observedText = spokenWords.lastOrNull(),
                    category = TajweedErrorCategory.UNCERTAIN_PLEASE_REPEAT,
                    certainty = DetectionCertainty.UNCERTAIN_LOW_CONFIDENCE,
                    confidence = recognizerConfidence,
                    timestampMillis = timestampMillis,
                    shouldPlayWarningTone = false,
                    isTeacherValidatedRule = false,
                    suggestedCorrection = LocalizedText(
                        english = "Audio was unclear around \"${expectedWords[approxIndex]}\". Please repeat this part clearly.",
                        hausa = "Sautin bai fito sarai ba kusa da \"${expectedWords[approxIndex]}\". Don Allah a maimaita wannan ɓangaren.",
                        arabic = "لم يتضح الصوت عند كلمة \"${expectedWords[approxIndex]}\". يُرجى إعادة هذا الجزء بوضوح."
                    )
                ),
                statusMessage = null
            )
        }

        var expectedCursor = 0
        for ((spokenIdx, rawSpoken) in spokenWords.withIndex()) {
            if (expectedCursor >= expectedWords.size) break
            val spokenNorm = normalizeConsonantSkeleton(rawSpoken)
            if (spokenNorm.isEmpty()) continue

            val expectedWord = expectedWords[expectedCursor]
            val expectedNorm = normalizeConsonantSkeleton(expectedWord)

            if (isAcceptableMatch(expectedNorm, spokenNorm)) {
                expectedCursor++
                continue
            }

            // Check if the learner skipped the current expected word and jumped to the next word
            if (expectedCursor + 1 < expectedWords.size) {
                val nextExpectedNorm = normalizeConsonantSkeleton(expectedWords[expectedCursor + 1])
                if (isAcceptableMatch(nextExpectedNorm, spokenNorm)) {
                    return LiveAssessmentUpdate(
                        currentWordIndex = expectedCursor,
                        recognizedTranscript = recognizedTranscript,
                        noiseTooHigh = false,
                        finding = AssessmentFinding(
                            wordIndex = expectedCursor,
                            expectedWord = expectedWord,
                            observedText = rawSpoken,
                            category = TajweedErrorCategory.MISSING_OR_EXTRA_WORD,
                            certainty = DetectionCertainty.CONFIRMED_HIGH_CONFIDENCE,
                            confidence = recognizerConfidence,
                            timestampMillis = timestampMillis,
                            shouldPlayWarningTone = true,
                            isTeacherValidatedRule = false,
                            suggestedCorrection = LocalizedText(
                                english = "It looks like \"$expectedWord\" was skipped before \"$rawSpoken\". Repeat \"$expectedWord\" and continue.",
                                hausa = "Kamar an tsallake kalmar \"$expectedWord\" kafin \"$rawSpoken\". Maimaita \"$expectedWord\" sannan ka ci gaba.",
                                arabic = "يبدو أنك تجاوزت كلمة \"$expectedWord\" قبل \"$rawSpoken\". أعد قراءة \"$expectedWord\" ثم تابع."
                            )
                        ),
                        statusMessage = null
                    )
                }
            }

            // If this is the final partial token still being spoken, wait before flagging substitution
            val isTrailingPartialToken = spokenIdx == spokenWords.lastIndex &&
                spokenNorm.length < expectedNorm.length &&
                expectedNorm.startsWith(spokenNorm)
            if (isTrailingPartialToken) {
                return LiveAssessmentUpdate(
                    currentWordIndex = expectedCursor,
                    recognizedTranscript = recognizedTranscript,
                    noiseTooHigh = false,
                    finding = null,
                    statusMessage = null
                )
            }

            // Substituted or mispronounced Arabic letters inside the word
            return LiveAssessmentUpdate(
                currentWordIndex = expectedCursor,
                recognizedTranscript = recognizedTranscript,
                noiseTooHigh = false,
                finding = AssessmentFinding(
                    wordIndex = expectedCursor,
                    expectedWord = expectedWord,
                    observedText = rawSpoken,
                    category = TajweedErrorCategory.MISSING_OR_CHANGED_LETTER,
                    certainty = DetectionCertainty.CONFIRMED_HIGH_CONFIDENCE,
                    confidence = recognizerConfidence,
                    timestampMillis = timestampMillis,
                    shouldPlayWarningTone = true,
                    isTeacherValidatedRule = false,
                    suggestedCorrection = LocalizedText(
                        english = "Check the letters in \"$expectedWord\" (heard \"$rawSpoken\"). Repeat \"$expectedWord\" slowly.",
                        hausa = "Duba haruffan \"$expectedWord\" (an ji \"$rawSpoken\"). Maimaita \"$expectedWord\" a hankali.",
                        arabic = "تحقّق من حروف كلمة \"$expectedWord\" (سُمعت \"$rawSpoken\"). أعد قراءتها بتمهّل."
                    )
                ),
                statusMessage = null
            )
        }

        val currentIdx = (expectedCursor - 1).coerceIn(0, expectedWords.lastIndex)
        return LiveAssessmentUpdate(
            currentWordIndex = currentIdx,
            recognizedTranscript = recognizedTranscript,
            noiseTooHigh = false,
            finding = null,
            statusMessage = null
        )
    }

    private fun isAcceptableMatch(expectedNorm: String, spokenNorm: String): Boolean {
        if (expectedNorm == spokenNorm) return true
        // Uthmani script often omits dagger-Alif while standard ASR spells it (e.g. الرحمن vs الرحمان)
        val expectedNoAlif = expectedNorm.replace("ا", "")
        val spokenNoAlif = spokenNorm.replace("ا", "")
        if (expectedNoAlif == spokenNoAlif && expectedNoAlif.length >= 2) return true

        val dist = editDistance(expectedNorm, spokenNorm)
        val maxLen = maxOf(expectedNorm.length, spokenNorm.length)
        // Allow at most 1 minor ASR character variance only on long 6+ letter words
        return maxLen >= 6 && dist <= 1
    }
}
