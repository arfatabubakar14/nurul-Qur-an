package com.example.core.model

enum class ContentVerificationStatus {
    VERIFIED_TEXT,
    DEMONSTRATION_PLACEHOLDER
}

data class Ayah(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicUthmaniText: String,
    val englishTranslation: String,
    val hausaTranslation: String,
    val verificationStatus: ContentVerificationStatus
)

data class Surah(
    val number: Int,
    val arabicName: String,
    val transliteration: String,
    val englishTitle: String,
    val hausaTitle: String,
    val revelationPlace: LocalizedText,
    val totalAyahs: Int,
    val riwayah: RiwayahStandard = RiwayahStandard.HAFS_AN_ASIM,
    val verificationStatus: ContentVerificationStatus,
    val ayahs: List<Ayah>
)

data class ArabicLetterLesson(
    val id: String,
    val order: Int,
    val isolatedChar: String,
    val arabicName: String,
    val transliteration: String,
    val articulationZone: LocalizedText,
    val pronunciationGuide: LocalizedText,
    val isHeavyLetter: Boolean = false
)

data class LetterConnectionExample(
    val id: String,
    val letter: String,
    val letterName: String,
    val isolatedForm: String,
    val initialForm: String,
    val medialForm: String,
    val finalForm: String,
    val connectsAfter: Boolean,
    val exampleWord: String,
    val note: LocalizedText
)

data class HarakatLesson(
    val id: String,
    val symbol: String,
    val arabicName: String,
    val title: LocalizedText,
    val explanation: LocalizedText,
    val examples: List<HarakatExample>
)

data class HarakatExample(
    val arabicText: String,
    val phoneticHint: String,
    val note: LocalizedText
)

data class ReadingExercise(
    val id: String,
    val levelLabel: LocalizedText,
    val arabicPhrase: String,
    val syllableBreakdown: String,
    val transliteration: String,
    val explanation: LocalizedText,
    val isVerifiedQuranicPhrase: Boolean
)

data class TajweedLesson(
    val id: String,
    val category: LocalizedText,
    val title: LocalizedText,
    val summary: LocalizedText,
    val ruleDetails: LocalizedText,
    val arabicExample: String,
    val exampleReference: String,
    val keyLetters: List<String>
)

data class MakhrajZone(
    val id: String,
    val arabicName: String,
    val title: LocalizedText,
    val anatomicalDescription: LocalizedText,
    val letters: List<String>,
    val sifatNotes: LocalizedText
)

data class AchievementMilestone(
    val id: String,
    val title: LocalizedText,
    val description: LocalizedText,
    val requiredPoints: Int,
    val requiredLessons: Int,
    val requiredPractices: Int
)
