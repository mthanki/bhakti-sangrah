package com.bhaktisangrah.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bhaktisangrah.app.R
import com.bhaktisangrah.app.data.AppLanguage
import com.bhaktisangrah.app.data.AppPreferences
import com.bhaktisangrah.app.data.CatalogEntry
import com.bhaktisangrah.app.data.TextRepository
import com.bhaktisangrah.app.ui.components.LanguageToggleChip
import com.bhaktisangrah.app.ui.components.SacredDivider
import com.bhaktisangrah.app.ui.components.formatForLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    entries: List<CatalogEntry>,
    prefs: AppPreferences,
    hasBookmarksOrProgress: Boolean,
    onOpenEntry: (CatalogEntry) -> Unit,
    onOpenBookmarks: () -> Unit,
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
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 10.dp, end = 2.dp)
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_lotus),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (isEn) "Bhakti Sangrah" else "भक्ति संग्रह",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isEn) "Offline • Sacred Texts" else "ऑफ़लाइन • पवित्र ग्रंथ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenBookmarks, modifier = Modifier.size(38.dp)) {
                        Icon(
                            painter = painterResource(
                                if (hasBookmarksOrProgress) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border
                            ),
                            contentDescription = if (isEn) "Bookmarks" else "बुकमार्क",
                            tint = if (hasBookmarksOrProgress) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    LanguageToggleChip(
                        currentLanguage = prefs.language,
                        onToggle = onToggleLanguage
                    )
                    IconButton(onClick = onOpenSettings, modifier = Modifier.size(38.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.ic_text_size),
                            contentDescription = if (isEn) "Reading settings" else "पाठ सेटिंग्स",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onToggleDarkMode, modifier = Modifier.size(38.dp)) {
                        Icon(
                            painter = painterResource(
                                if (prefs.isDarkMode) R.drawable.ic_light_mode
                                else R.drawable.ic_dark_mode
                            ),
                            contentDescription = if (isEn) "Toggle theme" else "थीम बदलें",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item(key = "invocation") {
                Text(
                    text = "॥ श्री गणेशाय नमः ॥",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }

            items(entries, key = { it.id }) { entry ->
                SacredTileCard(
                    entry = entry,
                    language = prefs.language,
                    onClick = { onOpenEntry(entry) }
                )
            }

            if (prefs.totalPaathCount > 0) {
                item(key = "count_pill") {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_lotus),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isEn) {
                                    "Today: ${prefs.todayPaathCount}  •  Total: ${prefs.totalPaathCount}"
                                } else {
                                    "आज: ${prefs.todayPaathCount.formatForLanguage(prefs.language)}  •  कुल पाठ: ${prefs.totalPaathCount.formatForLanguage(prefs.language)}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            item(key = "footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SacredDivider()
                    Text(
                        text = if (isEn) {
                            "Fully offline — read anytime without internet"
                        } else {
                            "पूर्णतः ऑफ़लाइन — बिना इंटरनेट के कभी भी पढ़ें"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SacredTileCard(
    entry: CatalogEntry,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val isEn = language == AppLanguage.ENGLISH
    val gradientColors = when (entry.id) {
        "bajrang_baan" -> listOf(Color(0xFF6B1A1F), Color(0xFFA02E12), Color(0xFFC25314))
        "bhagavad_gita" -> listOf(Color(0xFF282047), Color(0xFF4C2545), Color(0xFF7D2E28))
        "mahabharata_bori" -> listOf(Color(0xFF3E2614), Color(0xFF6C3419), Color(0xFF944917))
        "vishnu_purana", "purana_hub" -> listOf(Color(0xFF143C4A), Color(0xFF214E63), Color(0xFF53344A))
        else -> listOf(Color(0xFF7E1F28), Color(0xFF9C3116), Color(0xFFB8430E))
    }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.72f)),
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(gradientColors))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Multi-tone handcrafted SVG silhouette (rendered via Image to preserve carved detail!)
                Image(
                    painter = painterResource(TextRepository.resolveSilhouette(entry.silhouette)),
                    contentDescription = entry.localizedTitle(language),
                    modifier = Modifier.size(82.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = entry.localizedTitle(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFFF5E2)
                    )
                    Text(
                        text = entry.localizedSubtitle(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFDCAA)
                    )
                    Text(
                        text = entry.localizedSummary(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFEFC78D)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFFF5E2)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_book_open),
                                contentDescription = null,
                                tint = gradientColors.first(),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = when {
                                    entry.type == "gita" && isEn -> "Chapters"
                                    entry.type == "gita" -> "अध्याय खोलें"
                                    entry.type == "mahabharata" && isEn -> "Parvas"
                                    entry.type == "mahabharata" -> "पर्व खोलें"
                                    entry.type == "purana_hub" && isEn -> "Puranas"
                                    entry.type == "purana_hub" -> "पुराण खोलें"
                                    entry.type == "purana" && isEn -> "Books"
                                    entry.type == "purana" -> "अंश खोलें"
                                    isEn -> "Read"
                                    else -> "पाठ खोलें"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = gradientColors.first()
                            )
                        }
                    }
                }
            }
        }
    }
}
