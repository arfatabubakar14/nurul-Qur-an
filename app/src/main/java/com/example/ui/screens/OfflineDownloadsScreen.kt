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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.example.data.local.DownloadPackageEntity
import com.example.ui.components.GoldAccentBadge
import com.example.ui.components.HonestNoticeCard
import com.example.ui.components.NurulTopBar

@Composable
fun OfflineDownloadsScreen(
    language: AppLanguage,
    packages: List<DownloadPackageEntity>,
    pendingSyncCount: Int,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NurulTopBar(
            title = AppStrings.offlineTitle.forLanguage(language),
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HonestNoticeCard(
                        title = "Offline & Online Sync Foundation",
                        body = when (language) {
                            AppLanguage.ENGLISH -> "Beginner/Tajweed lessons and core verified Surahs work offline today. Full Qur'an text, authorized Qari audio, and full translations are prepared for Stage 2 downloads. Pending local records queued for future sync: $pendingSyncCount."
                            AppLanguage.HAUSA -> "Darussan farko da Tajwid da tabbatattun surori suna aiki ba tare da intanet ba. Cikakken Alkur'ani da sauti suna shirin Mataki na 2. Bayanan da ke jiran intanet: $pendingSyncCount."
                            AppLanguage.ARABIC -> "تعمل الدروس والسور الأساسية دون اتصال الآن، بينما حزم المصحف الكامل والصوتيات المعتمدة مهيأة للتنزيل في المرحلة الثانية. السجلات المنتظرة للمزامنة: $pendingSyncCount."
                        },
                        icon = Icons.Default.Sync
                    )
                }
            }

            items(packages, key = { it.packageId }) { pkg ->
                val title = when (language) {
                    AppLanguage.ENGLISH -> pkg.titleEnglish
                    AppLanguage.HAUSA -> pkg.titleHausa
                    AppLanguage.ARABIC -> pkg.titleArabic
                }
                val desc = when (language) {
                    AppLanguage.ENGLISH -> pkg.descriptionEnglish
                    AppLanguage.HAUSA -> pkg.descriptionHausa
                    AppLanguage.ARABIC -> pkg.descriptionArabic
                }
                val note = when (language) {
                    AppLanguage.ENGLISH -> pkg.availabilityNoteEnglish
                    AppLanguage.HAUSA -> pkg.availabilityNoteHausa
                    AppLanguage.ARABIC -> pkg.availabilityNoteArabic
                }

                Card(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (pkg.isDownloaded) Icons.Default.CloudDone else Icons.Default.CloudQueue,
                                contentDescription = null,
                                tint = if (pkg.isDownloaded) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GoldAccentBadge(text = note)
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Text(
                                    text = "${pkg.estimatedSizeMb} MB",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
