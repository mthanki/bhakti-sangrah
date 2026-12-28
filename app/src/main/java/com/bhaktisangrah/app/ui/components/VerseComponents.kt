package com.bhaktisangrah.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhaktisangrah.app.R
import com.bhaktisangrah.app.data.AppLanguage
import com.bhaktisangrah.app.data.SacredText
import com.bhaktisangrah.app.data.TextRepository

@Composable
fun ContinuousGranthPage(
    sacredText: SacredText,
    fontSizeSp: Float,
    modifier: Modifier = Modifier
) {
    // Sacred Hindi texts (Hanuman Chalisa, Bajrang Baan) always stay in pure Hindi Devanagari
    GranthPageFrame(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_silhouette_diya),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                modifier = Modifier
                    .width(126.dp)
                    .height(42.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (sacredText.invocation.isNotBlank()) {
                Text(
                    text = sacredText.invocation,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Text(
                text = sacredText.title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )

            Text(
                text = sacredText.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))
            SacredDivider()
            Spacer(modifier = Modifier.height(10.dp))

            // Continuous flowing text like a printed page — NO individual boxes
            sacredText.sections.forEachIndexed { secIdx, section ->
                SectionHeadingBanner(heading = section.heading)
                Spacer(modifier = Modifier.height(8.dp))

                section.verses.forEachIndexed { vIdx, verse ->
                    val isDoha = section.type == "doha"
                    val isJayakara = section.type == "jayakara"

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = if (isDoha) 9.dp else 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        verse.lines.forEachIndexed { lineIdx, line ->
                            val rawLine = if (section.showNumbers && lineIdx == verse.lines.lastIndex) {
                                "$line ${verse.numeral} ॥".replace("॥ ${verse.numeral} ॥", "॥${verse.numeral}॥")
                            } else {
                                line
                            }
                            // Split Doha lines at comma into 4 balanced poetic half-lines (चरण)
                            val displayLines = if (isDoha && rawLine.contains(", ")) {
                                val parts = rawLine.split(", ", limit = 2)
                                listOf("${parts[0]},", parts[1])
                            } else {
                                listOf(rawLine)
                            }
                            displayLines.forEach { dLine ->
                                Text(
                                    text = dLine,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = fontSizeSp.sp,
                                        lineHeight = (fontSizeSp * 1.68f).sp,
                                        fontWeight = when {
                                            isJayakara -> FontWeight.SemiBold
                                            isDoha -> FontWeight.Medium
                                            else -> FontWeight.Normal
                                        }
                                    ),
                                    color = when {
                                        isJayakara || isDoha -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    if (verse.motif != null) {
                        Icon(
                            painter = painterResource(TextRepository.resolveSilhouette(verse.motif)),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.72f),
                            modifier = Modifier
                                .padding(vertical = 8.dp)
                                .width(116.dp)
                                .height(38.dp)
                        )
                    } else if (section.type == "chaupai" && (vIdx + 1) % 4 == 0 && vIdx != section.verses.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 42.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                    }
                }

                if (secIdx < sacredText.sections.lastIndex) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SacredDivider(withLotus = secIdx == 1)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Icon(
                painter = painterResource(R.drawable.ic_silhouette_diya),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                modifier = Modifier
                    .width(104.dp)
                    .height(34.dp)
            )
        }
    }
}

@Composable
fun PaathCounterCard(
    language: AppLanguage,
    todayCount: Int,
    totalCount: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onResetToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = language == AppLanguage.ENGLISH
    GranthPageFrame(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isEn) "Reading Count" else "॥ पाठ संख्या ॥",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = todayCount.formatForLanguage(language),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isEn) "Today" else "आज के पाठ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = totalCount.formatForLanguage(language),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (isEn) "Total" else "कुल पाठ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = onDecrement,
                    enabled = todayCount > 0 || totalCount > 0,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_remove),
                        contentDescription = if (isEn) "Decrease count" else "पाठ घटाएँ"
                    )
                }
                Button(
                    onClick = onIncrement,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEn) "Mark Completed" else "एक पाठ जोड़ें",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                FilledTonalIconButton(
                    onClick = onResetToday,
                    enabled = todayCount > 0,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_refresh),
                        contentDescription = if (isEn) "Reset today" else "आज की संख्या रीसेट करें"
                    )
                }
            }
        }
    }
}
