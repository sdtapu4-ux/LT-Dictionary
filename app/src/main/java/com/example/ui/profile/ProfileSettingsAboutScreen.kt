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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.core.designsystem.LiquidGlassCard
import com.example.data.local.LocalAppPreferences
import com.example.data.local.OfflineSeedData
import com.example.domain.model.AppThemeMode
import com.example.domain.model.OfflinePackInfo
import com.example.domain.model.SearchDirection
import com.example.domain.model.UserProfile
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOut
import com.example.ui.theme.LocalLiquidGlassPalette
import com.example.ui.viewmodel.UiState
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    isGuestMode: Boolean,
    profileState: UiState<UserProfile?>,
    vocabCount: Int,
    bookmarkCount: Int,
    offlineWordCount: Int,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onSignInSuccess: () -> Unit,
    onSignOutComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val palette = LocalLiquidGlassPalette.current
    val profile = (profileState as? UiState.Success)?.data
    var isSigningIn by remember { mutableStateOf(false) }
    var signInError by remember { mutableStateOf<String?>(null) }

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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (!profile?.photoURL.isNullOrBlank()) {
                            AsyncImage(
                                model = profile?.photoURL,
                                contentDescription = "Profile photo",
                                modifier = Modifier.size(64.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "User avatar",
                                modifier = Modifier.size(56.dp),
                                tint = palette.accentCyan
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.displayName?.ifBlank { "LT Learner" } ?: "LT Learner",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                text = if (isGuestMode) {
                                    "Guest Mode • All features work without login"
                                } else {
                                    profile?.email?.ifBlank { "Google Account Synced" } ?: "Google Account Synced"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$vocabCount vocab • $bookmarkCount bookmarks • $offlineWordCount offline words",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accentEmerald
                            )
                        }
                    }
                }
            }

            if (isGuestMode) {
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = palette.accentCyan)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Optional Cloud Sync", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Everything works locally without login. Sign in with Google only if you want to sync bookmarks and flashcards across Android & Web.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (signInError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = signInError ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            enabled = !isSigningIn,
                            onClick = {
                                signInError = null
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onSignInSuccess()
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        signInError = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isSigningIn = false
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("optional_google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Sign in with Google (Optional)")
                            }
                        }
                    }
                }
            }

            item {
                LiquidGlassCard(onClick = onOpenProgress, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.Analytics, contentDescription = null, tint = palette.accentCyan)
                        Column {
                            Text("Learning Progress & Stats", style = MaterialTheme.typography.titleMedium)
                            Text("Daily streaks, quiz accuracy, and review history", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item {
                LiquidGlassCard(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = palette.accentEmerald)
                        Column {
                            Text("Settings & Offline Packs", style = MaterialTheme.typography.titleMedium)
                            Text("Liquid Glass themes, offline dictionary packs & voice speed", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item {
                LiquidGlassCard(onClick = onOpenAbout, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = palette.accentAmber)
                        Column {
                            Text("About LT Dictionary", style = MaterialTheme.typography.titleMedium)
                            Text("Developed by LT Tapu Sutradhar", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (!isGuestMode) {
                item {
                    OutlinedButton(
                        onClick = {
                            signOut(credentialManager, scope, onSignOutComplete)
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button")
                    ) {
                        Icon(Icons.Rounded.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Sign Out (Use Guest Mode)")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    isGuestMode: Boolean,
    prefs: LocalAppPreferences,
    offlinePacks: List<OfflinePackInfo>,
    onThemeChange: (AppThemeMode) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onDirectionChange: (SearchDirection) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onTogglePack: (OfflinePackInfo) -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Settings & Offline Manager", style = MaterialTheme.typography.headlineMedium)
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
                    text = "Only installed packs are searchable without internet. Download additional packs below.",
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

            if (!isGuestMode) {
                item {
                    Button(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete Account & Cloud Data")
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account?") },
            text = { Text("This permanently deletes your synced vocabulary, bookmarks, quiz history, and profile from Firebase.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete Permanently") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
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
                        text = "LT Dictionary is a production-grade bilingual English–Bangla dictionary and AI language learning ecosystem combining offline Room datasets, verified online dictionary providers, Google ML Kit OCR, Android Text-to-Speech, SM-2 spaced repetition, and Firebase-synced cloud learning.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            item {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Data Source Transparency", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Every dictionary result explicitly displays whether it originates from the Offline Dictionary, Online Dictionary API (Free Dictionary API + bilingual provider), or AI Explanation (Gemini via Firebase AI Logic).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
