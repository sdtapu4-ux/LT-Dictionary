package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.di.AppContainer
import com.example.core.firebase.configureAppCheck
import com.example.data.local.LocalAppPreferences
import com.example.ui.navigation.AuthenticatedAppShell
import com.example.ui.splash.AnimatedSplashScreen
import com.example.ui.splash.OnboardingScreen
import com.example.ui.theme.LTDictionaryTheme
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any Firebase calls
        configureAppCheck(applicationContext, intent)

        enableEdgeToEdge()

        setContent {
            val prefs by appContainer.settingsDataStore.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = LocalAppPreferences())

            LTDictionaryTheme(
                themeMode = prefs.themeMode,
                reducedMotion = prefs.reducedMotion
            ) {
                LTDictionaryRoot(
                    appContainer = appContainer,
                    onboardingCompleted = prefs.onboardingCompleted
                )
            }
        }
    }
}

@Composable
private fun LTDictionaryRoot(
    appContainer: AppContainer,
    onboardingCompleted: Boolean
) {
    var splashDone by remember { mutableStateOf(false) }
    var authReady by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(null) }
    val scope = rememberCoroutineScope()

    // Warm FirebaseAuth and local Room dictionary off the main thread so the first frame draws immediately
    LaunchedEffect(Unit) {
        val initialUser = withContext(Dispatchers.IO) {
            runCatching { appContainer.dictionaryRepository.ensureSeeded() }
            Firebase.auth.currentUser
        }
        currentUser = initialUser
        authReady = true
    }

    DisposableEffect(authReady) {
        if (!authReady) {
            onDispose { }
        } else {
            val auth = Firebase.auth
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                currentUser = firebaseAuth.currentUser
            }
            auth.addAuthStateListener(listener)
            onDispose { auth.removeAuthStateListener(listener) }
        }
    }

    when {
        !splashDone || !authReady -> {
            AnimatedSplashScreen(onFinished = { splashDone = true })
        }
        !onboardingCompleted && currentUser == null -> {
            OnboardingScreen(
                onComplete = {
                    scope.launch {
                        appContainer.settingsDataStore.setOnboardingCompleted(true)
                    }
                }
            )
        }
        else -> {
            val uid = currentUser?.uid ?: MainViewModel.GUEST_USER_ID
            key(uid) {
                AuthenticatedAppShell(
                    currentUserId = uid,
                    appContainer = appContainer,
                    onSignedOut = { currentUser = Firebase.auth.currentUser },
                    onSignedIn = { currentUser = Firebase.auth.currentUser }
                )
            }
        }
    }
}
