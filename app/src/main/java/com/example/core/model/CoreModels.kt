package com.example.core.model

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    ENGLISH("en", "English", false),
    HAUSA("ha", "Hausa", false),
    ARABIC("ar", "العربية", true);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class LearnerLevel(val id: String) {
    COMPLETE_BEGINNER("complete_beginner"),
    CAN_READ_NEEDS_IMPROVEMENT("can_read_needs_improvement"),
    INTERMEDIATE("intermediate"),
    ADVANCED_TAJWEED("advanced_tajweed");

    companion object {
        fun fromId(id: String): LearnerLevel =
            entries.firstOrNull { it.id == id } ?: COMPLETE_BEGINNER
    }
}

enum class ThemePreference(val id: String) {
    SYSTEM("system"),
    WARM_LIGHT("warm_light"),
    NIGHT_EMERALD("night_emerald");

    companion object {
        fun fromId(id: String): ThemePreference =
            entries.firstOrNull { it.id == id } ?: WARM_LIGHT
    }
}

enum class RiwayahStandard(
    val id: String,
    val arabicTitle: String,
    val englishTitle: String,
    val hausaTitle: String,
    val isActiveInStage1: Boolean,
    val validationStatus: String
) {
    HAFS_AN_ASIM(
        id = "hafs_an_asim",
        arabicTitle = "رواية حفص عن عاصم",
        englishTitle = "Hafs 'an Asim",
        hausaTitle = "Riwayar Hafs 'an Asim",
        isActiveInStage1 = true,
        validationStatus = "Intended Stage 1 standard (subject to qualified Qur'an teacher review)"
    ),
    WARSH_AN_NAFI(
        id = "warsh_an_nafi",
        arabicTitle = "رواية ورش عن نافع",
        englishTitle = "Warsh 'an Nafi'",
        hausaTitle = "Riwayar Warsh 'an Nafi'",
        isActiveInStage1 = false,
        validationStatus = "Planned for future multi-riwayah support"
    ),
    QALUN_AN_NAFI(
        id = "qalun_an_nafi",
        arabicTitle = "رواية قالون عن نافع",
        englishTitle = "Qalun 'an Nafi'",
        hausaTitle = "Riwayar Qalun 'an Nafi'",
        isActiveInStage1 = false,
        validationStatus = "Planned for future multi-riwayah support"
    );

    companion object {
        fun fromId(id: String): RiwayahStandard =
            entries.firstOrNull { it.id == id } ?: HAFS_AN_ASIM
    }
}

data class LocalizedText(
    val english: String,
    val hausa: String,
    val arabic: String
) {
    fun forLanguage(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> english
        AppLanguage.HAUSA -> hausa
        AppLanguage.ARABIC -> arabic
    }
}
