package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class FreeDictEntryDto(
    val word: String = "",
    val phonetic: String? = null,
    val phonetics: List<FreeDictPhoneticDto> = emptyList(),
    val meanings: List<FreeDictMeaningDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FreeDictPhoneticDto(
    val text: String? = null,
    val audio: String? = null
)

@JsonClass(generateAdapter = true)
data class FreeDictMeaningDto(
    val partOfSpeech: String = "",
    val definitions: List<FreeDictDefinitionDto> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FreeDictDefinitionDto(
    val definition: String = "",
    val example: String? = null,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MyMemoryResponseDto(
    val responseData: MyMemoryDataDto? = null,
    val responseStatus: Int? = null
)

@JsonClass(generateAdapter = true)
data class MyMemoryDataDto(
    val translatedText: String? = null
)

interface FreeDictionaryRetrofitApi {
    @GET("api/v2/entries/en/{word}")
    suspend fun lookupWord(@Path("word") word: String): Response<List<FreeDictEntryDto>>
}

interface BilingualTranslateRetrofitApi {
    @GET("get")
    suspend fun translate(
        @Query("q") text: String,
        @Query("langpair") langPair: String
    ): Response<MyMemoryResponseDto>
}

interface OnlineDictionaryProvider {
    suspend fun fetchEnglishWord(word: String): FreeDictEntryDto?
    suspend fun translateText(text: String, fromLang: String, toLang: String): String?
}

class NetworkDictionaryProvider(
    private val dictApi: FreeDictionaryRetrofitApi,
    private val translateApi: BilingualTranslateRetrofitApi
) : OnlineDictionaryProvider {

    override suspend fun fetchEnglishWord(word: String): FreeDictEntryDto? {
        val cleaned = word.trim().lowercase()
        if (cleaned.isBlank()) return null
        val resp = dictApi.lookupWord(cleaned)
        if (!resp.isSuccessful) return null
        return resp.body()?.firstOrNull()
    }

    override suspend fun translateText(text: String, fromLang: String, toLang: String): String? {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return null
        val resp = translateApi.translate(cleaned, "$fromLang|$toLang")
        if (!resp.isSuccessful) return null
        return resp.body()?.responseData?.translatedText?.trim()?.takeIf { it.isNotBlank() }
    }

    companion object {
        fun create(): NetworkDictionaryProvider {
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            val dictRetrofit = Retrofit.Builder()
                .baseUrl("https://api.dictionaryapi.dev/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()

            val translateRetrofit = Retrofit.Builder()
                .baseUrl("https://api.mymemory.translated.net/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()

            return NetworkDictionaryProvider(
                dictApi = dictRetrofit.create(FreeDictionaryRetrofitApi::class.java),
                translateApi = translateRetrofit.create(BilingualTranslateRetrofitApi::class.java)
            )
        }
    }
}
