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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bhaktisangrah.app.R
import com.bhaktisangrah.app.data.AppLanguage
import com.bhaktisangrah.app.data.AppPreferences
import com.bhaktisangrah.app.data.TtsManager

private fun langDisplayName(key: String, isEn: Boolean): String = when (key) {
    "sa" -> if (isEn) "Sanskrit" else "संस्कृत"
    "hi" -> if (isEn) "Hindi" else "हिन्दी"
    "en" -> "English"
    "gu" -> if (isEn) "Gujarati" else "ગુજરાતી"
    else -> key
}

@Composable
fun TtsMiniPlayerBar(
    ttsManager: TtsManager,
    language: AppLanguage,
    onOpenVoiceSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!ttsManager.isActive) return
    val isEn = language == AppLanguage.ENGLISH
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)),
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenVoiceSettings)
                    .padding(start = 6.dp)
            ) {
                Text(
                    text = ttsManager.currentItemLabel.ifBlank {
                        if (isEn) "Reading aloud" else "पाठ वाचन"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(if (ttsManager.isPaused) {
                            if (isEn) "Paused" else "रुका हुआ"
                        } else {
                            langDisplayName(ttsManager.currentLangKey, isEn)
                        })
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            IconButton(onClick = { ttsManager.skipPrev() }) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_prev),
                    contentDescription = if (isEn) "Previous" else "पिछला",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = {
                if (ttsManager.isPlaying) ttsManager.pause() else ttsManager.resume()
            }) {
                Icon(
                    painter = painterResource(if (ttsManager.isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                    contentDescription = if (ttsManager.isPlaying) {
                        if (isEn) "Pause" else "रोकें"
                    } else {
                        if (isEn) "Resume" else "जारी रखें"
                    },
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = { ttsManager.skipNext() }) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_next),
                    contentDescription = if (isEn) "Next" else "अगला",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = { ttsManager.stop() }) {
                Icon(
                    painter = painterResource(R.drawable.ic_stop),
                    contentDescription = if (isEn) "Stop" else "बंद करें",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onOpenVoiceSettings) {
                Icon(
                    painter = painterResource(R.drawable.ic_volume_up),
                    contentDescription = if (isEn) "Voice settings" else "आवाज़ सेटिंग्स",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TtsSettingsSheet(
    prefs: AppPreferences,
    ttsManager: TtsManager,
    onPrefsChange: (AppPreferences) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = prefs.language == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        ttsManager.ensureInitialized { ttsManager.refreshVoices() }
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_volume_up),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (isEn) "Voice Read-Aloud Settings" else "आवाज़ वाचन सेटिंग्स",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            // 1. Languages to read aloud (checkboxes: mix & match, all, or single!)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isEn) "Languages to Read Aloud" else "पढ़ी जाने वाली भाषाएँ चुनें",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (isEn) {
                        "Check all languages to read each shloka in full, only English, or any mix."
                    } else {
                        "सभी भाषाएँ चुनें, केवल अंग्रेज़ी, या अपनी पसंद का संयोजन।"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LangCheckItem(
                        label = if (isEn) "Sanskrit" else "संस्कृत",
                        checked = prefs.ttsReadSanskrit,
                        onCheckedChange = { onPrefsChange(prefs.copy(ttsReadSanskrit = it)) },
                        modifier = Modifier.weight(1f)
                    )
                    LangCheckItem(
                        label = if (isEn) "Hindi" else "हिन्दी",
                        checked = prefs.ttsReadHindi,
                        onCheckedChange = { onPrefsChange(prefs.copy(ttsReadHindi = it)) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LangCheckItem(
                        label = "English",
                        checked = prefs.ttsReadEnglish,
                        onCheckedChange = { onPrefsChange(prefs.copy(ttsReadEnglish = it)) },
                        modifier = Modifier.weight(1f)
                    )
                    LangCheckItem(
                        label = if (isEn) "Gujarati" else "ગુજરાતી",
                        checked = prefs.ttsReadGujarati,
                        onCheckedChange = { onPrefsChange(prefs.copy(ttsReadGujarati = it)) },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Quick presets
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = prefs.ttsReadSanskrit && prefs.ttsReadHindi && prefs.ttsReadEnglish && prefs.ttsReadGujarati,
                        onClick = { onPrefsChange(prefs.copy(ttsReadSanskrit = true, ttsReadHindi = true, ttsReadEnglish = true, ttsReadGujarati = true)) },
                        label = { Text(if (isEn) "All" else "सभी") }
                    )
                    FilterChip(
                        selected = !prefs.ttsReadSanskrit && !prefs.ttsReadHindi && prefs.ttsReadEnglish && !prefs.ttsReadGujarati,
                        onClick = { onPrefsChange(prefs.copy(ttsReadSanskrit = false, ttsReadHindi = false, ttsReadEnglish = true, ttsReadGujarati = false)) },
                        label = { Text(if (isEn) "English Only" else "केवल EN") }
                    )
                    FilterChip(
                        selected = prefs.ttsReadSanskrit && !prefs.ttsReadHindi && !prefs.ttsReadEnglish && !prefs.ttsReadGujarati,
                        onClick = { onPrefsChange(prefs.copy(ttsReadSanskrit = true, ttsReadHindi = false, ttsReadEnglish = false, ttsReadGujarati = false)) },
                        label = { Text(if (isEn) "Sanskrit Only" else "केवल संस्कृत") }
                    )
                    FilterChip(
                        selected = prefs.ttsReadSanskrit && prefs.ttsReadHindi && !prefs.ttsReadEnglish && !prefs.ttsReadGujarati,
                        onClick = { onPrefsChange(prefs.copy(ttsReadSanskrit = true, ttsReadHindi = true, ttsReadEnglish = false, ttsReadGujarati = false)) },
                        label = { Text(if (isEn) "SA + HI" else "संस्कृत + हिन्दी") }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 2. Voice gender preference
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isEn) "Preferred Voice Gender" else "पसंदीदा आवाज़",
                    style = MaterialTheme.typography.titleMedium
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        "any" to (if (isEn) "Any" else "कोई भी"),
                        "female" to (if (isEn) "Female" else "महिला"),
                        "male" to (if (isEn) "Male" else "पुरुष")
                    ).forEachIndexed { idx, (key, label) ->
                        SegmentedButton(
                            selected = prefs.ttsVoiceGender == key,
                            onClick = { onPrefsChange(prefs.copy(ttsVoiceGender = key)) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3)
                        ) {
                            Text(label)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Offline voices only" else "केवल ऑफ़लाइन आवाज़ें",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = if (isEn) "Hide voices that need internet" else "इंटरनेट वाली आवाज़ें छुपाएँ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.ttsOfflineOnly,
                        onCheckedChange = { onPrefsChange(prefs.copy(ttsOfflineOnly = it)) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 3. Per-language voice pickers (dynamically populated from phone's installed TTS voices!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEn) "Voices Installed on This Phone" else "फ़ोन में उपलब्ध आवाज़ें",
                    style = MaterialTheme.typography.titleMedium
                )
                val saHasNative = ttsManager.hasNativeVoice("sa", prefs.ttsOfflineOnly)
                listOf("sa", "hi", "en", "gu").forEach { langKey ->
                    val voices = ttsManager.voicesForLang(langKey, prefs)
                    val selected = prefs.selectedVoiceFor(langKey)
                    var expanded by remember(langKey) { mutableStateOf(false) }

                    val currentLabel = when {
                        selected.isNotBlank() -> voices.firstOrNull { it.name == selected }?.displayLabel ?: selected
                        voices.isEmpty() -> if (isEn) "Not downloaded on phone yet" else "फ़ोन में डाउनलोड नहीं है"
                        langKey == "sa" && !saHasNative -> if (isEn) "Auto (Hindi voice for Sanskrit)" else "स्वतः (संस्कृत हेतु हिन्दी आवाज़)"
                        else -> if (isEn) "Auto (${voices.size} available)" else "स्वतः (${voices.size} उपलब्ध)"
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = true }
                                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = langDisplayName(langKey, isEn),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = currentLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(if (isEn) "Auto (match gender)" else "स्वतः (पसंद अनुसार)") },
                                        onClick = {
                                            expanded = false
                                            onPrefsChange(updateVoicePref(prefs, langKey, ""))
                                        }
                                    )
                                    voices.forEach { v ->
                                        DropdownMenuItem(
                                            text = { Text(v.displayLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            onClick = {
                                                expanded = false
                                                onPrefsChange(updateVoicePref(prefs, langKey, v.name))
                                            }
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = { ttsManager.speakSample(langKey, prefs) }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_play),
                                    contentDescription = if (isEn) "Test voice" else "आवाज़ सुनें",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 4. Speed & Pitch sliders
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isEn) "Speed" else "गति", style = MaterialTheme.typography.titleSmall)
                    Text("${"%.2f".format(prefs.ttsRate)}×", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = prefs.ttsRate,
                    onValueChange = { onPrefsChange(prefs.copy(ttsRate = it)) },
                    valueRange = 0.6f..1.6f,
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isEn) "Pitch" else "स्वर (पिच)", style = MaterialTheme.typography.titleSmall)
                    Text("${"%.2f".format(prefs.ttsPitch)}×", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = prefs.ttsPitch,
                    onValueChange = { onPrefsChange(prefs.copy(ttsPitch = it)) },
                    valueRange = 0.7f..1.3f,
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary)
                )
            }

            OutlinedButton(
                onClick = { ttsManager.openSystemTtsSettings() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isEn) "Download More Voices (Phone TTS Settings)" else "अधिक आवाज़ें डाउनलोड करें (फ़ोन TTS सेटिंग्स)"
                )
            }

            if (ttsManager.engineName.isNotBlank()) {
                Text(
                    text = if (isEn) {
                        "Active phone engine: ${ttsManager.engineName}. Download offline Hindi, Gujarati & English male/female packs there (or install Hear2Read for dedicated Sanskrit TTS) — Bhakti Sangrah stays 100% offline with zero permissions."
                    } else {
                        "सक्रिय फ़ोन इंजन: ${ttsManager.engineName}। वहाँ से ऑफ़लाइन हिन्दी, गुजराती व अंग्रेज़ी पुरुष/महिला आवाज़ें डाउनलोड करें।"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}

@Composable
private fun LangCheckItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun updateVoicePref(prefs: AppPreferences, langKey: String, voiceName: String): AppPreferences =
    when (langKey) {
        "sa" -> prefs.copy(ttsVoiceSa = voiceName)
        "hi" -> prefs.copy(ttsVoiceHi = voiceName)
        "en" -> prefs.copy(ttsVoiceEn = voiceName)
        "gu" -> prefs.copy(ttsVoiceGu = voiceName)
        else -> prefs
    }
