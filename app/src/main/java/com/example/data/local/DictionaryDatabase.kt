package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.domain.model.AppThemeMode
import com.example.domain.model.SearchDirection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Database(
    entities = [
        OfflineWordEntity::class,
        OfflinePackEntity::class,
        LocalHistoryEntity::class,
        LocalBookmarkEntity::class,
        LocalVocabularyEntity::class,
        LocalQuizResultEntity::class,
        LocalProgressDayEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DictionaryDatabase : RoomDatabase() {
    abstract fun dictionaryDao(): DictionaryDao

    companion object {
        @Volatile
        private var INSTANCE: DictionaryDatabase? = null

        fun getInstance(context: Context): DictionaryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DictionaryDatabase::class.java,
                    "lt_dictionary_offline.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

private val Context.ltPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "lt_dictionary_settings")

data class LocalAppPreferences(
    val themeMode: AppThemeMode = AppThemeMode.DARK_GLASS,
    val reducedMotion: Boolean = false,
    val preferredDirection: SearchDirection = SearchDirection.EN_TO_BN,
    val onboardingCompleted: Boolean = false,
    val speechRate: Float = 1.0f,
    val dailyGoal: Int = 15
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val DIRECTION = stringPreferencesKey("preferred_direction")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val SPEECH_RATE_INT = intPreferencesKey("speech_rate_pct")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
    }

    val preferencesFlow: Flow<LocalAppPreferences> = context.ltPrefsDataStore.data.map { prefs ->
        LocalAppPreferences(
            themeMode = AppThemeMode.fromRaw(prefs[Keys.THEME_MODE]),
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            preferredDirection = SearchDirection.fromRaw(prefs[Keys.DIRECTION]),
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            speechRate = ((prefs[Keys.SPEECH_RATE_INT] ?: 100).coerceIn(50, 175)) / 100f,
            dailyGoal = (prefs[Keys.DAILY_GOAL] ?: 15).coerceIn(5, 200)
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.ltPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.ltPrefsDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setPreferredDirection(direction: SearchDirection) {
        context.ltPrefsDataStore.edit { it[Keys.DIRECTION] = direction.name }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.ltPrefsDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.ltPrefsDataStore.edit { it[Keys.SPEECH_RATE_INT] = (rate * 100).toInt().coerceIn(50, 175) }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.ltPrefsDataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceIn(5, 200) }
    }
}
