package com.bhaktisangrah.app.data

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

data class ReadSegment(
    val langKey: String, // "sa" | "hi" | "en" | "gu"
    val text: String
)

data class ReadItem(
    val itemIndex: Int, // index inside the reader list (for auto-scroll & highlight)
    val label: String,
    val segments: List<ReadSegment>
)

data class TtsVoiceInfo(
    val name: String,
    val language: String,
    val localeTag: String,
    val isNetworkRequired: Boolean,
    val genderGuess: String, // "female" | "male" | "unknown"
    val displayLabel: String
)

/**
 * Fully offline-capable Android system TextToSpeech controller.
 * Reads any mix of Sanskrit / Hindi / English / Gujarati using the user's
 * installed device TTS engines (Google Speech Services, Hear2Read, Sherpa/Piper system TTS, etc.)
 * with zero internet permission inside Bhakti Sangrah.
 */
class TtsManager(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var rawVoices: Map<String, Voice> = emptyMap()

    var isReady by mutableStateOf(false)
        private set
    var engineName by mutableStateOf("")
        private set
    var availableVoices by mutableStateOf<List<TtsVoiceInfo>>(emptyList())
        private set
    var isActive by mutableStateOf(false)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isPaused by mutableStateOf(false)
        private set
    var currentItemIndex by mutableIntStateOf(-1)
        private set
    var currentItemLabel by mutableStateOf("")
        private set
    var currentLangKey by mutableStateOf("")
        private set
    var errorMessage by mutableStateOf("")
        private set

    private var rawItems: List<ReadItem> = emptyList()
    private var queueItems: List<ReadItem> = emptyList()
    private var activePrefs: AppPreferences = AppPreferences()
    private var currentQueuePos: Int = 0
    private var currentChunks: List<Pair<String, String>> = emptyList()
    private var currentChunkPos: Int = 0
    private var sessionId: Long = 0L
    private var pendingStart: (() -> Unit)? = null

    fun ensureInitialized(onReady: (() -> Unit)? = null) {
        if (isReady && tts != null) {
            refreshVoices()
            onReady?.invoke()
            return
        }
        if (onReady != null) pendingStart = onReady
        if (tts != null) return

        tts = TextToSpeech(context.applicationContext) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts
                    engineName = engine?.defaultEngine ?: ""
                    engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}
                        override fun onDone(utteranceId: String?) {
                            mainHandler.post { handleUtteranceDone(utteranceId) }
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post { handleUtteranceDone(utteranceId) }
                        }
                        override fun onError(utteranceId: String?, errorCode: Int) {
                            mainHandler.post { handleUtteranceDone(utteranceId) }
                        }
                    })
                    isReady = true
                    errorMessage = ""
                    refreshVoices()
                    val pending = pendingStart
                    pendingStart = null
                    pending?.invoke()
                } else {
                    isReady = false
                    errorMessage = "Device TTS engine could not initialize."
                }
            }
        }
    }

    fun refreshVoices() {
        val engine = tts ?: return
        try {
            val all = engine.voices ?: return
            val map = HashMap<String, Voice>(all.size)
            val infos = all
                .filter { v ->
                    val lang = v.locale?.language?.lowercase(Locale.ROOT) ?: ""
                    lang in setOf("sa", "hi", "en", "gu")
                }
                .map { v ->
                    map[v.name] = v
                    val lang = v.locale.language.lowercase(Locale.ROOT)
                    val tag = v.locale.toLanguageTag()
                    val gender = guessGender(v)
                    val offlineTag = if (v.isNetworkConnectionRequired) "Online" else "Offline"
                    val gLabel = when (gender) {
                        "female" -> "Female"
                        "male" -> "Male"
                        else -> "Voice"
                    }
                    val shortCode = v.name.substringAfterLast("-").take(8)
                    TtsVoiceInfo(
                        name = v.name,
                        language = lang,
                        localeTag = tag,
                        isNetworkRequired = v.isNetworkConnectionRequired,
                        genderGuess = gender,
                        displayLabel = "$tag • $gLabel ($shortCode) • $offlineTag"
                    )
                }
                .sortedWith(
                    compareBy<TtsVoiceInfo>(
                        { it.isNetworkRequired },
                        { it.language },
                        { it.localeTag },
                        { it.genderGuess },
                        { it.name }
                    )
                )
            rawVoices = map
            availableVoices = infos
        } catch (_: Exception) {
            availableVoices = emptyList()
        }
    }

    /** Heuristic gender detection from Google/OEM/Indic TTS voice naming conventions. */
    private fun guessGender(v: Voice): String {
        val n = v.name.lowercase(Locale.ROOT)
        val feats = (v.features ?: emptySet()).joinToString(" ").lowercase(Locale.ROOT)
        val combined = "$n $feats"
        return when {
            Regex("\\b(female|woman|girl|priyamvada|kalpana|lekha)\\b").containsMatchIn(combined) -> "female"
            Regex("\\b(male|man|boy|pratham|rohan|hemant|rishi)\\b").containsMatchIn(combined) -> "male"
            // Common Google Speech Services India / US voice suffixes
            n.endsWith("-hia-local") || n.endsWith("-hia-network") ||
                n.endsWith("-hic-local") || n.endsWith("-hic-network") ||
                n.endsWith("-gua-local") || n.endsWith("-gua-network") ||
                n.endsWith("-guc-local") || n.endsWith("-guc-network") ||
                n.endsWith("-ena-local") || n.endsWith("-enc-local") ||
                n.endsWith("-tpf-local") || n.endsWith("-sfg-local") ||
                n.endsWith("-iob-local") || n.endsWith("-iog-local") -> "female"
            n.endsWith("-hib-local") || n.endsWith("-hib-network") ||
                n.endsWith("-hid-local") || n.endsWith("-hid-network") ||
                n.endsWith("-gub-local") || n.endsWith("-gub-network") ||
                n.endsWith("-gud-local") || n.endsWith("-gud-network") ||
                n.endsWith("-enb-local") || n.endsWith("-end-local") ||
                n.endsWith("-tpd-local") || n.endsWith("-iom-local") ||
                n.endsWith("-iol-local") -> "male"
            else -> "unknown"
        }
    }

    fun voicesForLang(langKey: String, prefs: AppPreferences): List<TtsVoiceInfo> {
        val direct = availableVoices.filter { v ->
            v.language == langKey && (!prefs.ttsOfflineOnly || !v.isNetworkRequired)
        }
        if (langKey == "sa") {
            // For Sanskrit, also show Hindi voices as fallback because Devanagari reads near-natively!
            val hiFallback = availableVoices.filter { v ->
                v.language == "hi" && (!prefs.ttsOfflineOnly || !v.isNetworkRequired)
            }
            return (direct + hiFallback).distinctBy { it.name }
        }
        return direct
    }

    fun hasNativeVoice(langKey: String, offlineOnly: Boolean): Boolean =
        availableVoices.any { it.language == langKey && (!offlineOnly || !it.isNetworkRequired) }

    fun updateLivePrefs(prefs: AppPreferences) {
        val prev = activePrefs
        activePrefs = prefs
        tts?.setSpeechRate(prefs.ttsRate.coerceIn(0.6f, 1.6f))
        tts?.setPitch(prefs.ttsPitch.coerceIn(0.7f, 1.3f))

        val langsChanged = prev.ttsReadSanskrit != prefs.ttsReadSanskrit ||
            prev.ttsReadHindi != prefs.ttsReadHindi ||
            prev.ttsReadEnglish != prefs.ttsReadEnglish ||
            prev.ttsReadGujarati != prefs.ttsReadGujarati

        if (isActive && langsChanged && rawItems.isNotEmpty()) {
            val anchorIdx = currentItemIndex
            val refiltered = rawItems.mapNotNull { item ->
                val segs = item.segments.filter { prefs.isTtsLangEnabled(it.langKey) && it.text.isNotBlank() }
                if (segs.isEmpty()) null else item.copy(segments = segs)
            }
            if (refiltered.isEmpty()) {
                stop()
                return
            }
            val nextPos = refiltered.indexOfFirst { it.itemIndex >= anchorIdx }.takeIf { it >= 0 } ?: 0
            queueItems = refiltered
            currentQueuePos = nextPos
            currentChunks = emptyList()
            currentChunkPos = 0
            if (isPlaying) {
                sessionId++
                tts?.stop()
                speakCurrentItem()
            } else {
                // Keep UI label synced while paused
                currentItemIndex = refiltered[nextPos].itemIndex
                currentItemLabel = refiltered[nextPos].label
                currentLangKey = refiltered[nextPos].segments.firstOrNull()?.langKey ?: ""
            }
        }
    }

    /** Returns false if none of the enabled languages exist in the provided items. */
    fun startReading(items: List<ReadItem>, prefs: AppPreferences, startIndex: Int = 0): Boolean {
        val filtered = items.mapNotNull { item ->
            val segs = item.segments.filter { prefs.isTtsLangEnabled(it.langKey) && it.text.isNotBlank() }
            if (segs.isEmpty()) null else item.copy(segments = segs)
        }
        if (filtered.isEmpty()) return false

        rawItems = items
        queueItems = filtered
        activePrefs = prefs
        currentQueuePos = filtered.indexOfFirst { it.itemIndex >= startIndex }.takeIf { it >= 0 } ?: 0
        isActive = true
        isPaused = false
        isPlaying = true
        errorMessage = ""

        ensureInitialized {
            speakCurrentItem()
        }
        return true
    }

    fun pause() {
        if (!isActive || !isPlaying) return
        sessionId++
        tts?.stop()
        isPlaying = false
        isPaused = true
    }

    fun resume() {
        if (!isActive || !isPaused) return
        isPaused = false
        isPlaying = true
        ensureInitialized {
            if (currentChunks.isEmpty()) speakCurrentItem() else speakCurrentChunk()
        }
    }

    fun stop() {
        sessionId++
        tts?.stop()
        isActive = false
        isPlaying = false
        isPaused = false
        currentItemIndex = -1
        currentItemLabel = ""
        currentLangKey = ""
        rawItems = emptyList()
        queueItems = emptyList()
        currentChunks = emptyList()
        currentChunkPos = 0
    }

    fun skipNext() {
        if (!isActive || queueItems.isEmpty()) return
        if (currentQueuePos < queueItems.lastIndex) {
            currentQueuePos++
            isPaused = false
            isPlaying = true
            speakCurrentItem()
        } else {
            stop()
        }
    }

    fun skipPrev() {
        if (!isActive || queueItems.isEmpty()) return
        if (currentQueuePos > 0) currentQueuePos--
        isPaused = false
        isPlaying = true
        speakCurrentItem()
    }

    fun speakSample(langKey: String, prefs: AppPreferences) {
        activePrefs = prefs
        val sample = when (langKey) {
            "sa" -> "नारायणं नमस्कृत्य नरं चैव नरोत्तमम्"
            "hi" -> "जय हनुमान ज्ञान गुन सागर, जय कपीस तिहुँ लोक उजागर।"
            "gu" -> "શ્રી પરાશરજી બોલ્યા, તમામ ભૂતોનો પ્રલય ત્રણ પ્રકારનો હોય છે."
            else -> "Thus begins the sacred verse, read aloud offline on your device."
        }
        ensureInitialized {
            sessionId++
            val sid = sessionId
            applyVoiceFor(langKey, prefs)
            tts?.speak(sample, TextToSpeech.QUEUE_FLUSH, null, "sample_${sid}_0")
        }
    }

    fun openSystemTtsSettings() {
        try {
            val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            errorMessage = "Could not open phone TTS settings."
        }
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    private fun speakCurrentItem() {
        val item = queueItems.getOrNull(currentQueuePos) ?: run {
            stop()
            return
        }
        currentItemIndex = item.itemIndex
        currentItemLabel = item.label
        val chunks = ArrayList<Pair<String, String>>()
        for (seg in item.segments) {
            val clean = cleanForSpeech(seg.text)
            if (clean.isBlank()) continue
            splitLongText(clean).forEach { part ->
                chunks.add(seg.langKey to part)
            }
        }
        if (chunks.isEmpty()) {
            advanceToNextItem()
            return
        }
        currentChunks = chunks
        currentChunkPos = 0
        speakCurrentChunk()
    }

    private fun speakCurrentChunk() {
        val engine = tts ?: return
        val pair = currentChunks.getOrNull(currentChunkPos) ?: run {
            advanceToNextItem()
            return
        }
        val (langKey, text) = pair
        currentLangKey = langKey
        sessionId++
        val sid = sessionId
        applyVoiceFor(langKey, activePrefs)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bs_${sid}_$currentChunkPos")
    }

    private fun handleUtteranceDone(utteranceId: String?) {
        if (!isPlaying || utteranceId == null || !utteranceId.startsWith("bs_${sessionId}_")) return
        if (currentChunkPos < currentChunks.lastIndex) {
            currentChunkPos++
            speakCurrentChunk()
        } else {
            advanceToNextItem()
        }
    }

    private fun advanceToNextItem() {
        if (currentQueuePos < queueItems.lastIndex) {
            currentQueuePos++
            speakCurrentItem()
        } else {
            stop()
        }
    }

    private fun applyVoiceFor(langKey: String, prefs: AppPreferences) {
        val engine = tts ?: return
        engine.setSpeechRate(prefs.ttsRate.coerceIn(0.6f, 1.6f))
        engine.setPitch(prefs.ttsPitch.coerceIn(0.7f, 1.3f))

        val explicitName = prefs.selectedVoiceFor(langKey)
        val explicitVoice = rawVoices[explicitName]
        if (explicitVoice != null && (!prefs.ttsOfflineOnly || !explicitVoice.isNetworkConnectionRequired)) {
            engine.voice = explicitVoice
            return
        }

        // Otherwise pick best installed voice matching language + gender preference
        val pool = voicesForLang(langKey, prefs)
        val preferred = when (prefs.ttsVoiceGender) {
            "female" -> pool.firstOrNull { it.language == langKey && it.genderGuess == "female" }
                ?: pool.firstOrNull { it.genderGuess == "female" }
                ?: pool.firstOrNull()
            "male" -> pool.firstOrNull { it.language == langKey && it.genderGuess == "male" }
                ?: pool.firstOrNull { it.genderGuess == "male" }
                ?: pool.firstOrNull()
            else -> pool.firstOrNull { it.language == langKey } ?: pool.firstOrNull()
        }

        val chosen = preferred?.let { rawVoices[it.name] }
        if (chosen != null) {
            engine.voice = chosen
        } else {
            val fallbackLocale = when (langKey) {
                "sa" -> Locale("hi", "IN")
                "hi" -> Locale("hi", "IN")
                "gu" -> Locale("gu", "IN")
                else -> Locale("en", "IN")
            }
            engine.language = fallbackLocale
        }
    }

    private fun cleanForSpeech(raw: String): String = raw
        .replace(Regex("[॥।|]+"), ". ")
        .replace(Regex("[०-९]+\\.?"), " ")
        .replace(Regex("\\[|\\]"), " ")
        .replace(Regex("\\s*\\n\\s*"), ", ")
        .replace(Regex("\\s+"), " ")
        .replace(Regex("([.,])\\s*([.,])+"), "$1")
        .trim()

    private fun splitLongText(text: String, maxLen: Int = 1800): List<String> {
        if (text.length <= maxLen) return listOf(text)
        val parts = ArrayList<String>()
        var start = 0
        while (start < text.length) {
            var end = (start + maxLen).coerceAtMost(text.length)
            if (end < text.length) {
                val period = text.lastIndexOf('.', end)
                val space = text.lastIndexOf(' ', end)
                end = when {
                    period > start + maxLen / 2 -> period + 1
                    space > start + maxLen / 2 -> space
                    else -> end
                }
            }
            val chunk = text.substring(start, end).trim()
            if (chunk.isNotEmpty()) parts.add(chunk)
            start = end
        }
        return parts
    }
}
