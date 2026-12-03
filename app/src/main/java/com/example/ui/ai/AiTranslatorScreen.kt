package com.example.ui.ai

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.example.domain.model.AiTranslationResult
import com.example.domain.model.DataSourceType
import com.example.domain.model.DictionaryEntry
import com.example.domain.model.SearchDirection
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiTranslatorScreen(
    direction: SearchDirection,
    translatorState: UiState<AiTranslationResult>,
    wordAiState: UiState<DictionaryEntry>,
    onToggleDirection: () -> Unit,
    onRunTranslator: (String, String) -> Unit,
    onRunAiWord: (String) -> Unit,
    onOpenWordDetails: (DictionaryEntry) -> Unit,
    onSpeak: (String, AccentVoice) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current
    val modes = remember {
        listOf(
            "Translate (EN ↔ BN)",
            "Sentence Correction",
            "Grammar Explanation",
            "Paragraph Explanation",
            "Word Deep Dive"
        )
    }
    var selectedMode by remember { mutableStateOf(modes.first()) }
    var inputText by remember { mutableStateOf("") }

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
                            Text("AI Language Studio", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                text = "Powered by Gemini via Firebase AI Logic",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentAmber
                            )
                        }
                        FilterChip(
                            selected = true,
                            onClick = onToggleDirection,
                            leadingIcon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null) },
                            label = { Text(direction.shortLabel) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        modes.forEach { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { selectedMode = mode },
                                label = { Text(mode) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_input_field"),
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(18.dp),
                        label = { Text("Enter word, sentence, or paragraph") },
                        placeholder = { Text("e.g. She don't knows how to write an epic essay.") }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (selectedMode == "Word Deep Dive") {
                                onRunAiWord(inputText)
                            } else {
                                onRunTranslator(inputText, selectedMode)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_analyze_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Analyze with AI")
                    }
                }
            }

            if (selectedMode == "Word Deep Dive") {
                when (wordAiState) {
                    UiState.Idle -> Unit
                    UiState.Loading -> item { LiquidShimmerBox(modifier = Modifier.fillMaxWidth().height(160.dp)) }
                    is UiState.Error -> item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(wordAiState.message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is UiState.Success -> item {
                        val entry = wordAiState.data
                        LiquidGlassCard(
                            elevated = true,
                            onClick = { onOpenWordDetails(entry) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SourceBadge(sourceType = DataSourceType.AI_EXPLANATION)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(entry.word, style = MaterialTheme.typography.headlineMedium)
                            Text(
                                text = entry.banglaMeaning,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoSansBengaliFontFamily),
                                color = palette.accentEmerald
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(entry.definition, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = entry.banglaExplanation,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap to view full 16-part word sheet →",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accentCyan
                            )
                        }
                    }
                }
            } else {
                when (translatorState) {
                    UiState.Idle -> item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Tips", style = MaterialTheme.typography.titleMedium, color = palette.accentCyan)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Choose Sentence Correction to polish English grammar with Bengali notes.\n• Choose Paragraph Explanation for deep bilingual breakdown.\n• All AI responses are clearly tagged as AI Explanation.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    UiState.Loading -> item {
                        LiquidShimmerBox(modifier = Modifier.fillMaxWidth().height(180.dp))
                    }
                    is UiState.Error -> item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(translatorState.message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is UiState.Success -> item {
                        val res = translatorState.data
                        LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SourceBadge(sourceType = DataSourceType.AI_EXPLANATION)
                                IconButton(onClick = { onSpeak(res.translatedText, AccentVoice.BANGLA) }) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Speak translation")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Translation", style = MaterialTheme.typography.labelLarge, color = palette.accentCyan)
                            Text(
                                text = res.translatedText,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoSansBengaliFontFamily),
                                color = palette.accentEmerald
                            )
                            if (res.correctedSentence.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Corrected / Polished English", style = MaterialTheme.typography.labelLarge, color = palette.accentCyan)
                                Text(res.correctedSentence, style = MaterialTheme.typography.bodyLarge)
                            }
                            if (res.grammarBreakdown.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Grammar Breakdown", style = MaterialTheme.typography.labelLarge, color = palette.accentCyan)
                                Text(res.grammarBreakdown, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (res.simpleBanglaNote.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("বাংলা ব্যাখ্যা", style = MaterialTheme.typography.labelLarge, color = palette.accentEmerald)
                                Text(
                                    text = res.simpleBanglaNote,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily)
                                )
                            }
                            if (res.keyVocabulary.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Key Vocabulary", style = MaterialTheme.typography.labelLarge)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    res.keyVocabulary.forEach { item ->
                                        AssistChip(onClick = { inputText = item.substringBefore("—").trim() }, label = { Text(item) })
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
