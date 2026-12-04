package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.example.data.content.BeginnerCurriculumCatalog
import com.example.ui.components.ArabicScriptContainer
import com.example.ui.components.GoldAccentBadge
import com.example.ui.components.LessonCompletionRow
import com.example.ui.components.ModuleNavigationCard
import com.example.ui.components.NurulTopBar
import com.example.ui.theme.displayArabicStyle

@Composable
fun BeginnerHubScreen(
    language: AppLanguage,
    completedLessonIds: Set<String>,
    onBack: (() -> Unit)?,
    onOpenAlphabet: () -> Unit,
    onOpenLetterShapes: () -> Unit,
    onOpenHarakat: () -> Unit,
    onOpenWordReading: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.beginnerTitle.forLanguage(language),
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
                val alphabetDone = BeginnerCurriculumCatalog.alphabetLessons.count {
                    completedLessonIds.contains(it.id)
                }
                val shapesDone = BeginnerCurriculumCatalog.connectionExamples.count {
                    completedLessonIds.contains(it.id)
                }
                val harakatDone = BeginnerCurriculumCatalog.harakatLessons.count {
                    completedLessonIds.contains(it.id)
                }
                val readingDone = BeginnerCurriculumCatalog.readingExercises.count {
                    completedLessonIds.contains(it.id)
                }

                ModuleNavigationCard(
                    title = AppStrings.alphabetTitle.forLanguage(language),
                    subtitle = "$alphabetDone / ${BeginnerCurriculumCatalog.alphabetLessons.size}",
                    icon = Icons.Default.Abc,
                    testTag = "beginner_card_alphabet",
                    onClick = onOpenAlphabet
                )
                ModuleNavigationCard(
                    title = AppStrings.shapesTitle.forLanguage(language),
                    subtitle = "$shapesDone / ${BeginnerCurriculumCatalog.connectionExamples.size}",
                    icon = Icons.Default.LinearScale,
                    testTag = "beginner_card_shapes",
                    onClick = onOpenLetterShapes
                )
                ModuleNavigationCard(
                    title = AppStrings.harakatTitle.forLanguage(language),
                    subtitle = "$harakatDone / ${BeginnerCurriculumCatalog.harakatLessons.size}",
                    icon = Icons.Default.RecordVoiceOver,
                    testTag = "beginner_card_harakat",
                    onClick = onOpenHarakat
                )
                ModuleNavigationCard(
                    title = AppStrings.readingTitle.forLanguage(language),
                    subtitle = "$readingDone / ${BeginnerCurriculumCatalog.readingExercises.size}",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    testTag = "beginner_card_reading",
                    onClick = onOpenWordReading
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlphabetLessonsScreen(
    language: AppLanguage,
    completedLessonIds: Set<String>,
    onBack: () -> Unit,
    onCompleteLesson: (String, String, String) -> Unit
) {
    val letters = BeginnerCurriculumCatalog.alphabetLessons
    var selectedLetter by remember { mutableStateOf(letters.first()) }

    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.alphabetTitle.forLanguage(language),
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Selected Letter Detail Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${selectedLetter.order}. ${selectedLetter.transliteration}",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = selectedLetter.arabicName,
                                    style = displayArabicStyle(24f),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(72.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = selectedLetter.isolatedChar,
                                        style = displayArabicStyle(40f),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GoldAccentBadge(
                                text = selectedLetter.articulationZone.forLanguage(language)
                            )
                            if (selectedLetter.isHeavyLetter) {
                                GoldAccentBadge(text = "Tafkhim (Heavy)")
                            }
                        }

                        Text(
                            text = selectedLetter.pronunciationGuide.forLanguage(language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LessonCompletionRow(
                            isCompleted = completedLessonIds.contains(selectedLetter.id),
                            language = language,
                            testTag = "alphabet_complete_${selectedLetter.id}",
                            onMarkComplete = {
                                onCompleteLesson(
                                    selectedLetter.id,
                                    "beginner_alphabet",
                                    "${selectedLetter.transliteration} (${selectedLetter.isolatedChar})"
                                )
                            }
                        )
                    }
                }

                // 28 Letters Interactive Grid
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    letters.forEach { item ->
                        val isSelected = item.id == selectedLetter.id
                        val isDone = completedLessonIds.contains(item.id)
                        Card(
                            onClick = { selectedLetter = item },
                            modifier = Modifier
                                .size(width = 76.dp, height = 84.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("alphabet_tile_${item.id}"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = item.isolatedChar,
                                    style = displayArabicStyle(28f),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.transliteration,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun LetterShapesScreen(
    language: AppLanguage,
    completedLessonIds: Set<String>,
    onBack: () -> Unit,
    onCompleteLesson: (String, String, String) -> Unit
) {
    val shapes = BeginnerCurriculumCatalog.connectionExamples
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.shapesTitle.forLanguage(language),
            language = language,
            onBackClick = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(shapes, key = { it.id }) { item ->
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
                            Text(
                                text = item.letterName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            GoldAccentBadge(
                                text = if (item.connectsAfter) "Connects Both Ways" else "Non-Connector After"
                            )
                        }

                        ArabicScriptContainer {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ShapePositionCell("Isolated", item.isolatedForm)
                                ShapePositionCell("Initial", item.initialForm)
                                ShapePositionCell("Medial", item.medialForm)
                                ShapePositionCell("Final", item.finalForm)
                            }
                        }

                        Text(
                            text = item.exampleWord,
                            style = displayArabicStyle(24f),
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = item.note.forLanguage(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LessonCompletionRow(
                            isCompleted = completedLessonIds.contains(item.id),
                            language = language,
                            testTag = "shapes_complete_${item.id}",
                            onMarkComplete = {
                                onCompleteLesson(item.id, "beginner_shapes", item.letterName)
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
private fun ShapePositionCell(label: String, glyph: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = glyph,
            style = displayArabicStyle(28f),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
