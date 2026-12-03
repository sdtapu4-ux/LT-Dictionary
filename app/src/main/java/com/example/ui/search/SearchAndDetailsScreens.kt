package com.example.ui.search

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.audio.AccentVoice
import com.example.core.designsystem.LiquidGlassCard
import com.example.core.designsystem.LiquidShimmerBox
import com.example.core.designsystem.SourceBadge
import com.example.data.local.LocalHistoryEntity
import com.example.data.repository.SearchLookupResult
import com.example.domain.model.DictionaryEntry
import com.example.domain.model.SearchDirection
import com.example.domain.model.VocabularyDifficulty
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.viewmodel.UiState

@Composable
fun DictionarySearchScreen(
    query: String,
    direction: SearchDirection,
    suggestions: List<DictionaryEntry>,
    searchState: UiState<SearchLookupResult>,
    recentHistory: List<LocalHistoryEntity>,
    onQueryChange: (String) -> Unit,
    onToggleDirection: () -> Unit,
    onExecuteSearch: (String, Boolean) -> Unit,
    onOpenEntry: (DictionaryEntry) -> Unit,
    onRequestAiExplanation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var offlineOnly by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = true,
                            onClick = onToggleDirection,
                            leadingIcon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null) },
                            label = { Text(direction.label) }
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Offline only", style = MaterialTheme.typography.labelLarge)
                            Switch(
                                checked = offlineOnly,
                                onCheckedChange = { offlineOnly = it }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_screen_input"),
                        placeholder = { Text("Type English or বাংলা word…") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onExecuteSearch(query, offlineOnly) })
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onExecuteSearch(query, offlineOnly) },
                            modifier = Modifier.weight(1f).testTag("search_submit_button")
                        ) {
                            Text("Search Dictionary")
                        }
                        OutlinedButton(
                            onClick = { onRequestAiExplanation(query) },
                            modifier = Modifier.weight(1f).testTag("search_ai_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Ask AI")
                        }
                    }
                }
            }

            // Live debounced autocomplete suggestions
            if (query.isNotBlank() && suggestions.isNotEmpty()) {
                item {
                    Text(
                        text = "Instant Suggestions",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(suggestions.take(6), key = { "sug_${it.word}" }) { entry ->
                    LiquidGlassCard(
                        onClick = { onOpenEntry(entry) },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 12.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.word, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = entry.banglaMeaning,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = LocalLiquidGlassPalette.current.accentCyan
                                )
                            }
                            SourceBadge(sourceType = entry.sourceType)
                        }
                    }
                }
            }

            // Active search state
            when (searchState) {
                UiState.Idle -> {
                    if (query.isBlank() && recentHistory.isNotEmpty()) {
                        item {
                            Text("Recent Searches", style = MaterialTheme.typography.titleMedium)
                        }
                        items(recentHistory.take(8), key = { "hist_${it.queryKey}" }) { hist ->
                            LiquidGlassCard(
                                onClick = { onExecuteSearch(hist.query, offlineOnly) },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = 12.dp
                            ) {
                                Text(hist.query, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = hist.banglaPreview,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                UiState.Loading -> {
                    item {
                        LiquidShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )
                    }
                }

                is UiState.Error -> {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = searchState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = { onRequestAiExplanation(query) }) {
                                Text("Try AI Explanation Instead")
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    when (val res = searchState.data) {
                        is SearchLookupResult.Found -> {
                            item {
                                LiquidGlassCard(
                                    elevated = true,
                                    onClick = { onOpenEntry(res.entry) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    SourceBadge(sourceType = res.entry.sourceType)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(res.entry.word, style = MaterialTheme.typography.headlineMedium)
                                    Text(
                                        text = res.entry.banglaMeaning,
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoSansBengaliFontFamily),
                                        color = LocalLiquidGlassPalette.current.accentEmerald
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(res.entry.definition, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Tap for full pronunciation, synonyms, antonyms & examples →",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LocalLiquidGlassPalette.current.accentCyan
                                    )
                                }
                            }
                        }
                        is SearchLookupResult.Suggestions -> {
                            item {
                                Text(
                                    text = "Partial matches for \"${res.query}\"",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            items(res.items, key = { "part_${it.word}" }) { entry ->
                                LiquidGlassCard(
                                    onClick = { onOpenEntry(entry) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(entry.word, style = MaterialTheme.typography.titleMedium)
                                    Text(entry.banglaMeaning, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        is SearchLookupResult.NotFound -> {
                            item {
                                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "No verified entry found",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(res.reason, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(onClick = { onRequestAiExplanation(res.query) }) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("Explain \"${res.query}\" with Gemini AI")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordDetailsScreen(
    entry: DictionaryEntry?,
    aiExplanationState: UiState<DictionaryEntry>,
    isBookmarked: Boolean,
    audioStatus: String?,
    speechRate: Float,
    onBack: () -> Unit,
    onToggleBookmark: (DictionaryEntry) -> Unit,
    onAddToVocabulary: (DictionaryEntry, String, VocabularyDifficulty) -> Unit,
    onSpeak: (String, AccentVoice, String?) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onLookupRelated: (String) -> Unit,
    onRequestAiDeepDive: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current
    var showAddVocabDialog by remember { mutableStateOf(false) }
    var currentRate by remember(speechRate) { mutableFloatStateOf(speechRate) }

    if (entry == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Select a word to inspect full bilingual details.")
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onBack) { Text("Back to Search") }
            }
        }
        return
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar + Word Header
            item {
                LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("details_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        SourceBadge(sourceType = entry.sourceType)
                        Row {
                            IconButton(
                                onClick = { showAddVocabDialog = true },
                                modifier = Modifier.testTag("details_add_vocab_button")
                            ) {
                                Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Add to vocabulary")
                            }
                            IconButton(
                                onClick = { onToggleBookmark(entry) },
                                modifier = Modifier.testTag("details_bookmark_button")
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Toggle bookmark",
                                    tint = if (isBookmarked) palette.accentAmber else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = entry.word,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = entry.banglaMeaning,
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                        color = palette.accentEmerald
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val pronLine = listOfNotNull(
                        entry.ipa.takeIf { it.isNotBlank() },
                        entry.banglaPronunciation.takeIf { it.isNotBlank() },
                        entry.partOfSpeech.takeIf { it.isNotBlank() }
                    ).joinToString("  •  ")
                    Text(
                        text = pronLine,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accentCyan
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { onSpeak(entry.word, AccentVoice.US_ENGLISH, entry.audioUrl) },
                            leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null) },
                            label = { Text("US Voice") }
                        )
                        AssistChip(
                            onClick = { onSpeak(entry.word, AccentVoice.UK_ENGLISH, null) },
                            leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null) },
                            label = { Text("UK Voice") }
                        )
                        AssistChip(
                            onClick = { onSpeak(entry.banglaMeaning, AccentVoice.BANGLA, null) },
                            leadingIcon = { Icon(Icons.Rounded.VolumeUp, contentDescription = null) },
                            label = { Text("বাংলা") }
                        )
                        listOf(0.75f to "0.75x", 1.0f to "1.0x", 1.25f to "1.25x").forEach { (rate, label) ->
                            FilterChip(
                                selected = kotlin.math.abs(currentRate - rate) < 0.05f,
                                onClick = {
                                    currentRate = rate
                                    onSpeechRateChange(rate)
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    if (!audioStatus.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = audioStatus,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.accentAmber
                        )
                    }
                }
            }

            // Definition & Bangla Explanation
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Detailed Definition", style = MaterialTheme.typography.titleMedium, color = palette.accentCyan)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(entry.definition, style = MaterialTheme.typography.bodyLarge)
                    if (entry.banglaExplanation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("বাংলা ব্যাখ্যা (Bangla Explanation)", style = MaterialTheme.typography.titleMedium, color = palette.accentEmerald)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = entry.banglaExplanation,
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = NotoSansBengaliFontFamily)
                        )
                    }
                }
            }

            // Examples + Bangla Translation
            if (entry.examples.isNotEmpty()) {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Example Sentences", style = MaterialTheme.typography.titleMedium, color = palette.accentCyan)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            entry.examples.forEach { ex ->
                                Column {
                                    Text("• ${ex.english}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    if (ex.bangla.isNotBlank()) {
                                        Text(
                                            text = "  ${ex.bangla}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Synonyms & Antonyms
            if (entry.synonyms.isNotEmpty() || entry.antonyms.isNotEmpty()) {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        if (entry.synonyms.isNotEmpty()) {
                            Text("Synonyms", style = MaterialTheme.typography.titleMedium, color = palette.accentEmerald)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                entry.synonyms.forEach { syn ->
                                    AssistChip(onClick = { onLookupRelated(syn) }, label = { Text(syn) })
                                }
                            }
                        }
                        if (entry.antonyms.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Antonyms", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                entry.antonyms.forEach { ant ->
                                    AssistChip(onClick = { onLookupRelated(ant) }, label = { Text(ant) })
                                }
                            }
                        }
                    }
                }
            }

            // Word Forms, Related Words, Common Phrases, Grammar Info
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    if (entry.wordForms.isNotEmpty()) {
                        Text("Word Forms", style = MaterialTheme.typography.titleMedium)
                        Text(entry.wordForms.joinToString(" • "), style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    if (entry.relatedWords.isNotEmpty()) {
                        Text("Related Words", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            entry.relatedWords.forEach { rel ->
                                AssistChip(onClick = { onLookupRelated(rel) }, label = { Text(rel) })
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    if (entry.commonPhrases.isNotEmpty()) {
                        Text("Common Phrases", style = MaterialTheme.typography.titleMedium)
                        Text(entry.commonPhrases.joinToString("  •  "), style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    if (entry.grammarInfo.isNotBlank()) {
                        Text("Grammar Notes", style = MaterialTheme.typography.titleMedium, color = palette.accentCyan)
                        Text(entry.grammarInfo, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // AI Deep Explanation Trigger
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gemini AI Deep Explanation", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Get nuanced examples, memory hooks, and Bengali usage tips.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = { onRequestAiDeepDive(entry.word) }) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Explain")
                        }
                    }
                    if (aiExplanationState is UiState.Loading) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LiquidShimmerBox(modifier = Modifier.fillMaxWidth().height(72.dp))
                    } else if (aiExplanationState is UiState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(aiExplanationState.message, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showAddVocabDialog) {
        var collectionName by remember { mutableStateOf("Daily Essentials") }
        var difficulty by remember { mutableStateOf(entry.difficulty) }
        AlertDialog(
            onDismissRequest = { showAddVocabDialog = false },
            title = { Text("Add \"${entry.word}\" to Vocabulary") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = collectionName,
                        onValueChange = { collectionName = it },
                        label = { Text("Collection") },
                        singleLine = true
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VocabularyDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = difficulty == diff,
                                onClick = { difficulty = diff },
                                label = { Text(diff.label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddToVocabulary(entry, collectionName, difficulty)
                    showAddVocabDialog = false
                }) {
                    Text("Save Card")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddVocabDialog = false }) { Text("Cancel") }
            }
        )
    }
}
