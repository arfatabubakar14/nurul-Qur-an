package com.example.core.i18n

import com.example.core.model.AppLanguage
import com.example.core.model.LearnerLevel
import com.example.core.model.LocalizedText

object AppStrings {
    val appTitle = LocalizedText("Nurul Quran", "Nurul Quran", "نور القرآن")
    val stage1Badge = LocalizedText(
        "Stage 1 Foundation • Hafs 'an Asim",
        "Mataki na 1 • Hafs 'an Asim",
        "المرحلة الأولى • حفص عن عاصم"
    )

    // Navigation & Shell
    val navHome = LocalizedText("Home", "Gida", "الرئيسية")
    val navLearn = LocalizedText("Learn", "Koyo", "التعلّم")
    val navQuran = LocalizedText("Qur'an", "Alkur'ani", "القرآن")
    val navPractice = LocalizedText("Practice", "Gwaji", "التلاوة")
    val navProgress = LocalizedText("Progress", "Ci Gaba", "التقدّم")
    val navDownloads = LocalizedText("Offline", "Ajiya", "التنزيلات")
    val navSettings = LocalizedText("Settings", "Saiti", "الإعدادات")

    // Welcome & Onboarding
    val welcomeHeadline = LocalizedText(
        "Learn the Qur'an with Clarity, Accuracy & Peace",
        "Koyi Karatun Alkur'ani cikin Tsabta, Daidaito da Natsuwa",
        "تعلّم القرآن الكريم بوضوح وإتقان وطمأنينة"
    )
    val welcomeSubtitle = LocalizedText(
        "A structured learning companion for children and adults — from your very first Arabic letter to confident Tajweed.",
        "Jagoran koyo mai tsari ga yara da manya — tun daga harafin Larabci na farko har zuwa kyakkyawan Tajwid.",
        "رفيق تعلّم متدرّج للصغار والكبار — من الحرف العربي الأول إلى إتقان التلاوة والتجويد."
    )
    val chooseLanguageTitle = LocalizedText("Choose Your Language", "Zaɓi Harshenka", "اختر لغتك")
    val chooseLevelTitle = LocalizedText("Your Current Level", "Matsayinka na Yanzu", "مستواك الحالي")
    val getStarted = LocalizedText("Continue", "Ci Gaba", "متابعة")
    val accuracyPromise = LocalizedText(
        "Accuracy First: Stage 1 uses only verified Uthmani Qur'anic texts (Hafs 'an Asim intended standard) and never invents verses or fake recitation feedback.",
        "Gaskiya da Daidaito: Mataki na 1 yana amfani da tabbatattun ayoyin Alkur'ani ne kawai kuma ba ya ƙirƙirar kuskuren karatu na ƙarya.",
        "الدقة أولًا: تعتمد المرحلة الأولى على نصوص قرآنية موثقة برواية حفص عن عاصم دون أي نصوص غير موثقة أو تقييم آلي وهمي."
    )

    fun levelLabel(level: LearnerLevel): LocalizedText = when (level) {
        LearnerLevel.COMPLETE_BEGINNER -> LocalizedText(
            "Complete Beginner (New to Arabic)",
            "Sabon Shiga (Ban iya Larabci ba)",
            "مبتدئ تمامًا (لا أقرأ العربية بعد)"
        )
        LearnerLevel.CAN_READ_NEEDS_IMPROVEMENT -> LocalizedText(
            "Can Read Arabic (Need Fluency)",
            "Ina Karantawa (Ina buƙatar gyara)",
            "أقرأ العربية وأحتاج للتحسين"
        )
        LearnerLevel.INTERMEDIATE -> LocalizedText(
            "Intermediate Learner",
            "Matsakaicin Matsayi",
            "متعلّم في المستوى المتوسط"
        )
        LearnerLevel.ADVANCED_TAJWEED -> LocalizedText(
            "Advanced (Tajweed & Makharij)",
            "Babban Matsayi (Tajwid da Makharij)",
            "متقدّم (التجويد والمخارج)"
        )
    }

    // Home Dashboard
    val greeting = LocalizedText("As-salamu 'alaykum", "Assalamu Alaikum", "السلام عليكم")
    val quickContinue = LocalizedText("Continue Your Path", "Ci Gaba da Karatunka", "تابع مسارك")
    val allModules = LocalizedText("Learning & Practice Modules", "Sassan Koyo da Gwaji", "أقسام التعلّم والتدريب")
    val pointsLabel = LocalizedText("Learning Points", "Maki", "النقاط")
    val streakLabel = LocalizedText("Day Streak", "Kwanaki a Jere", "أيام متتالية")
    val lessonsDoneLabel = LocalizedText("Lessons Done", "Darussa", "الدروس")

    // Module Cards
    val beginnerTitle = LocalizedText("Beginner Arabic", "Farkon Larabci", "أساسيات العربية")
    val beginnerDesc = LocalizedText(
        "28 letters, connections, Harakat & word reading",
        "Haruffa 28, haɗa haruffa, wasula da karatu",
        "الحروف، التوصيل، الحركات، وقراءة الكلمات"
    )
    val advancedTitle = LocalizedText("Tajweed & Makharij", "Tajwid da Makharij", "التجويد والمخارج")
    val advancedDesc = LocalizedText(
        "Nun/Mim rules, Qalqalah, Madd & articulation points",
        "Dokokin Nun/Mim, Qalqalah, Madd da Makharij",
        "أحكام النون والميم والمدود ومخارج الحروف"
    )
    val quranLibraryTitle = LocalizedText("Qur'an Library", "Ɗakin Alkur'ani", "مكتبة القرآن")
    val quranLibraryDesc = LocalizedText(
        "Verified Uthmani text separated from translations",
        "Rubutun Usmani tabbatacce daban da fassara",
        "النص العثماني الموثق مفصولًا عن الترجمات"
    )
    val recitationTitle = LocalizedText("Recitation Practice", "Gwajin Karatu", "التدرب على التلاوة")
    val recitationDesc = LocalizedText(
        "Record your voice & review locally (Hafs 'an Asim)",
        "Yi rikodin muryarka ka saurara a na'ura",
        "سجّل تلاوتك واستمع إليها محليًا"
    )
    val progressTitle = LocalizedText("My Progress", "Ci Gabana", "تقدّمي")
    val progressDesc = LocalizedText(
        "Milestones, history & local streak tracking",
        "Nasarori, tarihin karatu da kwanaki a jere",
        "الإنجازات، السجل، ومتابعة المواظبة"
    )
    val offlineTitle = LocalizedText("Offline Downloads", "Ajiyar Na'ura", "التنزيلات دون اتصال")
    val offlineDesc = LocalizedText(
        "Bundled lessons & Stage 2 verified packs",
        "Darussan na'ura da shirye-shiryen Mataki na 2",
        "الحزم المدمجة وحزم المرحلة الثانية"
    )

    // Beginner sub-screens
    val alphabetTitle = LocalizedText("Arabic Alphabet (28 Letters)", "Haruffan Larabci (28)", "الحروف العربية (٢٨ حرفًا)")
    val shapesTitle = LocalizedText("Letter Shapes & Connections", "Siffofin Haruffa da Haɗuwa", "أشكال الحروف واتصالها")
    val harakatTitle = LocalizedText("Harakat & Vowels", "Wasula (Harakat)", "الحركات والتنوين")
    val readingTitle = LocalizedText("Word & Sentence Reading", "Karanta Kalmomi da Jimloli", "تمارين القراءة")
    val markComplete = LocalizedText("Mark Complete (+10 pts)", "Cika Darasi (+10 maki)", "إتمام الدرس (+١٠ نقاط)")
    val completedBadge = LocalizedText("Completed", "An Kammala", "مكتمل")

    // Advanced sub-screens
    val tajweedTitle = LocalizedText("Tajweed Rules", "Dokokin Tajwid", "أحكام التجويد")
    val makharijTitle = LocalizedText("Makharij & Characteristics", "Makharij da Siffofin Haruffa", "مخارج الحروف وصفاتها")

    // Recitation Practice
    val selectSurah = LocalizedText("Select Surah", "Zaɓi Sura", "اختر السورة")
    val selectAyah = LocalizedText("Select Ayah", "Zaɓi Aya", "اختر الآية")
    val referenceAudioTitle = LocalizedText("Reference Audio Area", "Sautin Misali (Qari)", "التلاوة المرجعية")
    val referenceAudioNotBundled = LocalizedText(
        "Authorized Hafs 'an Asim reference audio is scheduled for Stage 2 Offline Downloads. No simulated audio is substituted.",
        "Sautin misali mai izini yana cikin shirye-shiryen Mataki na 2. Ba a sanya sautin jabu ba.",
        "التلاوة المرجعية المعتمدة مجدولة لحزم المرحلة الثانية. لا يتم استخدام صوت مصطنع."
    )
    val micPermissionNeeded = LocalizedText(
        "Microphone permission is required only when you choose to record your recitation.",
        "Ana buƙatar izinin makirufo ne kawai idan ka zaɓi yin rikodin karatunka.",
        "نحتاج إذن الميكروفون فقط عند رغبتك في تسجيل تلاوتك."
    )
    val startRecording = LocalizedText("Start Recording", "Fara Rikodin", "ابدأ التسجيل")
    val stopRecording = LocalizedText("Stop & Save", "Tsayar da Ajiye", "إيقاف وحفظ")
    val playMyRecording = LocalizedText("Play My Recording", "Saurari Rikodina", "تشغيل تسجيلي")
    val stopPlayback = LocalizedText("Stop Playback", "Tsayar da Sauti", "إيقاف التشغيل")
    val stage1AssessmentNotice = LocalizedText(
        "Stage 1 Honest Architecture: Your recitation is recorded and saved locally so you can listen and self-reflect. Automated pronunciation & Tajweed error detection is NOT simulated here and awaits Stage 2 teacher-validated models.",
        "Gaskiyar Mataki na 1: An adana karatunka a na'ura don ka saurara da kanka. Ba a yin binciken kuskuren Tajwid na ƙarya a wannan mataki.",
        "المرحلة الأولى: يتم حفظ تسجيلك محليًا للاستماع والمراجعة الذاتية فقط، ولا نقوم بمحاكاة أخطاء تجويد وهمية قبل تفعيل النظام المعتمد في المرحلة الثانية."
    )

    // Settings
    val readingComfort = LocalizedText("Arabic Reading Font Size", "Girman Rubutun Larabci", "حجم خط المصحف")
    val themeSelection = LocalizedText("Appearance Theme", "Yanayin Launi", "المظهر")
    val riwayahStandard = LocalizedText("Recitation Standard (Riwayah)", "Tsarin Karatu (Riwayah)", "الرواية المعتمدة")
    val translationsToggle = LocalizedText("Qur'an Translation Display", "Nuna Fassara a Alkur'ani", "عرض الترجمات")
    val resetOnboarding = LocalizedText("Revisit Welcome & Level Setup", "Sake Duba Shafin Farko", "إعادة فتح شاشة الترحيب")

    // Stage 2: Live Recitation Listening & Warning Settings
    val startRecitation = LocalizedText("Start Recitation", "Fara Karatu", "ابدأ التلاوة")
    val pauseRecitation = LocalizedText("Pause Listening", "Dakata", "إيقاف مؤقت")
    val resumeRecitation = LocalizedText("Resume Recitation", "Ci Gaba da Karatu", "متابعة التلاوة")
    val stopAndSaveRecitation = LocalizedText("Stop & Save", "Tsayar da Ajiye", "إيقاف وحفظ")
    val repeatHighlightedWord = LocalizedText("Repeat & Continue", "Maimaita Kalmar", "أعد الكلمة وتابع")
    val liveListeningActive = LocalizedText(
        "Live Listening & Recording Active",
        "Ana Sauraro da Rikodin Kai Tsaye",
        "الاستماع والتسجيل المباشر قيد التشغيل"
    )
    val livePausedAfterMistake = LocalizedText(
        "Paused after confirmed finding — repeat the highlighted word or resume.",
        "An dakata bayan gano kuskure — maimaita kalmar ko ka ci gaba.",
        "تم الإيقاف مؤقتًا عند الكلمة المحددة — أعد القراءة أو تابع."
    )
    val warningSettingsTitle = LocalizedText(
        "Recitation Warning & Audio",
        "Sautin Faɗakarwa na Karatu",
        "تنبيهات التلاوة والصوت"
    )
    val warningSoundLabel = LocalizedText(
        "Enable Gentle Warning Sound",
        "Kunna Sautin Faɗakarwa Mai Laushi",
        "تفعيل نغمة التنبيه اللطيفة"
    )
    val warningVolumeLabel = LocalizedText(
        "Warning Tone Volume",
        "Ƙarfin Sautin Faɗakarwa",
        "مستوى صوت التنبيه"
    )
    val testWarningTone = LocalizedText(
        "Test Warning Tone",
        "Gwada Sautin Faɗakarwa",
        "تجربة نغمة التنبيه"
    )
    val autoPauseLabel = LocalizedText(
        "Auto-Pause on Confirmed Mistake",
        "Dakata da Kansa idan aka Samu Kuskure",
        "إيقاف مؤقت تلقائي عند الخطأ المؤكد"
    )
    val liveAlignmentToggleLabel = LocalizedText(
        "Live Arabic Word Spotting (Device ASR)",
        "Gane Kalmomin Larabci Kai Tsaye",
        "مطابقة الكلمات العربية مباشرة"
    )
    val onlineProcessingConsentLabel = LocalizedText(
        "Allow Online Speech Service Processing",
        "Bada Izinin Aika Sauti zuwa Sabis na Intanet",
        "السماح بالمعالجة الصوتية عبر الإنترنت"
    )
    val privacyStorageNotice = LocalizedText(
        "Privacy: Recitation recordings are saved locally on your device only. Nothing is uploaded by Nurul Quran. If you enable online speech service processing, your device's system speech recognizer may send short audio segments online to transcribe words; no cloud Tajweed/AI model is active because Firebase AI Logic is unprovisioned.",
        "Sirri: Ana adana rikodin karatunka a cikin na'urarka kawai. Nurul Quran ba ta aika fayiloli ko'ina. Idan ka kunna sabis na magana na intanet, tsarin na'urar zai iya amfani da intanet don fassara kalmomi.",
        "الخصوصية: تُحفظ تسجيلاتك محليًا على جهازك فقط ولا يتم رفعها. عند تفعيل خدمة التعرّف الصوتي عبر الإنترنت قد يرسل نظام الجهاز مقاطع قصيرة للتعرّف على الكلمات."
    )

    fun commonBack(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Back"
        AppLanguage.HAUSA -> "Koma"
        AppLanguage.ARABIC -> "رجوع"
    }
}
