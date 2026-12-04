package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.model.AppLanguage
import com.example.core.model.ContentVerificationStatus
import com.example.core.model.Surah
import com.example.data.content.VerifiedQuranCatalog
import com.example.data.local.UserPreferences
import com.example.ui.components.ArabicScriptContainer
import com.example.ui.components.GoldAccentBadge
import com.example.ui.components.HonestNoticeCard
import com.example.ui.components.NurulTopBar
import com.example.ui.theme.displayArabicStyle
import com.example.ui.theme.quranicArabicStyle

@Composable
fun QuranLibraryScreen(
    preferences: UserPreferences,
    onBack: (() -> Unit)?,
    onPracticeSurahAyah: (Int, Int) -> Unit,
    onOpenOfflineDownloads: () -> Unit
) {
    val lang = preferences.language
    var openedSurah by remember { mutableStateOf<Surah?>(null) }

    if (openedSurah != null) {
        SurahReaderView(
            surah = openedSurah!!,
            preferences = preferences,
            onBack = { openedSurah = null },
            onPracticeAyah = { ayahNum ->
                onPracticeSurahAyah(openedSurah!!.number, ayahNum)
            },
            onOpenOfflineDownloads = onOpenOfflineDownloads
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.quranLibraryTitle.forLanguage(lang),
            language = lang,
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier.widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GoldAccentBadge(
                        text = "${preferences.preferredRiwayah.englishTitle} • ${preferences.preferredRiwayah.arabicTitle}"
                    )
                    HonestNoticeCard(
                        title = when (lang) {
                            AppLanguage.ENGLISH -> "Verified Text & Translation Separation"
                            AppLanguage.HAUSA -> "Tabbataccen Rubutu da Fassara a Ware"
                            AppLanguage.ARABIC -> "فصل النص القرآني الموثق عن الترجمات"
                        },
                        body = when (lang) {
                            AppLanguage.ENGLISH -> "Stage 1 bundles verified Uthmani texts for Al-Fatihah, Al-Ikhlas, Al-Falaq, and An-Nas. Additional Surahs are clearly marked as Stage 2 download entries."
                            AppLanguage.HAUSA -> "Mataki na 1 yana ɗauke da tabbatattun surori: Al-Fatihah, Al-Ikhlas, Al-Falaq da An-Nas. Sauran suna jiran Mataki na 2."
                            AppLanguage.ARABIC -> "تتضمن المرحلة الأولى النصوص الموثقة للفاتحة والإخلاص والفلق والناس، وبقية السور مُعلّمة بوضوح لتنزيلات المرحلة الثانية."
                        },
                        icon = Icons.Default.Verified
                    )
                }
            }

            items(VerifiedQuranCatalog.surahs, key = { it.number }) { surah ->
                val isVerified = surah.verificationStatus == ContentVerificationStatus.VERIFIED_TEXT
                Card(
                    onClick = { openedSurah = surah },
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("quran_surah_${surah.number}"),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${surah.number}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "${surah.transliteration} • ${
                                        if (lang == AppLanguage.HAUSA) surah.hausaTitle else surah.englishTitle
                                    }",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${surah.revelationPlace.forLanguage(lang)} • ${surah.totalAyahs} Ayahs • ${
                                        if (isVerified) "Verified Uthmani Text" else "Stage 2 Download Entry"
                                    }",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isVerified) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        Text(
                            text = surah.arabicName,
                            style = displayArabicStyle(22f),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SurahReaderView(
    surah: Surah,
    preferences: UserPreferences,
    onBack: () -> Unit,
    onPracticeAyah: (Int) -> Unit,
    onOpenOfflineDownloads: () -> Unit
) {
    val lang = preferences.language
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = "${surah.number}. ${surah.transliteration}",
            language = lang,
            onBackClick = onBack
        )

        if (surah.verificationStatus == ContentVerificationStatus.DEMONSTRATION_PLACEHOLDER) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 680.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = surah.arabicName,
                        style = displayArabicStyle(32f),
                        color = MaterialTheme.colorScheme.primary
                    )
                    GoldAccentBadge(text = "Stage 2 Mushaf Package Required")
                    HonestNoticeCard(
                        title = "Awaiting Verified Stage 2 Download",
                        body = when (lang) {
                            AppLanguage.ENGLISH -> "This Surah entry is prepared in the library index, and its verified Hafs 'an Asim text will be downloaded in Stage 2. Nurul Quran never invents or approximates verses."
                            AppLanguage.HAUSA -> "Wannan Sura tana nan a jerin Alkur'ani, kuma za a sauke tabbataccen rubutunta a Mataki na 2. Ba ma ƙirƙirar ayoyi."
                            AppLanguage.ARABIC -> "هذه السورة مُدرجة في الفهرس وسيتم تنزيل نصها الموثق برواية حفص عن عاصم في المرحلة الثانية."
                        },
                        icon = Icons.Default.CloudDownload
                    )
                    Button(
                        onClick = onOpenOfflineDownloads,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(text = AppStrings.offlineTitle.forLanguage(lang))
                    }
                }
            }
            return
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier.widthIn(max = 760.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = surah.arabicName,
                        style = displayArabicStyle(32f),
                        color = MaterialTheme.colorScheme.primary
                    )
                    GoldAccentBadge(
                        text = "${surah.riwayah.englishTitle} • Verified Uthmani Text"
                    )
                }
            }

            items(surah.ayahs, key = { it.ayahNumber }) { ayah ->
                Card(
                    modifier = Modifier.widthIn(max = 760.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "${surah.number}:${ayah.ayahNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            IconButton(
                                onClick = { onPracticeAyah(ayah.ayahNumber) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("quran_practice_ayah_${ayah.ayahNumber}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = AppStrings.recitationTitle.forLanguage(lang),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Strictly separated Arabic Qur'anic block
                        ArabicScriptContainer {
                            Text(
                                text = ayah.arabicUthmaniText,
                                style = quranicArabicStyle(preferences.arabicFontScale),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (preferences.showEnglishTranslation || preferences.showHausaTranslation) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        }

                        if (preferences.showEnglishTranslation) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "English (Sahih International)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = ayah.englishTranslation,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (preferences.showHausaTranslation) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Hausa (Sheikh Abubakar M. Gumi)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = ayah.hausaTranslation,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
