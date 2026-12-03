package com.example.ui.home

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.audio.AccentVoice
import com.example.core.designsystem.LiquidGlassCard
import com.example.core.designsystem.SourceBadge
import com.example.data.local.LocalHistoryEntity
import com.example.domain.model.DictionaryEntry
import com.example.domain.model.SearchDirection
import com.example.domain.model.UserProfile
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    userProfileState: UiState<UserProfile?>,
    searchQuery: String,
    direction: SearchDirection,
    wordOfTheDay: DictionaryEntry?,
    popularWords: List<DictionaryEntry>,
    recentHistory: List<LocalHistoryEntity>,
    offlineWordCount: Int,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onToggleDirection: () -> Unit,
    onOpenSearchScreen: () -> Unit,
    onOpenWordDetails: (DictionaryEntry) -> Unit,
    onOpenAiTranslator: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenVocabulary: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onSpeak: (String, AccentVoice, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current
    val profile = (userProfileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.ifBlank { "Learner" } ?: "Learner"
    val dailyGoal = (profile?.learningGoal ?: 15L).toInt().coerceAtLeast(1)
    val wordsToday = (profile?.wordsLearnedToday ?: 0L).toInt()
    val streak = (profile?.streakDays ?: 1L).toInt()
    var voiceMessage by remember { mutableStateOf<String?>(null) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                onQueryChange(spoken)
                onSearchSubmit(spoken)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Liquid Glass Header + Greeting
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_liquid_glass_1796291148588),
                        contentDescription = null,
                        modifier = Modifier
                            .matchParentSize(),
                        contentScale = ContentScale.Crop,
                        alpha = if (palette.isDarkSurface) 0.42f else 0.22f
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        palette.glassSurface.copy(alpha = 0.72f),
                                        palette.glassSurfaceElevated.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Welcome back, $displayName",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Words. Meaning. Knowledge. • $offlineWordCount offline entries",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = palette.accentAmber.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "$streak d streak",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.accentAmber,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // Direction Selector Pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = true,
                                onClick = onToggleDirection,
                                modifier = Modifier.testTag("direction_toggle_chip"),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = "Switch translation direction",
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = direction.label,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            )
                            Text(
                                text = "Tap to swap",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Primary Search Focus Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                onQueryChange(it)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input"),
                            placeholder = {
                                Text(
                                    text = if (direction == SearchDirection.EN_TO_BN) {
                                        "Search English word (e.g. Epic, Serene)…"
                                    } else {
                                        "বাংলা শব্দ খুঁজুন (যেমন: মহাকাব্য)…"
                                    }
                                )
                            },
                            leadingIcon = {
                                IconButton(
                                    onClick = {
                                        if (searchQuery.isNotBlank()) onSearchSubmit(searchQuery) else onOpenSearchScreen()
                                    },
                                    modifier = Modifier.testTag("home_search_button")
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = "Search word")
                                }
                            },
                            trailingIcon = {
                                Row {
                                    IconButton(
                                        onClick = {
                                            voiceMessage = null
                                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                putExtra(
                                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                                )
                                                putExtra(
                                                    RecognizerIntent.EXTRA_LANGUAGE,
                                                    if (direction == SearchDirection.BN_TO_EN) "bn-BD" else "en-US"
                                                )
                                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a word to search")
                                            }
                                            try {
                                                voiceLauncher.launch(intent)
                                            } catch (_: Exception) {
                                                voiceMessage = "Speech recognition service unavailable on this device."
                                            }
                                        },
                                        modifier = Modifier.testTag("home_voice_button")
                                    ) {
                                        Icon(Icons.Rounded.Mic, contentDescription = "Voice search")
                                    }
                                    IconButton(
                                        onClick = onOpenScanner,
                                        modifier = Modifier.testTag("home_camera_button")
                                    ) {
                                        Icon(Icons.Rounded.CameraAlt, contentDescription = "OCR Camera scanner")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { onSearchSubmit(searchQuery) }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                focusedBorderColor = palette.accentCyan,
                                unfocusedBorderColor = palette.glassBorder
                            )
                        )
                        if (voiceMessage != null) {
                            Text(
                                text = voiceMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.accentAmber
                            )
                        }
                    }
                }
            }

            // 2. Daily Learning Goal Progress
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    val progress = (wordsToday.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Learning Goal",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$wordsToday / $dailyGoal words",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accentEmerald
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = palette.accentEmerald,
                        trackColor = palette.glassBorder.copy(alpha = 0.3f)
                    )
                }
            }

            // 3. Word of the Day
            if (wordOfTheDay != null) {
                item {
                    LiquidGlassCard(
                        elevated = true,
                        onClick = { onOpenWordDetails(wordOfTheDay) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("word_of_day_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "WORD OF THE DAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentCyan
                            )
                            SourceBadge(sourceType = wordOfTheDay.sourceType)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = wordOfTheDay.word,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${wordOfTheDay.ipa} • ${wordOfTheDay.partOfSpeech}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    onSpeak(wordOfTheDay.word, AccentVoice.US_ENGLISH, wordOfTheDay.audioUrl)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(palette.accentCyan.copy(alpha = 0.16f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "Pronounce word of the day",
                                    tint = palette.accentCyan
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = wordOfTheDay.banglaMeaning,
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = NotoSansBengaliFontFamily),
                            color = palette.accentEmerald
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = wordOfTheDay.definition,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 4. Quick Access Hub
            item {
                Text(
                    text = "Quick Workspace",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickTile(
                            title = "AI Translator",
                            subtitle = "Grammar & Explain",
                            icon = Icons.Rounded.AutoAwesome,
                            tint = palette.accentCyan,
                            onClick = onOpenAiTranslator,
                            modifier = Modifier.weight(1f).testTag("quick_ai_tile")
                        )
                        QuickTile(
                            title = "OCR Scanner",
                            subtitle = "Camera & Gallery",
                            icon = Icons.Rounded.CameraAlt,
                            tint = palette.accentSapphire,
                            onClick = onOpenScanner,
                            modifier = Modifier.weight(1f).testTag("quick_ocr_tile")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickTile(
                            title = "Vocabulary",
                            subtitle = "SRS Flashcards",
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            tint = palette.accentEmerald,
                            onClick = onOpenVocabulary,
                            modifier = Modifier.weight(1f).testTag("quick_vocab_tile")
                        )
                        QuickTile(
                            title = "Daily Quiz",
                            subtitle = "8 Practice Modes",
                            icon = Icons.Rounded.Quiz,
                            tint = palette.accentAmber,
                            onClick = onOpenQuiz,
                            modifier = Modifier.weight(1f).testTag("quick_quiz_tile")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickTile(
                            title = "Bookmarks",
                            subtitle = "Saved Words",
                            icon = Icons.Rounded.Bookmark,
                            tint = Color(0xFFF43F5E),
                            onClick = onOpenBookmarks,
                            modifier = Modifier.weight(1f)
                        )
                        QuickTile(
                            title = "History",
                            subtitle = "Recent Lookups",
                            icon = Icons.Rounded.History,
                            tint = Color(0xFF8B5CF6),
                            onClick = onOpenHistory,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 5. Recent Searches
            if (recentHistory.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Searches",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentHistory.take(8).forEach { item ->
                            AssistChip(
                                onClick = {
                                    onQueryChange(item.query)
                                    onSearchSubmit(item.query)
                                },
                                label = { Text("${item.query} • ${item.banglaPreview.take(18)}") }
                            )
                        }
                    }
                }
            }

            // 6. Popular Vocabulary
            if (popularWords.isNotEmpty()) {
                item {
                    Text(
                        text = "Popular Vocabulary",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        popularWords.forEach { entry ->
                            AssistChip(
                                onClick = { onOpenWordDetails(entry) },
                                label = { Text("${entry.word} — ${entry.banglaMeaning.substringBefore(",")}") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        onClick = onClick,
        modifier = modifier,
        contentPadding = 14.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint)
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
