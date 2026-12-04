package com.example.data.content

import com.example.core.model.Ayah
import com.example.core.model.ContentVerificationStatus
import com.example.core.model.LocalizedText
import com.example.core.model.RiwayahStandard
import com.example.core.model.Surah

/**
 * Verified Qur'an Text Catalog for Stage 1.
 *
 * Accuracy Policy:
 * - Only verified Uthmani Arabic texts and verified English (Sahih International)
 *   and Hausa (Sheikh Abubakar Mahmud Gumi) translations are marked VERIFIED_TEXT.
 * - Surahs scheduled for Stage 2 downloadable Mushaf packs are marked DEMONSTRATION_PLACEHOLDER
 *   with empty ayah lists rather than inventing or approximating Qur'anic verses.
 */
object VerifiedQuranCatalog {

    private val makkah = LocalizedText(
        english = "Makkan",
        hausa = "Makkiyya",
        arabic = "مكية"
    )

    private val madinah = LocalizedText(
        english = "Madinan",
        hausa = "Madaniyya",
        arabic = "مدنية"
    )

    val surahs: List<Surah> = listOf(
        Surah(
            number = 1,
            arabicName = "سُورَةُ الْفَاتِحَةِ",
            transliteration = "Al-Fatihah",
            englishTitle = "The Opening",
            hausaTitle = "Buɗewa",
            revelationPlace = makkah,
            totalAyahs = 7,
            riwayah = RiwayahStandard.HAFS_AN_ASIM,
            verificationStatus = ContentVerificationStatus.VERIFIED_TEXT,
            ayahs = listOf(
                Ayah(
                    surahNumber = 1,
                    ayahNumber = 1,
                    arabicUthmaniText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    englishTranslation = "In the name of Allah, the Entirely Merciful, the Especially Merciful.",
                    hausaTranslation = "Da sunan Allah, Mai rahama, Mai jin ƙai.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 1,
                    ayahNumber = 2,
                    arabicUthmaniText = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                    englishTranslation = "[All] praise is [due] to Allah, Lord of the worlds -",
                    hausaTranslation = "Godiya ta tabbata ga Allah, Ubangijin halittu;",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 1,
                    ayahNumber = 3,
                    arabicUthmaniText = "الرَّحْمَٰنِ الرَّحِيمِ",
                    englishTranslation = "The Entirely Merciful, the Especially Merciful,",
                    hausaTranslation = "Mai rahama, Mai jin ƙai;",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 1,
                    ayahNumber = 4,
                    arabicUthmaniText = "مَالِكِ يَوْمِ الدِّينِ",
                    englishTranslation = "Sovereign of the Day of Recompense.",
                    hausaTranslation = "Mai nuna Mulkin Ranar Sakamako.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 1,
                    ayahNumber = 5,
                    arabicUthmaniText = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                    englishTranslation = "It is You we worship and You we ask for help.",
                    hausaTranslation = "Kai muke bauta wa, kuma Kai muke neman taimakonKa.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 1,
                    ayahNumber = 6,
                    arabicUthmaniText = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                    englishTranslation = "Guide us to the straight path -",
                    hausaTranslation = "Ka shiryar da mu ga hanya madaidaiciya.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 1,
                    ayahNumber = 7,
                    arabicUthmaniText = "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                    englishTranslation = "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.",
                    hausaTranslation = "Hanyar waɗanda Ka yi wa ni'ima, ba waɗanda aka yi wa fushi ba, kuma ba ɓatattu ba.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                )
            )
        ),
        Surah(
            number = 112,
            arabicName = "سُورَةُ الْإِخْلَاصِ",
            transliteration = "Al-Ikhlas",
            englishTitle = "The Sincerity",
            hausaTitle = "Tsarkake Tauhidi",
            revelationPlace = makkah,
            totalAyahs = 4,
            riwayah = RiwayahStandard.HAFS_AN_ASIM,
            verificationStatus = ContentVerificationStatus.VERIFIED_TEXT,
            ayahs = listOf(
                Ayah(
                    surahNumber = 112,
                    ayahNumber = 1,
                    arabicUthmaniText = "قُلْ هُوَ اللَّهُ أَحَدٌ",
                    englishTranslation = "Say, \"He is Allah, [who is] One,\"",
                    hausaTranslation = "Ka ce: \"Shi ne Allah Makaɗaici.\"",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 112,
                    ayahNumber = 2,
                    arabicUthmaniText = "اللَّهُ الصَّمَدُ",
                    englishTranslation = "Allah, the Eternal Refuge.",
                    hausaTranslation = "Allah wanda ake nufin Sa da buƙata.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 112,
                    ayahNumber = 3,
                    arabicUthmaniText = "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                    englishTranslation = "He neither begets nor is born,",
                    hausaTranslation = "Bai haifa ba, kuma ba a haife Shi ba.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 112,
                    ayahNumber = 4,
                    arabicUthmaniText = "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
                    englishTranslation = "Nor is there to Him any equivalent.",
                    hausaTranslation = "Kuma babu ɗaya da ya kasance tamka a gare Shi.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                )
            )
        ),
        Surah(
            number = 113,
            arabicName = "سُورَةُ الْفَلَقِ",
            transliteration = "Al-Falaq",
            englishTitle = "The Daybreak",
            hausaTitle = "Safiya",
            revelationPlace = makkah,
            totalAyahs = 5,
            riwayah = RiwayahStandard.HAFS_AN_ASIM,
            verificationStatus = ContentVerificationStatus.VERIFIED_TEXT,
            ayahs = listOf(
                Ayah(
                    surahNumber = 113,
                    ayahNumber = 1,
                    arabicUthmaniText = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
                    englishTranslation = "Say, \"I seek refuge in the Lord of daybreak,\"",
                    hausaTranslation = "Ka ce: \"Ina neman tsari da Ubangijin safiya,\"",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 113,
                    ayahNumber = 2,
                    arabicUthmaniText = "مِنْ شَرِّ مَا خَلَقَ",
                    englishTranslation = "From the evil of that which He created,",
                    hausaTranslation = "Daga sharrin abin da Ya halitta,",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 113,
                    ayahNumber = 3,
                    arabicUthmaniText = "وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ",
                    englishTranslation = "And from the evil of darkness when it settles,",
                    hausaTranslation = "Kuma daga sharrin duhu idan ya naɗe,",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 113,
                    ayahNumber = 4,
                    arabicUthmaniText = "وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ",
                    englishTranslation = "And from the evil of the blowers in knots,",
                    hausaTranslation = "Kuma daga sharrin masu hura a cikin ɗaurai,",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 113,
                    ayahNumber = 5,
                    arabicUthmaniText = "وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ",
                    englishTranslation = "And from the evil of an envier when he envies.",
                    hausaTranslation = "Kuma daga sharrin mai hassada idan ya yi hassada.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                )
            )
        ),
        Surah(
            number = 114,
            arabicName = "سُورَةُ النَّاسِ",
            transliteration = "An-Nas",
            englishTitle = "Mankind",
            hausaTitle = "Mutane",
            revelationPlace = makkah,
            totalAyahs = 6,
            riwayah = RiwayahStandard.HAFS_AN_ASIM,
            verificationStatus = ContentVerificationStatus.VERIFIED_TEXT,
            ayahs = listOf(
                Ayah(
                    surahNumber = 114,
                    ayahNumber = 1,
                    arabicUthmaniText = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
                    englishTranslation = "Say, \"I seek refuge in the Lord of mankind,\"",
                    hausaTranslation = "Ka ce: \"Ina neman tsari da Ubangijin mutane,\"",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 114,
                    ayahNumber = 2,
                    arabicUthmaniText = "مَلِكِ النَّاسِ",
                    englishTranslation = "The Sovereign of mankind,",
                    hausaTranslation = "Sarkin mutane,",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 114,
                    ayahNumber = 3,
                    arabicUthmaniText = "إِلَٰهِ النَّاسِ",
                    englishTranslation = "The God of mankind,",
                    hausaTranslation = "Abokin bautar mutane,",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 114,
                    ayahNumber = 4,
                    arabicUthmaniText = "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ",
                    englishTranslation = "From the evil of the retreating whisperer -",
                    hausaTranslation = "Daga sharrin mai sanya suƙa mai ɓuya,",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 114,
                    ayahNumber = 5,
                    arabicUthmaniText = "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ",
                    englishTranslation = "Who whispers [evil] into the breasts of mankind -",
                    hausaTranslation = "Wanda ke sanya suƙa a cikin ƙirazan mutane,",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                ),
                Ayah(
                    surahNumber = 114,
                    ayahNumber = 6,
                    arabicUthmaniText = "مِنَ الْجِنَّةِ وَالنَّاسِ",
                    englishTranslation = "From among the jinn and mankind.",
                    hausaTranslation = "Daga aljanu da mutane.",
                    verificationStatus = ContentVerificationStatus.VERIFIED_TEXT
                )
            )
        ),
        // Clearly labelled Stage 2 download-ready index entries (never inventing unverified verses)
        Surah(
            number = 2,
            arabicName = "سُورَةُ الْبَقَرَةِ",
            transliteration = "Al-Baqarah",
            englishTitle = "The Cow",
            hausaTitle = "Saniya",
            revelationPlace = madinah,
            totalAyahs = 286,
            riwayah = RiwayahStandard.HAFS_AN_ASIM,
            verificationStatus = ContentVerificationStatus.DEMONSTRATION_PLACEHOLDER,
            ayahs = emptyList()
        ),
        Surah(
            number = 36,
            arabicName = "سُورَةُ يٰسٓ",
            transliteration = "Ya-Sin",
            englishTitle = "Ya Sin",
            hausaTitle = "Yasin",
            revelationPlace = makkah,
            totalAyahs = 83,
            riwayah = RiwayahStandard.HAFS_AN_ASIM,
            verificationStatus = ContentVerificationStatus.DEMONSTRATION_PLACEHOLDER,
            ayahs = emptyList()
        ),
        Surah(
            number = 67,
            arabicName = "سُورَةُ الْمُلْكِ",
            transliteration = "Al-Mulk",
            englishTitle = "The Sovereignty",
            hausaTitle = "Mulki",
            revelationPlace = makkah,
            totalAyahs = 30,
            riwayah = RiwayahStandard.HAFS_AN_ASIM,
            verificationStatus = ContentVerificationStatus.DEMONSTRATION_PLACEHOLDER,
            ayahs = emptyList()
        )
    )

    val practiceReadySurahs: List<Surah>
        get() = surahs.filter { it.verificationStatus == ContentVerificationStatus.VERIFIED_TEXT }
}
