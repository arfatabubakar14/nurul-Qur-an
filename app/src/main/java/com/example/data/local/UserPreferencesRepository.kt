package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AppLanguage
import com.example.core.model.LearnerLevel
import com.example.core.model.RiwayahStandard
import com.example.core.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nurul_quran_preferences"
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val learnerLevel: LearnerLevel = LearnerLevel.COMPLETE_BEGINNER,
    val hasCompletedOnboarding: Boolean = false,
    val arabicFontScale: Float = 1.0f,
    val themePreference: ThemePreference = ThemePreference.WARM_LIGHT,
    val preferredRiwayah: RiwayahStandard = RiwayahStandard.HAFS_AN_ASIM,
    val showEnglishTranslation: Boolean = true,
    val showHausaTranslation: Boolean = true,
    // Stage 2: Live Recitation Listening & Warning Preferences
    val warningSoundEnabled: Boolean = true,
    val warningVolume: Float = 0.75f,
    val autoPauseOnMistake: Boolean = false,
    val liveWordAlignmentEnabled: Boolean = true,
    val allowOnlineSpeechProcessing: Boolean = false,
    val confidenceThreshold: Float = 0.80f
)

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.userPrefsDataStore)

    private object Keys {
        val LANGUAGE = stringPreferencesKey("ui_language")
        val LEARNER_LEVEL = stringPreferencesKey("learner_level")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val ARABIC_FONT_SCALE = floatPreferencesKey("arabic_font_scale")
        val THEME_PREF = stringPreferencesKey("theme_preference")
        val RIWAYAH = stringPreferencesKey("preferred_riwayah")
        val SHOW_ENGLISH = booleanPreferencesKey("show_english_translation")
        val SHOW_HAUSA = booleanPreferencesKey("show_hausa_translation")
        val WARNING_SOUND_ENABLED = booleanPreferencesKey("warning_sound_enabled")
        val WARNING_VOLUME = floatPreferencesKey("warning_volume")
        val AUTO_PAUSE_ON_MISTAKE = booleanPreferencesKey("auto_pause_on_mistake")
        val LIVE_WORD_ALIGNMENT = booleanPreferencesKey("live_word_alignment_enabled")
        val ALLOW_ONLINE_SPEECH = booleanPreferencesKey("allow_online_speech_processing")
        val CONFIDENCE_THRESHOLD = floatPreferencesKey("confidence_threshold")
    }

    val userPreferences: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.code),
            learnerLevel = LearnerLevel.fromId(
                prefs[Keys.LEARNER_LEVEL] ?: LearnerLevel.COMPLETE_BEGINNER.id
            ),
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            arabicFontScale = (prefs[Keys.ARABIC_FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f),
            themePreference = ThemePreference.fromId(
                prefs[Keys.THEME_PREF] ?: ThemePreference.WARM_LIGHT.id
            ),
            preferredRiwayah = RiwayahStandard.fromId(
                prefs[Keys.RIWAYAH] ?: RiwayahStandard.HAFS_AN_ASIM.id
            ),
            showEnglishTranslation = prefs[Keys.SHOW_ENGLISH] ?: true,
            showHausaTranslation = prefs[Keys.SHOW_HAUSA] ?: true,
            warningSoundEnabled = prefs[Keys.WARNING_SOUND_ENABLED] ?: true,
            warningVolume = (prefs[Keys.WARNING_VOLUME] ?: 0.75f).coerceIn(0f, 1f),
            autoPauseOnMistake = prefs[Keys.AUTO_PAUSE_ON_MISTAKE] ?: false,
            liveWordAlignmentEnabled = prefs[Keys.LIVE_WORD_ALIGNMENT] ?: true,
            allowOnlineSpeechProcessing = prefs[Keys.ALLOW_ONLINE_SPEECH] ?: false,
            confidenceThreshold = (prefs[Keys.CONFIDENCE_THRESHOLD] ?: 0.80f).coerceIn(0.65f, 0.95f)
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setLearnerLevel(level: LearnerLevel) {
        dataStore.edit { it[Keys.LEARNER_LEVEL] = level.id }
    }

    suspend fun completeOnboarding(language: AppLanguage, level: LearnerLevel) {
        dataStore.edit {
            it[Keys.LANGUAGE] = language.code
            it[Keys.LEARNER_LEVEL] = level.id
            it[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun resetOnboarding() {
        dataStore.edit { it[Keys.ONBOARDING_DONE] = false }
    }

    suspend fun setArabicFontScale(scale: Float) {
        dataStore.edit {
            it[Keys.ARABIC_FONT_SCALE] = scale.coerceIn(0.85f, 1.45f)
        }
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        dataStore.edit { it[Keys.THEME_PREF] = preference.id }
    }

    suspend fun setTranslationVisibility(showEnglish: Boolean, showHausa: Boolean) {
        dataStore.edit {
            it[Keys.SHOW_ENGLISH] = showEnglish
            it[Keys.SHOW_HAUSA] = showHausa
        }
    }

    suspend fun setWarningSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.WARNING_SOUND_ENABLED] = enabled }
    }

    suspend fun setWarningVolume(volume: Float) {
        dataStore.edit { it[Keys.WARNING_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setAutoPauseOnMistake(enabled: Boolean) {
        dataStore.edit { it[Keys.AUTO_PAUSE_ON_MISTAKE] = enabled }
    }

    suspend fun setLiveWordAlignmentEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.LIVE_WORD_ALIGNMENT] = enabled }
    }

    suspend fun setAllowOnlineSpeechProcessing(allowed: Boolean) {
        dataStore.edit { it[Keys.ALLOW_ONLINE_SPEECH] = allowed }
    }
}
