package com.dwiido.newsapp

import android.content.Context
import com.dwiido.newsapp.data.BookmarkStore
import com.dwiido.newsapp.data.JsonFileCache
import com.dwiido.newsapp.data.NewsApi
import com.dwiido.newsapp.data.NewsJson
import com.dwiido.newsapp.data.NewsRepository
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.io.File

class AppContainer(context: Context) {
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("X-Api-Key", BuildConfig.NEWSAPI_KEY)
                    .header("User-Agent", "NewsApp-Android/1.0")
                    .build()
            )
        }
        .build()

    private val api = Retrofit.Builder()
        .baseUrl("https://newsapi.org/v2/")
        .client(client)
        .addConverterFactory(NewsJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(NewsApi::class.java)

    val repository = NewsRepository(api, JsonFileCache(File(context.cacheDir, "news")))
    val bookmarks = BookmarkStore(File(context.filesDir, "bookmarks.json"))
    val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
}
