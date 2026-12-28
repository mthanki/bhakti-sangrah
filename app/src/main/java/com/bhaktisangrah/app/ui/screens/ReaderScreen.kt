package com.bhaktisangrah.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bhaktisangrah.app.R
import com.bhaktisangrah.app.data.AppLanguage
import com.bhaktisangrah.app.data.AppPreferences
import com.bhaktisangrah.app.data.ReadItem
import com.bhaktisangrah.app.data.ReadSegment
import com.bhaktisangrah.app.data.SacredText
import com.bhaktisangrah.app.data.TtsManager
import com.bhaktisangrah.app.ui.components.ContinuousGranthPage
import com.bhaktisangrah.app.ui.components.LanguageToggleChip
import com.bhaktisangrah.app.ui.components.PaathCounterCard
import com.bhaktisangrah.app.ui.components.TtsMiniPlayerBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    sacredText: SacredText,
    titleEn: String,
    prefs: AppPreferences,
    ttsManager: TtsManager,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onShareFullText: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    onToggleDarkMode: () -> Unit,
    onIncrementPaath: () -> Unit,
    onDecrementPaath: () -> Unit,
    onResetTodayPaath: () -> Unit
) {
    val isEn = prefs.language == AppLanguage.ENGLISH
    val scrollState = rememberScrollState()
    val progress by remember {
        derivedStateOf {
            if (scrollState.maxValue <= 0) 0f
            else (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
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
                            text = if (isEn && titleEn.isNotBlank()) titleEn else sacredText.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        IconButton(onClick = {
                            if (ttsManager.isActive) {
                                onOpenVoiceSettings()
                            } else {
                                val items = ArrayList<ReadItem>()
                                var idx = 0
                                sacredText.sections.forEach { section ->
                                    section.verses.forEach { v ->
                                        items.add(
                                            ReadItem(
                                                itemIndex = idx++,
                                                label = "${sacredText.title} • ${v.numeral}",
                                                segments = listOf(ReadSegment("hi", v.lines.joinToString(", ")))
                                            )
                                        )
                                    }
                                }
                                val startIdx = if (scrollState.maxValue <= 0 || items.isEmpty()) 0
                                else (progress * items.lastIndex).toInt().coerceIn(0, items.lastIndex)
                                if (!ttsManager.startReading(items, prefs, startIndex = startIdx)) {
                                    onShowMessage(if (isEn) "Enable Hindi in Voice Settings to read this prayer." else "इसे सुनने हेतु आवाज़ सेटिंग्स में हिन्दी चालू करें।")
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
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Actual sacred text always stays in authentic Hindi script
            ContinuousGranthPage(
                sacredText = sacredText,
                fontSizeSp = prefs.fontSizeSp
            )

            PaathCounterCard(
                language = prefs.language,
                todayCount = prefs.todayPaathCount,
                totalCount = prefs.totalPaathCount,
                onIncrement = onIncrementPaath,
                onDecrement = onDecrementPaath,
                onResetToday = onResetTodayPaath
            )

            OutlinedButton(
                onClick = onShareFullText,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_share),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isEn) "Share Full Text" else "सम्पूर्ण पाठ साझा करें")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
