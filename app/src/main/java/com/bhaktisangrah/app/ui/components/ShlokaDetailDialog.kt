package com.bhaktisangrah.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bhaktisangrah.app.R
import com.bhaktisangrah.app.data.AppLanguage
import com.bhaktisangrah.app.data.SanskritDictionary
import com.bhaktisangrah.app.data.WordBreakdown
import com.bhaktisangrah.app.ui.theme.NotoSerifGujarati
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Centered Material 3 popup dialog (NOT a bottom sheet) showing a verse's
 * original Sanskrit, IAST transliteration, instant offline Monier-Williams
 * (1899 PD) word-by-word lookup with compound splitting, and any bundled translations.
 */
@Composable
fun ShlokaDetailDialog(
    referenceLabel: String,
    saText: String,
    iastText: String = "",
    hiText: String = "",
    enText: String = "",
    guText: String = "",
    dictionary: SanskritDictionary,
    language: AppLanguage,
    isBookmarked: Boolean = false,
    onToggleBookmark: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val isEn = language == AppLanguage.ENGLISH
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.84f).dp
    val dialogSurface = MaterialTheme.colorScheme.surfaceContainerLow
    val highlightBg = MaterialTheme.colorScheme.tertiaryContainer
    val highlightFg = MaterialTheme.colorScheme.onTertiaryContainer
    val mutedVerseColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
    val closeRippleColor = MaterialTheme.colorScheme.tertiary
    val scrollThumbColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.72f)
    val listState = rememberLazyListState()
    val canScrollDown by remember { derivedStateOf { listState.canScrollForward } }
    val canScrollUp by remember { derivedStateOf { listState.canScrollBackward } }
    val isScrollable by remember { derivedStateOf { listState.canScrollForward || listState.canScrollBackward } }
    val scope = rememberCoroutineScope()
    val closeInteraction = remember { MutableInteractionSource() }
    var isClosing by remember { mutableStateOf(false) }
    var words by remember(saText, iastText) { mutableStateOf<List<WordBreakdown>?>(null) }

    LaunchedEffect(saText, iastText) {
        words = dictionary.analyzeVerse(saText, iastText)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .heightIn(max = maxHeight),
            shape = RoundedCornerShape(24.dp),
            color = dialogSurface,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)),
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                    ) {
                        Text(
                            text = referenceLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onToggleBookmark != null) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isBookmarked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                        else Color.Transparent
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(bounded = true, radius = 20.dp, color = closeRippleColor),
                                        role = Role.Button,
                                        onClickLabel = if (isBookmarked) {
                                            if (isEn) "Remove saved shloka" else "सहेजा श्लोक हटाएँ"
                                        } else {
                                            if (isEn) "Save shloka" else "श्लोक सहेजें"
                                        },
                                        onClick = onToggleBookmark
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(
                                        if (isBookmarked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border
                                    ),
                                    contentDescription = if (isBookmarked) {
                                        if (isEn) "Remove saved shloka" else "सहेजा श्लोक हटाएँ"
                                    } else {
                                        if (isEn) "Save shloka" else "श्लोक सहेजें"
                                    },
                                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = closeInteraction,
                                    indication = ripple(
                                        bounded = true,
                                        radius = 22.dp,
                                        color = closeRippleColor
                                    ),
                                    role = Role.Button,
                                    onClickLabel = if (isEn) "Close" else "बंद करें"
                                ) {
                                    if (!isClosing) {
                                        isClosing = true
                                        scope.launch {
                                            delay(130)
                                            onDismiss()
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = if (isEn) "Close" else "बंद करें",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                    item(key = "dlg_shloka") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = saText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 18.sp,
                                    lineHeight = 30.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center
                            )
                            if (iastText.isNotBlank()) {
                                Text(
                                    text = iastText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        fontStyle = FontStyle.Italic
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    if (hiText.isNotBlank() || enText.isNotBlank() || guText.isNotBlank()) {
                        item(key = "dlg_tr") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                if (hiText.isNotBlank()) {
                                    Text(
                                        text = hiText,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp, lineHeight = 23.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (enText.isNotBlank()) {
                                    Text(
                                        text = enText,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 21.sp),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                                    )
                                }
                                if (guText.isNotBlank()) {
                                    Text(
                                        text = guText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = NotoSerifGujarati,
                                            fontSize = 14.sp,
                                            lineHeight = 22.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item(key = "dlg_wbw_hdr") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
                            Text(
                                text = if (isEn) "Word-by-word (Monier-Williams 1899)" else "शब्दार्थ (Monier-Williams 1899)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    val loadedWords = words
                    if (loadedWords == null) {
                        item(key = "dlg_loading") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    } else {
                        itemsIndexed(loadedWords, key = { idx, w -> "${idx}_${w.startIdx}_${w.surfaceIast}" }) { idx, word ->
                            val highlightedShloka = remember(saText, word.startIdx, word.endIdx, highlightBg, highlightFg) {
                                buildAnnotatedString {
                                    if (word.startIdx in 0 until word.endIdx && word.endIdx <= saText.length) {
                                        append(saText.substring(0, word.startIdx))
                                        withStyle(
                                            SpanStyle(
                                                background = highlightBg,
                                                color = highlightFg,
                                                fontWeight = FontWeight.Bold
                                            )
                                        ) {
                                            append(saText.substring(word.startIdx, word.endIdx))
                                        }
                                        append(saText.substring(word.endIdx))
                                    } else {
                                        append(saText)
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = highlightedShloka,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.5.sp,
                                        lineHeight = 21.sp
                                    ),
                                    color = mutedVerseColor,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = word.surfaceSa,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    if (word.surfaceIast != word.surfaceSa) {
                                        Text(
                                            text = word.surfaceIast,
                                            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                                if (word.matches.isEmpty()) {
                                    Text(
                                        text = if (isEn) "(no direct stem match — try splitting sandhi)" else "(सीधा शब्द-मूल नहीं मिला)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                } else {
                                    word.matches.forEach { m ->
                                        Text(
                                            text = if (word.matches.size > 1 || m.stem != word.surfaceIast) {
                                                "${m.stem}: ${m.meaning}"
                                            } else {
                                                m.meaning
                                            },
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 13.sp,
                                                lineHeight = 19.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            if (idx < loadedWords.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            }
                        }
                    }

                    item(key = "dlg_footer") {
                        Text(
                            text = if (isEn) {
                                "Offline dictionary: Monier-Williams Sanskrit-English (1899, Public Domain — Cologne Digital Sanskrit Lexicon, 189,988 headwords). Compound splits are automatic."
                            } else {
                                "ऑफ़लाइन शब्दकोश: Monier-Williams संस्कृत-अंग्रेज़ी (1899, सार्वजनिक डोमेन — 1,89,988 शब्द)।"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 22.dp)
                        )
                    }
                    }

                    // Subtle top fade edge when scrolled down (no scrollbar)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = canScrollUp,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(dialogSurface, Color.Transparent)
                                    )
                                )
                        )
                    }

                    // Subtle bottom fade edge when more content lies below
                    androidx.compose.animation.AnimatedVisibility(
                        visible = canScrollDown,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, dialogSurface)
                                    )
                                )
                        )
                    }

                    // Right-side scroll position indicator ONLY (no track/bar background)
                    if (isScrollable) {
                        Spacer(
                            modifier = Modifier
                                .matchParentSize()
                                .drawBehind {
                                    val info = listState.layoutInfo
                                    val visible = info.visibleItemsInfo
                                    val totalItems = info.totalItemsCount
                                    if (visible.isNotEmpty() && totalItems > 0) {
                                        val avgItemPx = visible.sumOf { it.size }.toFloat() / visible.size
                                        val estTotalPx = (avgItemPx * totalItems).coerceAtLeast(size.height + 1f)
                                        val estOffsetPx = listState.firstVisibleItemIndex * avgItemPx +
                                            listState.firstVisibleItemScrollOffset
                                        val maxScrollPx = (estTotalPx - size.height).coerceAtLeast(1f)
                                        val fraction = (estOffsetPx / maxScrollPx).coerceIn(0f, 1f)
                                        val insetY = 10.dp.toPx()
                                        val trackSpan = (size.height - insetY * 2f).coerceAtLeast(1f)
                                        val thumbH = (trackSpan * (size.height / estTotalPx))
                                            .coerceIn(30.dp.toPx(), trackSpan * 0.45f)
                                        val thumbW = 3.5.dp.toPx()
                                        val thumbX = size.width - thumbW - 5.dp.toPx()
                                        val thumbY = insetY + fraction * (trackSpan - thumbH)
                                        drawRoundRect(
                                            color = scrollThumbColor,
                                            topLeft = Offset(thumbX, thumbY),
                                            size = Size(thumbW, thumbH),
                                            cornerRadius = CornerRadius(thumbW / 2f, thumbW / 2f)
                                        )
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}
