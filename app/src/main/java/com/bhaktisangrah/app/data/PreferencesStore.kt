package com.bhaktisangrah.app.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppPreferences(
    val isDarkMode: Boolean = false,
    val fontSizeSp: Float = 22f,
    val keepScreenOn: Boolean = true,
    val language: AppLanguage = AppLanguage.HINDI,
    val totalPaathCount: Int = 0,
    val todayPaathCount: Int = 0,
    // Voice Read-Aloud ("Dictation") settings — 100% on-device Android TTS
    val ttsReadSanskrit: Boolean = true,
    val ttsReadHindi: Boolean = true,
    val ttsReadEnglish: Boolean = true,
    val ttsReadGujarati: Boolean = true,
    val ttsVoiceGender: String = "any", // "any" | "female" | "male"
    val ttsOfflineOnly: Boolean = true,
    val ttsVoiceSa: String = "",
    val ttsVoiceHi: String = "",
    val ttsVoiceEn: String = "",
    val ttsVoiceGu: String = "",
    val ttsRate: Float = 0.9f,
    val ttsPitch: Float = 1.0f
) {
    fun isTtsLangEnabled(langKey: String): Boolean = when (langKey) {
        "sa" -> ttsReadSanskrit
        "hi" -> ttsReadHindi
        "en" -> ttsReadEnglish
        "gu" -> ttsReadGujarati
        else -> false
    }

    fun selectedVoiceFor(langKey: String): String = when (langKey) {
        "sa" -> ttsVoiceSa
        "hi" -> ttsVoiceHi
        "en" -> ttsVoiceEn
        "gu" -> ttsVoiceGu
        else -> ""
    }
}

class PreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences("bhakti_sangrah_prefs", Context.MODE_PRIVATE)

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun load(): AppPreferences {
        val savedDate = prefs.getString(KEY_LAST_DATE, "")
        val today = todayKey()
        val todayCount = if (savedDate == today) prefs.getInt(KEY_TODAY_COUNT, 0) else 0
        return AppPreferences(
            isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false),
            fontSizeSp = prefs.getFloat(KEY_FONT_SIZE, 22f).coerceIn(16f, 34f),
            keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, true),
            language = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.HINDI.code)),
            totalPaathCount = prefs.getInt(KEY_TOTAL_COUNT, 0),
            todayPaathCount = todayCount,
            ttsReadSanskrit = prefs.getBoolean(KEY_TTS_SA, true),
            ttsReadHindi = prefs.getBoolean(KEY_TTS_HI, true),
            ttsReadEnglish = prefs.getBoolean(KEY_TTS_EN, true),
            ttsReadGujarati = prefs.getBoolean(KEY_TTS_GU, true),
            ttsVoiceGender = prefs.getString(KEY_TTS_GENDER, "any") ?: "any",
            ttsOfflineOnly = prefs.getBoolean(KEY_TTS_OFFLINE_ONLY, true),
            ttsVoiceSa = prefs.getString(KEY_TTS_VOICE_SA, "") ?: "",
            ttsVoiceHi = prefs.getString(KEY_TTS_VOICE_HI, "") ?: "",
            ttsVoiceEn = prefs.getString(KEY_TTS_VOICE_EN, "") ?: "",
            ttsVoiceGu = prefs.getString(KEY_TTS_VOICE_GU, "") ?: "",
            ttsRate = prefs.getFloat(KEY_TTS_RATE, 0.9f).coerceIn(0.6f, 1.6f),
            ttsPitch = prefs.getFloat(KEY_TTS_PITCH, 1.0f).coerceIn(0.7f, 1.3f)
        )
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    fun setFontSize(sizeSp: Float) {
        prefs.edit().putFloat(KEY_FONT_SIZE, sizeSp.coerceIn(16f, 34f)).apply()
    }

    fun setKeepScreenOn(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, enabled).apply()
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun saveTtsPrefs(p: AppPreferences) {
        prefs.edit()
            .putBoolean(KEY_TTS_SA, p.ttsReadSanskrit)
            .putBoolean(KEY_TTS_HI, p.ttsReadHindi)
            .putBoolean(KEY_TTS_EN, p.ttsReadEnglish)
            .putBoolean(KEY_TTS_GU, p.ttsReadGujarati)
            .putString(KEY_TTS_GENDER, p.ttsVoiceGender)
            .putBoolean(KEY_TTS_OFFLINE_ONLY, p.ttsOfflineOnly)
            .putString(KEY_TTS_VOICE_SA, p.ttsVoiceSa)
            .putString(KEY_TTS_VOICE_HI, p.ttsVoiceHi)
            .putString(KEY_TTS_VOICE_EN, p.ttsVoiceEn)
            .putString(KEY_TTS_VOICE_GU, p.ttsVoiceGu)
            .putFloat(KEY_TTS_RATE, p.ttsRate.coerceIn(0.6f, 1.6f))
            .putFloat(KEY_TTS_PITCH, p.ttsPitch.coerceIn(0.7f, 1.3f))
            .apply()
    }

    fun updatePaathCount(delta: Int): Pair<Int, Int> {
        val current = load()
        val newTotal = (current.totalPaathCount + delta).coerceAtLeast(0)
        val newToday = (current.todayPaathCount + delta).coerceAtLeast(0)
        prefs.edit()
            .putInt(KEY_TOTAL_COUNT, newTotal)
            .putInt(KEY_TODAY_COUNT, newToday)
            .putString(KEY_LAST_DATE, todayKey())
            .apply()
        return newTotal to newToday
    }

    fun resetTodayCount(): Pair<Int, Int> {
        val current = load()
        prefs.edit()
            .putInt(KEY_TODAY_COUNT, 0)
            .putString(KEY_LAST_DATE, todayKey())
            .apply()
        return current.totalPaathCount to 0
    }

    companion object {
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_FONT_SIZE = "font_size_sp"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_TOTAL_COUNT = "total_paath_count"
        private const val KEY_TODAY_COUNT = "today_paath_count"
        private const val KEY_LAST_DATE = "last_paath_date"
        private const val KEY_TTS_SA = "tts_read_sa"
        private const val KEY_TTS_HI = "tts_read_hi"
        private const val KEY_TTS_EN = "tts_read_en"
        private const val KEY_TTS_GU = "tts_read_gu"
        private const val KEY_TTS_GENDER = "tts_voice_gender"
        private const val KEY_TTS_OFFLINE_ONLY = "tts_offline_only"
        private const val KEY_TTS_VOICE_SA = "tts_voice_sa"
        private const val KEY_TTS_VOICE_HI = "tts_voice_hi"
        private const val KEY_TTS_VOICE_EN = "tts_voice_en"
        private const val KEY_TTS_VOICE_GU = "tts_voice_gu"
        private const val KEY_TTS_RATE = "tts_rate"
        private const val KEY_TTS_PITCH = "tts_pitch"
    }
}
