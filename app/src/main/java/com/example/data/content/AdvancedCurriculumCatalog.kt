package com.example.data.content

import com.example.core.model.LocalizedText
import com.example.core.model.MakhrajZone
import com.example.core.model.TajweedLesson

object AdvancedCurriculumCatalog {

    private val catNun = LocalizedText("Nun Sakinah & Tanween", "Nun Sakinah da Tanween", "أحكام النون الساكنة والتنوين")
    private val catMim = LocalizedText("Mim Sakinah", "Mim Sakinah", "أحكام الميم الساكنة")
    private val catQalqalah = LocalizedText("Qalqalah & Echo", "Qalqalah", "القلقلة")
    private val catMadd = LocalizedText("Madd (Elongation)", "Madd (Ja)", "أحكام المد")
    private val catLam = LocalizedText("Lam Rules", "Dokokin Lam", "اللامات السواكن")

    val tajweedLessons: List<TajweedLesson> = listOf(
        TajweedLesson(
            id = "taj_izhar",
            category = catNun,
            title = LocalizedText("1. Izhar Halqi (Clear Pronunciation)", "1. Izhar Halqi (Furtawa a Fili)", "١. الإظهار الحلقي"),
            summary = LocalizedText(
                "Pronounce Nun Sakinah or Tanween clearly without extra nasalization before the 6 throat letters.",
                "Furtawa Nun Sakinah ko Tanween a fili ba tare da gunna mai tsawo ba kafin haruffan maƙogwaro 6.",
                "نطق النون الساكنة أو التنوين بوضوح من غير غنة زائدة عند حروف الحلق الستة."
            ),
            ruleDetails = LocalizedText(
                "When نْ or Tanween is followed by ء هـ ع ح غ خ, keep the tongue tip firmly on the Nun makhraj briefly and move cleanly to the throat letter.",
                "Idan نْ ko Tanween ya haɗu da ء هـ ع ح غ خ, a furta Nun a sarari sannan a wuce zuwa harafin maƙogwaro.",
                "إذا جاء بعد النون الساكنة أو التنوين أحد حروف الحلق الستة (ء هـ ع ح غ خ) وجب الإظهار."
            ),
            arabicExample = "مِنْ شَرِّ... ← لا!   مِثالٌ: حَاسِدٍ إِذَا (Al-Falaq 113:5)",
            exampleReference = "Al-Falaq 113:5 — حَاسِدٍ إِذَا",
            keyLetters = listOf("ء", "هـ", "ع", "ح", "غ", "خ")
        ),
        TajweedLesson(
            id = "taj_idgham",
            category = catNun,
            title = LocalizedText("2. Idgham (Merging)", "2. Idgham (Haɗewa)", "٢. الإدغام"),
            summary = LocalizedText(
                "Merge Nun Sakinah or Tanween into the following letter from ي ر م ل و ن.",
                "Haɗa Nun Sakinah ko Tanween cikin harafi na gaba daga ي ر م ل و ن.",
                "إدخال النون الساكنة أو التنوين في أحد حروف (يرملون)."
            ),
            ruleDetails = LocalizedText(
                "With Ghunnah (2 counts nasalization) for ي ن م و; without Ghunnah (complete merging) for ل and ر.",
                "Tare da Gunna (tsawon haruffa 2) ga ي ن م و; ba tare da Gunna ba ga ل da ر.",
                "إدغام بغنة (حركتان) مع (ينمو)، وإدغام بغير غنة مع (ل، ر)."
            ),
            arabicExample = "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ (Al-Ikhlas 112:4)",
            exampleReference = "Al-Ikhlas 112:4 — يَكُن لَّهُ (Idgham without Ghunnah)",
            keyLetters = listOf("ي", "ر", "م", "ل", "و", "ن")
        ),
        TajweedLesson(
            id = "taj_iqlab",
            category = catNun,
            title = LocalizedText("3. Iqlab (Conversion to Mim)", "3. Iqlab (Juyawa zuwa Mim)", "٣. الإقلاب"),
            summary = LocalizedText(
                "Convert Nun Sakinah or Tanween into a light hidden Mim with Ghunnah before the letter Ba (ب).",
                "Sauya Nun Sakinah ko Tanween zuwa Mim mai laushi tare da Gunna kafin harafin Ba (ب).",
                "قلب النون الساكنة أو التنوين ميمًا مخفاة بغنة عند حرف الباء."
            ),
            ruleDetails = LocalizedText(
                "Touch the lips gently without pressing tightly while holding a 2-count nasal Ghunnah before releasing Ba.",
                "Haɗa lebba a hankali ba tare da matsewa ba tare da Gunna na tsawon haruffa 2 kafin sakin Ba.",
                "تنطبق الشفتان برفق مع غنة بمقدار حركتين قبل النطق بالباء."
            ),
            arabicExample = "مِنْ بَعْدِ • سَمِيعٌ بَصِيرٌ",
            exampleReference = "Standard Tajweed Pattern — نْ / تنوين + ب",
            keyLetters = listOf("ب")
        ),
        TajweedLesson(
            id = "taj_ikhfa",
            category = catNun,
            title = LocalizedText("4. Ikhfa Haqiqi (Concealment)", "4. Ikhfa Haqiqi (Boyewa)", "٤. الإخفاء الحقيقي"),
            summary = LocalizedText(
                "Conceal Nun Sakinah or Tanween between clear pronunciation and merging with 2 counts of Ghunnah before the remaining 15 letters.",
                "Boye Nun Sakinah ko Tanween tsakanin Izhar da Idgham tare da Gunna kafin sauran haruffa 15.",
                "النطق بالنون الساكنة أو التنوين بصفة بين الإظهار والإدغام مع بقاء الغنة بمقدار حركتين."
            ),
            ruleDetails = LocalizedText(
                "Keep the tongue hovering near the next letter's makhraj (never touching the Nun makhraj) while maintaining nasal Ghunnah.",
                "Ajiye harshe kusa da makhrajin harafi na gaba yayin da ake riƙe sautin hanci (Gunna).",
                "يبقى اللسان مهيئًا لمخرج الحرف التالي مع إخراج الغنة من الخيشوم."
            ),
            arabicExample = "مِن شَرِّ مَا خَلَقَ (Al-Falaq 113:2)",
            exampleReference = "Al-Falaq 113:2 — مِنْ شَرِّ",
            keyLetters = listOf("ص", "ذ", "ث", "ك", "ج", "ش", "ق", "س", "د", "ط", "ز", "ف", "ت", "ض", "ظ")
        ),
        TajweedLesson(
            id = "taj_mim",
            category = catMim,
            title = LocalizedText("5. Mim Sakinah Rules (مْ)", "5. Dokokin Mim Sakinah (مْ)", "٥. أحكام الميم الساكنة"),
            summary = LocalizedText(
                "Three rules govern مْ: Ikhfa Shafawi before ب, Idgham Shafawi before م, and Izhar Shafawi before all other letters.",
                "Dokoki uku ga مْ: Ikhfa Shafawi kafin ب, Idgham Shafawi kafin م, da Izhar Shafawi ga sauran haruffa.",
                "للميم الساكنة ثلاثة أحكام: الإخفاء الشفوي عند الباء، الإدغام الشفوي عند الميم، والإظهار الشفوي عند الباقي."
            ),
            ruleDetails = LocalizedText(
                "In Izhar Shafawi (especially before و and ف), pronounce Mim clearly with closed lips so it does not disappear.",
                "A Izhar Shafawi (musamman kafin و da ف), a rufe lebba a furta Mim a fili.",
                "احذر أن تختفي الميم الساكنة عند الواو والفاء، وأظهرها بوضوح."
            ),
            arabicExample = "لَمْ يَلِدْ وَلَمْ يُولَدْ (Al-Ikhlas 112:3)",
            exampleReference = "Al-Ikhlas 112:3 — لَمْ يَلِدْ (Izhar Shafawi)",
            keyLetters = listOf("ب", "م")
        ),
        TajweedLesson(
            id = "taj_qalqalah",
            category = catQalqalah,
            title = LocalizedText("6. Qalqalah (Echoing Release)", "6. Qalqalah (Maimaita Sauti)", "٦. القلقلة"),
            summary = LocalizedText(
                "A crisp, natural echoing release when any of the 5 letters ق ط ب ج د carries Sukun.",
                "Sakin sauti mai amo idan ɗaya daga cikin haruffan ق ط ب ج د yana da Sukun.",
                "اضطراب المخرج عند النطق بأحد حروف (قطب جد) الساكنة حتى يُسمع له نبرة قوية."
            ),
            ruleDetails = LocalizedText(
                "Minor Qalqalah occurs mid-word or mid-verse; Major Qalqalah occurs when stopping on the letter at the end of a verse.",
                "Ƙaramar Qalqalah a tsakiyar kalma; Babbar Qalqalah lokacin tsayawa a ƙarshen aya.",
                "تكون صغرى في وسط الكلمة أو الكلام، وكبرى عند الوقف على الحرف المقلقل."
            ),
            arabicExample = "لَمْ يَلِدْ وَلَمْ يُولَدْ • قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
            exampleReference = "Al-Ikhlas 112:3 & Al-Falaq 113:1",
            keyLetters = listOf("ق", "ط", "ب", "ج", "د")
        ),
        TajweedLesson(
            id = "taj_madd",
            category = catMadd,
            title = LocalizedText("7. Madd Tabi'i (Natural Elongation)", "7. Madd Tabi'i (Jan Sauti na Asali)", "٧. المد الطبيعي"),
            summary = LocalizedText(
                "Hold a natural vowel elongation for 2 counts when Fatha meets ا, Kasra meets يْ, or Damma meets وْ with no Hamza or Sukun after.",
                "A ja sauti na tsawon haruffa 2 idan Fatha ta haɗu da ا, Kasra da يْ, ko Damma da وْ.",
                "إطالة الصوت بمقدار حركتين بأحرف المد الثلاثة (ا، و، ي) دون همز أو سكون بعدها."
            ),
            ruleDetails = LocalizedText(
                "Keep the elongation steady and smooth (2 vowel counts), avoiding shortening it or stretching it excessively.",
                "A riƙe jan a daidai (haruffa 2), ba tare da gajartawa ko wuce gona da iri ba.",
                "يُحافظ على زمن الحركتين باعتدال دون نقص أو زيادة."
            ),
            arabicExample = "مَالِكِ يَوْمِ الدِّينِ • يُوسْوِسُ فِي صُدُورِ النَّاسِ",
            exampleReference = "Al-Fatihah 1:4 & An-Nas 114:5",
            keyLetters = listOf("ا", "و", "ي")
        ),
        TajweedLesson(
            id = "taj_lam",
            category = catLam,
            title = LocalizedText("8. Lam Shamsiyyah & Lam Qamariyyah", "8. Lam Shamsiyyah da Qamariyyah", "٨. اللام الشمسية والقمرية"),
            summary = LocalizedText(
                "In 'Al-', Lam is pronounced clearly before Moon letters (الْقَمَرِيَّة) and merged into Sun letters (الشَّمْسِيَّة).",
                "A cikin 'Al-', ana furta Lam a fili kafin haruffan Wata, ana haɗa ta cikin haruffan Rana.",
                "تُظهر لام التعريف عند الحروف القمرية (ابغ حجك وخف عقيمه)، وتُدغم في الحروف الشمسية."
            ),
            ruleDetails = LocalizedText(
                "Example of Qamariyyah: الْحَمْدُ (Lam carries Sukun). Example of Shamsiyyah: النَّاسِ / الرَّحِيمِ (next letter carries Shadda).",
                "Misalin Qamariyyah: الْحَمْدُ. Misalin Shamsiyyah: النَّاسِ / الرَّحِيمِ.",
                "القمرية عليها سكون مثل: الْحَمْدُ، والشمسية خالية من السكون وبعدها شدة مثل: النَّاسِ."
            ),
            arabicExample = "الْحَمْدُ لِلَّهِ • الرَّحْمَٰنِ الرَّحِيمِ • النَّاسِ",
            exampleReference = "Al-Fatihah 1:1-2 & An-Nas 114:1",
            keyLetters = listOf("ل")
        )
    )

    val makharijZones: List<MakhrajZone> = listOf(
        MakhrajZone(
            id = "makhraj_jawf",
            arabicName = "الْجَوْفُ",
            title = LocalizedText("1. Al-Jawf (Oral & Throat Cavity)", "1. Al-Jawf (Sararin Baki da Maƙogwaro)", "١. الجوف"),
            anatomicalDescription = LocalizedText(
                "The empty open space through the throat and mouth. Produces the three natural Madd (elongation) letters.",
                "Sararin cikin baki da maƙogwaro. Daga nan haruffan jan sauti guda uku suke fita.",
                "الخلاء الممتد داخل الحلق والفم، وتخرج منه حروف المد الثلاثة."
            ),
            letters = listOf("ا", "و (مَدّ)", "ي (مَدّ)"),
            sifatNotes = LocalizedText(
                "Qualities: Openness (Infitah) and continuous airflow without obstruction.",
                "Siffofi: Saki da gudanar sauti ba tare da toshewa ba.",
                "تتميز بالامتداد الصوتي وعدم الانحباس."
            )
        ),
        MakhrajZone(
            id = "makhraj_halq",
            arabicName = "الْحَلْقُ",
            title = LocalizedText("2. Al-Halq (The Throat)", "2. Al-Halq (Maƙogwaro)", "٢. الحلق"),
            anatomicalDescription = LocalizedText(
                "Divided into three points: Deepest throat (ء هـ), Middle throat (ع ح), and Nearest/Upper throat (غ خ).",
                "Ya kasu kashi uku: Ƙasan maƙogwaro (ء هـ), Tsakiya (ع ح), da Sama (غ خ).",
                "ينقسم إلى ثلاثة مخارج: أقصى الحلق (ء هـ)، وسطه (ع ح)، وأدناه (غ خ)."
            ),
            letters = listOf("ء", "هـ", "ع", "ح", "غ", "خ"),
            sifatNotes = LocalizedText(
                "Note: غ and خ carry Tafkhim (heaviness), while ع ح ء هـ remain light (Tarqiq).",
                "Lura: غ da خ suna da kauri (Tafkhim), sauran suna da sauƙi (Tarqiq).",
                "تنبيه: الغين والخاء مفخمتان، وبقية حروف الحلق مرققة."
            )
        ),
        MakhrajZone(
            id = "makhraj_lisan",
            arabicName = "اللِّسَانُ",
            title = LocalizedText("3. Al-Lisan (The Tongue)", "3. Al-Lisan (Harshe)", "٣. اللسان"),
            anatomicalDescription = LocalizedText(
                "The richest articulation region containing 10 specific points across the root, middle, side edges, and tip of the tongue.",
                "Babban yanki mai wuraren furta haruffa 10 daga tushe, tsakiya, gefe, da kan harshe.",
                "أكبر مناطق المخارج ويضم عشرة مخارج فرعية لثمانية عشر حرفًا."
            ),
            letters = listOf("ق", "ك", "ج", "ش", "ي", "ض", "ل", "ن", "ر", "ط", "د", "ت", "ص", "ز", "س", "ظ", "ذ", "ث"),
            sifatNotes = LocalizedText(
                "Key Sifat here include Isti'la (elevation for ق ص ض ط ظ) and Safir (whistling for ص ز س).",
                "Muhimman siffofi sun haɗa da Isti'la (ɗaga bayan harshe) da Safir (fito).",
                "من أبرز الصفات هنا: الاستعلاء في (ق ص ض ط ظ) والصفير في (ص ز س)."
            )
        ),
        MakhrajZone(
            id = "makhraj_shafatan",
            arabicName = "الشَّفَتَانِ",
            title = LocalizedText("4. Ash-Shafatan (The Two Lips)", "4. Ash-Shafatan (Lebba Biyu)", "٤. الشفتان"),
            anatomicalDescription = LocalizedText(
                "Includes inner lower lip against upper teeth (ف) and both lips together (ب م و).",
                "Ya haɗa da leɓen ƙasa da haƙoran sama (ف) da lebba biyu tare (ب م و).",
                "يشمل بطن الشفة السفلى مع الثنايا العليا (ف)، والشفتين معًا (ب م و)."
            ),
            letters = listOf("ف", "ب", "م", "و"),
            sifatNotes = LocalizedText(
                "Note: Keep lips relaxed in Mim and Ba; round lips forward cleanly for non-Madd Waw.",
                "Lura: A zagaye lebba sosai don Waw mai motsi.",
                "تُضم الشفتان للواو غير المدية وتنطبقان للباء والميم."
            )
        ),
        MakhrajZone(
            id = "makhraj_khayshum",
            arabicName = "الْخَيْشُومُ",
            title = LocalizedText("5. Al-Khayshum (Nasal Passage)", "5. Al-Khayshum (Hanyar Hanci)", "٥. الخيشوم"),
            anatomicalDescription = LocalizedText(
                "The upper nasal cavity responsible for Ghunnah — the warm nasal resonance accompanying Nun and Mim.",
                "Sararin cikin hanci inda sautin Gunna yake fitowa tare da Nun da Mim.",
                "أعلى الأنف، وهو مخرج الغنة المصاحبة للنون والميم."
            ),
            letters = listOf("غُنَّةُ النُّونِ", "غُنَّةُ الْمِيمِ"),
            sifatNotes = LocalizedText(
                "Strongest when Nun or Mim carries Shadda (نّ / مّ), such as in السورة النَّاسِ.",
                "Ya fi ƙarfi idan Nun ko Mim tana da Shadda kamar النَّاسِ.",
                "تكون الغنة أكمل ما تكون في النون والميم المشددتين مثل: النَّاسِ."
            )
        )
    )
}
