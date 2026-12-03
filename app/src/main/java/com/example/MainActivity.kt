package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.example.ui.auth.AuthScreen
import com.example.ui.navigation.AuthenticatedAppShell
import com.example.ui.splash.AnimatedSplashScreen
import com.example.ui.splash.OnboardingScreen
import com.example.ui.theme.LTDictionaryTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val appContainer = remember { AppContainer(applicationContext) }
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
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    when {
        !splashDone -> {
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
        currentUser == null -> {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
        else -> {
            val uid = currentUser!!.uid
            key(uid) {
                AuthenticatedAppShell(
                    currentUserId = uid,
                    appContainer = appContainer,
                    onSignedOut = { currentUser = Firebase.auth.currentUser }
                )
            }
        }
    }
}
