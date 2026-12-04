package com.example.data.content

import com.example.core.model.ArabicLetterLesson
import com.example.core.model.HarakatExample
import com.example.core.model.HarakatLesson
import com.example.core.model.LetterConnectionExample
import com.example.core.model.LocalizedText
import com.example.core.model.ReadingExercise

object BeginnerCurriculumCatalog {

    private val throat = LocalizedText("Throat (Al-Halq)", "Makogwaro (Al-Halq)", "الحلق")
    private val tongue = LocalizedText("Tongue (Al-Lisan)", "Harshe (Al-Lisan)", "اللسان")
    private val lips = LocalizedText("Lips (Ash-Shafatan)", "Lebba (Ash-Shafatan)", "الشفتان")
    private val oralCavity = LocalizedText("Oral Cavity (Al-Jawf)", "Sararin Baki (Al-Jawf)", "الجوف")

    val alphabetLessons: List<ArabicLetterLesson> = listOf(
        ArabicLetterLesson("letter_alif", 1, "ا", "أَلِف", "Alif", oralCavity, LocalizedText("Straight vertical line; carries Hamza or elongates Fatha.", "Layin tsaye; yana ɗaukar Hamza ko jan Fatha.", "حرف ممدود يخرج من الجوف.")),
        ArabicLetterLesson("letter_ba", 2, "ب", "بَاء", "Ba", lips, LocalizedText("Close both lips gently and release with a soft 'b' sound.", "Haɗa lebba biyu a hankali ka saki sautin 'b'.", "يخرج بانطباق الشفتين مع نقطة واحدة من الأسفل.")),
        ArabicLetterLesson("letter_ta", 3, "ت", "تَاء", "Ta", tongue, LocalizedText("Tip of the tongue touches the upper front gum line; light 't'.", "Kan harshe ya taɓa dasashin sama; 't' mai sauƙi.", "من طرف اللسان وأصول الثنايا العليا.")),
        ArabicLetterLesson("letter_tha", 4, "ث", "ثَاء", "Tha", tongue, LocalizedText("Tip of tongue gently touches the edge of upper front teeth (like 'th' in think).", "Kan harshe ya taɓa bakin haƙoran gaba na sama.", "من طرف اللسان وأطراف الثنايا العليا.")),
        ArabicLetterLesson("letter_jim", 5, "ج", "جِيم", "Jim", tongue, LocalizedText("Middle of the tongue rises firmly against the middle palate.", "Tsakiyar harshe ta taɓa saman baki sosai.", "من وسط اللسان مع ما يحاذيه من الحنك الأعلى.")),
        ArabicLetterLesson("letter_ha_light", 6, "ح", "حَاء", "Ha (Light)", throat, LocalizedText("Smooth breathy 'h' from the middle throat without friction.", "Sautin 'h' mai laushi daga tsakiyar maƙogwaro.", "من وسط الحلق بصوت صافٍ مهموس.")),
        ArabicLetterLesson("letter_kha", 7, "خ", "خَاء", "Kha", throat, LocalizedText("Top of the throat with gentle friction; heavy letter (Tafkhim).", "Saman maƙogwaro; harafi mai kauri (Tafkhim).", "من أدنى الحلق وهو حرف مفخم."), isHeavyLetter = true),
        ArabicLetterLesson("letter_dal", 8, "د", "دَال", "Dal", tongue, LocalizedText("Tip of tongue taps upper front gum line clearly; light 'd'.", "Kan harshe ya taɓa dasashin sama; 'd' mai tsabta.", "من طرف اللسان وأصول الثنايا العليا.")),
        ArabicLetterLesson("letter_dhal", 9, "ذ", "ذَال", "Dhal", tongue, LocalizedText("Voiced 'th' (like 'this'); tongue tip at upper front teeth edges.", "Kan harshe a bakin haƙoran gaba na sama tare da sauti.", "من طرف اللسان وأطراف الثنايا العليا بجهر.")),
        ArabicLetterLesson("letter_ra", 10, "ر", "رَاء", "Ra", tongue, LocalizedText("Tongue tip taps upper gum ridge smoothly without excessive trilling.", "Kan harshe ya bugi dasashin sama a taƙaice.", "من طرف اللسان مائلاً إلى ظهره.")),
        ArabicLetterLesson("letter_zay", 11, "ز", "زَاي", "Zay", tongue, LocalizedText("Crisp buzzing 'z' with tongue tip behind lower front teeth.", "Sautin 'z' mai ƙarfi tare da iska.", "من طرف اللسان مع الصفير.")),
        ArabicLetterLesson("letter_sin", 12, "س", "سِين", "Sin", tongue, LocalizedText("Light, sharp 's' whistle from the tip of the tongue.", "Sautin 's' mai laushi da bushewa.", "من طرف اللسان مع الصفير والترقيق.")),
        ArabicLetterLesson("letter_shin", 13, "ش", "شِين", "Shin", tongue, LocalizedText("Spread air gently from middle of the tongue ('sh').", "Yada iska daga tsakiyar harshe ('sh').", "من وسط اللسان مع التفشي.")),
        ArabicLetterLesson("letter_sad", 14, "ص", "صَاد", "Sad", tongue, LocalizedText("Heavy 's' sound; raise the back of the tongue.", "Sautin 's' mai kauri; a ɗaga bayan harshe.", "حرف صفير مفخم مستعلٍ."), isHeavyLetter = true),
        ArabicLetterLesson("letter_dad", 15, "ض", "ضَاد", "Dad", tongue, LocalizedText("Side edge of the tongue presses against upper molars; heavy 'd'.", "Gefen harshe ya taɓa haƙoran baya na sama.", "من حافة اللسان مع الأضراس العليا."), isHeavyLetter = true),
        ArabicLetterLesson("letter_ta_heavy", 16, "ط", "طَاء", "Ta (Heavy)", tongue, LocalizedText("Heavy 't' with the back of the tongue raised firmly.", "Sautin 't' mai kauri tare da ɗaga bayan harshe.", "من طرف اللسان وأصول الثنايا العليا باستعلاء."), isHeavyLetter = true),
        ArabicLetterLesson("letter_za_heavy", 17, "ظ", "ظَاء", "Za (Heavy)", tongue, LocalizedText("Heavy voiced 'th' with tongue tip at upper teeth and raised back tongue.", "Sautin 'z/th' mai kauri.", "من طرف اللسان وأطراف الثنايا باستعلاء."), isHeavyLetter = true),
        ArabicLetterLesson("letter_ayn", 18, "ع", "عَيْن", "Ayn", throat, LocalizedText("Deep voiced sound from the middle throat; smooth and clear.", "Sauti mai zurfi daga tsakiyar maƙogwaro.", "من وسط الحلق بتوسط.")),
        ArabicLetterLesson("letter_ghayn", 19, "غ", "غَيْن", "Ghayn", throat, LocalizedText("Top of the throat, voiced and heavy like a gentle gargle.", "Saman maƙogwaro; harafi mai kauri.", "من أدنى الحلق باستعلاء وتفخيم."), isHeavyLetter = true),
        ArabicLetterLesson("letter_fa", 20, "ف", "فَاء", "Fa", lips, LocalizedText("Upper front teeth rest lightly on the inside of the lower lip.", "Haƙoran gaba na sama su taɓa ciki na leɓen ƙasa.", "من بطن الشفة السفلى مع أطراف الثنايا العليا.")),
        ArabicLetterLesson("letter_qaf", 21, "ق", "قَاف", "Qaf", tongue, LocalizedText("Deepest part of the tongue touches the soft palate; heavy.", "Tushen harshe ya taɓa saman maƙogwaro; mai kauri.", "من أقصى اللسان مع ما يحاذيه من الحنك اللحمي."), isHeavyLetter = true),
        ArabicLetterLesson("letter_kaf", 22, "ك", "كَاف", "Kaf", tongue, LocalizedText("Back of the tongue touches the hard-soft palate border; light 'k'.", "Bayan harshe ya taɓa saman baki; 'k' mai sauƙi.", "من أقصى اللسان أسفل مخرج القاف.")),
        ArabicLetterLesson("letter_lam", 23, "ل", "لَام", "Lam", tongue, LocalizedText("Front edge of the tongue touches the upper gum ridge ('l').", "Gefen gaban harshe ya taɓa dasashin sama ('l').", "من أدنى حافة اللسان إلى منتهاها.")),
        ArabicLetterLesson("letter_mim", 24, "م", "مِيم", "Mim", lips, LocalizedText("Close both lips naturally while letting nasal resonance flow.", "Rufe lebba biyu tare da sautin hanci.", "بانطباق الشفتين مع الغنة.")),
        ArabicLetterLesson("letter_nun", 25, "ن", "نُون", "Nun", tongue, LocalizedText("Tongue tip touches upper gum ridge with nasal resonance.", "Kan harshe a dasashin sama tare da sautin hanci.", "من طرف اللسان مع الغنة.")),
        ArabicLetterLesson("letter_ha_deep", 26, "ه", "هَاء", "Ha (Deep)", throat, LocalizedText("Soft breath from the deepest part of the throat.", "Numfashi mai laushi daga ƙasan maƙogwaro.", "من أقصى الحلق.")),
        ArabicLetterLesson("letter_waw", 27, "و", "وَاو", "Waw", lips, LocalizedText("Round both lips smoothly without touching ('w' or long 'oo').", "Zagaye lebba biyu ba tare da sun haɗu ba.", "بضم الشفتين إلى الأمام.")),
        ArabicLetterLesson("letter_ya", 28, "ي", "يَاء", "Ya", tongue, LocalizedText("Middle of the tongue rises gently ('y' or long 'ee').", "Tsakiyar harshe ya tashi sama a hankali.", "من وسط اللسان."))
    )

    val connectionExamples: List<LetterConnectionExample> = listOf(
        LetterConnectionExample(
            id = "conn_ba",
            letter = "ب",
            letterName = "Ba (باء)",
            isolatedForm = "ب",
            initialForm = "بـ",
            medialForm = "ـبـ",
            finalForm = "ـب",
            connectsAfter = true,
            exampleWord = "بَابٌ • كَتَبَ",
            note = LocalizedText("Connects on both sides. One dot always stays underneath.", "Yana haɗuwa ta gaba da baya. Ɗigo ɗaya koyaushe a ƙasa.", "يتصل بما قبله وما بعده وتبقى النقطة أسفل الحرف.")
        ),
        LetterConnectionExample(
            id = "conn_jim",
            letter = "ج",
            letterName = "Jim (جيم)",
            isolatedForm = "ج",
            initialForm = "جـ",
            medialForm = "ـجـ",
            finalForm = "ـج",
            connectsAfter = true,
            exampleWord = "جَمَلٌ • سَجَدَ",
            note = LocalizedText("Tail opens flat when initial or medial, and curves back at the end.", "Yana buɗewa a farko ko tsakiya, ya lanƙwasa a ƙarshe.", "ينبسط في أول ووسط الكلمة ويعود ذيله في آخرها.")
        ),
        LetterConnectionExample(
            id = "conn_sin",
            letter = "س",
            letterName = "Sin (سين)",
            isolatedForm = "س",
            initialForm = "سـ",
            medialForm = "ـسـ",
            finalForm = "ـس",
            connectsAfter = true,
            exampleWord = "سَمِعَ • مَسْجِدٌ",
            note = LocalizedText("Three small teeth remain visible in all positions.", "Ƙananan haƙoransa guda uku suna bayyana a ko'ina.", "تبقى أسنانه الثلاث واضحة في جميع المواضع.")
        ),
        LetterConnectionExample(
            id = "conn_ayn",
            letter = "ع",
            letterName = "Ayn (عين)",
            isolatedForm = "ع",
            initialForm = "عـ",
            medialForm = "ـعـ",
            finalForm = "ـع",
            connectsAfter = true,
            exampleWord = "عَلِمَ • سَمِعَ",
            note = LocalizedText("Notice how the head closes into a small triangle when medial or final.", "Ka lura yadda kansa ke rufe a tsakiya da ƙarshe.", "يُطمس رأسه في وسط الكلمة وآخرها متصلًا.")
        ),
        LetterConnectionExample(
            id = "conn_mim",
            letter = "م",
            letterName = "Mim (ميم)",
            isolatedForm = "م",
            initialForm = "مـ",
            medialForm = "ـمـ",
            finalForm = "ـم",
            connectsAfter = true,
            exampleWord = "مَلِكٌ • رَحِيمٌ",
            note = LocalizedText("Small loop connects smoothly on the baseline.", "Ƙaramin zobe yana haɗuwa a kan layi.", "حلقة صغيرة تتصل بسلاسة على السطر.")
        ),
        LetterConnectionExample(
            id = "conn_alif",
            letter = "ا",
            letterName = "Alif (ألف) — Non-Connecting After",
            isolatedForm = "ا",
            initialForm = "ا",
            medialForm = "ـا",
            finalForm = "ـا",
            connectsAfter = false,
            exampleWord = "أَحَدٌ • كِتَابٌ",
            note = LocalizedText("Non-connector after: Alif (with د ذ ر ز و) connects to the letter before it, never the letter after.", "Ba ya haɗuwa da harafin bayansa (kamar ا د ذ ر ز و).", "حرف لا يتصل بما بعده، ومثله: د ذ ر ز و.")
        ),
        LetterConnectionExample(
            id = "conn_ra",
            letter = "ر",
            letterName = "Ra (راء) — Non-Connecting After",
            isolatedForm = "ر",
            initialForm = "ر",
            medialForm = "ـر",
            finalForm = "ـر",
            connectsAfter = false,
            exampleWord = "رَبِّ • صِرَاطَ",
            note = LocalizedText("Connects only from the right; leaves a natural visual break before the next letter.", "Yana haɗuwa ta dama kaɗai, yana barin sarari gaban harafi na gaba.", "يتصل بما قبله فقط ولا يتصل بما بعده.")
        ),
        LetterConnectionExample(
            id = "conn_ha_end",
            letter = "ه",
            letterName = "Ha (هاء)",
            isolatedForm = "ه",
            initialForm = "هـ",
            medialForm = "ـهـ",
            finalForm = "ـه",
            connectsAfter = true,
            exampleWord = "هُوَ • لَهُ",
            note = LocalizedText("Has distinctive shapes in initial, medial, and final positions.", "Yana da siffofi daban-daban a farko da tsakiya da ƙarshe.", "تختلف رسمته بوضوح بين أول ووسط وآخر الكلمة.")
        )
    )

    val harakatLessons: List<HarakatLesson> = listOf(
        HarakatLesson(
            id = "harakat_fatha",
            symbol = "ـَ",
            arabicName = "الْفَتْحَةُ",
            title = LocalizedText("Fatha (Short 'a' above)", "Fatha (Sautin 'a' a sama)", "الفتحة"),
            explanation = LocalizedText("A short diagonal stroke above a letter. Open the mouth slightly for a crisp short 'a' sound (1 count).", "Ƙaramin layi a saman harafi. A buɗe baki kaɗan don sautin 'a'.", "شرطة مائلة فوق الحرف تُنطق بفتح الفم قليلًا."),
            examples = listOf(
                HarakatExample("بَ", "ba", LocalizedText("Short 'ba'", "'ba' guntuwa", "باء مفتوحة")),
                HarakatExample("تَ", "ta", LocalizedText("Short 'ta'", "'ta' guntuwa", "تاء مفتوحة")),
                HarakatExample("كَتَبَ", "ka-ta-ba", LocalizedText("Three Fathas in sequence", "Fatha uku a jere", "ثلاث فتحات متتالية"))
            )
        ),
        HarakatLesson(
            id = "harakat_kasra",
            symbol = "ـِ",
            arabicName = "الْكَسْرَةُ",
            title = LocalizedText("Kasra (Short 'i' below)", "Kasra (Sautin 'i' a ƙasa)", "الكسرة"),
            explanation = LocalizedText("A short diagonal stroke beneath a letter. Lower the jaw slightly for a clear short 'i' sound.", "Ƙaramin layi a ƙasan harafi don sautin 'i' guntuwa.", "شرطة مائلة تحت الحرف تُنطق بخفض الفك السفلي."),
            examples = listOf(
                HarakatExample("بِ", "bi", LocalizedText("Short 'bi'", "'bi' guntuwa", "باء مكسورة")),
                HarakatExample("مِ", "mi", LocalizedText("Short 'mi'", "'mi' guntuwa", "ميم مكسورة")),
                HarakatExample("سَمِعَ", "sa-mi-'a", LocalizedText("Fatha + Kasra + Fatha", "Fatha + Kasra + Fatha", "فتح وكسر وفتح"))
            )
        ),
        HarakatLesson(
            id = "harakat_damma",
            symbol = "ـُ",
            arabicName = "الضَّمَّةُ",
            title = LocalizedText("Damma (Short 'u' above)", "Damma (Sautin 'u' a sama)", "الضمة"),
            explanation = LocalizedText("A small curl above a letter. Round both lips gently for a short 'u' sound.", "Ƙaramar alama mai zagaye a sama; a zagaye lebba don sautin 'u'.", "واو صغيرة فوق الحرف تُنطق بضم الشفتين."),
            examples = listOf(
                HarakatExample("بُ", "bu", LocalizedText("Short 'bu'", "'bu' guntuwa", "باء مضمومة")),
                HarakatExample("قُلْ", "qul", LocalizedText("Damma followed by Sukun", "Damma sannan Sukun", "ضمة يتبعها سكون")),
                HarakatExample("كُتُبُ", "ku-tu-bu", LocalizedText("Three Dammas in sequence", "Damma uku a jere", "ثلاث ضمات متتالية"))
            )
        ),
        HarakatLesson(
            id = "harakat_sukun",
            symbol = "ـْ",
            arabicName = "السُّكُونُ",
            title = LocalizedText("Sukun (Vowelless Consonant)", "Sukun (Harafi marar wasali)", "السكون"),
            explanation = LocalizedText("Indicates the letter has no vowel and rests smoothly against the preceding vowel.", "Yana nuna harafi ba shi da wasali sai a tsaya a kansa.", "علامة تدل على خلو الحرف من الحركة والوقوف عليه."),
            examples = listOf(
                HarakatExample("مِنْ", "min", LocalizedText("Kasra on Mim + Sukun on Nun", "Kasra da Sukun", "كسر فسكون")),
                HarakatExample("بِسْمِ", "bis-mi", LocalizedText("Sukun connects 'b' and 's'", "Sukun ya haɗa 'b' da 's'", "باء مكسورة فسين ساكنة")),
                HarakatExample("لَمْ", "lam", LocalizedText("Fatha + Sukun on Mim", "Fatha da Sukun", "فتح فسكون"))
            )
        ),
        HarakatLesson(
            id = "harakat_shadda",
            symbol = "ـّ",
            arabicName = "الشَّدَّةُ",
            title = LocalizedText("Shadda (Doubled Letter)", "Shadda (Ninka Harafi)", "الشدة"),
            explanation = LocalizedText("Doubles the consonant: the first is held with Sukun, and the second moves with the accompanying vowel.", "Yana ninka harafi sau biyu: na farko da tsayawa, na biyu da motsi.", "تدل على حرفين متماثلين: أولهما ساكن والثاني متحرك."),
            examples = listOf(
                HarakatExample("رَبِّ", "rab-bi", LocalizedText("Double 'b' with Kasra", "Ninkakken 'b' da Kasra", "باء مشددة مكسورة")),
                HarakatExample("إِيَّا", "iy-yaa", LocalizedText("Double 'y' with Fatha + Alif", "Ninkakken 'y' da Fatha", "ياء مشددة مفتوحة")),
                HarakatExample("الصَّمَدُ", "as-sa-ma-du", LocalizedText("Shadda on Sad", "Shadda a kan Sad", "صاد مشددة"))
            )
        ),
        HarakatLesson(
            id = "harakat_tanween",
            symbol = "ـً ـٍ ـٌ",
            arabicName = "التَّنْوِينُ",
            title = LocalizedText("Tanween (Double Vowels)", "Tanween (Wasula biyu: -an, -in, -un)", "التنوين"),
            explanation = LocalizedText("Doubled Fatha (-an), Kasra (-in), or Damma (-un) at the end of a noun, adding a clear 'n' sound when continuing.", "Ninkakken wasali a ƙarshen suna yana ƙara sautin 'n'.", "فتحتان أو كسرتان أو ضمتان في آخر الاسم تُنطق نونًا ساكنة."),
            examples = listOf(
                HarakatExample("كُفُوًا", "ku-fu-wan", LocalizedText("Fathatan (-an)", "Fathatan (-an)", "تنوين فتح")),
                HarakatExample("غَاسِقٍ", "ghaa-si-qin", LocalizedText("Kasratan (-in)", "Kasratan (-in)", "تنوين كسر")),
                HarakatExample("أَحَدٌ", "a-ha-dun", LocalizedText("Dammatan (-un)", "Dammatan (-un)", "تنوين ضم"))
            )
        )
    )

    val readingExercises: List<ReadingExercise> = listOf(
        ReadingExercise(
            id = "read_ex_1",
            levelLabel = LocalizedText("Step 1 • Joined Fatha Words", "Mataki 1 • Kalmomi da Fatha", "الخطوة ١ • كلمات بالفتحة"),
            arabicPhrase = "كَتَبَ • قَرَأَ • سَأَلَ",
            syllableBreakdown = "كَـ + تَـ + بَ  |  قَـ + رَ + أَ  |  سَـ + أَ + لَ",
            transliteration = "ka-ta-ba • qa-ra-a • sa-a-la",
            explanation = LocalizedText("Read each short Fatha evenly without stretching any vowel.", "Karanta kowace Fatha daidai ba tare da ja ba.", "اقرأ كل فتحة بزمن قصير متساوٍ دون إطالة."),
            isVerifiedQuranicPhrase = false
        ),
        ReadingExercise(
            id = "read_ex_2",
            levelLabel = LocalizedText("Step 2 • Mixed Harakat", "Mataki 2 • Haɗaɗɗun Wasula", "الخطوة ٢ • حركات متنوعة"),
            arabicPhrase = "عَلِمَ • سَمِعَ • خُلِقَ",
            syllableBreakdown = "عَـ + لِـ + مَ  |  سَـ + مِـ + عَ  |  خُـ + لِـ + قَ",
            transliteration = "'a-li-ma • sa-mi-'a • khu-li-qa",
            explanation = LocalizedText("Pay attention to switching smoothly between Fatha, Kasra, and Damma.", "Lura da sauyawa tsakanin Fatha, Kasra, da Damma.", "انتبه للانتقال الواضح بين الفتحة والكسرة والضمة."),
            isVerifiedQuranicPhrase = false
        ),
        ReadingExercise(
            id = "read_ex_3",
            levelLabel = LocalizedText("Step 3 • Sukun & Shadda", "Mataki 3 • Sukun da Shadda", "الخطوة ٣ • السكون والشدة"),
            arabicPhrase = "بِسْمِ • قُلْ • رَبِّ",
            syllableBreakdown = "بِسْـ + مِ  |  قُلْ  |  رَبْـ + بِ",
            transliteration = "bis-mi • qul • rab-bi",
            explanation = LocalizedText("Pause gently on Sukun and hold the doubled consonant clearly on Shadda.", "Tsaya a Sukun kuma ka ninka harafin Shadda a fili.", "أظهر السكون واضحًا وشدد الحرف المشدد بلطف."),
            isVerifiedQuranicPhrase = false
        ),
        ReadingExercise(
            id = "read_ex_4",
            levelLabel = LocalizedText("Step 4 • Verified Qur'anic Phrase (Al-Fatihah 1:1)", "Mataki 4 • Jimlar Alkur'ani Tabbattaciya (Al-Fatihah 1:1)", "الخطوة ٤ • جملة قرآنية موثقة (الفاتحة ١)"),
            arabicPhrase = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            syllableBreakdown = "بِسْـمِ  |  اللَّـهِ  |  الرَّحْـمَٰـنِ  |  الرَّحِـيـمِ",
            transliteration = "Bismi Allahi ar-Rahmani ar-Rahim",
            explanation = LocalizedText("Authentic opening verse of the Qur'an. Observe the Lam Shamsiyyah in Ar-Rahman and Ar-Rahim.", "Ayar farko tabbatacciya ta Alkur'ani. Lura da Lam Shamsiyyah.", "الآية الأولى من الفاتحة؛ انتبه للام الشمسية في الرحمن والرحيم."),
            isVerifiedQuranicPhrase = true
        ),
        ReadingExercise(
            id = "read_ex_5",
            levelLabel = LocalizedText("Step 5 • Verified Qur'anic Verse (Al-Ikhlas 112:1)", "Mataki 5 • Ayar Alkur'ani Tabbattaciya (Al-Ikhlas 112:1)", "الخطوة ٥ • آية قرآنية موثقة (الإخلاص ١)"),
            arabicPhrase = "قُلْ هُوَ اللَّهُ أَحَدٌ",
            syllableBreakdown = "قُلْ  |  هُـوَ  |  اللَّـهُ  |  أَحَـدٌ",
            transliteration = "Qul Huwa Allahu Ahad",
            explanation = LocalizedText("Notice the clear Qaf with Damma, Sukun on Lam, heavy Lam in the Divine Name, and Dammatan at the end.", "Lura da Qaf da Damma, Sukun a Lam, da Tanween a ƙarshe.", "انتبه للقاف المضمومة وسكون اللام والتفخيم في لفظ الجلالة والتنوين."),
            isVerifiedQuranicPhrase = true
        )
    )
}
