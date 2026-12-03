package com.example.ui.vocabulary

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.audio.AccentVoice
import com.example.core.designsystem.LiquidGlassCard
import com.example.core.designsystem.LiquidShimmerBox
import com.example.core.designsystem.SourceBadge
import com.example.data.local.LocalBookmarkEntity
import com.example.data.local.LocalHistoryEntity
import com.example.domain.model.BookmarkItem
import com.example.domain.model.DataSourceType
import com.example.domain.model.ReviewQuality
import com.example.domain.model.SearchHistoryItem
import com.example.domain.model.VocabularyCard
import com.example.domain.model.VocabularyDifficulty
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VocabularyScreen(
    vocabState: UiState<List<VocabularyCard>>,
    onAddWord: (String, String, String, VocabularyDifficulty) -> Unit,
    onReviewCard: (VocabularyCard, ReviewQuality) -> Unit,
    onDeleteCard: (VocabularyCard) -> Unit,
    onSpeak: (String, AccentVoice) -> Unit,
    onLookupWord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedCollection by remember { mutableStateOf("All") }
    var revealAnswer by remember { mutableStateOf(false) }

    val cards = (vocabState as? UiState.Success)?.data.orEmpty()
    val collections = remember(cards) {
        listOf("All") + cards.map { it.collectionName }.distinct().sorted()
    }
    val filtered = remember(cards, selectedCollection) {
        if (selectedCollection == "All") cards else cards.filter { it.collectionName == selectedCollection }
    }
    val nowMs = System.currentTimeMillis()
    val dueCard = remember(filtered, nowMs) {
        filtered.firstOrNull { it.nextReviewEpochMs <= nowMs } ?: filtered.firstOrNull()
    }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Vocabulary Studio", style = MaterialTheme.typography.headlineMedium)
                            val dueCount = cards.count { it.nextReviewEpochMs <= nowMs }
                            Text(
                                text = "${cards.size} saved cards • $dueCount due for review",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.accentCyan
                            )
                        }
                        Button(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.testTag("add_vocab_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Add")
                        }
                    }
                    if (collections.size > 1) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            collections.forEach { col ->
                                FilterChip(
                                    selected = selectedCollection == col,
                                    onClick = { selectedCollection = col },
                                    label = { Text(col) }
                                )
                            }
                        }
                    }
                }
            }

            if (vocabState is UiState.Loading) {
                item { LiquidShimmerBox(modifier = Modifier.fillMaxWidth().height(160.dp)) }
            } else if (vocabState is UiState.Error) {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(vocabState.message, color = MaterialTheme.colorScheme.error)
                    }
                }
            } else if (dueCard != null) {
                // Spaced-repetition active review card
                item {
                    LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SPACED REPETITION REVIEW • ${dueCard.collectionName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentEmerald
                            )
                            IconButton(onClick = { onSpeak(dueCard.word, AccentVoice.US_ENGLISH) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Speak word")
                            }
                        }
                        Text(dueCard.word, style = MaterialTheme.typography.displayLarge)
                        if (dueCard.phonetic.isNotBlank()) {
                            Text(dueCard.phonetic, style = MaterialTheme.typography.labelLarge, color = palette.accentCyan)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (!revealAnswer) {
                            OutlinedButton(
                                onClick = { revealAnswer = true },
                                modifier = Modifier.fillMaxWidth().testTag("reveal_vocab_button")
                            ) {
                                Icon(Icons.Rounded.Flip, contentDescription = null)
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Show Bangla Meaning")
                            }
                        } else {
                            Text(
                                text = dueCard.banglaMeaning,
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                color = palette.accentEmerald
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Interval: ${dueCard.intervalDays}d • Ease: ${dueCard.easeFactor} • ${dueCard.difficulty}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    ReviewQuality.AGAIN to MaterialTheme.colorScheme.error,
                                    ReviewQuality.HARD to palette.accentAmber,
                                    ReviewQuality.GOOD to palette.accentCyan,
                                    ReviewQuality.EASY to palette.accentEmerald
                                ).forEach { (quality, tint) ->
                                    Button(
                                        onClick = {
                                            revealAnswer = false
                                            onReviewCard(dueCard, quality)
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = tint),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
                                    ) {
                                        Text(quality.label, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No vocabulary cards yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Tap + Add above or save any word from Word Details to build your spaced-repetition deck.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(filtered, key = { it.id.ifBlank { it.word } }) { card ->
                LiquidGlassCard(
                    onClick = { onLookupWord(card.word) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 12.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(card.word, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = card.banglaMeaning,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                color = palette.accentCyan
                            )
                            Text(
                                text = "${card.collectionName} • ${card.difficulty} • Next: ${card.intervalDays}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteCard(card) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete card")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var word by remember { mutableStateOf("") }
        var bangla by remember { mutableStateOf("") }
        var collection by remember { mutableStateOf("Daily Essentials") }
        var difficulty by remember { mutableStateOf(VocabularyDifficulty.INTERMEDIATE) }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add New Vocabulary") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = word, onValueChange = { word = it }, label = { Text("English Word") }, singleLine = true)
                    OutlinedTextField(value = bangla, onValueChange = { bangla = it }, label = { Text("বাংলা অর্থ (Bangla Meaning)") }, singleLine = true)
                    OutlinedTextField(value = collection, onValueChange = { collection = it }, label = { Text("Collection") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VocabularyDifficulty.entries.forEach { d ->
                            FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d.label) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = word.isNotBlank() && bangla.isNotBlank(),
                    onClick = {
                        onAddWord(word, bangla, collection, difficulty)
                        showAddDialog = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun BookmarksScreen(
    bookmarksState: UiState<List<BookmarkItem>>,
    localBookmarks: List<LocalBookmarkEntity>,
    onLookupWord: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cloudItems = (bookmarksState as? UiState.Success)?.data
    val displayItems = remember(cloudItems, localBookmarks) {
        if (!cloudItems.isNullOrEmpty()) {
            cloudItems.map { Triple(it.word, it.banglaMeaning, DataSourceType.fromRaw(it.sourceType)) }
        } else {
            localBookmarks.map { Triple(it.word, it.banglaMeaning, DataSourceType.fromRaw(it.sourceType)) }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 740.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Saved Bookmarks (${displayItems.size})", style = MaterialTheme.typography.headlineMedium)
            }
            if (displayItems.isEmpty()) {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No bookmarked words yet.", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Tap the bookmark icon on any word details page to save it on your device (and sync when signed in).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(displayItems, key = { it.first }) { (word, meaning, source) ->
                LiquidGlassCard(
                    onClick = { onLookupWord(word) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 14.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(word, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = meaning,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                color = LocalLiquidGlassPalette.current.accentEmerald
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            SourceBadge(sourceType = source)
                        }
                        IconButton(onClick = { onRemoveBookmark(word) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove bookmark")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchHistoryScreen(
    historyState: UiState<List<SearchHistoryItem>>,
    localHistory: List<LocalHistoryEntity>,
    onLookupWord: (String) -> Unit,
    onDeleteItem: (String?, String?) -> Unit,
    onClearAllLocal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cloudItems = (historyState as? UiState.Success)?.data
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 740.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Search History", style = MaterialTheme.typography.headlineMedium)
                    TextButton(onClick = onClearAllLocal) { Text("Clear Local") }
                }
            }
            if (!cloudItems.isNullOrEmpty()) {
                items(cloudItems, key = { it.id }) { item ->
                    LiquidGlassCard(
                        onClick = { onLookupWord(item.query) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 12.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.query, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = item.banglaPreview,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteItem(item.id, item.query.lowercase()) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete history")
                            }
                        }
                    }
                }
            } else if (localHistory.isNotEmpty()) {
                items(localHistory, key = { it.queryKey }) { item ->
                    LiquidGlassCard(
                        onClick = { onLookupWord(item.query) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 12.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.query, style = MaterialTheme.typography.titleMedium)
                                Text(item.banglaPreview, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { onDeleteItem(null, item.queryKey) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete history")
                            }
                        }
                    }
                }
            } else {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No search history recorded yet.")
                    }
                }
            }
        }
    }
}
