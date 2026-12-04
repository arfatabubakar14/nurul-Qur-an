package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.data.local.UserPreferences
import com.example.data.repository.LearningProgressSnapshot
import com.example.ui.components.EmeraldGradientBanner
import com.example.ui.components.ModuleNavigationCard
import com.example.ui.components.NurulTopBar

@Composable
fun HomeDashboardScreen(
    preferences: UserPreferences,
    progress: LearningProgressSnapshot,
    onOpenBeginner: () -> Unit,
    onOpenAdvanced: () -> Unit,
    onOpenQuranLibrary: () -> Unit,
    onOpenRecitationPractice: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenOfflineDownloads: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val lang = preferences.language

    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.appTitle.forLanguage(lang),
            language = lang,
            actions = {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = AppStrings.navSettings.forLanguage(lang)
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
                EmeraldGradientBanner {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = AppStrings.greeting.forLanguage(lang),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = AppStrings.levelLabel(preferences.learnerLevel).forLanguage(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DashboardStatPill(
                                label = AppStrings.pointsLabel.forLanguage(lang),
                                value = "${progress.totalPoints}",
                                modifier = Modifier.weight(1f)
                            )
                            DashboardStatPill(
                                label = AppStrings.streakLabel.forLanguage(lang),
                                value = "${progress.currentStreakDays}d",
                                modifier = Modifier.weight(1f)
                            )
                            DashboardStatPill(
                                label = AppStrings.lessonsDoneLabel.forLanguage(lang),
                                value = "${progress.completedLessons.size}",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        val recommendedAction = when (preferences.learnerLevel) {
                            LearnerLevel.COMPLETE_BEGINNER,
                            LearnerLevel.CAN_READ_NEEDS_IMPROVEMENT -> onOpenBeginner
                            LearnerLevel.INTERMEDIATE -> onOpenQuranLibrary
                            LearnerLevel.ADVANCED_TAJWEED -> onOpenAdvanced
                        }

                        Button(
                            onClick = recommendedAction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("home_quick_continue_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Text(
                                text = AppStrings.quickContinue.forLanguage(lang),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                Text(
                    text = AppStrings.allModules.forLanguage(lang),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                ModuleNavigationCard(
                    title = AppStrings.beginnerTitle.forLanguage(lang),
                    subtitle = AppStrings.beginnerDesc.forLanguage(lang),
                    icon = Icons.Default.School,
                    testTag = "home_card_beginner",
                    onClick = onOpenBeginner
                )

                ModuleNavigationCard(
                    title = AppStrings.advancedTitle.forLanguage(lang),
                    subtitle = AppStrings.advancedDesc.forLanguage(lang),
                    icon = Icons.Default.RecordVoiceOver,
                    testTag = "home_card_advanced",
                    onClick = onOpenAdvanced
                )

                ModuleNavigationCard(
                    title = AppStrings.quranLibraryTitle.forLanguage(lang),
                    subtitle = AppStrings.quranLibraryDesc.forLanguage(lang),
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    testTag = "home_card_quran_library",
                    badgeText = "Hafs 'an Asim",
                    onClick = onOpenQuranLibrary
                )

                ModuleNavigationCard(
                    title = AppStrings.recitationTitle.forLanguage(lang),
                    subtitle = AppStrings.recitationDesc.forLanguage(lang),
                    icon = Icons.Default.Mic,
                    testTag = "home_card_recitation",
                    onClick = onOpenRecitationPractice
                )

                ModuleNavigationCard(
                    title = AppStrings.progressTitle.forLanguage(lang),
                    subtitle = AppStrings.progressDesc.forLanguage(lang),
                    icon = Icons.Default.EmojiEvents,
                    testTag = "home_card_progress",
                    onClick = onOpenProgress
                )

                ModuleNavigationCard(
                    title = AppStrings.offlineTitle.forLanguage(lang),
                    subtitle = AppStrings.offlineDesc.forLanguage(lang),
                    icon = Icons.Default.CloudDownload,
                    testTag = "home_card_offline",
                    onClick = onOpenOfflineDownloads
                )

                ModuleNavigationCard(
                    title = AppStrings.navSettings.forLanguage(lang),
                    subtitle = languageSummary(lang),
                    icon = Icons.Default.GraphicEq,
                    testTag = "home_card_settings",
                    onClick = onOpenSettings
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DashboardStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

private fun languageSummary(lang: AppLanguage): String = when (lang) {
    AppLanguage.ENGLISH -> "English • Hausa • العربية"
    AppLanguage.HAUSA -> "Zaɓi Harshe, Girman Rubutu da Launi"
    AppLanguage.ARABIC -> "تغيير اللغة وحجم الخط والمظهر"
}
