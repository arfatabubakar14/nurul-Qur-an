package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.i18n.AppStrings
import com.example.core.model.AppLanguage
import com.example.data.local.DownloadPackageEntity
import com.example.data.local.UserPreferences
import com.example.data.repository.LearningProgressSnapshot
import com.example.ui.MainViewModel
import com.example.ui.RecitationPracticeUiState
import com.example.ui.screens.AdvancedHubScreen
import com.example.ui.screens.AlphabetLessonsScreen
import com.example.ui.screens.BeginnerHubScreen
import com.example.ui.screens.HarakatLessonsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LetterShapesScreen
import com.example.ui.screens.MakharijLessonsScreen
import com.example.ui.screens.OfflineDownloadsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuranLibraryScreen
import com.example.ui.screens.RecitationPracticeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TajweedLessonsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.WordReadingScreen

object AppRoutes {
    const val WELCOME = "welcome"
    const val HOME = "home_dashboard"
    const val BEGINNER_HUB = "beginner_hub"
    const val ALPHABET = "alphabet_lessons"
    const val LETTER_SHAPES = "letter_shapes"
    const val HARAKAT = "harakat_lessons"
    const val WORD_READING = "word_reading"
    const val ADVANCED_HUB = "advanced_hub"
    const val TAJWEED = "tajweed_lessons"
    const val MAKHARIJ = "makharij_lessons"
    const val QURAN_LIBRARY = "quran_library"
    const val RECITATION_PRACTICE = "recitation_practice"
    const val PROGRESS = "learning_progress"
    const val OFFLINE_DOWNLOADS = "offline_downloads"
    const val SETTINGS = "settings"
}

private data class TopLevelNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun NurulQuranAppShell(
    viewModel: MainViewModel
) {
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val progress by viewModel.progressSnapshot.collectAsStateWithLifecycle()
    val downloadPackages by viewModel.downloadPackages.collectAsStateWithLifecycle()
    val recitationState by viewModel.recitationState.collectAsStateWithLifecycle()

    val lang = preferences.language
    val layoutDir = if (lang == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        if (!preferences.hasCompletedOnboarding) {
            WelcomeScreen(
                initialLanguage = preferences.language,
                initialLevel = preferences.learnerLevel,
                onLanguagePreviewChange = viewModel::setLanguage,
                onCompleteOnboarding = { selectedLang, selectedLevel ->
                    viewModel.completeOnboarding(selectedLang, selectedLevel)
                }
            )
        } else {
            MainNavContent(
                viewModel = viewModel,
                preferences = preferences,
                progress = progress,
                downloadPackages = downloadPackages,
                recitationState = recitationState
            )
        }
    }
}

@Composable
private fun MainNavContent(
    viewModel: MainViewModel,
    preferences: UserPreferences,
    progress: LearningProgressSnapshot,
    downloadPackages: List<DownloadPackageEntity>,
    recitationState: RecitationPracticeUiState,
    navController: NavHostController = rememberNavController()
) {
    val completedLessonIds = progress.completedLessons.map { it.lessonId }.toSet()
    val lang = preferences.language
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.HOME

    val topLevelItems = listOf(
        TopLevelNavItem(
            route = AppRoutes.HOME,
            label = AppStrings.navHome.forLanguage(lang),
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            testTag = "nav_home"
        ),
        TopLevelNavItem(
            route = AppRoutes.BEGINNER_HUB,
            label = AppStrings.navLearn.forLanguage(lang),
            selectedIcon = Icons.Filled.School,
            unselectedIcon = Icons.Outlined.School,
            testTag = "nav_learn"
        ),
        TopLevelNavItem(
            route = AppRoutes.QURAN_LIBRARY,
            label = AppStrings.navQuran.forLanguage(lang),
            selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
            unselectedIcon = Icons.AutoMirrored.Filled.MenuBook,
            testTag = "nav_quran"
        ),
        TopLevelNavItem(
            route = AppRoutes.RECITATION_PRACTICE,
            label = AppStrings.navPractice.forLanguage(lang),
            selectedIcon = Icons.Filled.Mic,
            unselectedIcon = Icons.Outlined.Mic,
            testTag = "nav_practice"
        ),
        TopLevelNavItem(
            route = AppRoutes.PROGRESS,
            label = AppStrings.navProgress.forLanguage(lang),
            selectedIcon = Icons.Filled.EmojiEvents,
            unselectedIcon = Icons.Outlined.EmojiEvents,
            testTag = "nav_progress"
        )
    )

    val showPrimaryNavChrome = currentRoute in topLevelItems.map { it.route }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showPrimaryNavChrome && !useNavRail) {
                        NavigationBar {
                            topLevelItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showPrimaryNavChrome && useNavRail) {
                        NavigationRail {
                            topLevelItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(AppRoutes.HOME) {
                            HomeDashboardScreen(
                                preferences = preferences,
                                progress = progress,
                                onOpenBeginner = { navController.navigate(AppRoutes.BEGINNER_HUB) },
                                onOpenAdvanced = { navController.navigate(AppRoutes.ADVANCED_HUB) },
                                onOpenQuranLibrary = { navController.navigate(AppRoutes.QURAN_LIBRARY) },
                                onOpenRecitationPractice = { navController.navigate(AppRoutes.RECITATION_PRACTICE) },
                                onOpenProgress = { navController.navigate(AppRoutes.PROGRESS) },
                                onOpenOfflineDownloads = { navController.navigate(AppRoutes.OFFLINE_DOWNLOADS) },
                                onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) }
                            )
                        }

                        composable(AppRoutes.BEGINNER_HUB) {
                            BeginnerHubScreen(
                                language = lang,
                                completedLessonIds = completedLessonIds,
                                onBack = { navController.popBackStack() },
                                onOpenAlphabet = { navController.navigate(AppRoutes.ALPHABET) },
                                onOpenLetterShapes = { navController.navigate(AppRoutes.LETTER_SHAPES) },
                                onOpenHarakat = { navController.navigate(AppRoutes.HARAKAT) },
                                onOpenWordReading = { navController.navigate(AppRoutes.WORD_READING) }
                            )
                        }

                        composable(AppRoutes.ALPHABET) {
                            AlphabetLessonsScreen(
                                language = lang,
                                completedLessonIds = completedLessonIds,
                                onBack = { navController.popBackStack() },
                                onCompleteLesson = { id, track, title ->
                                    viewModel.markLessonCompleted(id, track, title, points = 10)
                                }
                            )
                        }

                        composable(AppRoutes.LETTER_SHAPES) {
                            LetterShapesScreen(
                                language = lang,
                                completedLessonIds = completedLessonIds,
                                onBack = { navController.popBackStack() },
                                onCompleteLesson = { id, track, title ->
                                    viewModel.markLessonCompleted(id, track, title, points = 10)
                                }
                            )
                        }

                        composable(AppRoutes.HARAKAT) {
                            HarakatLessonsScreen(
                                language = lang,
                                completedLessonIds = completedLessonIds,
                                onBack = { navController.popBackStack() },
                                onCompleteLesson = { id, track, title ->
                                    viewModel.markLessonCompleted(id, track, title, points = 10)
                                }
                            )
                        }

                        composable(AppRoutes.WORD_READING) {
                            WordReadingScreen(
                                language = lang,
                                arabicFontScale = preferences.arabicFontScale,
                                completedLessonIds = completedLessonIds,
                                onBack = { navController.popBackStack() },
                                onCompleteLesson = { id, track, title ->
                                    viewModel.markLessonCompleted(id, track, title, points = 15)
                                }
                            )
                        }

                        composable(AppRoutes.ADVANCED_HUB) {
                            AdvancedHubScreen(
                                language = lang,
                                completedLessonIds = completedLessonIds,
                                onBack = { navController.popBackStack() },
                                onOpenTajweed = { navController.navigate(AppRoutes.TAJWEED) },
                                onOpenMakharij = { navController.navigate(AppRoutes.MAKHARIJ) }
                            )
                        }

                        composable(AppRoutes.TAJWEED) {
                            TajweedLessonsScreen(
                                language = lang,
                                completedLessonIds = completedLessonIds,
                                onBack = { navController.popBackStack() },
                                onCompleteLesson = { id, track, title ->
                                    viewModel.markLessonCompleted(id, track, title, points = 15)
                                }
                            )
                        }

                        composable(AppRoutes.MAKHARIJ) {
                            MakharijLessonsScreen(
                                language = lang,
                                completedLessonIds = completedLessonIds,
                                onBack = { navController.popBackStack() },
                                onCompleteLesson = { id, track, title ->
                                    viewModel.markLessonCompleted(id, track, title, points = 15)
                                }
                            )
                        }

                        composable(AppRoutes.QURAN_LIBRARY) {
                            QuranLibraryScreen(
                                preferences = preferences,
                                onBack = { navController.popBackStack() },
                                onPracticeSurahAyah = { surahNum, ayahNum ->
                                    viewModel.selectPracticeSurah(surahNum)
                                    viewModel.selectPracticeAyah(ayahNum)
                                    navController.navigate(AppRoutes.RECITATION_PRACTICE)
                                },
                                onOpenOfflineDownloads = { navController.navigate(AppRoutes.OFFLINE_DOWNLOADS) }
                            )
                        }

                        composable(AppRoutes.RECITATION_PRACTICE) {
                            RecitationPracticeScreen(
                                preferences = preferences,
                                uiState = recitationState,
                                categoryCapabilities = viewModel.categoryCapabilities,
                                onBack = { navController.popBackStack() },
                                onSelectSurah = viewModel::selectPracticeSurah,
                                onSelectAyah = viewModel::selectPracticeAyah,
                                onToggleReferenceNotice = viewModel::toggleReferenceAudioNotice,
                                onToggleWarningSound = viewModel::setWarningSoundEnabled,
                                onStartRecording = viewModel::startRecitationRecording,
                                onTogglePause = viewModel::togglePauseRecitation,
                                onRepeatHighlightedWord = viewModel::repeatHighlightedWordAndContinue,
                                onStopAndSaveRecording = viewModel::stopAndSaveRecitationRecording,
                                onTogglePlaybackLast = { path ->
                                    viewModel.togglePlayback(path, sessionId = null)
                                }
                            )
                        }

                        composable(AppRoutes.PROGRESS) {
                            ProgressScreen(
                                language = lang,
                                progress = progress,
                                recitationState = recitationState,
                                onBack = { navController.popBackStack() },
                                onToggleSessionPlayback = { sessionId, path ->
                                    viewModel.togglePlayback(path, sessionId = sessionId)
                                },
                                onDeleteSession = viewModel::deletePracticeSession
                            )
                        }

                        composable(AppRoutes.OFFLINE_DOWNLOADS) {
                            OfflineDownloadsScreen(
                                language = lang,
                                packages = downloadPackages,
                                pendingSyncCount = progress.pendingSyncCount,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.SETTINGS) {
                            SettingsScreen(
                                preferences = preferences,
                                onBack = { navController.popBackStack() },
                                onLanguageSelected = viewModel::setLanguage,
                                onLevelSelected = viewModel::setLearnerLevel,
                                onThemeSelected = viewModel::setThemePreference,
                                onFontScaleChanged = viewModel::setArabicFontScale,
                                onTranslationsChanged = viewModel::setTranslationVisibility,
                                onWarningSoundChanged = viewModel::setWarningSoundEnabled,
                                onWarningVolumeChanged = viewModel::setWarningVolume,
                                onTestWarningTone = viewModel::testWarningTone,
                                onAutoPauseChanged = viewModel::setAutoPauseOnMistake,
                                onLiveWordAlignmentChanged = viewModel::setLiveWordAlignmentEnabled,
                                onOnlineSpeechConsentChanged = viewModel::setAllowOnlineSpeechProcessing,
                                onResetOnboarding = viewModel::resetOnboarding
                            )
                        }
                    }
                }
            }
        }
    }
