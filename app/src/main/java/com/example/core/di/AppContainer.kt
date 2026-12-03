package com.example.core.di

import android.content.Context
import com.example.R
import com.example.core.audio.SpeechManager
import com.example.core.ocr.OcrTextExtractor
import com.example.data.local.DictionaryDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.remote.AiDictionaryProvider
import com.example.data.remote.GeminiAiService
import com.example.data.remote.NetworkDictionaryProvider
import com.example.data.remote.OnlineDictionaryProvider
import com.example.data.repository.DictionaryRepository
import com.example.data.repository.UserSyncRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val databaseId: String by lazy {
        appContext.getString(R.string.firestore_database_id)
    }

    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(databaseId)
    }

    val auth: FirebaseAuth by lazy {
        Firebase.auth
    }

    val localDatabase: DictionaryDatabase by lazy {
        DictionaryDatabase.getInstance(appContext)
    }

    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(appContext)
    }

    val onlineDictionaryProvider: OnlineDictionaryProvider by lazy {
        NetworkDictionaryProvider.create()
    }

    val aiProvider: AiDictionaryProvider by lazy {
        GeminiAiService()
    }

    val speechManager: SpeechManager by lazy {
        SpeechManager(appContext)
    }

    val ocrExtractor: OcrTextExtractor by lazy {
        OcrTextExtractor()
    }

    val dictionaryRepository: DictionaryRepository by lazy {
        DictionaryRepository(
            dao = localDatabase.dictionaryDao(),
            onlineProvider = onlineDictionaryProvider,
            aiProvider = aiProvider,
            firestore = firestore,
            auth = auth
        )
    }

    val userSyncRepository: UserSyncRepository by lazy {
        UserSyncRepository(
            db = firestore,
            auth = auth
        )
    }
}
