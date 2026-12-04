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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.model.AppLanguage
import com.example.core.model.LearnerLevel
import com.example.core.model.RiwayahStandard
import com.example.core.model.ThemePreference
import com.example.data.local.UserPreferences
import com.example.ui.components.ArabicScriptContainer
import com.example.ui.components.GoldAccentBadge
import com.example.ui.components.HonestNoticeCard
import com.example.ui.components.NurulTopBar
import com.example.ui.theme.quranicArabicStyle

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onBack: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onLevelSelected: (LearnerLevel) -> Unit,
    onThemeSelected: (ThemePreference) -> Unit,
    onFontScaleChanged: (Float) -> Unit,
    onTranslationsChanged: (Boolean, Boolean) -> Unit,
    onWarningSoundChanged: (Boolean) -> Unit,
    onWarningVolumeChanged: (Float) -> Unit,
    onTestWarningTone: () -> Unit,
    onAutoPauseChanged: (Boolean) -> Unit,
    onLiveWordAlignmentChanged: (Boolean) -> Unit,
    onOnlineSpeechConsentChanged: (Boolean) -> Unit,
    onResetOnboarding: () -> Unit
) {
    val lang = preferences.language

    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.navSettings.forLanguage(lang),
            language = lang,
            onBackClick = onBack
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Language Selector
                SettingsSectionCard(title = AppStrings.chooseLanguageTitle.forLanguage(lang)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { item ->
                            FilterChip(
                                selected = item == preferences.language,
                                onClick = { onLanguageSelected(item) },
                                label = { Text(item.nativeLabel) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_lang_${item.code}")
                            )
                        }
                    }
                }

                // Stage 2: Recitation Warning & Audio Controls
                SettingsSectionCard(title = AppStrings.warningSettingsTitle.forLanguage(lang)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.warningSoundLabel.forLanguage(lang),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = preferences.warningSoundEnabled,
                            onCheckedChange = onWarningSoundChanged,
                            modifier = Modifier.testTag("settings_toggle_warning_sound")
                        )
                    }

                    Text(
                        text = "${AppStrings.warningVolumeLabel.forLanguage(lang)} (${(preferences.warningVolume * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = preferences.warningVolume,
                        onValueChange = onWarningVolumeChanged,
                        valueRange = 0f..1f,
                        enabled = preferences.warningSoundEnabled,
                        modifier = Modifier.testTag("settings_warning_volume_slider")
                    )

                    OutlinedButton(
                        onClick = onTestWarningTone,
                        enabled = preferences.warningSoundEnabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_test_warning_tone")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(AppStrings.testWarningTone.forLanguage(lang))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.autoPauseLabel.forLanguage(lang),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = preferences.autoPauseOnMistake,
                            onCheckedChange = onAutoPauseChanged,
                            modifier = Modifier.testTag("settings_toggle_auto_pause")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.liveAlignmentToggleLabel.forLanguage(lang),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = preferences.liveWordAlignmentEnabled,
                            onCheckedChange = onLiveWordAlignmentChanged,
                            modifier = Modifier.testTag("settings_toggle_live_alignment")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppStrings.onlineProcessingConsentLabel.forLanguage(lang),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = preferences.allowOnlineSpeechProcessing,
                            onCheckedChange = onOnlineSpeechConsentChanged,
                            modifier = Modifier.testTag("settings_toggle_online_speech")
                        )
                    }
                }

                HonestNoticeCard(
                    title = "Microphone & Audio Privacy",
                    body = AppStrings.privacyStorageNotice.forLanguage(lang),
                    icon = Icons.Default.PrivacyTip
                )

                // Theme Selector
                SettingsSectionCard(title = AppStrings.themeSelection.forLanguage(lang)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemePreference.entries.forEach { theme ->
                            val label = when (theme) {
                                ThemePreference.SYSTEM -> "System"
                                ThemePreference.WARM_LIGHT -> "Ivory"
                                ThemePreference.NIGHT_EMERALD -> "Emerald Night"
                            }
                            FilterChip(
                                selected = theme == preferences.themePreference,
                                onClick = { onThemeSelected(theme) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_theme_${theme.id}")
                            )
                        }
                    }
                }

                // Arabic Font Size
                SettingsSectionCard(title = AppStrings.readingComfort.forLanguage(lang)) {
                    Slider(
                        value = preferences.arabicFontScale,
                        onValueChange = onFontScaleChanged,
                        valueRange = 0.85f..1.45f,
                        modifier = Modifier.testTag("settings_font_slider")
                    )
                    ArabicScriptContainer {
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            style = quranicArabicStyle(preferences.arabicFontScale),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Translations Separation Toggles
                SettingsSectionCard(title = AppStrings.translationsToggle.forLanguage(lang)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("English (Sahih International)", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = preferences.showEnglishTranslation,
                            onCheckedChange = { onTranslationsChanged(it, preferences.showHausaTranslation) },
                            modifier = Modifier.testTag("settings_toggle_english")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hausa (Sheikh A. M. Gumi)", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = preferences.showHausaTranslation,
                            onCheckedChange = { onTranslationsChanged(preferences.showEnglishTranslation, it) },
                            modifier = Modifier.testTag("settings_toggle_hausa")
                        )
                    }
                }

                // Learner Level
                SettingsSectionCard(title = AppStrings.chooseLevelTitle.forLanguage(lang)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LearnerLevel.entries.forEach { level ->
                            FilterChip(
                                selected = level == preferences.learnerLevel,
                                onClick = { onLevelSelected(level) },
                                label = { Text(AppStrings.levelLabel(level).forLanguage(lang)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                            )
                        }
                    }
                }

                // Riwayah Readiness
                SettingsSectionCard(title = AppStrings.riwayahStandard.forLanguage(lang)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RiwayahStandard.entries.forEach { riwayah ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${riwayah.englishTitle} (${riwayah.arabicTitle})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = riwayah.validationStatus,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                GoldAccentBadge(
                                    text = if (riwayah.isActiveInStage1) "Active" else "Future"
                                )
                            }
                        }
                    }
                }

                HonestNoticeCard(
                    title = "Stage 2 Architecture Status",
                    body = "Continuous streaming AudioRecord capture and gentle AudioTrack warning chimes run locally. Live word alignment uses optional device SpeechRecognizer when available; cloud AI phonetic models (Firebase AI Logic) and bundled offline Tajweed models are not active.",
                    icon = Icons.Default.Shield
                )

                OutlinedButton(
                    onClick = onResetOnboarding,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_revisit_onboarding")
                ) {
                    Text(AppStrings.resetOnboarding.forLanguage(lang))
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
