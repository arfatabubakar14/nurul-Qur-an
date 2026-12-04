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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.data.repository.LearningProgressSnapshot
import com.example.ui.RecitationPracticeUiState
import com.example.ui.components.EmeraldGradientBanner
import com.example.ui.components.HonestNoticeCard
import com.example.ui.components.NurulTopBar
import java.text.DateFormat
import java.util.Date

@Composable
fun ProgressScreen(
    language: AppLanguage,
    progress: LearningProgressSnapshot,
    recitationState: RecitationPracticeUiState,
    onBack: (() -> Unit)?,
    onToggleSessionPlayback: (Long, String) -> Unit,
    onDeleteSession: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.progressTitle.forLanguage(language),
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
            item {
                Column(
                    modifier = Modifier.widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EmeraldGradientBanner {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ProgressStatBlock("${progress.totalPoints}", AppStrings.pointsLabel.forLanguage(language))
                            ProgressStatBlock("${progress.currentStreakDays}d", AppStrings.streakLabel.forLanguage(language))
                            ProgressStatBlock("${progress.completedLessons.size}", AppStrings.lessonsDoneLabel.forLanguage(language))
                            ProgressStatBlock("${progress.practiceSessions.size}", "Sessions")
                        }
                    }

                    HonestNoticeCard(
                        title = "Genuine Learning Milestones (Stage 1)",
                        body = when (language) {
                            AppLanguage.ENGLISH -> "Points and milestones reflect completed lessons and saved practice sessions locally on your device. No cash payouts or ad-click incentives exist."
                            AppLanguage.HAUSA -> "Maki da nasarori suna nuna darussan da aka kammala a cikin na'urarka. Babu biyan kuɗi ko tallace-tallace."
                            AppLanguage.ARABIC -> "تعكس النقاط والإنجازات الدروس المكتملة وجلسات التدريب المحفوظة محليًا، ولا توجد أي مكافآت مالية أو إعلانية."
                        },
                        icon = Icons.Default.EmojiEvents
                    )

                    Text(
                        text = when (language) {
                            AppLanguage.ENGLISH -> "Achievement Milestones"
                            AppLanguage.HAUSA -> "Nasarori"
                            AppLanguage.ARABIC -> "الإنجازات"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            items(progress.allMilestones, key = { it.id }) { milestone ->
                val unlocked = progress.unlockedMilestones.any { it.id == milestone.id }
                Card(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = milestone.title.forLanguage(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = milestone.description.forLanguage(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = when (language) {
                        AppLanguage.ENGLISH -> "Practice History (${progress.practiceSessions.size})"
                        AppLanguage.HAUSA -> "Tarihin Gwaji (${progress.practiceSessions.size})"
                        AppLanguage.ARABIC -> "سجل التلاوة (${progress.practiceSessions.size})"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }

            if (progress.practiceSessions.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.ENGLISH -> "No recordings yet. Visit Recitation Practice to record and review your first Ayah."
                                AppLanguage.HAUSA -> "Babu rikodin tukuna. Je zuwa Gwajin Karatu don yin rikodin ayarka ta farko."
                                AppLanguage.ARABIC -> "لا توجد تسجيلات بعد. انتقل إلى التدرب على التلاوة لتسجيل آيتك الأولى."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(progress.practiceSessions, key = { it.id }) { session ->
                    val isPlayingThis = recitationState.isPlayingBack && recitationState.playingSessionId == session.id
                    Card(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${session.surahName} (${session.surahNumber}:${session.ayahNumber})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${session.durationSeconds}s • +${session.pointsEarned} pts • ${
                                        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                            .format(Date(session.createdAtMillis))
                                    }",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { onToggleSessionPlayback(session.id, session.audioFilePath) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("history_play_${session.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = "Play practice recording",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteSession(session.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("history_delete_${session.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete recording",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ProgressStatBlock(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        )
    }
}
