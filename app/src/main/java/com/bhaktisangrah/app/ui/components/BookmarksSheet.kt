package com.bhaktisangrah.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhaktisangrah.app.R
import com.bhaktisangrah.app.data.AppLanguage
import com.bhaktisangrah.app.data.BookmarkEntry
import com.bhaktisangrah.app.data.BookmarkStore
import com.bhaktisangrah.app.ui.theme.NotoSerifGujarati
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun formatSavedTimestamp(epochMs: Long, isEn: Boolean): String {
    if (epochMs <= 0L) return ""
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = epochMs }
    val sameDay = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    if (sameDay) return if (isEn) "Today" else "आज"
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val isYesterday = yesterday.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        yesterday.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    if (isYesterday) return if (isEn) "Yesterday" else "कल"
    val fmt = SimpleDateFormat("MMM d", if (isEn) Locale.US else Locale("hi", "IN"))
    return fmt.format(Date(epochMs))
}

@Composable
fun ContinueReadingCard(
    entry: BookmarkEntry,
    language: AppLanguage,
    onResume: () -> Unit,
    modifier: Modifier = Modifier,
    compactRefOnly: Boolean = false
) {
    val isEn = language == AppLanguage.ENGLISH
    val headerText = if (compactRefOnly) {
        val ref = entry.shortRef(isEn)
        if (isEn) "Continue · $ref" else "जारी रखें · $ref"
    } else {
        if (isEn) "Continue Reading" else "यहाँ से जारी रखें"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onResume),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_bookmark),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = headerText,
                    style = if (compactRefOnly) {
                        MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    } else {
                        MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    },
                    color = if (compactRefOnly) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!compactRefOnly) {
                    Text(
                        text = entry.localizedTitle(isEn),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (entry.snippet.isNotBlank()) {
                    Text(
                        text = entry.snippet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun PuranaSavedShelfCard(
    savedEntries: List<BookmarkEntry>,
    language: AppLanguage,
    onJumpTo: (BookmarkEntry) -> Unit,
    onRemove: (String) -> Unit,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (savedEntries.isEmpty()) return
    val isEn = language == AppLanguage.ENGLISH
    val shown = savedEntries.take(3)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_bookmark),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isEn) {
                            "Saved Shlokas (${savedEntries.size})"
                        } else {
                            "सहेजे श्लोक (${savedEntries.size.formatForLanguage(language)})"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (savedEntries.size > 3) {
                    TextButton(onClick = onViewAll) {
                        Text(
                            text = if (isEn) "View all" else "सभी देखें",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1
                        )
                    }
                }
            }

            shown.forEachIndexed { idx, entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onJumpTo(entry) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = entry.shortRef(isEn),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (entry.snippet.isNotBlank()) {
                            Text(
                                text = entry.snippet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = { onRemove(entry.id) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_delete),
                            contentDescription = if (isEn) "Remove" else "हटाएँ",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (idx < shown.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksSheet(
    bookmarkStore: BookmarkStore,
    language: AppLanguage,
    onJumpTo: (BookmarkEntry) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = language == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val recent = bookmarkStore.recentProgressList()
    val saved = bookmarkStore.bookmarks

    // Default to Saved Shlokas shelf; only switch initially to Progress if Saved is empty and Progress has entries.
    var activeTab by remember {
        mutableIntStateOf(if (saved.isEmpty() && recent.isNotEmpty()) 1 else 0)
    }
    var filterKind by remember { mutableStateOf("all") }

    val hasPuranaSaved = saved.any { it.kind.startsWith("purana_") }
    val hasMbhSaved = saved.any { it.kind.startsWith("mbh_") }
    val hasGitaSaved = saved.any { it.kind == "gita" }
    val showFilterChips = (if (hasPuranaSaved) 1 else 0) + (if (hasMbhSaved) 1 else 0) + (if (hasGitaSaved) 1 else 0) > 1

    val filteredSaved = remember(saved, filterKind) {
        when (filterKind) {
            "purana" -> saved.filter { it.kind.startsWith("purana_") }
            "mbh" -> saved.filter { it.kind.startsWith("mbh_") }
            "gita" -> saved.filter { it.kind == "gita" }
            else -> saved
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_bookmark),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (isEn) "Saved Shlokas & Progress" else "सहेजे श्लोक और पाठ प्रगति",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) {
                    Text(
                        text = if (isEn) "Saved (${saved.size})" else "सहेजे (${saved.size.formatForLanguage(language)})",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                SegmentedButton(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) {
                    Text(
                        text = if (isEn) "Progress (${recent.size})" else "प्रगति (${recent.size.formatForLanguage(language)})",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (activeTab == 0) {
                if (showFilterChips) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterKind == "all",
                            onClick = { filterKind = "all" },
                            label = { Text(if (isEn) "All" else "सभी", style = MaterialTheme.typography.labelMedium) }
                        )
                        if (hasPuranaSaved) {
                            FilterChip(
                                selected = filterKind == "purana",
                                onClick = { filterKind = "purana" },
                                label = { Text(if (isEn) "Puranas" else "पुराण", style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                        if (hasMbhSaved) {
                            FilterChip(
                                selected = filterKind == "mbh",
                                onClick = { filterKind = "mbh" },
                                label = { Text(if (isEn) "Mahabharata" else "महाभारत", style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                        if (hasGitaSaved) {
                            FilterChip(
                                selected = filterKind == "gita",
                                onClick = { filterKind = "gita" },
                                label = { Text(if (isEn) "Gita" else "गीता", style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }

                if (filteredSaved.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = if (isEn) {
                                "No saved shlokas yet. Tap any shloka in Gita, Mahabharata, or any Purana, then tap the bookmark icon in the popup (or top bar) to save it here offline."
                            } else {
                                "अभी कोई श्लोक सहेजा नहीं गया है। गीता, महाभारत या किसी भी पुराण के श्लोक पर टैप करें और पॉपअप या ऊपर दिए बुकमार्क आइकन से ऑफ़लाइन सहेजें।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    filteredSaved.forEach { entry ->
                        BookmarkRow(
                            entry = entry,
                            isEn = isEn,
                            isPinned = true,
                            onOpen = {
                                onDismiss()
                                onJumpTo(entry)
                            },
                            onRemove = { bookmarkStore.removeBookmark(entry.id) }
                        )
                    }
                }
            } else {
                if (recent.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = if (isEn) {
                                "Reading progress is saved automatically for Gita, Mahabharata, and all Puranas as you scroll."
                            } else {
                                "गीता, महाभारत और सभी पुराणों की पाठ प्रगति स्क्रॉल करते समय स्वतः सहेजी जाती है।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    recent.forEach { entry ->
                        BookmarkRow(
                            entry = entry,
                            isEn = isEn,
                            isPinned = false,
                            onOpen = {
                                onDismiss()
                                onJumpTo(entry)
                            },
                            onRemove = null
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun BookmarkRow(
    entry: BookmarkEntry,
    isEn: Boolean,
    isPinned: Boolean,
    onOpen: () -> Unit,
    onRemove: (() -> Unit)?
) {
    val dateLabel = remember(entry.updatedAt, isEn) { formatSavedTimestamp(entry.updatedAt, isEn) }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            1.dp,
            if (isPinned) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(if (isPinned) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
                contentDescription = null,
                tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(top = 2.dp).size(18.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.localizedTitle(isEn),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (dateLabel.isNotBlank()) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                if (entry.snippet.isNotBlank()) {
                    Text(
                        text = entry.snippet,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (isPinned) 2 else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isPinned && entry.translationSnippet.isNotBlank()) {
                    Text(
                        text = entry.translationSnippet,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            fontFamily = if (entry.translationLang == "gu") NotoSerifGujarati else MaterialTheme.typography.bodySmall.fontFamily,
                            fontStyle = if (entry.translationLang == "iast") FontStyle.Italic else FontStyle.Normal
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onRemove != null) {
                IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete),
                        contentDescription = if (isEn) "Remove" else "हटाएँ",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 6.dp, top = 2.dp).size(18.dp)
                )
            }
        }
    }
}
