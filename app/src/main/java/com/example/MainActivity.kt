package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.di.AppContainer
import com.example.core.firebase.configureAppCheck
import com.example.data.local.LocalAppPreferences
import com.example.ui.navigation.LTAppShell
import com.example.ui.splash.AnimatedSplashScreen
import com.example.ui.theme.LTDictionaryTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any optional AI calls
        configureAppCheck(applicationContext, intent)

        enableEdgeToEdge()

        setContent {
            val prefs by appContainer.settingsDataStore.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = LocalAppPreferences())

            LTDictionaryTheme(
                themeMode = prefs.themeMode,
                reducedMotion = prefs.reducedMotion
            ) {
                LTDictionaryRoot(appContainer = appContainer)
            }
        }
    }
}

@Composable
private fun LTDictionaryRoot(appContainer: AppContainer) {
    var splashDone by remember { mutableStateOf(false) }
    var seeded by remember { mutableStateOf(false) }

    // Seed offline Room dictionary off the main thread so the first frame draws immediately
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            runCatching { appContainer.dictionaryRepository.ensureSeeded() }
        }
        seeded = true
    }

    if (!splashDone || !seeded) {
        AnimatedSplashScreen(onFinished = { splashDone = true })
    } else {
        LTAppShell(appContainer = appContainer)
    }
}
