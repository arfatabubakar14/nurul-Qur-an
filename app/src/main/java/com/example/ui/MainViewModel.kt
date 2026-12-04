package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ads.AdSlotProvider
import com.example.core.ads.Stage1NoOpAdSlotProvider
import com.example.core.assessment.AssessmentCategoryCapability
import com.example.core.assessment.AssessmentFinding
import com.example.core.assessment.DetectionCertainty
import com.example.core.assessment.LiveAssessmentSessionConfig
import com.example.core.assessment.RecitationAssessmentEngine
import com.example.core.assessment.RecitationAssessmentRequest
import com.example.core.assessment.RecitationAssessmentResult
import com.example.core.assessment.Stage2StreamingAssessmentEngine
import com.example.core.model.AppLanguage
import com.example.core.model.LearnerLevel
import com.example.core.model.ThemePreference
import com.example.data.content.VerifiedQuranCatalog
import com.example.data.local.DownloadPackageEntity
import com.example.data.local.QuranLearningDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.AudioPracticeManager
import com.example.data.repository.DeviceSpeechRecognitionBridge
import com.example.data.repository.LearningProgressSnapshot
import com.example.data.repository.LearningRepository
import com.example.data.repository.WarningTonePlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecitationPracticeUiState(
    val selectedSurahNumber: Int = 1,
    val selectedAyahNumber: Int = 1,
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedSeconds: Int = 0,
    val micAmplitude: Float = 0f,
    val lastRecordedFilePath: String? = null,
    val isPlayingBack: Boolean = false,
    val playingSessionId: Long? = null,
    val referenceAudioMessageVisible: Boolean = false,
    val currentWordIndex: Int? = null,
    val highlightedMistakeWordIndex: Int? = null,
    val activeFinding: AssessmentFinding? = null,
    val uncertainNotice: AssessmentFinding? = null,
    val liveRecognizedText: String = "",
    val speechBridgeStatus: String? = null,
    val isDeviceSpeechAvailable: Boolean = false,
    val lastAssessmentResult: RecitationAssessmentResult? = null,
    val errorMessage: String? = null,
    val savedBannerVisible: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = QuranLearningDatabase.getInstance(application)
    private val preferencesRepository = UserPreferencesRepository(application)
    private val learningRepository = LearningRepository(
        progressDao = database.progressDao(),
        downloadPackageDao = database.downloadPackageDao(),
        syncQueueDao = database.syncQueueDao()
    )
    private val audioPracticeManager = AudioPracticeManager(application)
    private val warningTonePlayer = WarningTonePlayer()
    private val speechBridge = DeviceSpeechRecognitionBridge(application)

    val recitationAssessmentEngine: RecitationAssessmentEngine = Stage2StreamingAssessmentEngine()
    val adSlotProvider: AdSlotProvider = Stage1NoOpAdSlotProvider()

    val userPreferences: StateFlow<UserPreferences> = preferencesRepository.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val progressSnapshot: StateFlow<LearningProgressSnapshot> = learningRepository.progressSnapshot
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LearningProgressSnapshot(
                completedLessons = emptyList(),
                practiceSessions = emptyList(),
                totalPoints = 0,
                currentStreakDays = 0,
                unlockedMilestones = emptyList(),
                allMilestones = learningRepository.allMilestones,
                pendingSyncCount = 0
            )
        )

    val downloadPackages: StateFlow<List<DownloadPackageEntity>> = learningRepository.downloadPackages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _recitationState = MutableStateFlow(
        RecitationPracticeUiState(
            isDeviceSpeechAvailable = speechBridge.isAvailableOnDevice()
        )
    )
    val recitationState: StateFlow<RecitationPracticeUiState> = _recitationState.asStateFlow()

    val categoryCapabilities: List<AssessmentCategoryCapability> =
        recitationAssessmentEngine.getCategoryCapabilities()

    private var recordingTickerJob: Job? = null
    private var sessionStartMillis: Long = 0L

    init {
        viewModelScope.launch {
            learningRepository.ensureDownloadCatalogSeeded()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setLanguage(language) }
    }

    fun setLearnerLevel(level: LearnerLevel) {
        viewModelScope.launch { preferencesRepository.setLearnerLevel(level) }
    }

    fun completeOnboarding(language: AppLanguage, level: LearnerLevel) {
        viewModelScope.launch { preferencesRepository.completeOnboarding(language, level) }
    }

    fun resetOnboarding() {
        viewModelScope.launch { preferencesRepository.resetOnboarding() }
    }

    fun setArabicFontScale(scale: Float) {
        viewModelScope.launch { preferencesRepository.setArabicFontScale(scale) }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch { preferencesRepository.setThemePreference(preference) }
    }

    fun setTranslationVisibility(showEnglish: Boolean, showHausa: Boolean) {
        viewModelScope.launch { preferencesRepository.setTranslationVisibility(showEnglish, showHausa) }
    }

    fun setWarningSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setWarningSoundEnabled(enabled) }
    }

    fun setWarningVolume(volume: Float) {
        viewModelScope.launch { preferencesRepository.setWarningVolume(volume) }
    }

    fun testWarningTone() {
        val prefs = userPreferences.value
        if (prefs.warningSoundEnabled) {
            warningTonePlayer.playGentleWarningChime(prefs.warningVolume, forcePlay = true)
        }
    }

    fun setAutoPauseOnMistake(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoPauseOnMistake(enabled) }
    }

    fun setLiveWordAlignmentEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setLiveWordAlignmentEnabled(enabled) }
    }

    fun setAllowOnlineSpeechProcessing(allowed: Boolean) {
        viewModelScope.launch { preferencesRepository.setAllowOnlineSpeechProcessing(allowed) }
    }

    fun markLessonCompleted(lessonId: String, trackId: String, title: String, points: Int = 10) {
        viewModelScope.launch {
            learningRepository.markLessonCompleted(lessonId, trackId, title, points)
        }
    }

    fun selectPracticeSurah(surahNumber: Int) {
        if (_recitationState.value.isRecording) return
        _recitationState.update {
            it.copy(
                selectedSurahNumber = surahNumber,
                selectedAyahNumber = 1,
                currentWordIndex = null,
                highlightedMistakeWordIndex = null,
                activeFinding = null,
                uncertainNotice = null,
                liveRecognizedText = "",
                savedBannerVisible = false,
                errorMessage = null
            )
        }
    }

    fun selectPracticeAyah(ayahNumber: Int) {
        if (_recitationState.value.isRecording) return
        _recitationState.update {
            it.copy(
                selectedAyahNumber = ayahNumber,
                currentWordIndex = null,
                highlightedMistakeWordIndex = null,
                activeFinding = null,
                uncertainNotice = null,
                liveRecognizedText = "",
                savedBannerVisible = false,
                errorMessage = null
            )
        }
    }

    fun toggleReferenceAudioNotice() {
        _recitationState.update {
            it.copy(referenceAudioMessageVisible = !it.referenceAudioMessageVisible)
        }
    }

    fun startRecitationRecording() {
        val state = _recitationState.value
        val prefs = userPreferences.value
        val surah = VerifiedQuranCatalog.practiceReadySurahs
            .firstOrNull { it.number == state.selectedSurahNumber }
        val expectedText = surah?.ayahs
            ?.firstOrNull { it.ayahNumber == state.selectedAyahNumber }
            ?.arabicUthmaniText
            .orEmpty()

        sessionStartMillis = System.currentTimeMillis()
        recitationAssessmentEngine.startLiveSession(
            LiveAssessmentSessionConfig(
                surahNumber = state.selectedSurahNumber,
                ayahNumber = state.selectedAyahNumber,
                expectedArabicText = expectedText,
                riwayah = prefs.preferredRiwayah,
                confidenceThreshold = prefs.confidenceThreshold,
                allowOnlineSpeechProcessing = prefs.allowOnlineSpeechProcessing
            )
        )

        val result = audioPracticeManager.startStreamingRecording(
            surahNumber = state.selectedSurahNumber,
            ayahNumber = state.selectedAyahNumber,
            onChunkReady = { chunk ->
                val update = recitationAssessmentEngine.analyzeAudioChunk(chunk)
                if (update.noiseTooHigh && update.finding != null) {
                    _recitationState.update {
                        it.copy(uncertainNotice = update.finding)
                    }
                }
            },
            onRecordingError = { msg ->
                _recitationState.update { it.copy(errorMessage = msg, isRecording = false) }
            }
        )

        result.onSuccess {
            var speechNote: String? = null
            if (prefs.liveWordAlignmentEnabled) {
                if (speechBridge.isAvailableOnDevice()) {
                    speechBridge.startListening(
                        preferOffline = !prefs.allowOnlineSpeechProcessing,
                        onPartialResult = { transcript, confidence ->
                            handleLiveTranscript(transcript, confidence)
                        },
                        onStatusError = { msg ->
                            _recitationState.update { it.copy(speechBridgeStatus = msg) }
                        }
                    )
                } else {
                    speechNote = "Device speech recognition unavailable; recording locally without simulated word errors."
                }
            }

            _recitationState.update {
                it.copy(
                    isRecording = true,
                    isPaused = false,
                    elapsedSeconds = 0,
                    micAmplitude = 0f,
                    isPlayingBack = false,
                    playingSessionId = null,
                    currentWordIndex = null,
                    highlightedMistakeWordIndex = null,
                    activeFinding = null,
                    uncertainNotice = null,
                    liveRecognizedText = "",
                    speechBridgeStatus = speechNote,
                    errorMessage = null,
                    savedBannerVisible = false
                )
            }

            recordingTickerJob?.cancel()
            recordingTickerJob = viewModelScope.launch {
                var ticks = 0
                while (true) {
                    delay(200)
                    if (!_recitationState.value.isPaused) {
                        ticks++
                    }
                    val amp = audioPracticeManager.getMaxAmplitudeNormalized()
                    _recitationState.update {
                        it.copy(
                            micAmplitude = amp,
                            elapsedSeconds = ticks / 5
                        )
                    }
                }
            }
        }.onFailure { err ->
            _recitationState.update {
                it.copy(errorMessage = err.localizedMessage ?: "Unable to access microphone")
            }
        }
    }

    private fun handleLiveTranscript(transcript: String, confidence: Float) {
        viewModelScope.launch {
            val timestamp = (System.currentTimeMillis() - sessionStartMillis).coerceAtLeast(0L)
            val update = recitationAssessmentEngine.analyzePartialTranscript(
                transcript = transcript,
                recognizerConfidence = confidence,
                timestampMillis = timestamp
            )
            val prefs = userPreferences.value
            val finding = update.finding

            if (finding != null && finding.certainty == DetectionCertainty.CONFIRMED_HIGH_CONFIDENCE) {
                if (finding.shouldPlayWarningTone && prefs.warningSoundEnabled) {
                    warningTonePlayer.playGentleWarningChime(prefs.warningVolume)
                }
                val shouldAutoPause = prefs.autoPauseOnMistake
                if (shouldAutoPause) {
                    audioPracticeManager.setRecordingPaused(true)
                }
                _recitationState.update {
                    it.copy(
                        currentWordIndex = update.currentWordIndex,
                        highlightedMistakeWordIndex = finding.wordIndex,
                        activeFinding = finding,
                        uncertainNotice = null,
                        liveRecognizedText = update.recognizedTranscript,
                        isPaused = if (shouldAutoPause) true else it.isPaused
                    )
                }
            } else if (finding != null && finding.certainty == DetectionCertainty.UNCERTAIN_LOW_CONFIDENCE) {
                // Never interrupt with warning tone on uncertain audio
                _recitationState.update {
                    it.copy(
                        currentWordIndex = update.currentWordIndex,
                        uncertainNotice = finding,
                        liveRecognizedText = update.recognizedTranscript
                    )
                }
            } else {
                _recitationState.update {
                    it.copy(
                        currentWordIndex = update.currentWordIndex,
                        liveRecognizedText = update.recognizedTranscript,
                        uncertainNotice = null
                    )
                }
            }
        }
    }

    fun togglePauseRecitation() {
        val current = _recitationState.value
        if (!current.isRecording) return
        val nextPaused = !current.isPaused
        audioPracticeManager.setRecordingPaused(nextPaused)
        _recitationState.update { it.copy(isPaused = nextPaused) }
    }

    fun repeatHighlightedWordAndContinue() {
        audioPracticeManager.setRecordingPaused(false)
        _recitationState.update {
            it.copy(
                isPaused = false,
                highlightedMistakeWordIndex = null,
                activeFinding = null,
                uncertainNotice = null
            )
        }
    }

    fun stopAndSaveRecitationRecording() {
        recordingTickerJob?.cancel()
        recordingTickerJob = null
        speechBridge.stopListening()

        val state = _recitationState.value
        val duration = state.elapsedSeconds.coerceAtLeast(1)

        viewModelScope.launch {
            val result = audioPracticeManager.stopRecording()
            result.onSuccess { filePath ->
                val surah = VerifiedQuranCatalog.practiceReadySurahs
                    .firstOrNull { it.number == state.selectedSurahNumber }
                val ayahText = surah?.ayahs
                    ?.firstOrNull { it.ayahNumber == state.selectedAyahNumber }
                    ?.arabicUthmaniText
                    .orEmpty()

                learningRepository.recordPracticeSession(
                    surahNumber = state.selectedSurahNumber,
                    surahName = surah?.transliteration ?: "Surah ${state.selectedSurahNumber}",
                    ayahNumber = state.selectedAyahNumber,
                    riwayahId = userPreferences.value.preferredRiwayah.id,
                    durationSeconds = duration,
                    audioFilePath = filePath
                )
                val assessment = recitationAssessmentEngine.finishSession(
                    RecitationAssessmentRequest(
                        audioFilePath = filePath,
                        surahNumber = state.selectedSurahNumber,
                        ayahNumber = state.selectedAyahNumber,
                        expectedArabicText = ayahText,
                        riwayah = userPreferences.value.preferredRiwayah
                    )
                )
                _recitationState.update {
                    it.copy(
                        isRecording = false,
                        isPaused = false,
                        micAmplitude = 0f,
                        lastRecordedFilePath = filePath,
                        lastAssessmentResult = assessment,
                        savedBannerVisible = true,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _recitationState.update {
                    it.copy(
                        isRecording = false,
                        isPaused = false,
                        micAmplitude = 0f,
                        errorMessage = err.localizedMessage ?: "Unable to save recording"
                    )
                }
            }
        }
    }

    fun togglePlayback(filePath: String, sessionId: Long? = null) {
        val current = _recitationState.value
        if (current.isPlayingBack && current.playingSessionId == sessionId) {
            stopPlayback()
            return
        }
        val playResult = audioPracticeManager.playLocalRecording(filePath) {
            _recitationState.update { it.copy(isPlayingBack = false, playingSessionId = null) }
        }
        playResult.onSuccess {
            _recitationState.update {
                it.copy(isPlayingBack = true, playingSessionId = sessionId, errorMessage = null)
            }
        }.onFailure { err ->
            _recitationState.update {
                it.copy(
                    isPlayingBack = false,
                    playingSessionId = null,
                    errorMessage = err.localizedMessage ?: "Audio file unavailable"
                )
            }
        }
    }

    fun stopPlayback() {
        audioPracticeManager.stopPlayback()
        _recitationState.update { it.copy(isPlayingBack = false, playingSessionId = null) }
    }

    fun deletePracticeSession(sessionId: Long) {
        viewModelScope.launch {
            learningRepository.deletePracticeSession(sessionId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        recordingTickerJob?.cancel()
        speechBridge.stopListening()
        audioPracticeManager.release()
    }
}
