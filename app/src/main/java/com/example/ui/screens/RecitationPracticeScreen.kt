package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.assessment.AssessmentCategoryCapability
import com.example.core.assessment.ModelSupportStatus
import com.example.core.assessment.QuranicWordAligner
import com.example.core.i18n.AppStrings
import com.example.core.model.AppLanguage
import com.example.data.content.VerifiedQuranCatalog
import com.example.data.local.UserPreferences
import com.example.ui.RecitationPracticeUiState
import com.example.ui.components.GoldAccentBadge
import com.example.ui.components.HonestNoticeCard
import com.example.ui.components.NurulTopBar
import com.example.ui.theme.InfoAmber
import com.example.ui.theme.RecordingCrimson
import com.example.ui.theme.quranicArabicStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecitationPracticeScreen(
    preferences: UserPreferences,
    uiState: RecitationPracticeUiState,
    categoryCapabilities: List<AssessmentCategoryCapability>,
    onBack: (() -> Unit)?,
    onSelectSurah: (Int) -> Unit,
    onSelectAyah: (Int) -> Unit,
    onToggleReferenceNotice: () -> Unit,
    onToggleWarningSound: (Boolean) -> Unit,
    onStartRecording: () -> Unit,
    onTogglePause: () -> Unit,
    onRepeatHighlightedWord: () -> Unit,
    onStopAndSaveRecording: () -> Unit,
    onTogglePlaybackLast: (String) -> Unit
) {
    val context = LocalContext.current
    val lang = preferences.language
    var permissionDeniedMessage by remember { mutableStateOf(false) }
    var showCapabilitiesMatrix by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMessage = false
            onStartRecording()
        } else {
            permissionDeniedMessage = true
        }
    }

    val availableSurahs = VerifiedQuranCatalog.practiceReadySurahs
    val activeSurah = availableSurahs.firstOrNull { it.number == uiState.selectedSurahNumber }
        ?: availableSurahs.first()
    val activeAyah = activeSurah.ayahs.firstOrNull { it.ayahNumber == uiState.selectedAyahNumber }
        ?: activeSurah.ayahs.first()
    val ayahWords = remember(activeAyah.arabicUthmaniText) {
        QuranicWordAligner.tokenizeVerifiedWords(activeAyah.arabicUthmaniText)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.recitationTitle.forLanguage(lang),
            language = lang,
            onBackClick = onBack,
            actions = {
                IconButton(
                    onClick = { onToggleWarningSound(!preferences.warningSoundEnabled) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("practice_quick_mute_warning")
                ) {
                    Icon(
                        imageVector = if (preferences.warningSoundEnabled) {
                            Icons.AutoMirrored.Filled.VolumeUp
                        } else {
                            Icons.AutoMirrored.Filled.VolumeOff
                        },
                        contentDescription = AppStrings.warningSoundLabel.forLanguage(lang)
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GoldAccentBadge(
                    text = "${preferences.preferredRiwayah.englishTitle} • Stage 2 Live Listening"
                )

                // Surah Selection
                Text(
                    text = AppStrings.selectSurah.forLanguage(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableSurahs.forEach { surah ->
                        FilterChip(
                            selected = surah.number == activeSurah.number,
                            onClick = { onSelectSurah(surah.number) },
                            enabled = !uiState.isRecording,
                            label = { Text("${surah.number}. ${surah.transliteration}") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("practice_surah_${surah.number}")
                        )
                    }
                }

                // Ayah Selection
                Text(
                    text = AppStrings.selectAyah.forLanguage(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeSurah.ayahs.forEach { ayah ->
                        FilterChip(
                            selected = ayah.ayahNumber == activeAyah.ayahNumber,
                            onClick = { onSelectAyah(ayah.ayahNumber) },
                            enabled = !uiState.isRecording,
                            label = { Text("Ayah ${ayah.ayahNumber}") },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("practice_ayah_${ayah.ayahNumber}")
                        )
                    }
                }

                // Interactive Word-Highlighted Ayah Display Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${activeSurah.transliteration} • ${activeSurah.number}:${activeAyah.ayahNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                            ) {
                                FlowRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ayahWords.forEachIndexed { index, word ->
                                        val isMistakeWord = uiState.highlightedMistakeWordIndex == index
                                        val isCurrentWord = uiState.currentWordIndex == index
                                        val chipColor = when {
                                            isMistakeWord -> RecordingCrimson.copy(alpha = 0.16f)
                                            isCurrentWord -> MaterialTheme.colorScheme.primaryContainer
                                            else -> androidx.compose.ui.graphics.Color.Transparent
                                        }
                                        val textColor = when {
                                            isMistakeWord -> RecordingCrimson
                                            isCurrentWord -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                        Surface(
                                            shape = MaterialTheme.shapes.small,
                                            color = chipColor,
                                            border = if (isMistakeWord) {
                                                BorderStroke(1.dp, RecordingCrimson)
                                            } else null
                                        ) {
                                            Text(
                                                text = word,
                                                style = quranicArabicStyle(preferences.arabicFontScale),
                                                color = textColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = if (lang == AppLanguage.HAUSA) {
                                activeAyah.hausaTranslation
                            } else {
                                activeAyah.englishTranslation
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Confirmed Live Mistake Warning Banner (Never interrupts for uncertain audio)
                uiState.activeFinding?.let { finding ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("practice_live_warning_card"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = RecordingCrimson.copy(alpha = 0.08f)
                        ),
                        border = BorderStroke(1.5.dp, RecordingCrimson)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = RecordingCrimson
                                )
                                Text(
                                    text = "${finding.expectedWord} • ${(finding.confidence * 100).toInt()}% • ${finding.timestampMillis / 1000}s",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = RecordingCrimson
                                )
                            }
                            Text(
                                text = finding.suggestedCorrection.forLanguage(lang),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (uiState.isPaused) {
                                Text(
                                    text = AppStrings.livePausedAfterMistake.forLanguage(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InfoAmber
                                )
                            }
                            OutlinedButton(
                                onClick = onRepeatHighlightedWord,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("practice_repeat_word_button")
                            ) {
                                Icon(imageVector = Icons.Default.Replay, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(AppStrings.repeatHighlightedWord.forLanguage(lang))
                            }
                        }
                    }
                }

                // Uncertain Detection Notice (No warning tone played)
                uiState.uncertainNotice?.let { uncertain ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, InfoAmber.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = uncertain.suggestedCorrection.forLanguage(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Recording & Live Listening Controls Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(
                        width = if (uiState.isRecording) 2.dp else 1.dp,
                        color = if (uiState.isRecording) RecordingCrimson else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = AppStrings.micPermissionNeeded.forLanguage(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (uiState.isRecording) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (uiState.isPaused) {
                                        AppStrings.pauseRecitation.forLanguage(lang)
                                    } else {
                                        AppStrings.liveListeningActive.forLanguage(lang)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (uiState.isPaused) InfoAmber else RecordingCrimson,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${uiState.elapsedSeconds}s",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { uiState.micAmplitude.coerceIn(0.06f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                color = if (uiState.isPaused) InfoAmber else RecordingCrimson
                            )
                            if (uiState.liveRecognizedText.isNotBlank()) {
                                Text(
                                    text = uiState.liveRecognizedText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (!uiState.isRecording) {
                            Button(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        permissionDeniedMessage = false
                                        onStartRecording()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("practice_start_record_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(AppStrings.startRecitation.forLanguage(lang))
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onTogglePause,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("practice_pause_resume_button")
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (uiState.isPaused) {
                                            AppStrings.resumeRecitation.forLanguage(lang)
                                        } else {
                                            AppStrings.pauseRecitation.forLanguage(lang)
                                        }
                                    )
                                }

                                Button(
                                    onClick = onStopAndSaveRecording,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RecordingCrimson
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("practice_stop_record_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Stop,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(AppStrings.stopAndSaveRecitation.forLanguage(lang))
                                }
                            }
                        }

                        uiState.speechBridgeStatus?.let { note ->
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (permissionDeniedMessage) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.ENGLISH -> "Microphone access was denied. Enable Microphone permission in Android Settings to record your practice."
                                    AppLanguage.HAUSA -> "An hana izinin makirufo. Kunna izinin a Saitin Android domin yin rikodin."
                                    AppLanguage.ARABIC -> "تم رفض إذن الميكروفون. يرجى تفعيله من إعدادات الجهاز لتسجيل التلاوة."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = RecordingCrimson
                            )
                        }

                        uiState.errorMessage?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodyMedium,
                                color = RecordingCrimson
                            )
                        }

                        if (uiState.lastRecordedFilePath != null && !uiState.isRecording) {
                            OutlinedButton(
                                onClick = { onTogglePlaybackLast(uiState.lastRecordedFilePath) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("practice_playback_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isPlayingBack && uiState.playingSessionId == null) {
                                        Icons.Default.Stop
                                    } else {
                                        Icons.Default.PlayArrow
                                    },
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (uiState.isPlayingBack && uiState.playingSessionId == null) {
                                        AppStrings.stopPlayback.forLanguage(lang)
                                    } else {
                                        AppStrings.playMyRecording.forLanguage(lang)
                                    }
                                )
                            }
                        }

                        if (uiState.savedBannerVisible && uiState.lastAssessmentResult != null) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = uiState.lastAssessmentResult.statusMessage.forLanguage(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                // Reference Audio Player Area
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = AppStrings.referenceAudioTitle.forLanguage(lang),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        OutlinedButton(
                            onClick = onToggleReferenceNotice,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("practice_reference_audio_button")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Listen to Reference (Authorized Pack)")
                        }

                        if (uiState.referenceAudioMessageVisible) {
                            Text(
                                text = AppStrings.referenceAudioNotBundled.forLanguage(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Honest Assessment Capabilities Matrix
                OutlinedButton(
                    onClick = { showCapabilitiesMatrix = !showCapabilitiesMatrix },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("practice_toggle_capabilities")
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (showCapabilitiesMatrix) {
                            "Hide Supported Mistake Categories"
                        } else {
                            "View Supported Mistake Categories & Model Status"
                        }
                    )
                }

                if (showCapabilitiesMatrix) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            categoryCapabilities.forEach { cap ->
                                val isSupported = cap.supportStatus == ModelSupportStatus.SUPPORTED_WITH_ASR_ALIGNMENT
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${cap.category.name} • ${
                                            if (isSupported) "ASR Word Alignment Ready" else "Needs Teacher-Validated Phonetic Model"
                                        }",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSupported) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            InfoAmber
                                        }
                                    )
                                    Text(
                                        text = cap.explanation.forLanguage(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                HonestNoticeCard(
                    title = "Privacy & Audio Processing",
                    body = AppStrings.privacyStorageNotice.forLanguage(lang),
                    icon = Icons.Default.PrivacyTip
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
