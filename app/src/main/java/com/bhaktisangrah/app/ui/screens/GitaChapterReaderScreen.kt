package com.bhaktisangrah.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhaktisangrah.app.R
import com.bhaktisangrah.app.data.AppLanguage
import com.bhaktisangrah.app.data.AppPreferences
import com.bhaktisangrah.app.data.BookmarkEntry
import com.bhaktisangrah.app.data.BookmarkStore
import com.bhaktisangrah.app.data.GitaChapter
import com.bhaktisangrah.app.data.GitaVerse
import com.bhaktisangrah.app.data.ReadItem
import com.bhaktisangrah.app.data.ReadSegment
import com.bhaktisangrah.app.data.SanskritDictionary
import com.bhaktisangrah.app.data.TtsManager
import kotlinx.coroutines.delay
import com.bhaktisangrah.app.ui.components.LanguageToggleChip
import com.bhaktisangrah.app.ui.components.SacredDivider
import com.bhaktisangrah.app.ui.components.ShlokaDetailDialog
import com.bhaktisangrah.app.ui.components.TtsMiniPlayerBar
import com.bhaktisangrah.app.ui.components.formatForLanguage
import com.bhaktisangrah.app.ui.theme.NotoSerifGujarati

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitaChapterReaderScreen(
    chapter: GitaChapter,
    chapterIndex: Int,
    initialItemIndex: Int = 0,
    attribution: String,
    dictionary: SanskritDictionary,
    ttsManager: TtsManager,
    bookmarkStore: BookmarkStore,
    prefs: AppPreferences,
    hasPrev: Boolean,
    hasNext: Boolean,
    onPrevChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val isEn = prefs.language == AppLanguage.ENGLISH
    val listState = rememberLazyListState()
    var showHindi by remember { mutableStateOf(true) }
    var showEnglish by remember { mutableStateOf(true) }
    var showGujarati by remember { mutableStateOf(true) }
    var selectedVerse by remember { mutableStateOf<GitaVerse?>(null) }

    fun buildBookmark(idx: Int, v: GitaVerse): BookmarkEntry {
        val (trSnippet, trLang) = when {
            isEn && showEnglish && v.en.isNotBlank() -> v.en.replace('\n', ' ').take(120) to "en"
            !isEn && showHindi && v.hi.isNotBlank() -> v.hi.replace('\n', ' ').take(120) to "hi"
            showEnglish && v.en.isNotBlank() -> v.en.replace('\n', ' ').take(120) to "en"
            showHindi && v.hi.isNotBlank() -> v.hi.replace('\n', ' ').take(120) to "hi"
            showGujarati && v.gu.isNotBlank() -> v.gu.replace('\n', ' ').take(120) to "gu"
            else -> "" to ""
        }
        return BookmarkEntry(
            id = "gita|0|$chapterIndex|$idx",
            kind = "gita",
            parvaOrBook = 0,
            chapterIndex = chapterIndex,
            itemIndex = idx,
            verseNumber = v.v,
            titleEn = "Bhagavad Gita • ${chapter.chapter}.${v.v}",
            titleHi = "भगवद्गीता • ${chapter.chapter.formatForLanguage(AppLanguage.HINDI)}.${v.vn}",
            snippet = v.sa.replace('\n', ' ').take(90),
            translationSnippet = trSnippet,
            translationLang = trLang
        )
    }

    val savedIndices = remember(bookmarkStore.bookmarks, chapterIndex) {
        bookmarkStore.savedItemIndices("gita", "", 0, chapterIndex)
    }

    val topVerseIdx by remember(chapter.verses.size) {
        derivedStateOf {
            (listState.firstVisibleItemIndex - 1).coerceIn(0, (chapter.verses.lastIndex).coerceAtLeast(0))
        }
    }
    val topVerse = chapter.verses.getOrNull(topVerseIdx)
    val topBookmarkId = topVerse?.let { "gita|0|$chapterIndex|$topVerseIdx" }
    val isTopBookmarked = topBookmarkId != null && bookmarkStore.isBookmarked(topBookmarkId)

    LaunchedEffect(chapter.chapter, initialItemIndex) {
        listState.scrollToItem(if (initialItemIndex > 0) initialItemIndex + 1 else 0)
    }

    LaunchedEffect(chapter.chapter, topVerseIdx) {
        val v = chapter.verses.getOrNull(topVerseIdx) ?: return@LaunchedEffect
        delay(450)
        bookmarkStore.saveProgress(BookmarkStore.gitaTrack(), buildBookmark(topVerseIdx, v))
    }

    LaunchedEffect(ttsManager.currentItemIndex) {
        if (ttsManager.isActive && ttsManager.currentItemIndex >= 0) {
            listState.animateScrollToItem(ttsManager.currentItemIndex + 1)
        }
    }

    val totalItems by remember { derivedStateOf { listState.layoutInfo.totalItemsCount.coerceAtLeast(1) } }
    val scrollProgress by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            if (totalItems <= 1) 0f
            else ((last + 1).toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            TtsMiniPlayerBar(
                ttsManager = ttsManager,
                language = prefs.language,
                onOpenVoiceSettings = onOpenVoiceSettings
            )
        },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = if (isEn) "Back" else "वापस जाएँ",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    title = {
                        Text(
                            text = if (isEn) {
                                "Chapter ${chapter.chapter}"
                            } else {
                                "अध्याय ${chapter.chapter.formatForLanguage(prefs.language)}"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        IconButton(onClick = {
                            topVerse?.let { v ->
                                val entry = buildBookmark(topVerseIdx, v)
                                val added = bookmarkStore.toggleBookmark(entry)
                                onShowMessage(
                                    if (added) {
                                        if (isEn) "Bookmarked ${entry.titleEn}" else "बुकमार्क सहेजा गया: ${entry.titleHi}"
                                    } else {
                                        if (isEn) "Bookmark removed" else "बुकमार्क हटाया गया"
                                    }
                                )
                            }
                        }) {
                            Icon(
                                painter = painterResource(if (isTopBookmarked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
                                contentDescription = if (isEn) "Bookmark" else "बुकमार्क",
                                tint = if (isTopBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = {
                            if (ttsManager.isActive) {
                                onOpenVoiceSettings()
                            } else {
                                val items = chapter.verses.mapIndexed { idx, v ->
                                    ReadItem(
                                        itemIndex = idx,
                                        label = if (isEn) "Gita ${chapter.chapter}.${v.v}" else "गीता ${chapter.chapter.formatForLanguage(prefs.language)}.${v.vn}",
                                        segments = listOf(
                                            ReadSegment("sa", v.sa),
                                            ReadSegment("hi", v.hi),
                                            ReadSegment("en", v.en),
                                            ReadSegment("gu", v.gu)
                                        )
                                    )
                                }
                                if (!ttsManager.startReading(items, prefs, startIndex = topVerseIdx)) {
                                    onShowMessage(if (isEn) "Select at least one language in Voice Settings." else "आवाज़ सेटिंग्स में कम से कम एक भाषा चुनें।")
                                    onOpenVoiceSettings()
                                }
                            }
                        }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_volume_up),
                                contentDescription = if (isEn) "Read aloud" else "सुनें",
                                tint = if (ttsManager.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        LanguageToggleChip(
                            currentLanguage = prefs.language,
                            onToggle = onToggleLanguage
                        )
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                painter = painterResource(R.drawable.ic_text_size),
                                contentDescription = if (isEn) "Settings" else "पाठ सेटिंग्स",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = onToggleDarkMode) {
                            Icon(
                                painter = painterResource(
                                    if (prefs.isDarkMode) R.drawable.ic_light_mode
                                    else R.drawable.ic_dark_mode
                                ),
                                contentDescription = if (isEn) "Toggle theme" else "थीम बदलें",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                )
                LinearProgressIndicator(
                    progress = { scrollProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            item(key = "ch_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isEn) "Chapter ${chapter.chapter}" else "॥ अध्याय ${chapter.chapter.formatForLanguage(prefs.language)} ॥",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = chapter.nameSa,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isEn) chapter.meaningEn else chapter.meaningHi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (chapter.nameGu.isNotBlank()) {
                        Text(
                            text = chapter.nameGu,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = NotoSerifGujarati),
                            color = MaterialTheme.colorScheme.tertiary,
                            textAlign = TextAlign.Center
                        )
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = true,
                            onClick = {},
                            label = { Text("संस्कृत", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.secondary
                            )
                        )
                        FilterChip(
                            selected = showHindi,
                            onClick = { showHindi = !showHindi },
                            label = { Text("हिन्दी", style = MaterialTheme.typography.labelMedium) }
                        )
                        FilterChip(
                            selected = showEnglish,
                            onClick = { showEnglish = !showEnglish },
                            label = { Text("English", style = MaterialTheme.typography.labelMedium) }
                        )
                        FilterChip(
                            selected = showGujarati,
                            onClick = { showGujarati = !showGujarati },
                            label = {
                                Text(
                                    "ગુજરાતી",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = NotoSerifGujarati
                                    )
                                )
                            }
                        )
                    }

                    Text(
                        text = if (isEn) "Tap any verse for word-by-word meaning" else "शब्दार्थ के लिए किसी भी श्लोक पर टैप करें",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    SacredDivider()
                }
            }

            itemsIndexed(chapter.verses, key = { _, v -> "${chapter.chapter}_${v.v}" }) { idx, verse ->
                val saSize = (prefs.fontSizeSp - 2.5f).coerceAtLeast(15f)
                val trSize = (prefs.fontSizeSp - 5.5f).coerceAtLeast(14f)

                val isSpeaking = ttsManager.isActive && ttsManager.currentItemIndex == idx
                val isSaved = idx in savedIndices
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            when {
                                isSpeaking -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
                                isSaved -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f)
                                else -> Color.Transparent
                            },
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedVerse = verse }
                        .padding(vertical = 14.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSaved) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.8f)
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (isSaved) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_bookmark),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = if (isEn) "${chapter.chapter}.${verse.v}" else "॥ ${chapter.chapter.formatForLanguage(prefs.language)}.${verse.vn} ॥",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    // Original Sanskrit shloka
                    Text(
                        text = verse.sa,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = saSize.sp,
                            lineHeight = (saSize * 1.72f).sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Hindi translation (Swami Tejomayananda)
                    if (showHindi && verse.hi.isNotBlank()) {
                        Text(
                            text = verse.hi,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = (trSize + 1f).sp,
                                lineHeight = ((trSize + 1f) * 1.60f).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp)
                        )
                    }

                    // English translation (Swami Sivananda)
                    if (showEnglish && verse.en.isNotBlank()) {
                        Text(
                            text = verse.en,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = trSize.sp,
                                lineHeight = (trSize * 1.56f).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp)
                        )
                    }

                    // Gujarati translation (Gitadhvani)
                    if (showGujarati && verse.gu.isNotBlank()) {
                        Text(
                            text = verse.gu,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = NotoSerifGujarati,
                                fontSize = (trSize + 0.5f).sp,
                                lineHeight = ((trSize + 0.5f) * 1.62f).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp)
                        )
                    }
                }

                if (idx < chapter.verses.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    )
                }
            }

            item(key = "ch_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SacredDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (hasPrev) {
                            OutlinedButton(
                                onClick = onPrevChapter,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isEn) "← Previous" else "← पिछला अध्याय")
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        if (hasNext) {
                            OutlinedButton(
                                onClick = onNextChapter,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isEn) "Next →" else "अगला अध्याय →")
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Text(
                        text = attribution,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    selectedVerse?.let { v ->
        val vIdx = chapter.verses.indexOfFirst { it.v == v.v }.coerceAtLeast(0)
        val bmEntry = buildBookmark(vIdx, v)
        ShlokaDetailDialog(
            referenceLabel = if (isEn) "${chapter.chapter}.${v.v}" else "॥ ${chapter.chapter.formatForLanguage(prefs.language)}.${v.vn} ॥",
            saText = v.sa,
            hiText = v.hi,
            enText = v.en,
            guText = v.gu,
            dictionary = dictionary,
            language = prefs.language,
            isBookmarked = bookmarkStore.isBookmarked(bmEntry.id),
            onToggleBookmark = {
                val added = bookmarkStore.toggleBookmark(bmEntry)
                onShowMessage(if (added) { if (isEn) "Bookmarked ${bmEntry.titleEn}" else "बुकमार्क सहेजा गया" } else { if (isEn) "Bookmark removed" else "बुकमार्क हटाया गया" })
            },
            onDismiss = { selectedVerse = null }
        )
    }
}
