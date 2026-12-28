package com.bhaktisangrah.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bhaktisangrah.app.R
import com.bhaktisangrah.app.data.AppLanguage
import com.bhaktisangrah.app.data.AppPreferences
import com.bhaktisangrah.app.data.BookmarkEntry
import com.bhaktisangrah.app.data.BookmarkStore
import com.bhaktisangrah.app.data.GitaChapterSummary
import com.bhaktisangrah.app.data.GitaIndex
import com.bhaktisangrah.app.ui.components.ContinueReadingCard
import com.bhaktisangrah.app.ui.components.LanguageToggleChip
import com.bhaktisangrah.app.ui.components.formatForLanguage
import com.bhaktisangrah.app.ui.theme.NotoSerifGujarati

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitaChaptersScreen(
    gitaIndex: GitaIndex,
    bookmarkStore: BookmarkStore,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSelectChapter: (GitaChapterSummary) -> Unit,
    onResumeBookmark: (BookmarkEntry) -> Unit,
    onOpenBookmarks: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val isEn = prefs.language == AppLanguage.ENGLISH
    val lastGita = bookmarkStore.progressFor(BookmarkStore.gitaTrack())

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
                        text = if (isEn) "Bhagavad Gita" else gitaIndex.titleHi,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    IconButton(onClick = onOpenBookmarks) {
                        Icon(
                            painter = painterResource(if (lastGita != null || bookmarkStore.bookmarks.isNotEmpty()) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
                            contentDescription = if (isEn) "Bookmarks" else "बुकमार्क",
                            tint = if (lastGita != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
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
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (lastGita != null) {
                item(key = "gita_resume") {
                    ContinueReadingCard(
                        entry = lastGita,
                        language = prefs.language,
                        onResume = { onResumeBookmark(lastGita) }
                    )
                }
            }
            item(key = "gita_intro") {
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
                                "18 Chapters • ${gitaIndex.totalVerses} Verses"
                            } else {
                                "१८ अध्याय • ${gitaIndex.totalVerses.formatForLanguage(prefs.language)} श्लोक"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (isEn) {
                                "Original Sanskrit with English & Gujarati translations"
                            } else {
                                "मूल संस्कृत श्लोक, अंग्रेज़ी एवं गुजराती अनुवाद सहित"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items(gitaIndex.chapters, key = { it.chapter }) { ch ->
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectChapter(ch) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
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
                                text = ch.chapter.formatForLanguage(prefs.language),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = ch.nameSa,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isEn) ch.meaningEn else ch.meaningHi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (ch.nameGu.isNotBlank()) {
                                Text(
                                    text = ch.nameGu,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = NotoSerifGujarati
                                    ),
                                    color = MaterialTheme.colorScheme.tertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isEn) "${ch.versesCount} v." else "${ch.versesCount.formatForLanguage(prefs.language)} श्लोक",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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

            item(key = "gita_attr") {
                Text(
                    text = if (isEn) gitaIndex.attributionEn else gitaIndex.attributionHi,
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
