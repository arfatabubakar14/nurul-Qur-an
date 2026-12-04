package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.model.AppLanguage
import com.example.data.content.AdvancedCurriculumCatalog
import com.example.ui.components.ArabicScriptContainer
import com.example.ui.components.GoldAccentBadge
import com.example.ui.components.LessonCompletionRow
import com.example.ui.components.ModuleNavigationCard
import com.example.ui.components.NurulTopBar
import com.example.ui.theme.displayArabicStyle

@Composable
fun AdvancedHubScreen(
    language: AppLanguage,
    completedLessonIds: Set<String>,
    onBack: (() -> Unit)?,
    onOpenTajweed: () -> Unit,
    onOpenMakharij: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.advancedTitle.forLanguage(language),
            language = language,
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val tajweedDone = AdvancedCurriculumCatalog.tajweedLessons.count {
                    completedLessonIds.contains(it.id)
                }
                val makharijDone = AdvancedCurriculumCatalog.makharijZones.count {
                    completedLessonIds.contains(it.id)
                }

                ModuleNavigationCard(
                    title = AppStrings.tajweedTitle.forLanguage(language),
                    subtitle = "$tajweedDone / ${AdvancedCurriculumCatalog.tajweedLessons.size}",
                    icon = Icons.Default.RecordVoiceOver,
                    testTag = "advanced_card_tajweed",
                    badgeText = "Hafs 'an Asim",
                    onClick = onOpenTajweed
                )

                ModuleNavigationCard(
                    title = AppStrings.makharijTitle.forLanguage(language),
                    subtitle = "$makharijDone / ${AdvancedCurriculumCatalog.makharijZones.size}",
                    icon = Icons.Default.GraphicEq,
                    testTag = "advanced_card_makharij",
                    onClick = onOpenMakharij
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TajweedLessonsScreen(
    language: AppLanguage,
    completedLessonIds: Set<String>,
    onBack: () -> Unit,
    onCompleteLesson: (String, String, String) -> Unit
) {
    val lessons = AdvancedCurriculumCatalog.tajweedLessons
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.tajweedTitle.forLanguage(language),
            language = language,
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(lessons, key = { it.id }) { rule ->
                Card(
                    modifier = Modifier.widthIn(max = 760.dp),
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
                        GoldAccentBadge(text = rule.category.forLanguage(language))

                        Text(
                            text = rule.title.forLanguage(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = rule.summary.forLanguage(language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = rule.ruleDetails.forLanguage(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rule.keyLetters.forEach { letter ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = letter,
                                        style = displayArabicStyle(20f),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        ArabicScriptContainer {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = rule.arabicExample,
                                    style = displayArabicStyle(24f),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = rule.exampleReference,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        LessonCompletionRow(
                            isCompleted = completedLessonIds.contains(rule.id),
                            language = language,
                            testTag = "tajweed_complete_${rule.id}",
                            onMarkComplete = {
                                onCompleteLesson(
                                    rule.id,
                                    "advanced_tajweed",
                                    rule.title.forLanguage(language)
                                )
                            }
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MakharijLessonsScreen(
    language: AppLanguage,
    completedLessonIds: Set<String>,
    onBack: () -> Unit,
    onCompleteLesson: (String, String, String) -> Unit
) {
    val zones = AdvancedCurriculumCatalog.makharijZones
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.makharijTitle.forLanguage(language),
            language = language,
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(zones, key = { it.id }) { zone ->
                Card(
                    modifier = Modifier.widthIn(max = 760.dp),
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
                            text = zone.arabicName,
                            style = displayArabicStyle(26f),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = zone.title.forLanguage(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = zone.anatomicalDescription.forLanguage(language),
                            style = MaterialTheme.typography.bodyLarge
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            zone.letters.forEach { letter ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = letter,
                                        style = displayArabicStyle(20f),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = zone.sifatNotes.forLanguage(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LessonCompletionRow(
                            isCompleted = completedLessonIds.contains(zone.id),
                            language = language,
                            testTag = "makharij_complete_${zone.id}",
                            onMarkComplete = {
                                onCompleteLesson(
                                    zone.id,
                                    "advanced_makharij",
                                    zone.title.forLanguage(language)
                                )
                            }
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
