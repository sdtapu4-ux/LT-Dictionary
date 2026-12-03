package com.example.core.di

import android.content.Context
import com.example.core.audio.SpeechManager
import com.example.core.ocr.OcrTextExtractor
import com.example.data.local.DictionaryDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.remote.AiDictionaryProvider
import com.example.data.remote.GeminiAiService
import com.example.data.remote.NetworkDictionaryProvider
import com.example.data.remote.OnlineDictionaryProvider
import com.example.data.repository.DictionaryRepository

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext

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
            appContext = appContext,
            dao = localDatabase.dictionaryDao(),
            onlineProvider = onlineDictionaryProvider,
            aiProvider = aiProvider
        )
    }
}
