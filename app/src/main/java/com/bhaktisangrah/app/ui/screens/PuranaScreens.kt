package com.bhaktisangrah.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import com.bhaktisangrah.app.data.PuranaBook
import kotlinx.coroutines.delay
import com.bhaktisangrah.app.data.PuranaBookSummary
import com.bhaktisangrah.app.data.PuranaChapter
import com.bhaktisangrah.app.data.PuranaHubCatalog
import com.bhaktisangrah.app.data.PuranaHubEntry
import com.bhaktisangrah.app.data.PuranaIndex
import com.bhaktisangrah.app.data.ReadItem
import com.bhaktisangrah.app.data.ReadSegment
import com.bhaktisangrah.app.data.SanskritDictionary
import com.bhaktisangrah.app.data.SanskritPuranaBook
import com.bhaktisangrah.app.data.SanskritPuranaBookSummary
import com.bhaktisangrah.app.data.SanskritPuranaChapter
import com.bhaktisangrah.app.data.SanskritPuranaIndex
import com.bhaktisangrah.app.data.SanskritPuranaVerse
import com.bhaktisangrah.app.data.TtsManager
import com.bhaktisangrah.app.ui.components.LanguageToggleChip
import com.bhaktisangrah.app.ui.components.SacredDivider
import com.bhaktisangrah.app.ui.components.ShlokaDetailDialog
import com.bhaktisangrah.app.ui.components.TtsMiniPlayerBar
import com.bhaktisangrah.app.ui.components.formatForLanguage
import com.bhaktisangrah.app.ui.theme.NotoSerifGujarati

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuranaHubScreen(
    hubCatalog: PuranaHubCatalog,
    bookmarkStore: BookmarkStore,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectPurana: (PuranaHubEntry) -> Unit,
    onOpenBookmarks: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val isEn = prefs.language == AppLanguage.ENGLISH
    val anyBookmarks = bookmarkStore.bookmarks.isNotEmpty() || bookmarkStore.progressMap.keys.any { it.startsWith("purana_") }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                },
                title = {
                    Text(
                        text = if (isEn) "Puranas" else "पुराण संग्रह",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1
                    )
                },
                actions = {
                    IconButton(onClick = onOpenBookmarks) {
                        Icon(
                            painter = painterResource(if (anyBookmarks) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
                            contentDescription = if (isEn) "Bookmarks" else "बुकमार्क",
                            tint = if (anyBookmarks) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    LanguageToggleChip(currentLanguage = prefs.language, onToggle = onToggleLanguage)
                    IconButton(onClick = onOpenSettings) { Icon(painter = painterResource(R.drawable.ic_text_size), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                    IconButton(onClick = onToggleDarkMode) { Icon(painter = painterResource(if (prefs.isDarkMode) R.drawable.ic_light_mode else R.drawable.ic_dark_mode), contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "ph_intro") {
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
                        Text(
                            text = if (isEn) {
                                "${hubCatalog.totalPuranas} Mahapuranas • ${hubCatalog.totalShlokas} Shlokas"
                            } else {
                                "${hubCatalog.totalPuranas.formatForLanguage(prefs.language)} महापुराण • ${hubCatalog.totalShlokas.formatForLanguage(prefs.language)} श्लोक"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (isEn) {
                                "Original Sanskrit (GRETIL, Devanagari + IAST) • Public-domain English tabs where available"
                            } else {
                                "मूल संस्कृत (GRETIL, देवनागरी + रोमन) • जहाँ उपलब्ध हो वहाँ सार्वजनिक डोमेन अंग्रेज़ी अनुवाद सहित"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            itemsIndexed(hubCatalog.puranas, key = { _, p -> p.id }) { idx, p ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectPurana(p) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (p.hasEnglish) 1.5.dp else 1.dp,
                        color = if (p.hasEnglish) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.75f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (p.hasEnglish) Color(0xFF4A1F12)
                                    else Color(0xFF3A1E24)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val iconRes = when (p.id) {
                                "vishnu" -> R.drawable.ic_purana_vishnu
                                "garuda" -> R.drawable.ic_purana_garuda
                                "markandeya" -> R.drawable.ic_purana_markandeya
                                "bhagavata" -> R.drawable.ic_purana_bhagavata
                                "agni" -> R.drawable.ic_purana_agni
                                "matsya" -> R.drawable.ic_purana_matsya
                                "kurma" -> R.drawable.ic_purana_kurma
                                "linga" -> R.drawable.ic_purana_linga
                                "brahma" -> R.drawable.ic_purana_brahma
                                "brahmanda" -> R.drawable.ic_purana_brahmanda
                                "narada" -> R.drawable.ic_purana_narada
                                "vamana" -> R.drawable.ic_purana_vamana
                                "shiva" -> R.drawable.ic_purana_shiva
                                else -> R.drawable.ic_lotus
                            }
                            Image(
                                painter = painterResource(iconRes),
                                contentDescription = if (isEn) p.titleEn else p.titleHi,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isEn) p.titleEn else p.titleHi,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (p.hasEnglish) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = if (isEn) "SA + EN" else "संस्कृत + EN",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (isEn) p.descEn else p.descHi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isEn) {
                                    val bPart = if (p.booksCount > 1) "${p.booksCount} parts • " else ""
                                    "${bPart}${p.chaptersCount} ch • ${p.shlokasCount} shlokas"
                                } else {
                                    val bPart = if (p.booksCount > 1) "${p.booksCount.formatForLanguage(prefs.language)} भाग • " else ""
                                    "${bPart}${p.chaptersCount.formatForLanguage(prefs.language)} अध्याय • ${p.shlokasCount.formatForLanguage(prefs.language)} श्लोक"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            val lastP = bookmarkStore.progressFor(BookmarkStore.puranaSaTrack(p.id))
                                ?: bookmarkStore.progressFor(BookmarkStore.puranaEnTrack(p.id))
                            if (lastP != null) {
                                Text(
                                    text = if (isEn) "Last: ${lastP.titleEn}" else "अंतिम: ${lastP.titleHi}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(painter = painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
            item(key = "ph_attr") {
                Text(
                    text = if (isEn) {
                        "Sanskrit texts: GRETIL (CC BY-NC-SA 4.0) converted to Devanagari + IAST Roman. Public-domain English chapter prose via wisdomlib.org: Vishnu (H. H. Wilson, 1840), Garuda (M. N. Dutt, 1908), Markandeya (F. E. Pargiter, 1904)."
                    } else {
                        "मूल संस्कृत: GRETIL (CC BY-NC-SA 4.0), देवनागरी + रोमन लिप्यंतरण। सार्वजनिक डोमेन अंग्रेज़ी गद्य (wisdomlib.org): विष्णु (H. H. Wilson, 1840), गरुड (M. N. Dutt, 1908), मार्कण्डेय (F. E. Pargiter, 1904)।"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanskritPuranaBooksScreen(
    puranaIndex: SanskritPuranaIndex,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectBook: (SanskritPuranaBookSummary) -> Unit,
    englishTabLabel: String = "English",
    onSwitchToEnglish: (() -> Unit)? = null,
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
                    IconButton(onClick = onBack) { Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                },
                title = {
                    Text(
                        text = if (isEn) puranaIndex.titleEn else puranaIndex.titleHi,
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onSwitchToEnglish != null) {
                item(key = "vp_sa_edition_toggle") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = true,
                            onClick = {},
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) {
                            Text(if (isEn) "Sanskrit (GRETIL)" else "संस्कृत (GRETIL)", maxLines = 1)
                        }
                        SegmentedButton(
                            selected = false,
                            onClick = onSwitchToEnglish,
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) {
                            Text(englishTabLabel, maxLines = 1)
                        }
                    }
                }
            }
            item(key = "sp_intro") {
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
                        Text(
                            text = if (isEn) {
                                "${puranaIndex.books.size} Parts • ${puranaIndex.totalChapters} Chapters • ${puranaIndex.totalShlokas} Shlokas"
                            } else {
                                "${puranaIndex.books.size.formatForLanguage(prefs.language)} भाग • ${puranaIndex.totalChapters.formatForLanguage(prefs.language)} अध्याय • ${puranaIndex.totalShlokas.formatForLanguage(prefs.language)} श्लोक"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isEn) puranaIndex.attributionEn else puranaIndex.attributionHi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            items(puranaIndex.books, key = { it.book }) { book ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectBook(book) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = book.book.formatForLanguage(prefs.language),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isEn) book.nameEn else book.nameSa,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isEn) {
                                    "${book.chaptersCount} chapters • ${book.shlokasCount} shlokas"
                                } else {
                                    "${book.chaptersCount.formatForLanguage(prefs.language)} अध्याय • ${book.shlokasCount.formatForLanguage(prefs.language)} श्लोक"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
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
fun SanskritPuranaChaptersScreen(
    puranaTitle: String,
    bookSummary: SanskritPuranaBookSummary,
    book: SanskritPuranaBook,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    englishTabLabel: String = "English",
    onSwitchToEnglish: (() -> Unit)? = null,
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
                    IconButton(onClick = onBack) { Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                },
                title = {
                    Text(
                        text = if (bookSummary.nameEn == puranaTitle || bookSummary.nameSa == puranaTitle) puranaTitle else "$puranaTitle • ${if (isEn) bookSummary.nameEn else bookSummary.nameSa}",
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
            if (onSwitchToEnglish != null) {
                item(key = "spc_edition_toggle") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = true,
                            onClick = {},
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) {
                            Text(if (isEn) "Sanskrit (GRETIL)" else "संस्कृत (GRETIL)", maxLines = 1)
                        }
                        SegmentedButton(
                            selected = false,
                            onClick = onSwitchToEnglish,
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) {
                            Text(englishTabLabel, maxLines = 1)
                        }
                    }
                }
            }
            item(key = "spc_header") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = if (isEn) "${book.ch.size} Adhyayas • ${bookSummary.shlokasCount} Shlokas (Sanskrit + Roman)" else "${book.ch.size.formatForLanguage(prefs.language)} अध्याय • ${bookSummary.shlokasCount.formatForLanguage(prefs.language)} श्लोक (मूल संस्कृत + रोमन)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            itemsIndexed(book.ch, key = { _, ch -> ch.c }) { idx, ch ->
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
                                text = buildString {
                                    append(if (isEn) "${ch.v.size} shlokas" else "${ch.v.size.formatForLanguage(prefs.language)} श्लोक")
                                    if (ch.v.any { it.hi.isNotBlank() || it.en.isNotBlank() || it.gu.isNotBlank() }) {
                                        append(if (isEn) " • HI/EN/GU (Machine-translated)" else " • हिन्दी/EN/गुजराती (मशीन अनुवाद)")
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ch.v.any { it.hi.isNotBlank() || it.en.isNotBlank() || it.gu.isNotBlank() }) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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
fun SanskritPuranaReaderScreen(
    puranaId: String,
    puranaTitle: String,
    puranaTitleEn: String = puranaTitle,
    puranaTitleHi: String = puranaTitle,
    bookSummary: SanskritPuranaBookSummary,
    chapter: SanskritPuranaChapter,
    chapterIndex: Int,
    initialItemIndex: Int = 0,
    totalChapters: Int,
    attribution: String,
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
    val hasHi = remember(chapter) { chapter.v.any { it.hi.isNotBlank() } }
    val hasEn = remember(chapter) { chapter.v.any { it.en.isNotBlank() } }
    val hasGu = remember(chapter) { chapter.v.any { it.gu.isNotBlank() } }
    val hasTranslations = hasHi || hasEn || hasGu
    var showHindi by remember { mutableStateOf(true) }
    var showEnglish by remember { mutableStateOf(true) }
    var showGujarati by remember { mutableStateOf(true) }
    var showRoman by remember(chapter, hasTranslations) { mutableStateOf(!hasTranslations) }
    var selectedVerse by remember { mutableStateOf<SanskritPuranaVerse?>(null) }

    fun buildBookmark(idx: Int, v: SanskritPuranaVerse): BookmarkEntry {
        val refEn = if (v.n > 0) "${bookSummary.book}.${chapter.c}.${v.n}" else "Ch ${chapter.c}"
        val refHi = if (v.n > 0) {
            "${bookSummary.book.formatForLanguage(AppLanguage.HINDI)}.${chapter.c.formatForLanguage(AppLanguage.HINDI)}.${v.n.formatForLanguage(AppLanguage.HINDI)}"
        } else "अध्याय ${chapter.c.formatForLanguage(AppLanguage.HINDI)}"
        return BookmarkEntry(
            id = "purana_sa|$puranaId|${bookSummary.book}|$chapterIndex|$idx",
            kind = "purana_sa",
            puranaId = puranaId,
            parvaOrBook = bookSummary.book,
            chapterIndex = chapterIndex,
            itemIndex = idx,
            titleEn = "$puranaTitleEn • $refEn",
            titleHi = "$puranaTitleHi • $refHi",
            snippet = v.s.replace('\n', ' ').take(72)
        )
    }

    val topVerseIdx by remember(chapter.v.size) {
        derivedStateOf { (listState.firstVisibleItemIndex - 1).coerceIn(0, (chapter.v.lastIndex).coerceAtLeast(0)) }
    }
    val topVerse = chapter.v.getOrNull(topVerseIdx)
    val isTopBookmarked = topVerse != null && bookmarkStore.isBookmarked("purana_sa|$puranaId|${bookSummary.book}|$chapterIndex|$topVerseIdx")

    LaunchedEffect(bookSummary.book, chapterIndex, initialItemIndex) {
        listState.scrollToItem(if (initialItemIndex > 0) initialItemIndex + 1 else 0)
    }
    LaunchedEffect(bookSummary.book, chapterIndex, topVerseIdx) {
        val v = chapter.v.getOrNull(topVerseIdx) ?: return@LaunchedEffect
        delay(450)
        bookmarkStore.saveProgress(BookmarkStore.puranaSaTrack(puranaId), buildBookmark(topVerseIdx, v))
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
                        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) { Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                    },
                    title = {
                        Text(
                            text = "$puranaTitle • ${chapter.c.formatForLanguage(prefs.language)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                topVerse?.let { v ->
                                    val e = buildBookmark(topVerseIdx, v)
                                    val added = bookmarkStore.toggleBookmark(e)
                                    onShowMessage(if (added) { if (isEn) "Bookmarked ${e.titleEn}" else "बुकमार्क सहेजा गया" } else { if (isEn) "Bookmark removed" else "बुकमार्क हटाया गया" })
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                painter = painterResource(if (isTopBookmarked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
                                contentDescription = if (isEn) "Bookmark" else "बुकमार्क",
                                tint = if (isTopBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                if (ttsManager.isActive) {
                                    onOpenVoiceSettings()
                                } else {
                                    val items = chapter.v.mapIndexed { idx, v ->
                                        ReadItem(
                                            itemIndex = idx,
                                            label = if (v.n > 0) "${bookSummary.book}.${chapter.c}.${v.n}" else "$puranaTitle • ${chapter.c}",
                                            segments = listOf(
                                                ReadSegment("sa", v.s),
                                                ReadSegment("hi", v.hi),
                                                ReadSegment("en", v.en),
                                                ReadSegment("gu", v.gu)
                                            )
                                        )
                                    }
                                    if (!ttsManager.startReading(items, prefs, startIndex = topVerseIdx)) {
                                        onShowMessage(if (isEn) "Select an available language in Voice Settings." else "आवाज़ सेटिंग्स में उपलब्ध भाषा चुनें।")
                                        onOpenVoiceSettings()
                                    }
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_volume_up),
                                contentDescription = if (isEn) "Read aloud" else "सुनें",
                                tint = if (ttsManager.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        LanguageToggleChip(currentLanguage = prefs.language, onToggle = onToggleLanguage)
                        IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp)) { Icon(painter = painterResource(R.drawable.ic_text_size), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(19.dp)) }
                        IconButton(onClick = onToggleDarkMode, modifier = Modifier.size(36.dp)) { Icon(painter = painterResource(if (prefs.isDarkMode) R.drawable.ic_light_mode else R.drawable.ic_dark_mode), contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(19.dp)) }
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
            item(key = "sp_ch_header") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isEn) {
                            "${if (bookSummary.nameEn == puranaTitle) puranaTitle else "$puranaTitle • ${bookSummary.nameEn}"} • Adhyaya ${chapter.c}"
                        } else {
                            "॥ ${if (bookSummary.nameSa == puranaTitle) puranaTitle else "$puranaTitle • ${bookSummary.nameSa}"} • अध्याय ${chapter.c.formatForLanguage(prefs.language)} ॥"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = true, onClick = {},
                            label = { Text("संस्कृत", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.secondary
                            )
                        )
                        if (hasHi) {
                            FilterChip(
                                selected = showHindi, onClick = { showHindi = !showHindi },
                                label = { Text("हिन्दी", style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                        if (hasEn) {
                            FilterChip(
                                selected = showEnglish, onClick = { showEnglish = !showEnglish },
                                label = { Text("English", style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                        if (hasGu) {
                            FilterChip(
                                selected = showGujarati, onClick = { showGujarati = !showGujarati },
                                label = {
                                    Text(
                                        "ગુજરાતી",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = NotoSerifGujarati)
                                    )
                                }
                            )
                        }
                        FilterChip(
                            selected = showRoman, onClick = { showRoman = !showRoman },
                            label = { Text("Roman", style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                    if (hasTranslations) {
                        val refNoteEn = when {
                            puranaTitle.contains("Vishnu", ignoreCase = true) || puranaTitle.contains("विष्णु") -> ", cross-checked against H. H. Wilson (1840 PD)."
                            puranaTitle.contains("Garuda", ignoreCase = true) || puranaTitle.contains("गरुड") -> ", cross-checked against M. N. Dutt (1908 PD)."
                            else -> "."
                        }
                        val refNoteHi = when {
                            puranaTitle.contains("Vishnu", ignoreCase = true) || puranaTitle.contains("विष्णु") -> ", H. H. Wilson (1840 PD) से मिलान सहित।"
                            puranaTitle.contains("Garuda", ignoreCase = true) || puranaTitle.contains("गरुड") -> ", M. N. Dutt (1908 PD) से मिलान सहित।"
                            else -> "।"
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (isEn) {
                                    "Machine translation (AI) from original Sanskrit$refNoteEn"
                                } else {
                                    "मशीन अनुवाद (AI): मूल संस्कृत से निर्मित$refNoteHi"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Text(
                        text = if (isEn) "Tap any shloka for word-by-word meaning" else "शब्दार्थ के लिए किसी भी श्लोक पर टैप करें",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    SacredDivider()
                }
            }

            itemsIndexed(chapter.v, key = { idx, v -> "${idx}_${chapter.c}_${v.n}" }) { idx, verse ->
                val saSize = (prefs.fontSizeSp - 2.5f).coerceAtLeast(15f)
                val trSize = (prefs.fontSizeSp - 5.5f).coerceAtLeast(14f)
                val rmSize = (prefs.fontSizeSp - 6f).coerceAtLeast(13f)
                val isSpeaking = ttsManager.isActive && ttsManager.currentItemIndex == idx
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSpeaking) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f) else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedVerse = verse }
                        .padding(vertical = if (hasTranslations) 14.dp else 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (hasTranslations) 10.dp else 6.dp)
                ) {
                    if (hasTranslations && verse.n > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = if (isEn) "${bookSummary.book}.${chapter.c}.${verse.n}" else "॥ ${bookSummary.book.formatForLanguage(prefs.language)}.${chapter.c.formatForLanguage(prefs.language)}.${verse.n.formatForLanguage(prefs.language)} ॥",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = verse.s,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = saSize.sp,
                            lineHeight = (saSize * 1.72f).sp,
                            fontWeight = if (hasTranslations) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (hasTranslations) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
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
                    if (showHindi && verse.hi.isNotBlank()) {
                        Text(
                            text = verse.hi,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = (trSize + 1f).sp,
                                lineHeight = ((trSize + 1f) * 1.60f).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
                        )
                    }
                    if (showEnglish && verse.en.isNotBlank()) {
                        Text(
                            text = verse.en,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = trSize.sp,
                                lineHeight = (trSize * 1.56f).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
                        )
                    }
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
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
                        )
                    }
                }
                if (idx < chapter.v.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = if (hasTranslations) 24.dp else 36.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (hasTranslations) 0.65f else 0.45f)
                    )
                }
            }

            item(key = "sp_ch_footer") {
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
                    Text(
                        text = if (hasTranslations) {
                            val refFooterEn = when {
                                puranaTitle.contains("Vishnu", ignoreCase = true) || puranaTitle.contains("विष्णु") -> ", cross-checked against H. H. Wilson (1840 PD)."
                                puranaTitle.contains("Garuda", ignoreCase = true) || puranaTitle.contains("गरुड") -> ", cross-checked against M. N. Dutt (1908 PD)."
                                else -> "."
                            }
                            val refFooterHi = when {
                                puranaTitle.contains("Vishnu", ignoreCase = true) || puranaTitle.contains("विष्णु") -> ", H. H. Wilson (1840 PD) से मिलान सहित।"
                                puranaTitle.contains("Garuda", ignoreCase = true) || puranaTitle.contains("गरुड") -> ", M. N. Dutt (1908 PD) से मिलान सहित।"
                                else -> "।"
                            }
                            "$attribution\n" + if (isEn) "HI/EN/GU: Machine translation (AI) rendered directly from the Sanskrit$refFooterEn"
                            else "हिन्दी/EN/गुजराती: मशीन अनुवाद (AI) — मूल संस्कृत से निर्मित$refFooterHi"
                        } else attribution,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    selectedVerse?.let { v ->
        val vIdx = chapter.v.indexOfFirst { it === v }.coerceAtLeast(0)
        val bm = buildBookmark(vIdx, v)
        val ref = if (v.n > 0) {
            if (isEn) "${bookSummary.book}.${chapter.c}.${v.n}" else "॥ ${bookSummary.book.formatForLanguage(prefs.language)}.${chapter.c.formatForLanguage(prefs.language)}.${v.n.formatForLanguage(prefs.language)} ॥"
        } else {
            if (isEn) "$puranaTitle • Ch ${chapter.c}" else "$puranaTitle • अध्याय ${chapter.c.formatForLanguage(prefs.language)}"
        }
        ShlokaDetailDialog(
            referenceLabel = ref,
            saText = v.s,
            iastText = v.r,
            hiText = v.hi,
            enText = v.en,
            guText = v.gu,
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
fun PuranaBooksScreen(
    puranaIndex: PuranaIndex,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectBook: (PuranaBookSummary) -> Unit,
    englishTabLabel: String = "English",
    onSwitchToSanskrit: (() -> Unit)? = null,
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
                    IconButton(onClick = onBack) { Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                },
                title = {
                    Text(
                        text = if (isEn) puranaIndex.titleEn else puranaIndex.titleHi,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onSwitchToSanskrit != null) {
                item(key = "vp_en_edition_toggle") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = false,
                            onClick = onSwitchToSanskrit,
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) {
                            Text(if (isEn) "Sanskrit (GRETIL)" else "संस्कृत (GRETIL)", maxLines = 1)
                        }
                        SegmentedButton(
                            selected = true,
                            onClick = {},
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) {
                            Text(englishTabLabel, maxLines = 1)
                        }
                    }
                }
            }
            item(key = "p_intro") {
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
                        Text(
                            text = if (isEn) "${puranaIndex.books.size} Books • ${puranaIndex.totalChapters} Chapters" else "${puranaIndex.books.size.formatForLanguage(prefs.language)} अंश • ${puranaIndex.totalChapters.formatForLanguage(prefs.language)} अध्याय",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (isEn) puranaIndex.attributionEn else puranaIndex.attributionHi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            items(puranaIndex.books, key = { it.book }) { book ->
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectBook(book) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = book.book.formatForLanguage(prefs.language),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isEn) "${book.nameEn} (${book.nameSa})" else book.nameSa,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isEn) book.meaningEn else book.meaningHi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isEn) "${book.chaptersCount} chapters" else "${book.chaptersCount.formatForLanguage(prefs.language)} अध्याय",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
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
fun PuranaChaptersScreen(
    bookSummary: PuranaBookSummary,
    book: PuranaBook,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    titleOverride: String? = null,
    attributionOverride: String? = null,
    englishTabLabel: String = "English",
    onSwitchToSanskrit: (() -> Unit)? = null,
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
                    IconButton(onClick = onBack) { Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) }
                },
                title = {
                    Text(
                        text = titleOverride ?: if (isEn) bookSummary.nameEn else bookSummary.nameSa,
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
            if (onSwitchToSanskrit != null) {
                item(key = "pec_edition_toggle") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = false,
                            onClick = onSwitchToSanskrit,
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) {
                            Text(if (isEn) "Sanskrit (GRETIL)" else "संस्कृत (GRETIL)", maxLines = 1)
                        }
                        SegmentedButton(
                            selected = true,
                            onClick = {},
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) {
                            Text(englishTabLabel, maxLines = 1)
                        }
                    }
                }
            }
            if (!attributionOverride.isNullOrBlank()) {
                item(key = "pec_intro") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = if (isEn) "${book.ch.size} Chapters • ${bookSummary.meaningEn}" else "${book.ch.size.formatForLanguage(prefs.language)} अध्याय • ${bookSummary.meaningHi}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = attributionOverride,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            itemsIndexed(book.ch, key = { _, ch -> ch.c }) { idx, ch ->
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
                        Text(
                            text = ch.t,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(painter = painterResource(R.drawable.ic_chevron_right), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuranaReaderScreen(
    puranaId: String,
    bookSummary: PuranaBookSummary,
    chapter: PuranaChapter,
    chapterIndex: Int,
    initialItemIndex: Int = 0,
    totalChapters: Int,
    attribution: String,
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

    fun buildBookmark(idx: Int, para: String): BookmarkEntry = BookmarkEntry(
        id = "purana_en|$puranaId|${bookSummary.book}|$chapterIndex|$idx",
        kind = "purana_en",
        puranaId = puranaId,
        parvaOrBook = bookSummary.book,
        chapterIndex = chapterIndex,
        itemIndex = idx,
        titleEn = "${bookSummary.nameEn} • ${chapter.t} (§${idx + 1})",
        titleHi = "${bookSummary.nameSa} (EN) • ${chapter.c.formatForLanguage(AppLanguage.HINDI)} (§${idx + 1})",
        snippet = para.take(72)
    )

    val topParaIdx by remember(chapter.p.size) {
        derivedStateOf { (listState.firstVisibleItemIndex - 1).coerceIn(0, (chapter.p.lastIndex).coerceAtLeast(0)) }
    }
    val topPara = chapter.p.getOrNull(topParaIdx)
    val isTopBookmarked = topPara != null && bookmarkStore.isBookmarked("purana_en|$puranaId|${bookSummary.book}|$chapterIndex|$topParaIdx")

    LaunchedEffect(bookSummary.book, chapterIndex, initialItemIndex) {
        listState.scrollToItem(if (initialItemIndex > 0) initialItemIndex + 1 else 0)
    }
    LaunchedEffect(bookSummary.book, chapterIndex, topParaIdx) {
        val para = chapter.p.getOrNull(topParaIdx) ?: return@LaunchedEffect
        delay(450)
        bookmarkStore.saveProgress(BookmarkStore.puranaEnTrack(puranaId), buildBookmark(topParaIdx, para))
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
    val proseSize = (prefs.fontSizeSp - 4.5f).coerceAtLeast(15f)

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
                            text = if (isEn) "${bookSummary.nameEn} • ${chapter.t}" else "${bookSummary.nameSa} • ${chapter.c.formatForLanguage(prefs.language)}",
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
                                val items = chapter.p.mapIndexed { idx, para ->
                                    ReadItem(
                                        itemIndex = idx,
                                        label = "${chapter.t} (§${idx + 1})",
                                        segments = listOf(ReadSegment("en", para))
                                    )
                                }
                                if (!ttsManager.startReading(items, prefs, startIndex = topParaIdx)) {
                                    onShowMessage(if (isEn) "Enable English in Voice Settings to read this chapter." else "इसे सुनने हेतु आवाज़ सेटिंग्स में English चालू करें।")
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
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "vp_hdr") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isEn) bookSummary.nameEn else bookSummary.nameSa,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = chapter.t,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                    SacredDivider()
                }
            }
            itemsIndexed(chapter.p, key = { idx, _ -> idx }) { idx, para ->
                val isSpeaking = ttsManager.isActive && ttsManager.currentItemIndex == idx
                Text(
                    text = para,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = proseSize.sp, lineHeight = (proseSize * 1.62f).sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSpeaking) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f) else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = if (isSpeaking) 6.dp else 0.dp, vertical = if (isSpeaking) 4.dp else 0.dp)
                )
            }
            item(key = "vp_ftr") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp),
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
}
