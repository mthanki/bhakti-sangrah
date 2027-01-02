package com.bhaktisangrah.app

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.bhaktisangrah.app.data.AppLanguage
import com.bhaktisangrah.app.data.BookmarkEntry
import com.bhaktisangrah.app.data.BookmarkStore
import com.bhaktisangrah.app.data.CatalogEntry
import com.bhaktisangrah.app.data.GitaChapter
import com.bhaktisangrah.app.data.GitaChapterSummary
import com.bhaktisangrah.app.data.MbhEnParva
import com.bhaktisangrah.app.data.MbhEnParvaSummary
import com.bhaktisangrah.app.data.MbhParva
import com.bhaktisangrah.app.data.MbhParvaSummary
import com.bhaktisangrah.app.data.PreferencesStore
import com.bhaktisangrah.app.data.PuranaBook
import com.bhaktisangrah.app.data.PuranaBookSummary
import com.bhaktisangrah.app.data.PuranaHubEntry
import com.bhaktisangrah.app.data.PuranaIndex
import com.bhaktisangrah.app.data.SacredText
import com.bhaktisangrah.app.data.SanskritDictionary
import com.bhaktisangrah.app.data.SanskritPuranaBook
import com.bhaktisangrah.app.data.SanskritPuranaBookSummary
import com.bhaktisangrah.app.data.SanskritPuranaIndex
import com.bhaktisangrah.app.data.TextRepository
import com.bhaktisangrah.app.data.TtsManager
import com.bhaktisangrah.app.ui.components.BookmarksSheet
import com.bhaktisangrah.app.ui.components.ReadingSettingsSheet
import com.bhaktisangrah.app.ui.components.TtsSettingsSheet
import com.bhaktisangrah.app.ui.screens.GitaChapterReaderScreen
import com.bhaktisangrah.app.ui.screens.GitaChaptersScreen
import com.bhaktisangrah.app.ui.screens.HomeScreen
import com.bhaktisangrah.app.ui.screens.MbhChaptersScreen
import com.bhaktisangrah.app.ui.screens.MbhEnReaderScreen
import com.bhaktisangrah.app.ui.screens.MbhEnSectionsScreen
import com.bhaktisangrah.app.ui.screens.MbhParvasScreen
import com.bhaktisangrah.app.ui.screens.MbhReaderScreen
import com.bhaktisangrah.app.ui.screens.PuranaBooksScreen
import com.bhaktisangrah.app.ui.screens.PuranaChaptersScreen
import com.bhaktisangrah.app.ui.screens.PuranaHubScreen
import com.bhaktisangrah.app.ui.screens.PuranaReaderScreen
import com.bhaktisangrah.app.ui.screens.ReaderScreen
import com.bhaktisangrah.app.ui.screens.SanskritPuranaBooksScreen
import com.bhaktisangrah.app.ui.screens.SanskritPuranaChaptersScreen
import com.bhaktisangrah.app.ui.screens.SanskritPuranaReaderScreen
import com.bhaktisangrah.app.ui.theme.BhaktiSangrahTheme
import kotlinx.coroutines.launch

private sealed interface AppScreen {
    data object Home : AppScreen
    data class PaathReader(val entry: CatalogEntry, val text: SacredText) : AppScreen
    data object GitaChapters : AppScreen
    data class GitaReader(val chapterIndex: Int, val chapter: GitaChapter, val initialItemIndex: Int = 0) : AppScreen
    data object MbhParvas : AppScreen
    data class MbhChapters(val parvaSummary: MbhParvaSummary, val parva: MbhParva) : AppScreen
    data class MbhReader(val parvaSummary: MbhParvaSummary, val parva: MbhParva, val chapterIndex: Int, val initialItemIndex: Int = 0) : AppScreen
    data class MbhEnSections(val parvaSummary: MbhEnParvaSummary, val parva: MbhEnParva) : AppScreen
    data class MbhEnReader(val parvaSummary: MbhEnParvaSummary, val parva: MbhEnParva, val sectionIndex: Int, val initialItemIndex: Int = 0) : AppScreen
    data object PuranaHub : AppScreen
    data class SanskritPuranaBooks(val entry: PuranaHubEntry, val index: SanskritPuranaIndex) : AppScreen
    data class SanskritPuranaChapters(
        val entry: PuranaHubEntry,
        val index: SanskritPuranaIndex,
        val bookSummary: SanskritPuranaBookSummary,
        val book: SanskritPuranaBook
    ) : AppScreen
    data class SanskritPuranaReader(
        val entry: PuranaHubEntry,
        val index: SanskritPuranaIndex,
        val bookSummary: SanskritPuranaBookSummary,
        val book: SanskritPuranaBook,
        val chapterIndex: Int,
        val initialItemIndex: Int = 0
    ) : AppScreen
    data class PuranaEnBooks(val entry: PuranaHubEntry, val enIndex: PuranaIndex) : AppScreen
    data class PuranaEnChapters(
        val entry: PuranaHubEntry,
        val enIndex: PuranaIndex,
        val bookSummary: PuranaBookSummary,
        val book: PuranaBook
    ) : AppScreen
    data class PuranaEnReader(
        val entry: PuranaHubEntry,
        val enIndex: PuranaIndex,
        val bookSummary: PuranaBookSummary,
        val book: PuranaBook,
        val chapterIndex: Int,
        val initialItemIndex: Int = 0
    ) : AppScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = TextRepository(applicationContext)
        val dictionary = SanskritDictionary(applicationContext)
        val prefsStore = PreferencesStore(applicationContext)
        val catalog = repository.loadCatalog()
        val gitaIndex = repository.loadGitaIndex()
        val mbhIndex = repository.loadMbhIndex()
        val mbhEnIndex = repository.loadMbhEnIndex()
        val puranaHubCatalog = repository.loadPuranaHubCatalog()

        val paathCache = mutableMapOf<String, SacredText>()
        val gitaCache = mutableMapOf<Int, GitaChapter>()
        var lastMbhParva: MbhParva? = null
        var lastMbhEnParva: MbhEnParva? = null
        var lastPuranaEnIndexKey: String? = null
        var lastPuranaEnIndex: PuranaIndex? = null
        var lastPuranaBookKey: String? = null
        var lastPuranaBook: PuranaBook? = null
        var lastSanskritPuranaIndex: SanskritPuranaIndex? = null
        var lastSanskritPuranaBookKey: String? = null
        var lastSanskritPuranaBook: SanskritPuranaBook? = null

        fun getPaath(entry: CatalogEntry): SacredText =
            paathCache.getOrPut(entry.id) { repository.loadSacredText(entry.assetFile) }

        fun getGitaChapter(summary: GitaChapterSummary): GitaChapter =
            gitaCache.getOrPut(summary.chapter) { repository.loadGitaChapter(summary.assetFile) }

        fun getMbhParva(summary: MbhParvaSummary): MbhParva {
            val cached = lastMbhParva
            if (cached != null && cached.p == summary.parva) return cached
            return repository.loadMbhParva(summary.assetFile).also { lastMbhParva = it }
        }

        fun getMbhEnParva(summary: MbhEnParvaSummary): MbhEnParva {
            val cached = lastMbhEnParva
            if (cached != null && cached.p == summary.parva) return cached
            return repository.loadMbhEnParva(summary.assetFile).also { lastMbhEnParva = it }
        }

        fun getPuranaEnIndex(entry: PuranaHubEntry): PuranaIndex {
            val file = entry.englishIndexFile.ifBlank { "texts/vishnu_purana/index.json" }
            val cached = lastPuranaEnIndex
            if (cached != null && lastPuranaEnIndexKey == file) return cached
            return repository.loadPuranaIndex(file).also {
                lastPuranaEnIndexKey = file
                lastPuranaEnIndex = it
            }
        }

        fun getPuranaEnBook(summary: PuranaBookSummary): PuranaBook {
            val cached = lastPuranaBook
            if (cached != null && lastPuranaBookKey == summary.assetFile) return cached
            return repository.loadPuranaBook(summary.assetFile).also {
                lastPuranaBookKey = summary.assetFile
                lastPuranaBook = it
            }
        }

        fun getSanskritPuranaIndex(entry: PuranaHubEntry): SanskritPuranaIndex {
            val cached = lastSanskritPuranaIndex
            if (cached != null && cached.id == entry.id) return cached
            return repository.loadSanskritPuranaIndex(entry.indexFile).also { lastSanskritPuranaIndex = it }
        }

        fun getSanskritPuranaBook(summary: SanskritPuranaBookSummary): SanskritPuranaBook {
            val cached = lastSanskritPuranaBook
            if (cached != null && lastSanskritPuranaBookKey == summary.assetFile) return cached
            return repository.loadSanskritPuranaBook(summary.assetFile).also {
                lastSanskritPuranaBookKey = summary.assetFile
                lastSanskritPuranaBook = it
            }
        }

        setContent {
            val context = LocalContext.current
            val haptics = LocalHapticFeedback.current
            val scope = rememberCoroutineScope()
            val snackbarHostState = remember { SnackbarHostState() }

            var prefs by remember { mutableStateOf(prefsStore.load()) }
            var screen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
            var mbhEditionEnglish by remember { mutableStateOf(false) }
            var showSettings by remember { mutableStateOf(false) }
            var showTtsSettings by remember { mutableStateOf(false) }
            var showBookmarks by remember { mutableStateOf(false) }
            val ttsManager = remember { TtsManager(applicationContext) }
            val bookmarkStore = remember { BookmarkStore(applicationContext) }

            DisposableEffect(Unit) {
                onDispose { ttsManager.release() }
            }
            LaunchedEffect(screen) {
                ttsManager.stop()
            }

            val isEn = prefs.language == AppLanguage.ENGLISH
            val isReading = screen is AppScreen.PaathReader ||
                screen is AppScreen.GitaReader ||
                screen is AppScreen.MbhReader ||
                screen is AppScreen.MbhEnReader ||
                screen is AppScreen.SanskritPuranaReader ||
                screen is AppScreen.PuranaEnReader

            DisposableEffect(isReading, prefs.keepScreenOn) {
                if (isReading && prefs.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                onDispose { window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
            }

            BackHandler(enabled = screen !is AppScreen.Home) {
                screen = when (val cur = screen) {
                    is AppScreen.GitaReader -> AppScreen.GitaChapters
                    is AppScreen.MbhReader -> AppScreen.MbhChapters(cur.parvaSummary, cur.parva)
                    is AppScreen.MbhChapters -> AppScreen.MbhParvas
                    is AppScreen.MbhEnReader -> AppScreen.MbhEnSections(cur.parvaSummary, cur.parva)
                    is AppScreen.MbhEnSections -> AppScreen.MbhParvas
                    is AppScreen.SanskritPuranaReader -> AppScreen.SanskritPuranaChapters(cur.entry, cur.index, cur.bookSummary, cur.book)
                    is AppScreen.SanskritPuranaChapters -> {
                        if (cur.index.books.size == 1) AppScreen.PuranaHub
                        else AppScreen.SanskritPuranaBooks(cur.entry, cur.index)
                    }
                    is AppScreen.SanskritPuranaBooks -> AppScreen.PuranaHub
                    is AppScreen.PuranaEnReader -> AppScreen.PuranaEnChapters(cur.entry, cur.enIndex, cur.bookSummary, cur.book)
                    is AppScreen.PuranaEnChapters -> {
                        if (cur.enIndex.books.size == 1) AppScreen.PuranaHub
                        else AppScreen.PuranaEnBooks(cur.entry, cur.enIndex)
                    }
                    is AppScreen.PuranaEnBooks -> AppScreen.PuranaHub
                    is AppScreen.PuranaHub -> AppScreen.Home
                    else -> AppScreen.Home
                }
            }

            fun showMessage(msg: String) {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(msg)
                }
            }

            fun setLanguage(lang: AppLanguage) {
                prefsStore.setLanguage(lang)
                prefs = prefs.copy(language = lang)
            }

            fun toggleDarkMode() {
                val next = !prefs.isDarkMode
                prefsStore.setDarkMode(next)
                prefs = prefs.copy(isDarkMode = next)
            }

            fun shareFullText(text: SacredText) {
                val formatted = buildString {
                    appendLine("॥ ${text.title} ॥")
                    appendLine(text.subtitle)
                    appendLine()
                    text.sections.forEach { section ->
                        appendLine(section.heading)
                        section.verses.forEach { verse ->
                            verse.lines.forEachIndexed { idx, line ->
                                val out = if (section.showNumbers && idx == verse.lines.lastIndex) {
                                    "$line ${verse.numeral} ॥".replace("॥ ${verse.numeral} ॥", "॥${verse.numeral}॥")
                                } else line
                                appendLine(out)
                            }
                            appendLine()
                        }
                    }
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, formatted.trim())
                }
                context.startActivity(Intent.createChooser(intent, if (isEn) "Share" else "साझा करें"))
            }

            fun updateCount(delta: Int) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                val (total, today) = prefsStore.updatePaathCount(delta)
                prefs = prefs.copy(totalPaathCount = total, todayPaathCount = today)
                if (delta > 0) showMessage(if (isEn) "Jai Shri Ram! Reading count updated" else "जय श्री राम! पाठ संख्या जोड़ी गई")
            }

            fun resetToday() {
                val (total, today) = prefsStore.resetTodayCount()
                prefs = prefs.copy(totalPaathCount = total, todayPaathCount = today)
                showMessage(if (isEn) "Today's count reset" else "आज की पाठ संख्या रीसेट की गई")
            }

            fun openBookmark(bm: BookmarkEntry) {
                try {
                    when (bm.kind) {
                        "gita" -> {
                            val sum = gitaIndex.chapters.getOrNull(bm.chapterIndex) ?: return
                            screen = AppScreen.GitaReader(bm.chapterIndex, getGitaChapter(sum), bm.itemIndex)
                        }
                        "mbh_sa" -> {
                            val ps = mbhIndex.parvas.firstOrNull { it.parva == bm.parvaOrBook } ?: return
                            val p = getMbhParva(ps)
                            val ci = bm.chapterIndex.coerceIn(0, (p.ch.lastIndex).coerceAtLeast(0))
                            mbhEditionEnglish = false
                            screen = AppScreen.MbhReader(ps, p, ci, bm.itemIndex)
                        }
                        "mbh_en" -> {
                            val ps = mbhEnIndex.parvas.firstOrNull { it.parva == bm.parvaOrBook } ?: return
                            val p = getMbhEnParva(ps)
                            val si = bm.chapterIndex.coerceIn(0, (p.sec.lastIndex).coerceAtLeast(0))
                            mbhEditionEnglish = true
                            screen = AppScreen.MbhEnReader(ps, p, si, bm.itemIndex)
                        }
                        "purana_sa" -> {
                            val pe = puranaHubCatalog.puranas.firstOrNull { it.id == bm.puranaId } ?: return
                            val idx = getSanskritPuranaIndex(pe)
                            val bs = idx.books.firstOrNull { it.book == bm.parvaOrBook } ?: idx.books.firstOrNull() ?: return
                            val b = getSanskritPuranaBook(bs)
                            val ci = bm.chapterIndex.coerceIn(0, (b.ch.lastIndex).coerceAtLeast(0))
                            screen = AppScreen.SanskritPuranaReader(pe, idx, bs, b, ci, bm.itemIndex)
                        }
                        "purana_en" -> {
                            val pe = puranaHubCatalog.puranas.firstOrNull { it.id == bm.puranaId } ?: return
                            val idx = getPuranaEnIndex(pe)
                            val bs = idx.books.firstOrNull { it.book == bm.parvaOrBook } ?: idx.books.firstOrNull() ?: return
                            val b = getPuranaEnBook(bs)
                            val ci = bm.chapterIndex.coerceIn(0, (b.ch.lastIndex).coerceAtLeast(0))
                            screen = AppScreen.PuranaEnReader(pe, idx, bs, b, ci, bm.itemIndex)
                        }
                    }
                } catch (_: Exception) {
                    showMessage(if (isEn) "Could not open bookmark." else "बुकमार्क नहीं खुल सका।")
                }
            }

            BhaktiSangrahTheme(darkTheme = prefs.isDarkMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (val current = screen) {
                        is AppScreen.Home -> HomeScreen(
                            entries = catalog.texts.filter { it.available },
                            prefs = prefs,
                            hasBookmarksOrProgress = bookmarkStore.bookmarks.isNotEmpty() || bookmarkStore.progressMap.isNotEmpty(),
                            onOpenEntry = { entry ->
                                screen = when (entry.type) {
                                    "gita" -> AppScreen.GitaChapters
                                    "mahabharata" -> AppScreen.MbhParvas
                                    "purana_hub" -> AppScreen.PuranaHub
                                    else -> AppScreen.PaathReader(entry, getPaath(entry))
                                }
                            },
                            onOpenBookmarks = { showBookmarks = true },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.PaathReader -> ReaderScreen(
                            sacredText = current.text,
                            titleEn = current.entry.titleEn,
                            prefs = prefs,
                            ttsManager = ttsManager,
                            onBack = { screen = AppScreen.Home },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onShareFullText = { shareFullText(current.text) },
                            onOpenSettings = { showSettings = true },
                            onOpenVoiceSettings = { showTtsSettings = true },
                            onShowMessage = ::showMessage,
                            onToggleDarkMode = ::toggleDarkMode,
                            onIncrementPaath = { updateCount(1) },
                            onDecrementPaath = { updateCount(-1) },
                            onResetTodayPaath = ::resetToday
                        )

                        is AppScreen.GitaChapters -> GitaChaptersScreen(
                            gitaIndex = gitaIndex,
                            bookmarkStore = bookmarkStore,
                            prefs = prefs,
                            onBack = { screen = AppScreen.Home },
                            onSelectChapter = { summary ->
                                val idx = gitaIndex.chapters.indexOfFirst { it.chapter == summary.chapter }
                                screen = AppScreen.GitaReader(idx, getGitaChapter(summary))
                            },
                            onResumeBookmark = ::openBookmark,
                            onOpenBookmarks = { showBookmarks = true },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.GitaReader -> {
                            val chapters = gitaIndex.chapters
                            GitaChapterReaderScreen(
                                chapter = current.chapter,
                                chapterIndex = current.chapterIndex,
                                initialItemIndex = current.initialItemIndex,
                                attribution = if (isEn) gitaIndex.attributionEn else gitaIndex.attributionHi,
                                dictionary = dictionary,
                                ttsManager = ttsManager,
                                bookmarkStore = bookmarkStore,
                                prefs = prefs,
                                hasPrev = current.chapterIndex > 0,
                                hasNext = current.chapterIndex < chapters.lastIndex,
                                onPrevChapter = {
                                    val prevIdx = current.chapterIndex - 1
                                    if (prevIdx >= 0) screen = AppScreen.GitaReader(prevIdx, getGitaChapter(chapters[prevIdx]))
                                },
                                onNextChapter = {
                                    val nextIdx = current.chapterIndex + 1
                                    if (nextIdx <= chapters.lastIndex) screen = AppScreen.GitaReader(nextIdx, getGitaChapter(chapters[nextIdx]))
                                },
                                onBack = { screen = AppScreen.GitaChapters },
                                onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                                onOpenSettings = { showSettings = true },
                                onOpenVoiceSettings = { showTtsSettings = true },
                                onShowMessage = ::showMessage,
                                onToggleDarkMode = ::toggleDarkMode
                            )
                        }

                        is AppScreen.MbhParvas -> MbhParvasScreen(
                            mbhIndex = mbhIndex,
                            mbhEnIndex = mbhEnIndex,
                            editionEnglish = mbhEditionEnglish,
                            onEditionChange = { mbhEditionEnglish = it },
                            bookmarkStore = bookmarkStore,
                            prefs = prefs,
                            onBack = { screen = AppScreen.Home },
                            onSelectParva = { summary -> screen = AppScreen.MbhChapters(summary, getMbhParva(summary)) },
                            onSelectEnParva = { summary -> screen = AppScreen.MbhEnSections(summary, getMbhEnParva(summary)) },
                            onResumeBookmark = ::openBookmark,
                            onOpenBookmarks = { showBookmarks = true },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.MbhChapters -> MbhChaptersScreen(
                            parvaSummary = current.parvaSummary,
                            parva = current.parva,
                            prefs = prefs,
                            onBack = { screen = AppScreen.MbhParvas },
                            onSelectChapter = { chIdx -> screen = AppScreen.MbhReader(current.parvaSummary, current.parva, chIdx) },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.MbhReader -> MbhReaderScreen(
                            parvaSummary = current.parvaSummary,
                            chapter = current.parva.ch[current.chapterIndex],
                            chapterIndex = current.chapterIndex,
                            initialItemIndex = current.initialItemIndex,
                            totalChapters = current.parva.ch.size,
                            dictionary = dictionary,
                            ttsManager = ttsManager,
                            bookmarkStore = bookmarkStore,
                            prefs = prefs,
                            onPrevChapter = {
                                if (current.chapterIndex > 0) screen = AppScreen.MbhReader(current.parvaSummary, current.parva, current.chapterIndex - 1)
                            },
                            onNextChapter = {
                                if (current.chapterIndex < current.parva.ch.size - 1) screen = AppScreen.MbhReader(current.parvaSummary, current.parva, current.chapterIndex + 1)
                            },
                            onBack = { screen = AppScreen.MbhChapters(current.parvaSummary, current.parva) },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onOpenVoiceSettings = { showTtsSettings = true },
                            onShowMessage = ::showMessage,
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.MbhEnSections -> MbhEnSectionsScreen(
                            parvaSummary = current.parvaSummary,
                            parva = current.parva,
                            prefs = prefs,
                            onBack = { screen = AppScreen.MbhParvas },
                            onSelectSection = { sIdx -> screen = AppScreen.MbhEnReader(current.parvaSummary, current.parva, sIdx) },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.MbhEnReader -> MbhEnReaderScreen(
                            parvaSummary = current.parvaSummary,
                            section = current.parva.sec[current.sectionIndex],
                            sectionIndex = current.sectionIndex,
                            initialItemIndex = current.initialItemIndex,
                            totalSections = current.parva.sec.size,
                            ttsManager = ttsManager,
                            bookmarkStore = bookmarkStore,
                            prefs = prefs,
                            onPrevSection = {
                                if (current.sectionIndex > 0) screen = AppScreen.MbhEnReader(current.parvaSummary, current.parva, current.sectionIndex - 1)
                            },
                            onNextSection = {
                                if (current.sectionIndex < current.parva.sec.size - 1) screen = AppScreen.MbhEnReader(current.parvaSummary, current.parva, current.sectionIndex + 1)
                            },
                            onBack = { screen = AppScreen.MbhEnSections(current.parvaSummary, current.parva) },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onOpenVoiceSettings = { showTtsSettings = true },
                            onShowMessage = ::showMessage,
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.PuranaHub -> PuranaHubScreen(
                            hubCatalog = puranaHubCatalog,
                            bookmarkStore = bookmarkStore,
                            prefs = prefs,
                            onBack = { screen = AppScreen.Home },
                            onSelectPurana = { entry ->
                                val idx = getSanskritPuranaIndex(entry)
                                screen = if (idx.books.size == 1) {
                                    val firstBook = idx.books.first()
                                    AppScreen.SanskritPuranaChapters(entry, idx, firstBook, getSanskritPuranaBook(firstBook))
                                } else {
                                    AppScreen.SanskritPuranaBooks(entry, idx)
                                }
                            },
                            onOpenBookmarks = { showBookmarks = true },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.SanskritPuranaBooks -> {
                            val enLabel = current.entry.englishTabLabel.ifBlank { "English" }
                            val switchToEn: (() -> Unit)? = if (current.entry.hasEnglish) {
                                {
                                    val enIdx = getPuranaEnIndex(current.entry)
                                    screen = if (enIdx.books.size == 1) {
                                        val fb = enIdx.books.first()
                                        AppScreen.PuranaEnChapters(current.entry, enIdx, fb, getPuranaEnBook(fb))
                                    } else {
                                        AppScreen.PuranaEnBooks(current.entry, enIdx)
                                    }
                                }
                            } else null
                            SanskritPuranaBooksScreen(
                                puranaId = current.entry.id,
                                puranaIndex = current.index,
                                bookmarkStore = bookmarkStore,
                                prefs = prefs,
                                onBack = { screen = AppScreen.PuranaHub },
                                onSelectBook = { summary ->
                                    screen = AppScreen.SanskritPuranaChapters(current.entry, current.index, summary, getSanskritPuranaBook(summary))
                                },
                                onResumeBookmark = ::openBookmark,
                                onOpenBookmarks = { showBookmarks = true },
                                englishTabLabel = enLabel,
                                onSwitchToEnglish = switchToEn,
                                onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                                onOpenSettings = { showSettings = true },
                                onToggleDarkMode = ::toggleDarkMode
                            )
                        }

                        is AppScreen.SanskritPuranaChapters -> {
                            val enLabel = current.entry.englishTabLabel.ifBlank { "English" }
                            val switchToEn: (() -> Unit)? = if (current.index.books.size == 1 && current.entry.hasEnglish) {
                                {
                                    val enIdx = getPuranaEnIndex(current.entry)
                                    screen = if (enIdx.books.size == 1) {
                                        val fb = enIdx.books.first()
                                        AppScreen.PuranaEnChapters(current.entry, enIdx, fb, getPuranaEnBook(fb))
                                    } else {
                                        AppScreen.PuranaEnBooks(current.entry, enIdx)
                                    }
                                }
                            } else null
                            SanskritPuranaChaptersScreen(
                                puranaId = current.entry.id,
                                puranaTitle = if (isEn) current.index.titleEn else current.index.titleHi,
                                bookSummary = current.bookSummary,
                                book = current.book,
                                bookmarkStore = bookmarkStore,
                                prefs = prefs,
                                onBack = {
                                    screen = if (current.index.books.size == 1) {
                                        AppScreen.PuranaHub
                                    } else {
                                        AppScreen.SanskritPuranaBooks(current.entry, current.index)
                                    }
                                },
                                onSelectChapter = { chIdx ->
                                    screen = AppScreen.SanskritPuranaReader(current.entry, current.index, current.bookSummary, current.book, chIdx)
                                },
                                onResumeBookmark = ::openBookmark,
                                onOpenBookmarks = { showBookmarks = true },
                                showPuranaSavedShelf = current.index.books.size == 1,
                                englishTabLabel = enLabel,
                                onSwitchToEnglish = switchToEn,
                                onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                                onOpenSettings = { showSettings = true },
                                onToggleDarkMode = ::toggleDarkMode
                            )
                        }

                        is AppScreen.SanskritPuranaReader -> SanskritPuranaReaderScreen(
                            puranaId = current.entry.id,
                            puranaTitle = if (isEn) current.index.titleEn else current.index.titleHi,
                            puranaTitleEn = current.index.titleEn,
                            puranaTitleHi = current.index.titleHi,
                            bookSummary = current.bookSummary,
                            chapter = current.book.ch[current.chapterIndex],
                            chapterIndex = current.chapterIndex,
                            initialItemIndex = current.initialItemIndex,
                            totalChapters = current.book.ch.size,
                            attribution = if (isEn) current.index.attributionEn else current.index.attributionHi,
                            dictionary = dictionary,
                            ttsManager = ttsManager,
                            bookmarkStore = bookmarkStore,
                            prefs = prefs,
                            onPrevChapter = {
                                if (current.chapterIndex > 0) {
                                    screen = AppScreen.SanskritPuranaReader(current.entry, current.index, current.bookSummary, current.book, current.chapterIndex - 1)
                                }
                            },
                            onNextChapter = {
                                if (current.chapterIndex < current.book.ch.size - 1) {
                                    screen = AppScreen.SanskritPuranaReader(current.entry, current.index, current.bookSummary, current.book, current.chapterIndex + 1)
                                }
                            },
                            onBack = { screen = AppScreen.SanskritPuranaChapters(current.entry, current.index, current.bookSummary, current.book) },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onOpenVoiceSettings = { showTtsSettings = true },
                            onShowMessage = ::showMessage,
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.PuranaEnBooks -> PuranaBooksScreen(
                            puranaId = current.entry.id,
                            puranaIndex = current.enIndex,
                            bookmarkStore = bookmarkStore,
                            prefs = prefs,
                            onBack = { screen = AppScreen.PuranaHub },
                            onSelectBook = { summary -> screen = AppScreen.PuranaEnChapters(current.entry, current.enIndex, summary, getPuranaEnBook(summary)) },
                            onResumeBookmark = ::openBookmark,
                            onOpenBookmarks = { showBookmarks = true },
                            englishTabLabel = current.entry.englishTabLabel.ifBlank { "English" },
                            onSwitchToSanskrit = {
                                val saIdx = getSanskritPuranaIndex(current.entry)
                                screen = if (saIdx.books.size == 1) {
                                    val fb = saIdx.books.first()
                                    AppScreen.SanskritPuranaChapters(current.entry, saIdx, fb, getSanskritPuranaBook(fb))
                                } else {
                                    AppScreen.SanskritPuranaBooks(current.entry, saIdx)
                                }
                            },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.PuranaEnChapters -> PuranaChaptersScreen(
                            puranaId = current.entry.id,
                            bookSummary = current.bookSummary,
                            book = current.book,
                            bookmarkStore = bookmarkStore,
                            prefs = prefs,
                            onBack = {
                                screen = if (current.enIndex.books.size == 1) {
                                    AppScreen.PuranaHub
                                } else {
                                    AppScreen.PuranaEnBooks(current.entry, current.enIndex)
                                }
                            },
                            onSelectChapter = { chIdx -> screen = AppScreen.PuranaEnReader(current.entry, current.enIndex, current.bookSummary, current.book, chIdx) },
                            onResumeBookmark = ::openBookmark,
                            onOpenBookmarks = { showBookmarks = true },
                            showPuranaSavedShelf = current.enIndex.books.size == 1,
                            titleOverride = if (current.enIndex.books.size == 1) {
                                if (isEn) current.enIndex.titleEn else current.enIndex.titleHi
                            } else null,
                            attributionOverride = if (current.enIndex.books.size == 1) {
                                if (isEn) current.enIndex.attributionEn else current.enIndex.attributionHi
                            } else null,
                            englishTabLabel = current.entry.englishTabLabel.ifBlank { "English" },
                            onSwitchToSanskrit = if (current.enIndex.books.size == 1) {
                                {
                                    val saIdx = getSanskritPuranaIndex(current.entry)
                                    screen = if (saIdx.books.size == 1) {
                                        val fb = saIdx.books.first()
                                        AppScreen.SanskritPuranaChapters(current.entry, saIdx, fb, getSanskritPuranaBook(fb))
                                    } else {
                                        AppScreen.SanskritPuranaBooks(current.entry, saIdx)
                                    }
                                }
                            } else null,
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onToggleDarkMode = ::toggleDarkMode
                        )

                        is AppScreen.PuranaEnReader -> PuranaReaderScreen(
                            puranaId = current.entry.id,
                            bookSummary = current.bookSummary,
                            chapter = current.book.ch[current.chapterIndex],
                            chapterIndex = current.chapterIndex,
                            initialItemIndex = current.initialItemIndex,
                            totalChapters = current.book.ch.size,
                            attribution = if (isEn) current.enIndex.attributionEn else current.enIndex.attributionHi,
                            ttsManager = ttsManager,
                            bookmarkStore = bookmarkStore,
                            prefs = prefs,
                            onPrevChapter = {
                                if (current.chapterIndex > 0) screen = AppScreen.PuranaEnReader(current.entry, current.enIndex, current.bookSummary, current.book, current.chapterIndex - 1)
                            },
                            onNextChapter = {
                                if (current.chapterIndex < current.book.ch.size - 1) screen = AppScreen.PuranaEnReader(current.entry, current.enIndex, current.bookSummary, current.book, current.chapterIndex + 1)
                            },
                            onBack = { screen = AppScreen.PuranaEnChapters(current.entry, current.enIndex, current.bookSummary, current.book) },
                            onToggleLanguage = { setLanguage(prefs.language.toggled()) },
                            onOpenSettings = { showSettings = true },
                            onOpenVoiceSettings = { showTtsSettings = true },
                            onShowMessage = ::showMessage,
                            onToggleDarkMode = ::toggleDarkMode
                        )
                    }

                    SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp))
                }

                if (showSettings) {
                    ReadingSettingsSheet(
                        language = prefs.language,
                        fontSizeSp = prefs.fontSizeSp,
                        isDarkMode = prefs.isDarkMode,
                        keepScreenOn = prefs.keepScreenOn,
                        onLanguageChange = ::setLanguage,
                        onFontSizeChange = { size -> prefsStore.setFontSize(size); prefs = prefs.copy(fontSizeSp = size) },
                        onDarkModeChange = { dark -> prefsStore.setDarkMode(dark); prefs = prefs.copy(isDarkMode = dark) },
                        onKeepScreenOnChange = { keep -> prefsStore.setKeepScreenOn(keep); prefs = prefs.copy(keepScreenOn = keep) },
                        onOpenVoiceSettings = { showTtsSettings = true },
                        onDismiss = { showSettings = false }
                    )
                }

                if (showTtsSettings) {
                    TtsSettingsSheet(
                        prefs = prefs,
                        ttsManager = ttsManager,
                        onPrefsChange = { next ->
                            prefsStore.saveTtsPrefs(next)
                            prefs = next
                            ttsManager.updateLivePrefs(next)
                        },
                        onDismiss = { showTtsSettings = false }
                    )
                }

                if (showBookmarks) {
                    BookmarksSheet(
                        bookmarkStore = bookmarkStore,
                        language = prefs.language,
                        onJumpTo = ::openBookmark,
                        onDismiss = { showBookmarks = false }
                    )
                }
            }
        }
    }
}
