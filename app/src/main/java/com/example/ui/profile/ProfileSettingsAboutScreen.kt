package com.example.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.LiquidGlassCard
import com.example.data.local.LocalAppPreferences
import com.example.data.local.OfflineSeedData
import com.example.domain.model.AppThemeMode
import com.example.domain.model.OfflinePackInfo
import com.example.domain.model.SearchDirection
import com.example.ui.theme.LocalLiquidGlassPalette
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: LocalAppPreferences,
    offlinePacks: List<OfflinePackInfo>,
    offlineWordCount: Int,
    vocabCount: Int,
    bookmarkCount: Int,
    onThemeChange: (AppThemeMode) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onDirectionChange: (SearchDirection) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onTogglePack: (OfflinePackInfo) -> Unit,
    onOpenProgress: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Text("Settings & Offline Library", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$offlineWordCount offline words • $vocabCount flashcards • $bookmarkCount bookmarks (stored locally)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.accentEmerald
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassCard(onClick = onOpenProgress, modifier = Modifier.weight(1f), contentPadding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Analytics, contentDescription = null, tint = palette.accentCyan)
                            Column {
                                Text("Progress", style = MaterialTheme.typography.titleMedium)
                                Text("Stats & streaks", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    LiquidGlassCard(onClick = onOpenBookmarks, modifier = Modifier.weight(1f), contentPadding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = palette.accentEmerald)
                            Column {
                                Text("Bookmarks", style = MaterialTheme.typography.titleMedium)
                                Text("Saved words", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassCard(onClick = onOpenHistory, modifier = Modifier.weight(1f), contentPadding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = palette.accentSapphire)
                            Column {
                                Text("History", style = MaterialTheme.typography.titleMedium)
                                Text("Recent searches", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    LiquidGlassCard(onClick = onOpenAbout, modifier = Modifier.weight(1f), contentPadding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = palette.accentAmber)
                            Column {
                                Text("About", style = MaterialTheme.typography.titleMedium)
                                Text("LT Dictionary", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Text("Liquid Glass Theme Mode", style = MaterialTheme.typography.titleMedium, color = palette.accentCyan)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { onThemeChange(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reduced Motion", style = MaterialTheme.typography.titleMedium)
                            Text("Minimizes transitions for comfortable reading", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = prefs.reducedMotion,
                            onCheckedChange = onReducedMotionChange
                        )
                    }
                }
            }

            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Default Search Direction", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SearchDirection.entries.forEach { dir ->
                            FilterChip(
                                selected = prefs.preferredDirection == dir,
                                onClick = { onDirectionChange(dir) },
                                label = { Text(dir.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Daily Learning Goal: ${prefs.dailyGoal} words", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = prefs.dailyGoal.toFloat(),
                        onValueChange = { onDailyGoalChange(it.roundToInt()) },
                        valueRange = 5f..60f,
                        steps = 10
                    )
                    Text("Voice Playback Speed: ${"%.2f".format(prefs.speechRate)}x", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = prefs.speechRate,
                        onValueChange = { onSpeechRateChange(it) },
                        valueRange = 0.6f..1.5f
                    )
                }
            }

            item {
                Text("Offline Dictionary Dataset Manager", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Only installed packs are searched without internet. Install additional bundled packs below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(offlinePacks, key = { it.id }) { pack ->
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pack.title, style = MaterialTheme.typography.titleMedium)
                            Text(pack.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${pack.entryCount} entries • ${pack.sizeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (pack.installed) palette.accentEmerald else palette.accentCyan
                            )
                        }
                        if (pack.id == OfflineSeedData.PACK_CORE) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = "Built-in pack installed", tint = palette.accentEmerald)
                        } else {
                            OutlinedButton(onClick = { onTogglePack(pack) }) {
                                Text(if (pack.installed) "Remove" else "Install")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    val palette = LocalLiquidGlassPalette.current
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Text("LT Dictionary", style = MaterialTheme.typography.displayLarge)
                    Text("Words. Meaning. Knowledge.", style = MaterialTheme.typography.titleMedium, color = palette.accentCyan)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Developer: LT Tapu Sutradhar", style = MaterialTheme.typography.titleMedium, color = palette.accentEmerald)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "LT Dictionary is a standalone, local-first bilingual English–Bangla dictionary and learning app built for Android. All your search history, bookmarks, spaced-repetition flashcards, and quiz records stay private on your device with Room and DataStore.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Data Source Transparency", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Every dictionary result explicitly displays whether it comes from the Offline Dictionary, Online Dictionary API (when internet is available), or optional AI Explanation (Gemini via Firebase AI Logic — no account required).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
