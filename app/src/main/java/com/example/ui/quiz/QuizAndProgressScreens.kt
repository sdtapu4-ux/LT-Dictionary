package com.example.ui.quiz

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.LiquidGlassCard
import com.example.domain.model.LearningProgressDay
import com.example.domain.model.QuizResultRecord
import com.example.domain.model.QuizType
import com.example.domain.model.UserProfile
import com.example.domain.model.VocabularyDifficulty
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.viewmodel.QuizSessionState
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    session: QuizSessionState,
    historyState: UiState<List<QuizResultRecord>>,
    onStartQuiz: (QuizType, VocabularyDifficulty) -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current
    var chosenType by remember { mutableStateOf(QuizType.EN_TO_BN) }
    var chosenDifficulty by remember { mutableStateOf(VocabularyDifficulty.INTERMEDIATE) }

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
                    Text("Interactive English Quiz Lab", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Practice all 8 bilingual modes with instant explanations and cloud score tracking.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Mode", style = MaterialTheme.typography.labelLarge, color = palette.accentCyan)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuizType.entries.forEach { type ->
                            FilterChip(
                                selected = chosenType == type,
                                onClick = { chosenType = type },
                                label = { Text(type.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Difficulty", style = MaterialTheme.typography.labelLarge, color = palette.accentCyan)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VocabularyDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = chosenDifficulty == diff,
                                onClick = { chosenDifficulty = diff },
                                label = { Text(diff.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onStartQuiz(chosenType, chosenDifficulty) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_quiz_button")
                    ) {
                        Text(if (session.questions.isEmpty()) "Start Quiz" else "Restart New Quiz")
                    }
                }
            }

            if (session.questions.isNotEmpty()) {
                if (session.isFinished) {
                    item {
                        val total = session.questions.size.coerceAtLeast(1)
                        val pct = (session.correctCount * 100) / total
                        LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                            Text("Quiz Complete!", style = MaterialTheme.typography.headlineLarge, color = palette.accentEmerald)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Score: ${session.correctCount} / $total ($pct%)",
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (session.saveMessage != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(session.saveMessage, style = MaterialTheme.typography.labelLarge, color = palette.accentCyan)
                            }
                        }
                    }
                } else {
                    val q = session.questions[session.currentIndex]
                    item {
                        LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Question ${session.currentIndex + 1} / ${session.questions.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.accentCyan
                                )
                                Text(
                                    text = "Correct: ${session.correctCount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.accentEmerald
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (session.currentIndex + 1).toFloat() / session.questions.size.toFloat() },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp))
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(q.prompt, style = MaterialTheme.typography.titleLarge)
                            if (q.subtitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = q.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                q.options.forEachIndexed { idx, opt ->
                                    val answered = session.selectedOptionIndex != null
                                    val isSelected = session.selectedOptionIndex == idx
                                    val isCorrect = idx == q.correctIndex
                                    val containerColor = when {
                                        !answered -> MaterialTheme.colorScheme.surfaceVariant
                                        isCorrect -> palette.accentEmerald
                                        isSelected -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    }
                                    Button(
                                        onClick = { onSelectOption(idx) },
                                        enabled = !answered,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = containerColor,
                                            disabledContainerColor = containerColor,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            disabledContentColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = NotoSansBengaliFontFamily),
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            if (session.selectedOptionIndex != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = NotoSansBengaliFontFamily),
                                    color = palette.accentCyan
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = onNextQuestion,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (session.currentIndex + 1 >= session.questions.size) "Finish Quiz" else "Next Question"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val history = (historyState as? UiState.Success)?.data.orEmpty()
            if (history.isNotEmpty()) {
                item {
                    Text("Recent Quiz Attempts", style = MaterialTheme.typography.titleLarge)
                }
                items(history.take(8), key = { it.id }) { item ->
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(QuizType.fromRaw(item.quizType).label, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${item.difficulty} • ${item.correctCount}/${item.totalQuestions} correct • ${item.durationSeconds}s",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${item.scorePercent}%",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentEmerald
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LearningProgressScreen(
    profileState: UiState<UserProfile?>,
    progressState: UiState<List<LearningProgressDay>>,
    quizState: UiState<List<QuizResultRecord>>,
    vocabCount: Int,
    bookmarkCount: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current
    val profile = (profileState as? UiState.Success)?.data
    val days = (progressState as? UiState.Success)?.data.orEmpty()
    val quizzes = (quizState as? UiState.Success)?.data.orEmpty()
    val avgQuiz = if (quizzes.isEmpty()) 0 else quizzes.map { it.scorePercent.toInt() }.average().toInt()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Learning Analytics", style = MaterialTheme.typography.headlineMedium)
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox("Streak", "${profile?.streakDays ?: 1} days", palette.accentAmber, Modifier.weight(1f))
                    StatBox("Vocab Cards", "$vocabCount", palette.accentEmerald, Modifier.weight(1f))
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox("Bookmarks", "$bookmarkCount", palette.accentCyan, Modifier.weight(1f))
                    StatBox("Quiz Avg", if (quizzes.isEmpty()) "—" else "$avgQuiz%", palette.accentSapphire, Modifier.weight(1f))
                }
            }
            item {
                Text("Daily Activity Log", style = MaterialTheme.typography.titleLarge)
            }
            if (days.isEmpty()) {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Search words, review flashcards, or take a quiz to start recording verified daily statistics.")
                    }
                }
            } else {
                items(days, key = { it.id.ifBlank { it.dateKey } }) { day ->
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(day.dateKey, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Goal: ${day.goalTarget}",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accentCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Searched: ${day.wordsSearched} • Reviewed: ${day.wordsReviewed} • Quizzes: ${day.quizzesCompleted}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(
    label: String,
    value: String,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = tint)
    }
}
