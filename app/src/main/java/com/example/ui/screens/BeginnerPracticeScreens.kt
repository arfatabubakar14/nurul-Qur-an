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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.content.BeginnerCurriculumCatalog
import com.example.ui.components.ArabicScriptContainer
import com.example.ui.components.GoldAccentBadge
import com.example.ui.components.LessonCompletionRow
import com.example.ui.components.NurulTopBar
import com.example.ui.theme.displayArabicStyle
import com.example.ui.theme.quranicArabicStyle

@Composable
fun HarakatLessonsScreen(
    language: AppLanguage,
    completedLessonIds: Set<String>,
    onBack: () -> Unit,
    onCompleteLesson: (String, String, String) -> Unit
) {
    val lessons = BeginnerCurriculumCatalog.harakatLessons
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.harakatTitle.forLanguage(language),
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
            items(lessons, key = { it.id }) { item ->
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title.forLanguage(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.arabicName,
                                    style = displayArabicStyle(22f),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = item.symbol,
                                    style = displayArabicStyle(28f),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Text(
                            text = item.explanation.forLanguage(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        ArabicScriptContainer {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                item.examples.forEach { ex ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = ex.arabicText,
                                            style = displayArabicStyle(26f),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = ex.phoneticHint,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = ex.note.forLanguage(language),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        LessonCompletionRow(
                            isCompleted = completedLessonIds.contains(item.id),
                            language = language,
                            testTag = "harakat_complete_${item.id}",
                            onMarkComplete = {
                                onCompleteLesson(
                                    item.id,
                                    "beginner_harakat",
                                    item.title.forLanguage(language)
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

@Composable
fun WordReadingScreen(
    language: AppLanguage,
    arabicFontScale: Float,
    completedLessonIds: Set<String>,
    onBack: () -> Unit,
    onCompleteLesson: (String, String, String) -> Unit
) {
    val exercises = BeginnerCurriculumCatalog.readingExercises
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.readingTitle.forLanguage(language),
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
            items(exercises, key = { it.id }) { ex ->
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
                            text = ex.levelLabel.forLanguage(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        if (ex.isVerifiedQuranicPhrase) {
                            GoldAccentBadge(text = "Verified Qur'anic Phrase")
                        }

                        ArabicScriptContainer {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = ex.arabicPhrase,
                                    style = quranicArabicStyle(arabicFontScale),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = ex.syllableBreakdown,
                                    style = displayArabicStyle(20f),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Text(
                            text = ex.transliteration,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Text(
                            text = ex.explanation.forLanguage(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LessonCompletionRow(
                            isCompleted = completedLessonIds.contains(ex.id),
                            language = language,
                            testTag = "reading_complete_${ex.id}",
                            onMarkComplete = {
                                onCompleteLesson(
                                    ex.id,
                                    "beginner_reading",
                                    ex.levelLabel.forLanguage(language)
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
