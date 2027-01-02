package com.bhaktisangrah.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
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
import com.bhaktisangrah.app.data.MbhChapter
import kotlinx.coroutines.delay
import com.bhaktisangrah.app.data.MbhEnIndex
import com.bhaktisangrah.app.data.MbhEnParva
import com.bhaktisangrah.app.data.MbhEnParvaSummary
import com.bhaktisangrah.app.data.MbhEnSection
import com.bhaktisangrah.app.data.MbhIndex
import com.bhaktisangrah.app.data.MbhParva
import com.bhaktisangrah.app.data.MbhParvaSummary
import com.bhaktisangrah.app.data.MbhVerse
import com.bhaktisangrah.app.data.ReadItem
import com.bhaktisangrah.app.data.ReadSegment
import com.bhaktisangrah.app.data.SanskritDictionary
import com.bhaktisangrah.app.data.TtsManager
import com.bhaktisangrah.app.ui.components.ContinueReadingCard
import com.bhaktisangrah.app.ui.components.LanguageToggleChip
import com.bhaktisangrah.app.ui.components.SacredDivider
import com.bhaktisangrah.app.ui.components.ShlokaDetailDialog
import com.bhaktisangrah.app.ui.components.TtsMiniPlayerBar
import com.bhaktisangrah.app.ui.components.formatForLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MbhParvasScreen(
    mbhIndex: MbhIndex,
    mbhEnIndex: MbhEnIndex,
    editionEnglish: Boolean,
    onEditionChange: (Boolean) -> Unit,
    bookmarkStore: BookmarkStore,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectParva: (MbhParvaSummary) -> Unit,
    onSelectEnParva: (MbhEnParvaSummary) -> Unit,
    onResumeBookmark: (BookmarkEntry) -> Unit,
    onOpenBookmarks: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val isEn = prefs.language == AppLanguage.ENGLISH
    val lastMbh = bookmarkStore.progressFor(
        if (editionEnglish) BookmarkStore.mbhEnTrack() else BookmarkStore.mbhSaTrack()
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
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
                        text = if (isEn) "Mahabharata" else "महाभारत",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1
                    )
                },
                actions = {
                    IconButton(onClick = onOpenBookmarks) {
                        Icon(
                            painter = painterResource(if (lastMbh != null || bookmarkStore.bookmarks.isNotEmpty()) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
                            contentDescription = if (isEn) "Bookmarks" else "बुकमार्क",
                            tint = if (lastMbh != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    LanguageToggleChip(currentLanguage = prefs.language, onToggle = onToggleLanguage)
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            painter = painterResource(R.drawable.ic_text_size),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onToggleDarkMode) {
                        Icon(
                            painter = painterResource(if (prefs.isDarkMode) R.drawable.ic_light_mode else R.drawable.ic_dark_mode),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "mbh_edition_toggle") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !editionEnglish,
                        onClick = { onEditionChange(false) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) {
                        Text(if (isEn) "BORI Sanskrit" else "BORI संस्कृत", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = editionEnglish,
                        onClick = { onEditionChange(true) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) {
                        Text("English (KMG)", maxLines = 1)
                    }
                }
            }

            if (lastMbh != null) {
                item(key = "mbh_resume") {
                    ContinueReadingCard(
                        entry = lastMbh,
                        language = prefs.language,
                        onResume = { onResumeBookmark(lastMbh) }
                    )
                }
            }

            item(key = "mbh_intro") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (!editionEnglish) {
                            Text(
                                text = if (isEn) "BORI Critical Edition • 18 Parvas" else "बो.ओ.री. प्रामाणिक संस्करण • १८ पर्व",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (isEn) {
                                    "${mbhIndex.totalChapters} Adhyayas • ${mbhIndex.totalShlokas} Shlokas (Sanskrit + Roman)"
                                } else {
                                    "${mbhIndex.totalChapters.formatForLanguage(prefs.language)} अध्याय • ${mbhIndex.totalShlokas.formatForLanguage(prefs.language)} श्लोक (मूल संस्कृत + रोमन)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = "Kisari Mohan Ganguli (1883–1896)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (isEn) {
                                    "18 Parvas • ${mbhEnIndex.totalSections} Sections • Public Domain Prose"
                                } else {
                                    "१८ पर्व • ${mbhEnIndex.totalSections.formatForLanguage(prefs.language)} खंड • सार्वजनिक डोमेन अंग्रेज़ी गद्य"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (!editionEnglish) {
                items(mbhIndex.parvas, key = { "sa_${it.parva}" }) { parva ->
                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectParva(parva) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = parva.parva.formatForLanguage(prefs.language),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isEn) "${parva.nameSa} (${parva.nameEn})" else parva.nameSa,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isEn) parva.meaningEn else parva.meaningHi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isEn) {
                                        "${parva.chaptersCount} adhyayas • ${parva.shlokasCount} shlokas"
                                    } else {
                                        "${parva.chaptersCount.formatForLanguage(prefs.language)} अध्याय • ${parva.shlokasCount.formatForLanguage(prefs.language)} श्लोक"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Icon(
                                painter = painterResource(R.drawable.ic_chevron_right),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                items(mbhEnIndex.parvas, key = { "en_${it.parva}" }) { parva ->
                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectEnParva(parva) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = parva.parva.formatForLanguage(prefs.language),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = parva.nameEn,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (parva.nameSa.isNotBlank()) {
                                    Text(
                                        text = parva.nameSa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (isEn) "${parva.sectionsCount} sections" else "${parva.sectionsCount.formatForLanguage(prefs.language)} खंड",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Icon(
                                painter = painterResource(R.drawable.ic_chevron_right),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item(key = "mbh_attr") {
                Text(
                    text = if (editionEnglish) {
                        if (isEn) mbhEnIndex.noteEn else mbhEnIndex.noteHi
                    } else {
                        if (isEn) mbhIndex.attributionEn else mbhIndex.attributionHi
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MbhChaptersScreen(
    parvaSummary: MbhParvaSummary,
    parva: MbhParva,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val isEn = prefs.language == AppLanguage.ENGLISH

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                title = {
                    Text(
                        text = if (isEn) parvaSummary.nameEn else parvaSummary.nameSa,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    LanguageToggleChip(currentLanguage = prefs.language, onToggle = onToggleLanguage)
                    IconButton(onClick = onOpenSettings) {
                        Icon(painter = painterResource(R.drawable.ic_text_size), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onToggleDarkMode) {
                        Icon(painter = painterResource(if (prefs.isDarkMode) R.drawable.ic_light_mode else R.drawable.ic_dark_mode), contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "p_header") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = if (isEn) "${parvaSummary.meaningEn} • ${parva.ch.size} Adhyayas" else "${parvaSummary.meaningHi} • ${parva.ch.size.formatForLanguage(prefs.language)} अध्याय",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            itemsIndexed(parva.ch, key = { _, ch -> ch.c }) { idx, ch ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectChapter(idx) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Adhyaya ${ch.c}" else "अध्याय ${ch.c.formatForLanguage(prefs.language)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (isEn) "${ch.v.size} shlokas" else "${ch.v.size.formatForLanguage(prefs.language)} श्लोक",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(painter = painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MbhReaderScreen(
    parvaSummary: MbhParvaSummary,
    chapter: MbhChapter,
    chapterIndex: Int,
    initialItemIndex: Int = 0,
    totalChapters: Int,
    dictionary: SanskritDictionary,
    ttsManager: TtsManager,
    bookmarkStore: BookmarkStore,
    prefs: AppPreferences,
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
    var showRoman by remember { mutableStateOf(true) }
    var selectedVerse by remember { mutableStateOf<MbhVerse?>(null) }

    fun buildBookmark(idx: Int, v: MbhVerse): BookmarkEntry = BookmarkEntry(
        id = "mbh_sa|${parvaSummary.parva}|$chapterIndex|$idx",
        kind = "mbh_sa",
        parvaOrBook = parvaSummary.parva,
        chapterIndex = chapterIndex,
        itemIndex = idx,
        verseNumber = v.n,
        titleEn = "${parvaSummary.nameEn} • ${chapter.c}.${v.n}",
        titleHi = "${parvaSummary.nameSa} • ${chapter.c.formatForLanguage(AppLanguage.HINDI)}.${v.n.formatForLanguage(AppLanguage.HINDI)}",
        snippet = v.s.replace('\n', ' ').take(90),
        translationSnippet = v.r.replace('\n', ' ').take(110),
        translationLang = if (v.r.isNotBlank()) "iast" else ""
    )

    val savedIndices = remember(bookmarkStore.bookmarks, parvaSummary.parva, chapterIndex) {
        bookmarkStore.savedItemIndices("mbh_sa", "", parvaSummary.parva, chapterIndex)
    }

    val topVerseIdx by remember(chapter.v.size) {
        derivedStateOf { (listState.firstVisibleItemIndex - 1).coerceIn(0, (chapter.v.lastIndex).coerceAtLeast(0)) }
    }
    val topVerse = chapter.v.getOrNull(topVerseIdx)
    val isTopBookmarked = topVerse != null && bookmarkStore.isBookmarked("mbh_sa|${parvaSummary.parva}|$chapterIndex|$topVerseIdx")

    LaunchedEffect(parvaSummary.parva, chapter.c, initialItemIndex) {
        listState.scrollToItem(if (initialItemIndex > 0) initialItemIndex + 1 else 0)
    }
    LaunchedEffect(parvaSummary.parva, chapter.c, topVerseIdx) {
        val v = chapter.v.getOrNull(topVerseIdx) ?: return@LaunchedEffect
        delay(450)
        bookmarkStore.saveProgress(BookmarkStore.mbhSaTrack(), buildBookmark(topVerseIdx, v))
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
            if (totalItems <= 1) 0f else ((last + 1).toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            TtsMiniPlayerBar(ttsManager = ttsManager, language = prefs.language, onOpenVoiceSettings = onOpenVoiceSettings)
        },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                        }
                    },
                    title = {
                        Text(
                            text = if (isEn) "${parvaSummary.nameEn} • ${chapter.c}" else "${parvaSummary.nameSa} • ${chapter.c.formatForLanguage(prefs.language)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        IconButton(onClick = {
                            topVerse?.let { v ->
                                val e = buildBookmark(topVerseIdx, v)
                                val added = bookmarkStore.toggleBookmark(e)
                                onShowMessage(if (added) { if (isEn) "Bookmarked ${e.titleEn}" else "बुकमार्क सहेजा गया" } else { if (isEn) "Bookmark removed" else "बुकमार्क हटाया गया" })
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
                                val items = chapter.v.mapIndexed { idx, v ->
                                    ReadItem(
                                        itemIndex = idx,
                                        label = "${parvaSummary.parva}.${chapter.c}.${v.n}",
                                        segments = listOf(ReadSegment("sa", v.s))
                                    )
                                }
                                if (!ttsManager.startReading(items, prefs, startIndex = topVerseIdx)) {
                                    onShowMessage(if (isEn) "Enable Sanskrit in Voice Settings to read this chapter." else "इसे सुनने हेतु आवाज़ सेटिंग्स में संस्कृत चालू करें।")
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
                        LanguageToggleChip(currentLanguage = prefs.language, onToggle = onToggleLanguage)
                        IconButton(onClick = onOpenSettings) {
                            Icon(painter = painterResource(R.drawable.ic_text_size), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                        }
                        IconButton(onClick = onToggleDarkMode) {
                            Icon(painter = painterResource(if (prefs.isDarkMode) R.drawable.ic_light_mode else R.drawable.ic_dark_mode), contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                )
                LinearProgressIndicator(progress = { scrollProgress }, modifier = Modifier.fillMaxWidth().height(2.5.dp), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceContainerHighest)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            item(key = "mbh_ch_header") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isEn) "${parvaSummary.nameEn} • Adhyaya ${chapter.c}" else "॥ ${parvaSummary.nameSa} • अध्याय ${chapter.c.formatForLanguage(prefs.language)} ॥",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = true, onClick = {},
                            label = { Text("संस्कृत", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.secondary
                            )
                        )
                        FilterChip(
                            selected = showRoman, onClick = { showRoman = !showRoman },
                            label = { Text("Roman (IAST)", style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                    Text(
                        text = if (isEn) "Tap any shloka for word-by-word meaning" else "शब्दार्थ के लिए किसी भी श्लोक पर टैप करें",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    SacredDivider()
                }
            }

            itemsIndexed(chapter.v, key = { _, v -> "${chapter.c}_${v.n}" }) { idx, verse ->
                val saSize = (prefs.fontSizeSp - 2.5f).coerceAtLeast(15f)
                val rmSize = (prefs.fontSizeSp - 6f).coerceAtLeast(13f)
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
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isSaved) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.8f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_bookmark),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = if (isEn) "${chapter.c}.${verse.n}" else "॥ ${chapter.c.formatForLanguage(prefs.language)}.${verse.n.formatForLanguage(prefs.language)} ॥",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                    Text(
                        text = verse.s,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = saSize.sp, lineHeight = (saSize * 1.70f).sp, fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (showRoman && verse.r.isNotBlank()) {
                        Text(
                            text = verse.r,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = rmSize.sp, lineHeight = (rmSize * 1.55f).sp, fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (idx < chapter.v.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 36.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                }
            }

            item(key = "mbh_ch_footer") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SacredDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (chapterIndex > 0) OutlinedButton(onClick = onPrevChapter, modifier = Modifier.weight(1f)) { Text(if (isEn) "← Previous" else "← पिछला अध्याय") }
                        else Spacer(modifier = Modifier.weight(1f))
                        if (chapterIndex < totalChapters - 1) OutlinedButton(onClick = onNextChapter, modifier = Modifier.weight(1f)) { Text(if (isEn) "Next →" else "अगला अध्याय →") }
                        else Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    selectedVerse?.let { v ->
        val vIdx = chapter.v.indexOfFirst { it.n == v.n }.coerceAtLeast(0)
        val bm = buildBookmark(vIdx, v)
        ShlokaDetailDialog(
            referenceLabel = if (isEn) "${parvaSummary.nameEn} ${chapter.c}.${v.n}" else "॥ ${parvaSummary.parva.formatForLanguage(prefs.language)}.${chapter.c.formatForLanguage(prefs.language)}.${v.n.formatForLanguage(prefs.language)} ॥",
            saText = v.s,
            iastText = v.r,
            dictionary = dictionary,
            language = prefs.language,
            isBookmarked = bookmarkStore.isBookmarked(bm.id),
            onToggleBookmark = {
                val added = bookmarkStore.toggleBookmark(bm)
                onShowMessage(if (added) { if (isEn) "Bookmarked ${bm.titleEn}" else "बुकमार्क सहेजा गया" } else { if (isEn) "Bookmark removed" else "बुकमार्क हटाया गया" })
            },
            onDismiss = { selectedVerse = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MbhEnSectionsScreen(
    parvaSummary: MbhEnParvaSummary,
    parva: MbhEnParva,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectSection: (Int) -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val isEn = prefs.language == AppLanguage.ENGLISH
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                title = {
                    Text(
                        text = parvaSummary.nameEn,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    LanguageToggleChip(currentLanguage = prefs.language, onToggle = onToggleLanguage)
                    IconButton(onClick = onOpenSettings) { Icon(painter = painterResource(R.drawable.ic_text_size), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                    IconButton(onClick = onToggleDarkMode) { Icon(painter = painterResource(if (prefs.isDarkMode) R.drawable.ic_light_mode else R.drawable.ic_dark_mode), contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "en_p_hdr") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "K. M. Ganguli (1883–1896) • ${parva.sec.size} Sections",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            itemsIndexed(parva.sec, key = { idx, s -> "${idx}_${s.n}" }) { idx, sec ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectSection(idx) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Section ${sec.n}" else "खंड ${sec.n.formatForLanguage(prefs.language)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            if (sec.sub.isNotBlank()) {
                                Text(
                                    text = sec.sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(painter = painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MbhEnReaderScreen(
    parvaSummary: MbhEnParvaSummary,
    section: MbhEnSection,
    sectionIndex: Int,
    initialItemIndex: Int = 0,
    totalSections: Int,
    ttsManager: TtsManager,
    bookmarkStore: BookmarkStore,
    prefs: AppPreferences,
    onPrevSection: () -> Unit,
    onNextSection: () -> Unit,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val isEn = prefs.language == AppLanguage.ENGLISH
    val listState = rememberLazyListState()

    fun buildBookmark(idx: Int, para: String): BookmarkEntry = BookmarkEntry(
        id = "mbh_en|${parvaSummary.parva}|$sectionIndex|$idx",
        kind = "mbh_en",
        parvaOrBook = parvaSummary.parva,
        chapterIndex = sectionIndex,
        itemIndex = idx,
        verseNumber = idx + 1,
        titleEn = "${parvaSummary.nameEn} • Sec ${section.n} (§${idx + 1})",
        titleHi = "${parvaSummary.nameSa} (EN) • खंड ${section.n} (§${idx + 1})",
        snippet = para.take(110)
    )

    val savedIndices = remember(bookmarkStore.bookmarks, parvaSummary.parva, sectionIndex) {
        bookmarkStore.savedItemIndices("mbh_en", "", parvaSummary.parva, sectionIndex)
    }

    val topParaIdx by remember(section.p.size) {
        derivedStateOf { (listState.firstVisibleItemIndex - 1).coerceIn(0, (section.p.lastIndex).coerceAtLeast(0)) }
    }
    val topPara = section.p.getOrNull(topParaIdx)
    val isTopBookmarked = topPara != null && bookmarkStore.isBookmarked("mbh_en|${parvaSummary.parva}|$sectionIndex|$topParaIdx")

    LaunchedEffect(parvaSummary.parva, sectionIndex, initialItemIndex) {
        listState.scrollToItem(if (initialItemIndex > 0) initialItemIndex + 1 else 0)
    }
    LaunchedEffect(parvaSummary.parva, sectionIndex, topParaIdx) {
        val para = section.p.getOrNull(topParaIdx) ?: return@LaunchedEffect
        delay(450)
        bookmarkStore.saveProgress(BookmarkStore.mbhEnTrack(), buildBookmark(topParaIdx, para))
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
            if (totalItems <= 1) 0f else ((last + 1).toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            TtsMiniPlayerBar(ttsManager = ttsManager, language = prefs.language, onOpenVoiceSettings = onOpenVoiceSettings)
        },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    navigationIcon = {
                        IconButton(onClick = onBack) { Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                    },
                    title = {
                        Text(
                            text = "${parvaSummary.nameEn} • ${section.n}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        IconButton(onClick = {
                            topPara?.let { para ->
                                val e = buildBookmark(topParaIdx, para)
                                val added = bookmarkStore.toggleBookmark(e)
                                onShowMessage(if (added) { if (isEn) "Bookmarked ${e.titleEn}" else "बुकमार्क सहेजा गया" } else { if (isEn) "Bookmark removed" else "बुकमार्क हटाया गया" })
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
                                val items = section.p.mapIndexed { idx, para ->
                                    ReadItem(
                                        itemIndex = idx,
                                        label = "${parvaSummary.nameEn} • ${section.n} (§${idx + 1})",
                                        segments = listOf(ReadSegment("en", para))
                                    )
                                }
                                if (!ttsManager.startReading(items, prefs, startIndex = topParaIdx)) {
                                    onShowMessage(if (isEn) "Enable English in Voice Settings to read this section." else "इसे सुनने हेतु आवाज़ सेटिंग्स में English चालू करें।")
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
                        LanguageToggleChip(currentLanguage = prefs.language, onToggle = onToggleLanguage)
                        IconButton(onClick = onOpenSettings) { Icon(painter = painterResource(R.drawable.ic_text_size), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                        IconButton(onClick = onToggleDarkMode) { Icon(painter = painterResource(if (prefs.isDarkMode) R.drawable.ic_light_mode else R.drawable.ic_dark_mode), contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) }
                    }
                )
                LinearProgressIndicator(progress = { scrollProgress }, modifier = Modifier.fillMaxWidth().height(2.5.dp), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceContainerHighest)
            }
        }
    ) { innerPadding ->
        val proseSize = (prefs.fontSizeSp - 4.5f).coerceAtLeast(15f)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "en_sec_hdr") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Section ${section.n}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (section.sub.isNotBlank()) {
                        Text(
                            text = section.sub,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                    SacredDivider()
                }
            }
            itemsIndexed(section.p, key = { idx, _ -> idx }) { idx, para ->
                val isSpeaking = ttsManager.isActive && ttsManager.currentItemIndex == idx
                val isSaved = idx in savedIndices
                Text(
                    text = para,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = proseSize.sp,
                        lineHeight = (proseSize * 1.62f).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            when {
                                isSpeaking -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
                                isSaved -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                                else -> Color.Transparent
                            },
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = if (isSpeaking || isSaved) 6.dp else 0.dp, vertical = if (isSpeaking || isSaved) 4.dp else 0.dp)
                )
            }
            item(key = "en_sec_ftr") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SacredDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (sectionIndex > 0) OutlinedButton(onClick = onPrevSection, modifier = Modifier.weight(1f)) { Text(if (isEn) "← Previous" else "← पिछला खंड") }
                        else Spacer(modifier = Modifier.weight(1f))
                        if (sectionIndex < totalSections - 1) OutlinedButton(onClick = onNextSection, modifier = Modifier.weight(1f)) { Text(if (isEn) "Next →" else "अगला खंड →") }
                        else Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
